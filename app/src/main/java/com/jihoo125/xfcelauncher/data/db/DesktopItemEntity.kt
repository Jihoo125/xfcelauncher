package com.jihoo125.xfcelauncher.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.jihoo125.xfcelauncher.data.model.DesktopItem
import com.jihoo125.xfcelauncher.data.model.DesktopItemType

@Entity(tableName = "desktop_items")
data class DesktopItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val type: String,
    val target: String,
    val gridCol: Int,
    val gridRow: Int,
    val customIconKey: String? = null
) {
    fun toModel(): DesktopItem = DesktopItem(
        id = id,
        title = title,
        type = runCatching { DesktopItemType.valueOf(type) }.getOrDefault(DesktopItemType.APP_SHORTCUT),
        target = target,
        gridCol = gridCol,
        gridRow = gridRow,
        customIconKey = customIconKey
    )

    companion object {
        fun fromModel(item: DesktopItem): DesktopItemEntity = DesktopItemEntity(
            id = item.id,
            title = item.title,
            type = item.type.name,
            target = item.target,
            gridCol = item.gridCol,
            gridRow = item.gridRow,
            customIconKey = item.customIconKey
        )
    }
}
