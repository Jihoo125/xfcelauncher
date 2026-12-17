package com.jihoo125.xfcelauncher.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppUsageDao {
    @Query("SELECT * FROM app_usage ORDER BY lastLaunchedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int = 24): Flow<List<AppUsageEntity>>

    @Query("SELECT * FROM app_usage ORDER BY launchCount DESC, lastLaunchedAt DESC LIMIT :limit")
    fun observeFrequent(limit: Int = 12): Flow<List<AppUsageEntity>>

    @Query("SELECT * FROM app_usage WHERE componentKey = :componentKey LIMIT 1")
    suspend fun get(componentKey: String): AppUsageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: AppUsageEntity)

    @Query("DELETE FROM app_usage WHERE componentKey = :componentKey")
    suspend fun delete(componentKey: String)

    @Query("DELETE FROM app_usage WHERE packageName = :packageName")
    suspend fun deleteByPackage(packageName: String)
}
