package com.jihoo125.xfcelauncher.viewmodel

import android.app.Application
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jihoo125.xfcelauncher.XfceLauncherApp
import com.jihoo125.xfcelauncher.data.db.AppUsageEntity
import com.jihoo125.xfcelauncher.data.db.DesktopItemEntity
import com.jihoo125.xfcelauncher.data.model.AppEntry
import com.jihoo125.xfcelauncher.data.model.DesktopItem
import com.jihoo125.xfcelauncher.data.model.DesktopItemType
import com.jihoo125.xfcelauncher.data.model.FileManagerMode
import com.jihoo125.xfcelauncher.data.model.GestureAction
import com.jihoo125.xfcelauncher.data.model.LauncherSettings
import com.jihoo125.xfcelauncher.data.model.PanelConfig
import com.jihoo125.xfcelauncher.data.model.PanelPosition
import com.jihoo125.xfcelauncher.data.model.PanelWidgetType
import com.jihoo125.xfcelauncher.data.model.WallpaperMode
import com.jihoo125.xfcelauncher.data.repo.SystemStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class InternalWindow {
    FILE_MANAGER,
    SETTINGS,
    TASK_SWITCHER
}

enum class PanelPopupType {
    NONE,
    CLOCK_CALENDAR,
    VOLUME,
    WIFI,
    NOTIFICATIONS,
    BATTERY
}

@Immutable
data class WindowUiState(
    val openWindows: List<InternalWindow> = emptyList(),
    val minimizedWindows: Set<InternalWindow> = emptySet(),
    val activeWindow: InternalWindow? = null,
    val whiskerMenuOpen: Boolean = false,
    val activePanelPopup: PanelPopupType = PanelPopupType.NONE,
    val selectedDesktopItemIds: Set<Long> = emptySet(),
    val fileManagerInitialPlace: String = "HOME",
    val settingsInitialTab: Int = 0,
    val statusMessage: String? = null
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as XfceLauncherApp
    private val db = app.database
    private val prefs = app.preferences
    val appRepository = app.appRepository
    val systemStatusRepository = app.systemStatusRepository
    val fileRepository = app.fileRepository

    val settings: StateFlow<LauncherSettings> = prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, LauncherSettings())

    val installedApps: StateFlow<List<AppEntry>> = appRepository.apps

    val desktopItems: StateFlow<List<DesktopItem>> = db.desktopItemDao().observeAll()
        .map { list -> list.map { it.toModel() } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val systemStatus: StateFlow<SystemStatus> = systemStatusRepository.status

    private val usageStatsRecentPkgs = MutableStateFlow<List<String>>(emptyList())

    val recentApps: StateFlow<List<AppEntry>> = combine(
        installedApps,
        db.appUsageDao().observeRecent(20),
        usageStatsRecentPkgs
    ) { allApps, localRecent, osRecentPkgs ->
        val byKey = allApps.associateBy { it.componentKey }
        val byPkg = allApps.associateBy { it.packageName }
        val ordered = LinkedHashMap<String, AppEntry>()
        localRecent.forEach { usage ->
            byKey[usage.componentKey]?.let { ordered[it.componentKey] = it }
        }
        osRecentPkgs.forEach { pkg ->
            byPkg[pkg]?.let { ordered.putIfAbsent(it.componentKey, it) }
        }
        ordered.values.toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val frequentApps: StateFlow<List<AppEntry>> = combine(
        installedApps,
        db.appUsageDao().observeFrequent(8)
    ) { allApps, freq ->
        val byKey = allApps.associateBy { it.componentKey }
        freq.mapNotNull { byKey[it.componentKey] }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(WindowUiState())
    val uiState: StateFlow<WindowUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            seedDefaultDesktopIconsIfNeeded()
        }
        refreshRecentUsageStats()
    }

    private suspend fun seedDefaultDesktopIconsIfNeeded() {
        if (db.desktopItemDao().count() == 0) {
            val defaults = listOf(
                DesktopItemEntity(title = "Home", type = DesktopItemType.HOME.name, target = "HOME", gridCol = 0, gridRow = 0),
                DesktopItemEntity(title = "Applications", type = DesktopItemType.APPLICATIONS.name, target = "", gridCol = 0, gridRow = 1),
                DesktopItemEntity(title = "File Manager", type = DesktopItemType.FILE_MANAGER.name, target = "HOME", gridCol = 0, gridRow = 2),
                DesktopItemEntity(title = "Downloads", type = DesktopItemType.DOWNLOADS.name, target = "DOWNLOADS", gridCol = 0, gridRow = 3),
                DesktopItemEntity(title = "Settings", type = DesktopItemType.SETTINGS.name, target = "", gridCol = 0, gridRow = 4)
            )
            db.desktopItemDao().insertAll(defaults)
        }
    }

    fun restoreDefaultDesktopIcons() {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = db.desktopItemDao().getAllSync().map { it.type }.toSet()
            val defaults = listOf(
                DesktopItemEntity(title = "Home", type = DesktopItemType.HOME.name, target = "HOME", gridCol = 0, gridRow = 0),
                DesktopItemEntity(title = "Applications", type = DesktopItemType.APPLICATIONS.name, target = "", gridCol = 0, gridRow = 1),
                DesktopItemEntity(title = "File Manager", type = DesktopItemType.FILE_MANAGER.name, target = "HOME", gridCol = 0, gridRow = 2),
                DesktopItemEntity(title = "Downloads", type = DesktopItemType.DOWNLOADS.name, target = "DOWNLOADS", gridCol = 0, gridRow = 3),
                DesktopItemEntity(title = "Settings", type = DesktopItemType.SETTINGS.name, target = "", gridCol = 0, gridRow = 4)
            )
            defaults.filter { it.type !in existing }.forEach { item ->
                val free = findFreeGridSlot(db.desktopItemDao().getAllSync().map { it.gridCol to it.gridRow }.toSet())
                db.desktopItemDao().insert(item.copy(gridCol = free.first, gridRow = free.second))
            }
        }
    }

    fun refreshRecentUsageStats() {
        viewModelScope.launch(Dispatchers.IO) {
            systemStatusRepository.updateUsageStatsPermission()
            usageStatsRecentPkgs.value = systemStatusRepository.queryRecentlyUsedPackages(16)
        }
    }

    fun onResume() {
        systemStatusRepository.start()
        refreshRecentUsageStats()
    }

    fun onPause() {
        systemStatusRepository.stop()
    }

    fun isDefaultHomeLauncher(): Boolean {
        val context = getApplication<Application>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = context.getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return rm.isRoleHeld(RoleManager.ROLE_HOME)
            }
        }
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val res = context.packageManager.resolveActivity(intent, 0)
        return res?.activityInfo?.packageName == context.packageName
    }

    fun createHomeRoleIntent(): Intent? {
        val context = getApplication<Application>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = context.getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                return rm.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return Intent(Settings.ACTION_HOME_SETTINGS)
    }

    // --- Window & Overlay controls ---

    fun toggleWhiskerMenu() {
        _uiState.update {
            it.copy(
                whiskerMenuOpen = !it.whiskerMenuOpen,
                activePanelPopup = PanelPopupType.NONE
            )
        }
    }

    fun closeAllOverlays() {
        _uiState.update {
            it.copy(
                whiskerMenuOpen = false,
                activePanelPopup = PanelPopupType.NONE,
                selectedDesktopItemIds = emptySet()
            )
        }
    }

    fun showDesktop() {
        _uiState.update {
            it.copy(
                whiskerMenuOpen = false,
                activePanelPopup = PanelPopupType.NONE,
                minimizedWindows = it.openWindows.toSet(),
                activeWindow = null
            )
        }
    }

    fun togglePanelPopup(type: PanelPopupType) {
        _uiState.update {
            val next = if (it.activePanelPopup == type) PanelPopupType.NONE else type
            it.copy(activePanelPopup = next, whiskerMenuOpen = false)
        }
        if (type == PanelPopupType.VOLUME) {
            systemStatusRepository.updateAudio()
        }
    }

    fun openFileManager(initialPlace: String = "HOME") {
        if (settings.value.fileManagerMode == FileManagerMode.SYSTEM_DOCUMENTS_UI) {
            fileRepository.openSystemFilesApp()
            return
        }
        _uiState.update { state ->
            val list = if (InternalWindow.FILE_MANAGER in state.openWindows) state.openWindows
            else state.openWindows + InternalWindow.FILE_MANAGER
            state.copy(
                openWindows = list,
                minimizedWindows = state.minimizedWindows - InternalWindow.FILE_MANAGER,
                activeWindow = InternalWindow.FILE_MANAGER,
                whiskerMenuOpen = false,
                activePanelPopup = PanelPopupType.NONE,
                fileManagerInitialPlace = initialPlace
            )
        }
    }

    fun openSettings(initialTab: Int = 0) {
        _uiState.update { state ->
            val list = if (InternalWindow.SETTINGS in state.openWindows) state.openWindows
            else state.openWindows + InternalWindow.SETTINGS
            state.copy(
                openWindows = list,
                minimizedWindows = state.minimizedWindows - InternalWindow.SETTINGS,
                activeWindow = InternalWindow.SETTINGS,
                whiskerMenuOpen = false,
                activePanelPopup = PanelPopupType.NONE,
                settingsInitialTab = initialTab
            )
        }
    }

    fun openTaskSwitcher() {
        refreshRecentUsageStats()
        _uiState.update { state ->
            val list = if (InternalWindow.TASK_SWITCHER in state.openWindows) state.openWindows
            else state.openWindows + InternalWindow.TASK_SWITCHER
            state.copy(
                openWindows = list,
                minimizedWindows = state.minimizedWindows - InternalWindow.TASK_SWITCHER,
                activeWindow = InternalWindow.TASK_SWITCHER,
                whiskerMenuOpen = false,
                activePanelPopup = PanelPopupType.NONE
            )
        }
    }

    fun focusOrToggleWindow(window: InternalWindow) {
        _uiState.update { state ->
            if (state.activeWindow == window && window !in state.minimizedWindows) {
                val nextMinimized = state.minimizedWindows + window
                val nextActive = state.openWindows.lastOrNull { it !in nextMinimized }
                state.copy(minimizedWindows = nextMinimized, activeWindow = nextActive)
            } else {
                state.copy(
                    minimizedWindows = state.minimizedWindows - window,
                    activeWindow = window,
                    whiskerMenuOpen = false,
                    activePanelPopup = PanelPopupType.NONE
                )
            }
        }
    }

    fun minimizeWindow(window: InternalWindow) {
        _uiState.update { state ->
            val nextMinimized = state.minimizedWindows + window
            val nextActive = state.openWindows.lastOrNull { it !in nextMinimized }
            state.copy(minimizedWindows = nextMinimized, activeWindow = nextActive)
        }
    }

    fun closeWindow(window: InternalWindow) {
        _uiState.update { state ->
            val nextOpen = state.openWindows - window
            val nextMinimized = state.minimizedWindows - window
            val nextActive = nextOpen.lastOrNull { it !in nextMinimized }
            state.copy(
                openWindows = nextOpen,
                minimizedWindows = nextMinimized,
                activeWindow = nextActive
            )
        }
    }

    // --- App launching & usage ---

    fun launchApp(entry: AppEntry, closeWhisker: Boolean = settings.value.whiskerCloseOnLaunch) {
        val ok = appRepository.launchApp(entry)
        if (ok) {
            recordAppLaunch(entry)
            if (closeWhisker) {
                _uiState.update { it.copy(whiskerMenuOpen = false, activePanelPopup = PanelPopupType.NONE) }
            }
        } else {
            showStatus("Unable to launch ${entry.label}")
        }
    }

    fun launchAppSplitScreenHint(entry: AppEntry) {
        // Launch with FLAG_ACTIVITY_LAUNCH_ADJACENT when supported on multi-window devices
        val context = getApplication<Application>()
        val ok = runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                setClassName(entry.packageName, entry.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or
                    Intent.FLAG_ACTIVITY_MULTIPLE_TASK
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
        if (ok) {
            recordAppLaunch(entry)
            showStatus("Opened ${entry.label} (use Android Recents to pair split-screen)")
        } else {
            launchApp(entry)
        }
    }

    private fun recordAppLaunch(entry: AppEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = db.appUsageDao().get(entry.componentKey)
            db.appUsageDao().upsert(
                AppUsageEntity(
                    componentKey = entry.componentKey,
                    packageName = entry.packageName,
                    lastLaunchedAt = System.currentTimeMillis(),
                    launchCount = (existing?.launchCount ?: 0) + 1
                )
            )
        }
    }

    fun removeFromRecentApps(componentKey: String) {
        viewModelScope.launch(Dispatchers.IO) {
            db.appUsageDao().delete(componentKey)
        }
    }

    fun openDesktopItem(item: DesktopItem) {
        when (item.type) {
            DesktopItemType.HOME -> openFileManager("HOME")
            DesktopItemType.DOWNLOADS -> openFileManager("DOWNLOADS")
            DesktopItemType.FILE_MANAGER -> openFileManager("HOME")
            DesktopItemType.APPLICATIONS -> toggleWhiskerMenu()
            DesktopItemType.SETTINGS -> openSettings(0)
            DesktopItemType.APP_SHORTCUT -> {
                val appEntry = installedApps.value.firstOrNull { it.componentKey == item.target }
                    ?: installedApps.value.firstOrNull { it.packageName == item.target.substringBefore("/") }
                if (appEntry != null) {
                    launchApp(appEntry, closeWhisker = false)
                } else {
                    showStatus("Application not installed")
                }
            }
            DesktopItemType.WEB_SHORTCUT -> {
                val url = item.target.let {
                    if (it.startsWith("http://") || it.startsWith("https://")) it else "https://$it"
                }
                runCatching {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        val prefBrowser = settings.value.defaultBrowserPackage
                        if (prefBrowser.isNotBlank()) setPackage(prefBrowser)
                    }
                    getApplication<Application>().startActivity(intent)
                }.onFailure {
                    runCatching {
                        val fallback = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        getApplication<Application>().startActivity(fallback)
                    }
                }
            }
            DesktopItemType.FOLDER_SHORTCUT -> {
                openFileManager(item.target.ifBlank { "HOME" })
            }
        }
    }

    // --- Desktop icon management ---

    fun selectDesktopItem(id: Long, additive: Boolean = false) {
        _uiState.update { state ->
            val next = if (additive) {
                if (id in state.selectedDesktopItemIds) state.selectedDesktopItemIds - id
                else state.selectedDesktopItemIds + id
            } else {
                setOf(id)
            }
            state.copy(selectedDesktopItemIds = next, activePanelPopup = PanelPopupType.NONE)
        }
    }

    fun clearDesktopSelection() {
        _uiState.update { it.copy(selectedDesktopItemIds = emptySet()) }
    }

    fun moveDesktopItem(id: Long, targetCol: Int, targetRow: Int, maxCols: Int, maxRows: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val all = db.desktopItemDao().getAllSync()
            val clampedCol = targetCol.coerceIn(0, (maxCols - 1).coerceAtLeast(0))
            val clampedRow = targetRow.coerceIn(0, (maxRows - 1).coerceAtLeast(0))
            val occupied = all.filter { it.id != id }.map { it.gridCol to it.gridRow }.toSet()
            val finalPos = if ((clampedCol to clampedRow) !in occupied) {
                clampedCol to clampedRow
            } else {
                findNearestFreeSlot(clampedCol, clampedRow, occupied, maxCols.coerceAtLeast(4), maxRows.coerceAtLeast(6))
            }
            db.desktopItemDao().updatePosition(id, finalPos.first, finalPos.second)
        }
    }

    fun addAppToDesktop(entry: AppEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            val all = db.desktopItemDao().getAllSync()
            if (all.any { it.type == DesktopItemType.APP_SHORTCUT.name && it.target == entry.componentKey }) {
                showStatus("${entry.label} is already on the desktop")
                return@launch
            }
            val occupied = all.map { it.gridCol to it.gridRow }.toSet()
            val slot = findFreeGridSlot(occupied)
            db.desktopItemDao().insert(
                DesktopItemEntity(
                    title = entry.label,
                    type = DesktopItemType.APP_SHORTCUT.name,
                    target = entry.componentKey,
                    gridCol = slot.first,
                    gridRow = slot.second
                )
            )
            showStatus("Added ${entry.label} to Desktop")
        }
    }

    fun addWebShortcutToDesktop(title: String, url: String) {
        if (title.isBlank() || url.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            val occupied = db.desktopItemDao().getAllSync().map { it.gridCol to it.gridRow }.toSet()
            val slot = findFreeGridSlot(occupied)
            db.desktopItemDao().insert(
                DesktopItemEntity(
                    title = title.trim(),
                    type = DesktopItemType.WEB_SHORTCUT.name,
                    target = url.trim(),
                    gridCol = slot.first,
                    gridRow = slot.second
                )
            )
            showStatus("Created shortcut \"$title\"")
        }
    }

    fun addFolderShortcutToDesktop(title: String, targetUriOrPath: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val occupied = db.desktopItemDao().getAllSync().map { it.gridCol to it.gridRow }.toSet()
            val slot = findFreeGridSlot(occupied)
            db.desktopItemDao().insert(
                DesktopItemEntity(
                    title = title.ifBlank { "Folder" },
                    type = DesktopItemType.FOLDER_SHORTCUT.name,
                    target = targetUriOrPath,
                    gridCol = slot.first,
                    gridRow = slot.second
                )
            )
        }
    }

    fun renameDesktopItem(id: Long, newTitle: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            db.desktopItemDao().rename(id, newTitle.trim())
        }
    }

    fun deleteDesktopItem(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            db.desktopItemDao().deleteById(id)
        }
        _uiState.update { it.copy(selectedDesktopItemIds = it.selectedDesktopItemIds - id) }
    }

    fun autoArrangeDesktopIcons(maxRows: Int = 6) {
        viewModelScope.launch(Dispatchers.IO) {
            val rows = maxRows.coerceAtLeast(4)
            val all = db.desktopItemDao().getAllSync()
                .sortedWith(compareBy<DesktopItemEntity> { it.type != DesktopItemType.HOME.name }
                    .thenBy { it.title.lowercase() })
            all.forEachIndexed { idx, item ->
                val col = idx / rows
                val row = idx % rows
                db.desktopItemDao().updatePosition(item.id, col, row)
            }
            showStatus("Desktop icons arranged")
        }
    }

    private fun findFreeGridSlot(occupied: Set<Pair<Int, Int>>, maxRows: Int = 6): Pair<Int, Int> {
        for (col in 0..12) {
            for (row in 0 until maxRows) {
                if ((col to row) !in occupied) return col to row
            }
        }
        return 0 to 0
    }

    private fun findNearestFreeSlot(
        col: Int,
        row: Int,
        occupied: Set<Pair<Int, Int>>,
        maxCols: Int,
        maxRows: Int
    ): Pair<Int, Int> {
        var best = col to row
        var bestDist = Int.MAX_VALUE
        for (c in 0 until maxCols) {
            for (r in 0 until maxRows) {
                if ((c to r) !in occupied) {
                    val d = (c - col) * (c - col) + (r - row) * (r - row)
                    if (d < bestDist) {
                        bestDist = d
                        best = c to r
                    }
                }
            }
        }
        return best
    }

    // --- Favorites, Pinned panel apps, SAF, & Settings ---

    fun toggleFavorite(componentKey: String) {
        updateSettings { s ->
            val next = if (componentKey in s.favoriteApps) s.favoriteApps - componentKey
            else s.favoriteApps + componentKey
            s.copy(favoriteApps = next)
        }
    }

    fun togglePinnedPanelApp(componentKey: String) {
        updateSettings { s ->
            val next = if (componentKey in s.pinnedPanelApps) s.pinnedPanelApps - componentKey
            else s.pinnedPanelApps + componentKey
            s.copy(pinnedPanelApps = next)
        }
    }

    fun addSafTreeUri(uriString: String) {
        updateSettings { s ->
            if (uriString in s.savedSafTreeUris) s
            else s.copy(savedSafTreeUris = s.savedSafTreeUris + uriString)
        }
    }

    fun removeSafTreeUri(uriString: String) {
        updateSettings { s -> s.copy(savedSafTreeUris = s.savedSafTreeUris - uriString) }
    }

    fun setCustomWallpaperUri(uriString: String) {
        updateSettings { s ->
            s.copy(
                wallpaperMode = WallpaperMode.CUSTOM_IMAGE,
                customWallpaperUri = uriString
            )
        }
        showStatus("Wallpaper updated")
    }

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch(Dispatchers.IO) {
            prefs.updateSettings(transform)
        }
    }

    fun addNewPanel() {
        updateSettings { s ->
            val existingPositions = s.panels.map { it.position }.toSet()
            val pos = listOf(
                PanelPosition.BOTTOM,
                PanelPosition.LEFT,
                PanelPosition.RIGHT,
                PanelPosition.TOP
            ).firstOrNull { it !in existingPositions } ?: PanelPosition.BOTTOM
            val nextNum = s.panels.size + 1
            val newPanel = PanelConfig(
                id = "panel-${System.currentTimeMillis()}",
                name = "Panel $nextNum (${pos.label})",
                position = pos,
                sizeDp = if (pos.isVertical) 42 else 36,
                transparency = s.globalPanelTransparency,
                widgets = PanelConfig.defaultDockWidgets()
            )
            s.copy(panels = s.panels + newPanel)
        }
    }

    fun updatePanel(panel: PanelConfig) {
        updateSettings { s ->
            s.copy(panels = s.panels.map { if (it.id == panel.id) panel else it })
        }
    }

    fun removePanel(panelId: String) {
        updateSettings { s ->
            if (s.panels.size <= 1) s
            else s.copy(panels = s.panels.filterNot { it.id == panelId })
        }
    }

    fun movePanelWidget(panelId: String, fromIdx: Int, toIdx: Int) {
        updateSettings { s ->
            s.copy(
                panels = s.panels.map { panel ->
                    if (panel.id != panelId) panel
                    else {
                        val list = panel.widgets.toMutableList()
                        if (fromIdx in list.indices && toIdx in list.indices) {
                            val item = list.removeAt(fromIdx)
                            list.add(toIdx, item)
                        }
                        panel.copy(widgets = list)
                    }
                }
            )
        }
    }

    fun togglePanelWidget(panelId: String, widget: PanelWidgetType) {
        updateSettings { s ->
            s.copy(
                panels = s.panels.map { panel ->
                    if (panel.id != panelId) panel
                    else {
                        val next = if (widget in panel.widgets) {
                            if (panel.widgets.size > 1) panel.widgets - widget else panel.widgets
                        } else {
                            panel.widgets + widget
                        }
                        panel.copy(widgets = next)
                    }
                }
            )
        }
    }

    fun performGesture(action: GestureAction, context: Context) {
        when (action) {
            GestureAction.NONE -> Unit
            GestureAction.OPEN_WHISKER -> toggleWhiskerMenu()
            GestureAction.OPEN_TASK_SWITCHER -> openTaskSwitcher()
            GestureAction.OPEN_FILE_MANAGER -> openFileManager("HOME")
            GestureAction.OPEN_SETTINGS -> openSettings(0)
            GestureAction.EXPAND_NOTIFICATIONS -> expandNotificationShade(context)
            GestureAction.TOGGLE_DESKTOP_ICONS -> updateSettings { it.copy(showDesktopIcons = !it.showDesktopIcons) }
        }
    }

    fun expandNotificationShade(context: Context) {
        runCatching {
            val sbService = context.getSystemService("statusbar")
            val clazz = Class.forName("android.app.StatusBarManager")
            val method = clazz.getMethod("expandNotificationsPanel")
            method.invoke(sbService)
        }.onFailure {
            showStatus("Swipe from top edge to open Android notifications")
        }
    }

    suspend fun loadIconBitmap(entry: AppEntry, sizePx: Int = 96): Bitmap? =
        appRepository.loadIconBitmap(entry, sizePx)

    fun showStatus(message: String?) {
        _uiState.update { it.copy(statusMessage = message) }
    }
}
