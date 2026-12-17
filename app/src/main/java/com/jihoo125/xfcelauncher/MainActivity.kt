package com.jihoo125.xfcelauncher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jihoo125.xfcelauncher.data.model.PanelPosition
import com.jihoo125.xfcelauncher.ui.desktop.DesktopSurface
import com.jihoo125.xfcelauncher.ui.desktop.DesktopWallpaperLayer
import com.jihoo125.xfcelauncher.ui.files.FileManagerWindow
import com.jihoo125.xfcelauncher.ui.menu.WhiskerMenuOverlay
import com.jihoo125.xfcelauncher.ui.panel.PanelSystemPopup
import com.jihoo125.xfcelauncher.ui.panel.XfcePanelBar
import com.jihoo125.xfcelauncher.ui.settings.SettingsWindow
import com.jihoo125.xfcelauncher.ui.switcher.TaskSwitcherWindow
import com.jihoo125.xfcelauncher.ui.theme.LocalXfceColors
import com.jihoo125.xfcelauncher.ui.theme.XfceTheme
import com.jihoo125.xfcelauncher.viewmodel.InternalWindow
import com.jihoo125.xfcelauncher.viewmodel.LauncherViewModel
import com.jihoo125.xfcelauncher.viewmodel.PanelPopupType
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val state = viewModel.uiState.value
                when {
                    state.whiskerMenuOpen || state.activePanelPopup != PanelPopupType.NONE -> {
                        viewModel.closeAllOverlays()
                    }
                    state.activeWindow != null -> {
                        viewModel.closeWindow(state.activeWindow)
                    }
                    state.selectedDesktopItemIds.isNotEmpty() -> {
                        viewModel.clearDesktopSelection()
                    }
                    // Home launchers do not exit on back press when already on empty desktop
                }
            }
        })

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            LaunchedEffect(settings.showAndroidStatusBar) {
                val controller = WindowInsetsControllerCompat(window, window.decorView)
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                if (settings.showAndroidStatusBar) {
                    controller.show(WindowInsetsCompat.Type.statusBars())
                } else {
                    controller.hide(WindowInsetsCompat.Type.statusBars())
                }
            }

            XfceTheme(
                preset = settings.themePreset,
                darkModeOverride = settings.darkMode,
                accentColorArgb = settings.accentColorArgb
            ) {
                XfceDesktopRoot(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }

    override fun onPause() {
        super.onPause()
        viewModel.onPause()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Pressing Home key while already on XFCE Launcher closes menus & reveals desktop cleanly
        viewModel.closeAllOverlays()
    }
}

@Composable
private fun XfceDesktopRoot(viewModel: LauncherViewModel) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val desktopItems by viewModel.desktopItems.collectAsStateWithLifecycle()
    val recentApps by viewModel.recentApps.collectAsStateWithLifecycle()
    val frequentApps by viewModel.frequentApps.collectAsStateWithLifecycle()
    val systemStatus by viewModel.systemStatus.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalXfceColors.current

    var isDefaultHome by remember { mutableStateOf(viewModel.isDefaultHomeLauncher()) }

    val homeRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        isDefaultHome = viewModel.isDefaultHomeLauncher()
    }

    val wallpaperPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.setCustomWallpaperUri(uri.toString())
        }
    }

    val safTreePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            viewModel.addSafTreeUri(uri.toString())
            viewModel.showStatus("Mounted folder via Android SAF")
        }
    }

    val appsByKey = remember(installedApps) { installedApps.associateBy { it.componentKey } }

    // Quick launch apps: user-pinned panel apps first, then frequent apps fallback
    val quickLaunchApps = remember(settings.pinnedPanelApps, frequentApps, appsByKey) {
        val pinned = settings.pinnedPanelApps.mapNotNull { appsByKey[it] }
        if (pinned.isNotEmpty()) pinned else frequentApps.take(4)
    }

    // Auto-clear transient status banner
    LaunchedEffect(uiState.statusMessage) {
        if (uiState.statusMessage != null) {
            delay(2600L)
            viewModel.showStatus(null)
        }
    }

    val topPanels = remember(settings.panels) { settings.panels.filter { it.position == PanelPosition.TOP } }
    val bottomPanels = remember(settings.panels) { settings.panels.filter { it.position == PanelPosition.BOTTOM } }
    val leftPanels = remember(settings.panels) { settings.panels.filter { it.position == PanelPosition.LEFT } }
    val rightPanels = remember(settings.panels) { settings.panels.filter { it.position == PanelPosition.RIGHT } }

    val primaryPosition = settings.panels.firstOrNull()?.position ?: PanelPosition.TOP

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Wallpaper layer (draws behind system bars too)
        DesktopWallpaperLayer(settings = settings)

        // 2. Main Desktop + Multi-Panel Shell (respecting safe drawing / status & nav bars)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // Top Panels
            topPanels.forEach { panel ->
                XfcePanelBar(
                    panel = panel,
                    systemStatus = systemStatus,
                    uiState = uiState,
                    quickLaunchApps = quickLaunchApps,
                    recentApps = recentApps,
                    iconTheme = settings.iconTheme,
                    appRepository = viewModel.appRepository,
                    onToggleWhisker = { viewModel.toggleWhiskerMenu() },
                    onShowDesktop = { viewModel.showDesktop() },
                    onLaunchApp = { viewModel.launchApp(it) },
                    onFocusWindow = { viewModel.focusOrToggleWindow(it) },
                    onOpenTaskSwitcher = { viewModel.openTaskSwitcher() },
                    onTogglePopup = { viewModel.togglePanelPopup(it) }
                )
            }

            // Middle row: Left Panels + Desktop Workspace + Right Panels
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                leftPanels.forEach { panel ->
                    XfcePanelBar(
                        panel = panel,
                        systemStatus = systemStatus,
                        uiState = uiState,
                        quickLaunchApps = quickLaunchApps,
                        recentApps = recentApps,
                        iconTheme = settings.iconTheme,
                        appRepository = viewModel.appRepository,
                        onToggleWhisker = { viewModel.toggleWhiskerMenu() },
                        onShowDesktop = { viewModel.showDesktop() },
                        onLaunchApp = { viewModel.launchApp(it) },
                        onFocusWindow = { viewModel.focusOrToggleWindow(it) },
                        onOpenTaskSwitcher = { viewModel.openTaskSwitcher() },
                        onTogglePopup = { viewModel.togglePanelPopup(it) }
                    )
                }

                // Interactive Desktop Workspace + Internal Windows + Overlays
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    DesktopSurface(
                        items = desktopItems,
                        installedAppsByKey = appsByKey,
                        selectedIds = uiState.selectedDesktopItemIds,
                        settings = settings,
                        appRepository = viewModel.appRepository,
                        onSelectItem = { viewModel.selectDesktopItem(it) },
                        onClearSelection = { viewModel.closeAllOverlays() },
                        onOpenItem = { viewModel.openDesktopItem(it) },
                        onMoveItem = { id, c, r, mc, mr -> viewModel.moveDesktopItem(id, c, r, mc, mr) },
                        onRenameItem = { id, title -> viewModel.renameDesktopItem(id, title) },
                        onDeleteItem = { viewModel.deleteDesktopItem(it) },
                        onCreateWebShortcut = { t, u -> viewModel.addWebShortcutToDesktop(t, u) },
                        onArrangeIcons = { rows -> viewModel.autoArrangeDesktopIcons(rows) },
                        onRestoreDefaults = { viewModel.restoreDefaultDesktopIcons() },
                        onOpenApplications = { viewModel.toggleWhiskerMenu() },
                        onOpenFileManager = { viewModel.openFileManager("HOME") },
                        onOpenDesktopSettings = { viewModel.openSettings(1) },
                        onOpenWallpaperSettings = { viewModel.openSettings(0) },
                        onOpenAppInfo = { pkg -> viewModel.appRepository.openAppInfo(pkg) },
                        onGestureSwipeUp = { viewModel.performGesture(settings.gestureSwipeUp, context) },
                        onGestureSwipeDown = { viewModel.performGesture(settings.gestureSwipeDown, context) },
                        onGestureDoubleTap = { viewModel.performGesture(settings.gestureDoubleTap, context) }
                    )

                    // Active Internal XFCE Desktop Window
                    val activeWin = uiState.activeWindow
                    if (activeWin != null && activeWin !in uiState.minimizedWindows) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x33000000))
                                .padding(8.dp)
                                .zIndex(20f),
                            contentAlignment = Alignment.Center
                        ) {
                            when (activeWin) {
                                InternalWindow.FILE_MANAGER -> FileManagerWindow(
                                    initialPlace = uiState.fileManagerInitialPlace,
                                    savedSafTreeUris = settings.savedSafTreeUris,
                                    fileRepository = viewModel.fileRepository,
                                    onRequestSafTree = { safTreePickerLauncher.launch(null) },
                                    onRemoveSafUri = { viewModel.removeSafTreeUri(it) },
                                    onPinFolderToDesktop = { t, target -> viewModel.addFolderShortcutToDesktop(t, target) },
                                    onShowStatus = { viewModel.showStatus(it) },
                                    onMinimize = { viewModel.minimizeWindow(InternalWindow.FILE_MANAGER) },
                                    onClose = { viewModel.closeWindow(InternalWindow.FILE_MANAGER) }
                                )

                                InternalWindow.SETTINGS -> SettingsWindow(
                                    initialTab = uiState.settingsInitialTab,
                                    settings = settings,
                                    installedApps = installedApps,
                                    isDefaultHome = isDefaultHome,
                                    onRequestHomeRole = {
                                        viewModel.createHomeRoleIntent()?.let { homeRoleLauncher.launch(it) }
                                    },
                                    onPickCustomWallpaper = { wallpaperPickerLauncher.launch(arrayOf("image/*")) },
                                    onUpdateSettings = { viewModel.updateSettings(it) },
                                    onAddPanel = { viewModel.addNewPanel() },
                                    onUpdatePanel = { viewModel.updatePanel(it) },
                                    onRemovePanel = { viewModel.removePanel(it) },
                                    onMovePanelWidget = { pid, f, t -> viewModel.movePanelWidget(pid, f, t) },
                                    onTogglePanelWidget = { pid, w -> viewModel.togglePanelWidget(pid, w) },
                                    onRestoreDesktopIcons = { viewModel.restoreDefaultDesktopIcons() },
                                    onArrangeDesktopIcons = { viewModel.autoArrangeDesktopIcons() },
                                    onMinimize = { viewModel.minimizeWindow(InternalWindow.SETTINGS) },
                                    onClose = { viewModel.closeWindow(InternalWindow.SETTINGS) }
                                )

                                InternalWindow.TASK_SWITCHER -> TaskSwitcherWindow(
                                    uiState = uiState,
                                    recentApps = recentApps,
                                    hasUsageAccess = systemStatus.hasUsageStatsPermission,
                                    iconTheme = settings.iconTheme,
                                    appRepository = viewModel.appRepository,
                                    onFocusWindow = { viewModel.focusOrToggleWindow(it) },
                                    onCloseInternalWindow = { viewModel.closeWindow(it) },
                                    onSwitchApp = {
                                        viewModel.closeWindow(InternalWindow.TASK_SWITCHER)
                                        viewModel.launchApp(it)
                                    },
                                    onLaunchSplitScreen = {
                                        viewModel.closeWindow(InternalWindow.TASK_SWITCHER)
                                        viewModel.launchAppSplitScreenHint(it)
                                    },
                                    onRemoveRecent = { viewModel.removeFromRecentApps(it) },
                                    onOpenUsageAccess = { viewModel.systemStatusRepository.openUsageAccessSettings() },
                                    onRefresh = { viewModel.refreshRecentUsageStats() },
                                    onMinimize = { viewModel.minimizeWindow(InternalWindow.TASK_SWITCHER) },
                                    onClose = { viewModel.closeWindow(InternalWindow.TASK_SWITCHER) }
                                )
                            }
                        }
                    }

                    // Whisker Menu Overlay (anchored to primary panel side)
                    if (uiState.whiskerMenuOpen) {
                        val whiskerAlign = when (primaryPosition) {
                            PanelPosition.BOTTOM -> Alignment.BottomStart
                            PanelPosition.RIGHT -> Alignment.TopEnd
                            else -> Alignment.TopStart
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(35f)
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) { viewModel.closeAllOverlays() }
                                .padding(4.dp),
                            contentAlignment = whiskerAlign
                        ) {
                            Box(
                                modifier = Modifier.clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) { /* consume tap inside menu */ }
                            ) {
                                WhiskerMenuOverlay(
                                    allApps = installedApps,
                                    recentApps = recentApps,
                                    settings = settings,
                                    appRepository = viewModel.appRepository,
                                    onLaunchApp = { viewModel.launchApp(it) },
                                    onLaunchSplitScreen = { viewModel.launchAppSplitScreenHint(it) },
                                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                                    onAddToDesktop = { viewModel.addAppToDesktop(it) },
                                    onTogglePinPanel = { viewModel.togglePinnedPanelApp(it) },
                                    onOpenAppInfo = { viewModel.appRepository.openAppInfo(it) },
                                    onUninstallApp = { viewModel.appRepository.requestUninstall(it) },
                                    onOpenSettings = { viewModel.openSettings(0) },
                                    onOpenFileManager = { viewModel.openFileManager("HOME") },
                                    onRefreshApps = {
                                        viewModel.appRepository.refreshAppsAsync()
                                        viewModel.showStatus("Reloaded installed applications")
                                    },
                                    onDismiss = { viewModel.closeAllOverlays() }
                                )
                            }
                        }
                    }

                    // System Tray Popups (Clock/Calendar, Volume, Wi-Fi, Battery, Notifications)
                    if (uiState.activePanelPopup != PanelPopupType.NONE) {
                        val popupAlign = when (primaryPosition) {
                            PanelPosition.BOTTOM -> Alignment.BottomEnd
                            PanelPosition.LEFT -> Alignment.BottomStart
                            else -> Alignment.TopEnd
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(40f)
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) { viewModel.closeAllOverlays() }
                                .padding(6.dp),
                            contentAlignment = popupAlign
                        ) {
                            Box(
                                modifier = Modifier.clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) { /* consume */ }
                            ) {
                                PanelSystemPopup(
                                    popupType = uiState.activePanelPopup,
                                    systemStatus = systemStatus,
                                    onSetMediaVolume = { viewModel.systemStatusRepository.setMediaVolume(it) },
                                    onSetRingVolume = { viewModel.systemStatusRepository.setRingVolume(it) },
                                    onOpenWifiSettings = { viewModel.systemStatusRepository.openWifiSettings() },
                                    onOpenSoundSettings = { viewModel.systemStatusRepository.openSystemSoundSettings() },
                                    onOpenBatterySettings = { viewModel.systemStatusRepository.openBatterySettings() },
                                    onExpandNotifications = { viewModel.expandNotificationShade(context) },
                                    onOpenNotificationSettings = { viewModel.systemStatusRepository.openNotificationSettings() },
                                    onDismiss = { viewModel.closeAllOverlays() }
                                )
                            }
                        }
                    }

                    // Subtle XFCE Notification Toast Banner
                    uiState.statusMessage?.let { msg ->
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(12.dp)
                                .zIndex(60f)
                                .clip(RoundedCornerShape(colors.cornerRadius))
                                .background(colors.panelBg.copy(alpha = 0.94f))
                                .border(1.dp, colors.accent, RoundedCornerShape(colors.cornerRadius))
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(text = msg, color = colors.panelFg, fontSize = 12.sp)
                        }
                    }
                }

                rightPanels.forEach { panel ->
                    XfcePanelBar(
                        panel = panel,
                        systemStatus = systemStatus,
                        uiState = uiState,
                        quickLaunchApps = quickLaunchApps,
                        recentApps = recentApps,
                        iconTheme = settings.iconTheme,
                        appRepository = viewModel.appRepository,
                        onToggleWhisker = { viewModel.toggleWhiskerMenu() },
                        onShowDesktop = { viewModel.showDesktop() },
                        onLaunchApp = { viewModel.launchApp(it) },
                        onFocusWindow = { viewModel.focusOrToggleWindow(it) },
                        onOpenTaskSwitcher = { viewModel.openTaskSwitcher() },
                        onTogglePopup = { viewModel.togglePanelPopup(it) }
                    )
                }
            }

            // Bottom Panels
            bottomPanels.forEach { panel ->
                XfcePanelBar(
                    panel = panel,
                    systemStatus = systemStatus,
                    uiState = uiState,
                    quickLaunchApps = quickLaunchApps,
                    recentApps = recentApps,
                    iconTheme = settings.iconTheme,
                    appRepository = viewModel.appRepository,
                    onToggleWhisker = { viewModel.toggleWhiskerMenu() },
                    onShowDesktop = { viewModel.showDesktop() },
                    onLaunchApp = { viewModel.launchApp(it) },
                    onFocusWindow = { viewModel.focusOrToggleWindow(it) },
                    onOpenTaskSwitcher = { viewModel.openTaskSwitcher() },
                    onTogglePopup = { viewModel.togglePanelPopup(it) }
                )
            }
        }
    }
}
