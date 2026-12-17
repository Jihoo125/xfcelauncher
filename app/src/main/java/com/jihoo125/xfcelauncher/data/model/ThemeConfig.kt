package com.jihoo125.xfcelauncher.data.model

import androidx.compose.runtime.Immutable

enum class GtkThemePreset(val displayName: String, val isDark: Boolean) {
    GREYBIRD_LIGHT("Greybird (XFCE Default)", false),
    GREYBIRD_DARK("Greybird Dark", true),
    ADWAITA_LIGHT("Adwaita", false),
    ADWAITA_DARK("Adwaita Dark", true),
    XFCE_CLASSIC("XFCE Classic (Raleigh)", false),
    XFCE_DUSK("XFCE Dusk", true)
}

enum class IconThemePreset(val displayName: String) {
    ELEMENTARY_XFCE("elementary-xfce"),
    TANGO_CLASSIC("Tango Classic"),
    PAPIRUS_FLAT("Papirus"),
    SYSTEM_NATIVE("Android Native")
}

enum class WallpaperMode(val displayName: String) {
    BUILT_IN_XFCE("XFCE Wallpaper"),
    SOLID_COLOR("Solid Color"),
    CUSTOM_IMAGE("Custom Image"),
    ANDROID_SYSTEM("Android System Wallpaper")
}

enum class BuiltInWallpaper(val displayName: String) {
    XFCE_BLUE_HORIZON("XFCE Blue Horizon"),
    XFCE_SLATE_GRID("XFCE Slate Grid"),
    XFCE_MOUNTAIN_DUSK("XFCE Mountain Dusk"),
    XFCE_CLASSIC_TEAL("XFCE 4.12 Classic Teal"),
    XFCE_MINIMAL_GREY("Greybird Minimal")
}

enum class GestureAction(val displayName: String) {
    NONE("None"),
    OPEN_WHISKER("Open Applications Menu"),
    OPEN_TASK_SWITCHER("Open Task Switcher"),
    OPEN_FILE_MANAGER("Open File Manager"),
    OPEN_SETTINGS("Open Settings"),
    EXPAND_NOTIFICATIONS("Expand Android Notifications"),
    TOGGLE_DESKTOP_ICONS("Toggle Desktop Icons")
}

enum class FileManagerMode(val displayName: String) {
    BUILT_IN_THUNAR("Built-in Thunar File Manager"),
    SYSTEM_DOCUMENTS_UI("Android System File Manager")
}

@Immutable
data class LauncherSettings(
    // Appearance
    val themePreset: GtkThemePreset = GtkThemePreset.GREYBIRD_LIGHT,
    val darkMode: Boolean = false,
    val accentColorArgb: Long = 0xFF3584E4L,
    val iconTheme: IconThemePreset = IconThemePreset.ELEMENTARY_XFCE,
    val wallpaperMode: WallpaperMode = WallpaperMode.BUILT_IN_XFCE,
    val builtInWallpaper: BuiltInWallpaper = BuiltInWallpaper.XFCE_BLUE_HORIZON,
    val solidWallpaperColorArgb: Long = 0xFF28435CL,
    val customWallpaperUri: String? = null,
    val globalPanelTransparency: Float = 0.06f,

    // Desktop
    val desktopIconSizeDp: Int = 46,
    val desktopGridSpacingDp: Int = 10,
    val showDesktopIconLabels: Boolean = true,
    val snapToGrid: Boolean = true,
    val showDesktopIcons: Boolean = true,
    val showDefaultShortcuts: Boolean = true,

    // Panels
    val panels: List<PanelConfig> = listOf(PanelConfig.defaultPrimaryPanel()),

    // Behavior
    val fileManagerMode: FileManagerMode = FileManagerMode.BUILT_IN_THUNAR,
    val defaultBrowserPackage: String = "",
    val gestureSwipeUp: GestureAction = GestureAction.OPEN_WHISKER,
    val gestureSwipeDown: GestureAction = GestureAction.EXPAND_NOTIFICATIONS,
    val gestureDoubleTap: GestureAction = GestureAction.OPEN_TASK_SWITCHER,
    val whiskerDefaultSection: WhiskerSection = WhiskerSection.ALL,
    val whiskerCloseOnLaunch: Boolean = true,
    val whiskerShowPackageSubtitle: Boolean = false,
    val animationsEnabled: Boolean = false,
    val showAndroidStatusBar: Boolean = true,

    // Collections
    val favoriteApps: Set<String> = emptySet(),
    val pinnedPanelApps: List<String> = emptyList(),
    val savedSafTreeUris: List<String> = emptyList()
)
