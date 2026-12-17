package com.jihoo125.xfcelauncher.data.model

import androidx.compose.runtime.Immutable

enum class DesktopItemType {
    HOME,
    APPLICATIONS,
    FILE_MANAGER,
    SETTINGS,
    DOWNLOADS,
    APP_SHORTCUT,
    WEB_SHORTCUT,
    FOLDER_SHORTCUT
}

@Immutable
data class DesktopItem(
    val id: Long = 0L,
    val title: String,
    val type: DesktopItemType,
    val target: String = "",
    val gridCol: Int = 0,
    val gridRow: Int = 0,
    val customIconKey: String? = null
)
