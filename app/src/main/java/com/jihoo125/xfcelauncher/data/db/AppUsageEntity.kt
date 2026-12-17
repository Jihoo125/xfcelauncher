package com.jihoo125.xfcelauncher.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_usage")
data class AppUsageEntity(
    @PrimaryKey val componentKey: String,
    val packageName: String,
    val lastLaunchedAt: Long,
    val launchCount: Int
)
