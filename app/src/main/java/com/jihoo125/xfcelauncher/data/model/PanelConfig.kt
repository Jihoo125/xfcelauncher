package com.jihoo125.xfcelauncher.data.model

import androidx.compose.runtime.Immutable

enum class PanelPosition(val label: String) {
    TOP("Top"),
    BOTTOM("Bottom"),
    LEFT("Left"),
    RIGHT("Right");

    val isVertical: Boolean get() = this == LEFT || this == RIGHT
}

enum class PanelWidgetType(val label: String) {
    APPLICATIONS_MENU("Applications Menu"),
    QUICK_LAUNCHERS("Quick Launchers"),
    WINDOW_BUTTONS("Window Buttons"),
    SPACER("Flexible Spacer"),
    SHOW_DESKTOP("Show Desktop"),
    NOTIFICATIONS("Notifications"),
    WIFI("Wi-Fi Indicator"),
    BATTERY("Battery Indicator"),
    VOLUME("Volume Control"),
    CLOCK("Clock & Calendar")
}

@Immutable
data class PanelConfig(
    val id: String,
    val name: String,
    val position: PanelPosition = PanelPosition.TOP,
    val sizeDp: Int = 36,
    val autoHide: Boolean = false,
    val transparency: Float = 0.06f,
    val useCustomColor: Boolean = false,
    val customColorArgb: Long = 0xFF2B3038L,
    val widgets: List<PanelWidgetType> = defaultPrimaryWidgets()
) {
    companion object {
        fun defaultPrimaryWidgets(): List<PanelWidgetType> = listOf(
            PanelWidgetType.APPLICATIONS_MENU,
            PanelWidgetType.QUICK_LAUNCHERS,
            PanelWidgetType.WINDOW_BUTTONS,
            PanelWidgetType.SPACER,
            PanelWidgetType.NOTIFICATIONS,
            PanelWidgetType.WIFI,
            PanelWidgetType.BATTERY,
            PanelWidgetType.VOLUME,
            PanelWidgetType.CLOCK
        )

        fun defaultDockWidgets(): List<PanelWidgetType> = listOf(
            PanelWidgetType.SPACER,
            PanelWidgetType.SHOW_DESKTOP,
            PanelWidgetType.QUICK_LAUNCHERS,
            PanelWidgetType.SPACER
        )

        fun defaultPrimaryPanel(): PanelConfig = PanelConfig(
            id = "panel-1",
            name = "Panel 1 (Main)",
            position = PanelPosition.TOP,
            sizeDp = 36,
            autoHide = false,
            transparency = 0.06f,
            widgets = defaultPrimaryWidgets()
        )
    }
}
