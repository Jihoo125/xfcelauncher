package com.jihoo125.xfcelauncher.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DesktopItemDao {
    @Query("SELECT * FROM desktop_items ORDER BY gridCol ASC, gridRow ASC, id ASC")
    fun observeAll(): Flow<List<DesktopItemEntity>>

    @Query("SELECT * FROM desktop_items")
    suspend fun getAllSync(): List<DesktopItemEntity>

    @Query("SELECT COUNT(*) FROM desktop_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: DesktopItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DesktopItemEntity>)

    @Update
    suspend fun update(item: DesktopItemEntity)

    @Query("UPDATE desktop_items SET gridCol = :col, gridRow = :row WHERE id = :id")
    suspend fun updatePosition(id: Long, col: Int, row: Int)

    @Query("UPDATE desktop_items SET title = :title WHERE id = :id")
    suspend fun rename(id: Long, title: String)

    @Query("DELETE FROM desktop_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM desktop_items WHERE type = 'APP_SHORTCUT' AND target LIKE :packagePrefix")
    suspend fun deleteShortcutsForPackage(packagePrefix: String)
}
