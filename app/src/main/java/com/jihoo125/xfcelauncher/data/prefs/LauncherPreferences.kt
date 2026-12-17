package com.jihoo125.xfcelauncher.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.jihoo125.xfcelauncher.data.model.BuiltInWallpaper
import com.jihoo125.xfcelauncher.data.model.FileManagerMode
import com.jihoo125.xfcelauncher.data.model.GestureAction
import com.jihoo125.xfcelauncher.data.model.GtkThemePreset
import com.jihoo125.xfcelauncher.data.model.IconThemePreset
import com.jihoo125.xfcelauncher.data.model.LauncherSettings
import com.jihoo125.xfcelauncher.data.model.PanelConfig
import com.jihoo125.xfcelauncher.data.model.PanelPosition
import com.jihoo125.xfcelauncher.data.model.PanelWidgetType
import com.jihoo125.xfcelauncher.data.model.WallpaperMode
import com.jihoo125.xfcelauncher.data.model.WhiskerSection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "xfce_launcher_prefs")

class LauncherPreferences(private val context: Context) {

    private object Keys {
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val ACCENT_COLOR = longPreferencesKey("accent_color")
        val ICON_THEME = stringPreferencesKey("icon_theme")
        val WALLPAPER_MODE = stringPreferencesKey("wallpaper_mode")
        val BUILTIN_WALLPAPER = stringPreferencesKey("builtin_wallpaper")
        val SOLID_WALLPAPER_COLOR = longPreferencesKey("solid_wallpaper_color")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val GLOBAL_PANEL_TRANSPARENCY = floatPreferencesKey("global_panel_transparency")

        val DESKTOP_ICON_SIZE = intPreferencesKey("desktop_icon_size")
        val DESKTOP_GRID_SPACING = intPreferencesKey("desktop_grid_spacing")
        val SHOW_ICON_LABELS = booleanPreferencesKey("show_icon_labels")
        val SNAP_TO_GRID = booleanPreferencesKey("snap_to_grid")
        val SHOW_DESKTOP_ICONS = booleanPreferencesKey("show_desktop_icons")
        val SHOW_DEFAULT_SHORTCUTS = booleanPreferencesKey("show_default_shortcuts")

        val PANELS_JSON = stringPreferencesKey("panels_json")

        val FILE_MANAGER_MODE = stringPreferencesKey("file_manager_mode")
        val DEFAULT_BROWSER_PKG = stringPreferencesKey("default_browser_pkg")
        val GESTURE_SWIPE_UP = stringPreferencesKey("gesture_swipe_up")
        val GESTURE_SWIPE_DOWN = stringPreferencesKey("gesture_swipe_down")
        val GESTURE_DOUBLE_TAP = stringPreferencesKey("gesture_double_tap")
        val WHISKER_DEFAULT_SECTION = stringPreferencesKey("whisker_default_section")
        val WHISKER_CLOSE_ON_LAUNCH = booleanPreferencesKey("whisker_close_on_launch")
        val WHISKER_SHOW_SUBTITLE = booleanPreferencesKey("whisker_show_subtitle")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val SHOW_STATUS_BAR = booleanPreferencesKey("show_status_bar")

        val FAVORITE_APPS = stringSetPreferencesKey("favorite_apps")
        val PINNED_PANEL_APPS_JSON = stringPreferencesKey("pinned_panel_apps_json")
        val SAVED_SAF_URIS_JSON = stringPreferencesKey("saved_saf_uris_json")
    }

    val settingsFlow: Flow<LauncherSettings> = context.dataStore.data
        .catch { e ->
            if (e is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw e
        }
        .map { prefs ->
            LauncherSettings(
                themePreset = prefs[Keys.THEME_PRESET]?.let { enumOrNull<GtkThemePreset>(it) }
                    ?: GtkThemePreset.GREYBIRD_LIGHT,
                darkMode = prefs[Keys.DARK_MODE] ?: false,
                accentColorArgb = prefs[Keys.ACCENT_COLOR] ?: 0xFF3584E4L,
                iconTheme = prefs[Keys.ICON_THEME]?.let { enumOrNull<IconThemePreset>(it) }
                    ?: IconThemePreset.ELEMENTARY_XFCE,
                wallpaperMode = prefs[Keys.WALLPAPER_MODE]?.let { enumOrNull<WallpaperMode>(it) }
                    ?: WallpaperMode.BUILT_IN_XFCE,
                builtInWallpaper = prefs[Keys.BUILTIN_WALLPAPER]?.let { enumOrNull<BuiltInWallpaper>(it) }
                    ?: BuiltInWallpaper.XFCE_BLUE_HORIZON,
                solidWallpaperColorArgb = prefs[Keys.SOLID_WALLPAPER_COLOR] ?: 0xFF28435CL,
                customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI]?.takeIf { it.isNotBlank() },
                globalPanelTransparency = prefs[Keys.GLOBAL_PANEL_TRANSPARENCY] ?: 0.06f,

                desktopIconSizeDp = prefs[Keys.DESKTOP_ICON_SIZE] ?: 46,
                desktopGridSpacingDp = prefs[Keys.DESKTOP_GRID_SPACING] ?: 10,
                showDesktopIconLabels = prefs[Keys.SHOW_ICON_LABELS] ?: true,
                snapToGrid = prefs[Keys.SNAP_TO_GRID] ?: true,
                showDesktopIcons = prefs[Keys.SHOW_DESKTOP_ICONS] ?: true,
                showDefaultShortcuts = prefs[Keys.SHOW_DEFAULT_SHORTCUTS] ?: true,

                panels = decodePanels(prefs[Keys.PANELS_JSON]),

                fileManagerMode = prefs[Keys.FILE_MANAGER_MODE]?.let { enumOrNull<FileManagerMode>(it) }
                    ?: FileManagerMode.BUILT_IN_THUNAR,
                defaultBrowserPackage = prefs[Keys.DEFAULT_BROWSER_PKG] ?: "",
                gestureSwipeUp = prefs[Keys.GESTURE_SWIPE_UP]?.let { enumOrNull<GestureAction>(it) }
                    ?: GestureAction.OPEN_WHISKER,
                gestureSwipeDown = prefs[Keys.GESTURE_SWIPE_DOWN]?.let { enumOrNull<GestureAction>(it) }
                    ?: GestureAction.EXPAND_NOTIFICATIONS,
                gestureDoubleTap = prefs[Keys.GESTURE_DOUBLE_TAP]?.let { enumOrNull<GestureAction>(it) }
                    ?: GestureAction.OPEN_TASK_SWITCHER,
                whiskerDefaultSection = prefs[Keys.WHISKER_DEFAULT_SECTION]?.let { enumOrNull<WhiskerSection>(it) }
                    ?: WhiskerSection.ALL,
                whiskerCloseOnLaunch = prefs[Keys.WHISKER_CLOSE_ON_LAUNCH] ?: true,
                whiskerShowPackageSubtitle = prefs[Keys.WHISKER_SHOW_SUBTITLE] ?: false,
                animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: false,
                showAndroidStatusBar = prefs[Keys.SHOW_STATUS_BAR] ?: true,

                favoriteApps = prefs[Keys.FAVORITE_APPS] ?: emptySet(),
                pinnedPanelApps = decodeStringList(prefs[Keys.PINNED_PANEL_APPS_JSON]),
                savedSafTreeUris = decodeStringList(prefs[Keys.SAVED_SAF_URIS_JSON])
            )
        }

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        context.dataStore.edit { prefs ->
            val current = LauncherSettings(
                themePreset = prefs[Keys.THEME_PRESET]?.let { enumOrNull<GtkThemePreset>(it) }
                    ?: GtkThemePreset.GREYBIRD_LIGHT,
                darkMode = prefs[Keys.DARK_MODE] ?: false,
                accentColorArgb = prefs[Keys.ACCENT_COLOR] ?: 0xFF3584E4L,
                iconTheme = prefs[Keys.ICON_THEME]?.let { enumOrNull<IconThemePreset>(it) }
                    ?: IconThemePreset.ELEMENTARY_XFCE,
                wallpaperMode = prefs[Keys.WALLPAPER_MODE]?.let { enumOrNull<WallpaperMode>(it) }
                    ?: WallpaperMode.BUILT_IN_XFCE,
                builtInWallpaper = prefs[Keys.BUILTIN_WALLPAPER]?.let { enumOrNull<BuiltInWallpaper>(it) }
                    ?: BuiltInWallpaper.XFCE_BLUE_HORIZON,
                solidWallpaperColorArgb = prefs[Keys.SOLID_WALLPAPER_COLOR] ?: 0xFF28435CL,
                customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI]?.takeIf { it.isNotBlank() },
                globalPanelTransparency = prefs[Keys.GLOBAL_PANEL_TRANSPARENCY] ?: 0.06f,
                desktopIconSizeDp = prefs[Keys.DESKTOP_ICON_SIZE] ?: 46,
                desktopGridSpacingDp = prefs[Keys.DESKTOP_GRID_SPACING] ?: 10,
                showDesktopIconLabels = prefs[Keys.SHOW_ICON_LABELS] ?: true,
                snapToGrid = prefs[Keys.SNAP_TO_GRID] ?: true,
                showDesktopIcons = prefs[Keys.SHOW_DESKTOP_ICONS] ?: true,
                showDefaultShortcuts = prefs[Keys.SHOW_DEFAULT_SHORTCUTS] ?: true,
                panels = decodePanels(prefs[Keys.PANELS_JSON]),
                fileManagerMode = prefs[Keys.FILE_MANAGER_MODE]?.let { enumOrNull<FileManagerMode>(it) }
                    ?: FileManagerMode.BUILT_IN_THUNAR,
                defaultBrowserPackage = prefs[Keys.DEFAULT_BROWSER_PKG] ?: "",
                gestureSwipeUp = prefs[Keys.GESTURE_SWIPE_UP]?.let { enumOrNull<GestureAction>(it) }
                    ?: GestureAction.OPEN_WHISKER,
                gestureSwipeDown = prefs[Keys.GESTURE_SWIPE_DOWN]?.let { enumOrNull<GestureAction>(it) }
                    ?: GestureAction.EXPAND_NOTIFICATIONS,
                gestureDoubleTap = prefs[Keys.GESTURE_DOUBLE_TAP]?.let { enumOrNull<GestureAction>(it) }
                    ?: GestureAction.OPEN_TASK_SWITCHER,
                whiskerDefaultSection = prefs[Keys.WHISKER_DEFAULT_SECTION]?.let { enumOrNull<WhiskerSection>(it) }
                    ?: WhiskerSection.ALL,
                whiskerCloseOnLaunch = prefs[Keys.WHISKER_CLOSE_ON_LAUNCH] ?: true,
                whiskerShowPackageSubtitle = prefs[Keys.WHISKER_SHOW_SUBTITLE] ?: false,
                animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: false,
                showAndroidStatusBar = prefs[Keys.SHOW_STATUS_BAR] ?: true,
                favoriteApps = prefs[Keys.FAVORITE_APPS] ?: emptySet(),
                pinnedPanelApps = decodeStringList(prefs[Keys.PINNED_PANEL_APPS_JSON]),
                savedSafTreeUris = decodeStringList(prefs[Keys.SAVED_SAF_URIS_JSON])
            )
            val next = transform(current)
            prefs[Keys.THEME_PRESET] = next.themePreset.name
            prefs[Keys.DARK_MODE] = next.darkMode
            prefs[Keys.ACCENT_COLOR] = next.accentColorArgb
            prefs[Keys.ICON_THEME] = next.iconTheme.name
            prefs[Keys.WALLPAPER_MODE] = next.wallpaperMode.name
            prefs[Keys.BUILTIN_WALLPAPER] = next.builtInWallpaper.name
            prefs[Keys.SOLID_WALLPAPER_COLOR] = next.solidWallpaperColorArgb
            prefs[Keys.CUSTOM_WALLPAPER_URI] = next.customWallpaperUri ?: ""
            prefs[Keys.GLOBAL_PANEL_TRANSPARENCY] = next.globalPanelTransparency
            prefs[Keys.DESKTOP_ICON_SIZE] = next.desktopIconSizeDp
            prefs[Keys.DESKTOP_GRID_SPACING] = next.desktopGridSpacingDp
            prefs[Keys.SHOW_ICON_LABELS] = next.showDesktopIconLabels
            prefs[Keys.SNAP_TO_GRID] = next.snapToGrid
            prefs[Keys.SHOW_DESKTOP_ICONS] = next.showDesktopIcons
            prefs[Keys.SHOW_DEFAULT_SHORTCUTS] = next.showDefaultShortcuts
            prefs[Keys.PANELS_JSON] = encodePanels(next.panels)
            prefs[Keys.FILE_MANAGER_MODE] = next.fileManagerMode.name
            prefs[Keys.DEFAULT_BROWSER_PKG] = next.defaultBrowserPackage
            prefs[Keys.GESTURE_SWIPE_UP] = next.gestureSwipeUp.name
            prefs[Keys.GESTURE_SWIPE_DOWN] = next.gestureSwipeDown.name
            prefs[Keys.GESTURE_DOUBLE_TAP] = next.gestureDoubleTap.name
            prefs[Keys.WHISKER_DEFAULT_SECTION] = next.whiskerDefaultSection.name
            prefs[Keys.WHISKER_CLOSE_ON_LAUNCH] = next.whiskerCloseOnLaunch
            prefs[Keys.WHISKER_SHOW_SUBTITLE] = next.whiskerShowPackageSubtitle
            prefs[Keys.ANIMATIONS_ENABLED] = next.animationsEnabled
            prefs[Keys.SHOW_STATUS_BAR] = next.showAndroidStatusBar
            prefs[Keys.FAVORITE_APPS] = next.favoriteApps
            prefs[Keys.PINNED_PANEL_APPS_JSON] = encodeStringList(next.pinnedPanelApps)
            prefs[Keys.SAVED_SAF_URIS_JSON] = encodeStringList(next.savedSafTreeUris)
        }
    }

    private inline fun <reified T : Enum<T>> enumOrNull(name: String): T? =
        runCatching { enumValueOf<T>(name) }.getOrNull()

    private fun encodeStringList(list: List<String>): String {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        return arr.toString()
    }

    private fun decodeStringList(json: String?): List<String> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { arr.getString(it) }
        }.getOrDefault(emptyList())
    }

    private fun encodePanels(panels: List<PanelConfig>): String {
        val arr = JSONArray()
        panels.forEach { p ->
            val obj = JSONObject()
            obj.put("id", p.id)
            obj.put("name", p.name)
            obj.put("position", p.position.name)
            obj.put("sizeDp", p.sizeDp)
            obj.put("autoHide", p.autoHide)
            obj.put("transparency", p.transparency.toDouble())
            obj.put("useCustomColor", p.useCustomColor)
            obj.put("customColorArgb", p.customColorArgb)
            val wArr = JSONArray()
            p.widgets.forEach { wArr.put(it.name) }
            obj.put("widgets", wArr)
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodePanels(json: String?): List<PanelConfig> {
        if (json.isNullOrBlank()) return listOf(PanelConfig.defaultPrimaryPanel())
        return runCatching {
            val arr = JSONArray(json)
            if (arr.length() == 0) return listOf(PanelConfig.defaultPrimaryPanel())
            List(arr.length()) { idx ->
                val obj = arr.getJSONObject(idx)
                val wArr = obj.optJSONArray("widgets")
                val widgets = if (wArr != null) {
                    buildList {
                        for (i in 0 until wArr.length()) {
                            enumOrNull<PanelWidgetType>(wArr.getString(i))?.let { add(it) }
                        }
                    }.ifEmpty { PanelConfig.defaultPrimaryWidgets() }
                } else {
                    PanelConfig.defaultPrimaryWidgets()
                }
                PanelConfig(
                    id = obj.optString("id", "panel-${idx + 1}"),
                    name = obj.optString("name", "Panel ${idx + 1}"),
                    position = enumOrNull<PanelPosition>(obj.optString("position", "TOP"))
                        ?: PanelPosition.TOP,
                    sizeDp = obj.optInt("sizeDp", 36).coerceIn(26, 60),
                    autoHide = obj.optBoolean("autoHide", false),
                    transparency = obj.optDouble("transparency", 0.06).toFloat().coerceIn(0f, 0.85f),
                    useCustomColor = obj.optBoolean("useCustomColor", false),
                    customColorArgb = obj.optLong("customColorArgb", 0xFF2B3038L),
                    widgets = widgets
                )
            }
        }.getOrDefault(listOf(PanelConfig.defaultPrimaryPanel()))
    }
}
