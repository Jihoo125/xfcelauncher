package com.jihoo125.xfcelauncher.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val isSystemApp: Boolean = false,
    val versionName: String = "",
    val firstInstallTime: Long = 0L
) {
    val componentKey: String get() = "$packageName/$activityName"
}
