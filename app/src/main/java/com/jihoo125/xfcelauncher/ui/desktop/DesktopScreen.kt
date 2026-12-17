package com.jihoo125.xfcelauncher.ui.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.jihoo125.xfcelauncher.data.model.AppEntry
import com.jihoo125.xfcelauncher.data.model.DesktopItem
import com.jihoo125.xfcelauncher.data.model.DesktopItemType
import com.jihoo125.xfcelauncher.data.model.LauncherSettings
import com.jihoo125.xfcelauncher.data.repo.AppRepository
import com.jihoo125.xfcelauncher.ui.components.DesktopItemIconView
import com.jihoo125.xfcelauncher.ui.theme.GtkMenuItem
import com.jihoo125.xfcelauncher.ui.theme.GtkPopupCard
import com.jihoo125.xfcelauncher.ui.theme.LocalXfceColors
import kotlin.math.roundToInt

@Composable
fun DesktopSurface(
    items: List<DesktopItem>,
    installedAppsByKey: Map<String, AppEntry>,
    selectedIds: Set<Long>,
    settings: LauncherSettings,
    appRepository: AppRepository,
    onSelectItem: (Long) -> Unit,
    onClearSelection: () -> Unit,
    onOpenItem: (DesktopItem) -> Unit,
    onMoveItem: (id: Long, col: Int, row: Int, maxCols: Int, maxRows: Int) -> Unit,
    onRenameItem: (Long, String) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onCreateWebShortcut: (String, String) -> Unit,
    onArrangeIcons: (Int) -> Unit,
    onRestoreDefaults: () -> Unit,
    onOpenApplications: () -> Unit,
    onOpenFileManager: () -> Unit,
    onOpenDesktopSettings: () -> Unit,
    onOpenWallpaperSettings: () -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onGestureSwipeUp: () -> Unit,
    onGestureSwipeDown: () -> Unit,
    onGestureDoubleTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalXfceColors.current
    val density = LocalDensity.current

    var desktopMenuOffset by remember { mutableStateOf<Offset?>(null) }
    var itemMenuState by remember { mutableStateOf<Pair<DesktopItem, Offset>?>(null) }
    var showCreateShortcut by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<DesktopItem?>(null) }
    var propsTarget by remember { mutableStateOf<DesktopItem?>(null) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        desktopMenuOffset = null
                        itemMenuState = null
                        onClearSelection()
                    },
                    onDoubleTap = {
                        desktopMenuOffset = null
                        itemMenuState = null
                        onGestureDoubleTap()
                    },
                    onLongPress = { pos ->
                        itemMenuState = null
                        desktopMenuOffset = pos
                    }
                )
            }
            .pointerInput(Unit) {
                var accumY = 0f
                detectVerticalDragGestures(
                    onDragStart = { accumY = 0f },
                    onVerticalDrag = { _, dragAmount -> accumY += dragAmount },
                    onDragEnd = {
                        if (accumY < -95f) onGestureSwipeUp()
                        else if (accumY > 95f) onGestureSwipeDown()
                    }
                )
            }
    ) {
        val paddingPx = with(density) { 8.dp.toPx() }
        val cellWidthDp = (settings.desktopIconSizeDp + 34 + settings.desktopGridSpacingDp).dp
        val cellHeightDp = (settings.desktopIconSizeDp + (if (settings.showDesktopIconLabels) 40 else 18) + settings.desktopGridSpacingDp).dp
        val cellWidthPx = with(density) { cellWidthDp.toPx() }
        val cellHeightPx = with(density) { cellHeightDp.toPx() }
        val availWidthPx = with(density) { maxWidth.toPx() } - paddingPx * 2
        val availHeightPx = with(density) { maxHeight.toPx() } - paddingPx * 2

        val maxCols = (availWidthPx / cellWidthPx).toInt().coerceAtLeast(3)
        val maxRows = (availHeightPx / cellHeightPx).toInt().coerceAtLeast(4)

        val visibleItems = remember(items, settings.showDesktopIcons, settings.showDefaultShortcuts) {
            if (!settings.showDesktopIcons) emptyList()
            else items.filter { item ->
                if (!settings.showDefaultShortcuts) {
                    item.type == DesktopItemType.APP_SHORTCUT ||
                        item.type == DesktopItemType.WEB_SHORTCUT ||
                        item.type == DesktopItemType.FOLDER_SHORTCUT
                } else true
            }
        }

        visibleItems.forEach { item ->
            key(item.id) {
                val clampedCol = item.gridCol.coerceIn(0, maxCols - 1)
                val clampedRow = item.gridRow.coerceIn(0, maxRows - 1)
                val baseX = paddingPx + clampedCol * cellWidthPx
                val baseY = paddingPx + clampedRow * cellHeightPx

                var isDragging by remember { mutableStateOf(false) }
                var dragOffsetX by remember { mutableFloatStateOf(0f) }
                var dragOffsetY by remember { mutableFloatStateOf(0f) }

                val isSelected = item.id in selectedIds
                val appEntry = if (item.type == DesktopItemType.APP_SHORTCUT) {
                    installedAppsByKey[item.target]
                } else null

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (baseX + dragOffsetX).roundToInt(),
                                (baseY + dragOffsetY).roundToInt()
                            )
                        }
                        .zIndex(if (isDragging) 10f else 1f)
                        .width(cellWidthDp - settings.desktopGridSpacingDp.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            when {
                                isDragging -> colors.accent.copy(alpha = 0.35f)
                                isSelected -> colors.accent.copy(alpha = 0.28f)
                                else -> Color.Transparent
                            }
                        )
                        .then(
                            if (isSelected || isDragging) {
                                Modifier.border(
                                    1.dp,
                                    colors.accent.copy(alpha = 0.85f),
                                    RoundedCornerShape(3.dp)
                                )
                            } else Modifier
                        )
                        .pointerInput(item.id, maxCols, maxRows, cellWidthPx, cellHeightPx) {
                            detectTapGestures(
                                onTap = {
                                    desktopMenuOffset = null
                                    itemMenuState = null
                                    if (isSelected) {
                                        onOpenItem(item)
                                    } else {
                                        onSelectItem(item.id)
                                        onOpenItem(item)
                                    }
                                },
                                onLongPress = { localOffset ->
                                    desktopMenuOffset = null
                                    onSelectItem(item.id)
                                    itemMenuState = item to Offset(
                                        baseX + localOffset.x,
                                        baseY + localOffset.y
                                    )
                                }
                            )
                        }
                        .pointerInput(item.id, maxCols, maxRows, cellWidthPx, cellHeightPx) {
                            detectDragGestures(
                                onDragStart = {
                                    desktopMenuOffset = null
                                    itemMenuState = null
                                    isDragging = true
                                    onSelectItem(item.id)
                                },
                                onDragEnd = {
                                    val finalX = baseX + dragOffsetX - paddingPx
                                    val finalY = baseY + dragOffsetY - paddingPx
                                    val newCol = (finalX / cellWidthPx).roundToInt().coerceIn(0, maxCols - 1)
                                    val newRow = (finalY / cellHeightPx).roundToInt().coerceIn(0, maxRows - 1)
                                    isDragging = false
                                    dragOffsetX = 0f
                                    dragOffsetY = 0f
                                    onMoveItem(item.id, newCol, newRow, maxCols, maxRows)
                                },
                                onDragCancel = {
                                    isDragging = false
                                    dragOffsetX = 0f
                                    dragOffsetY = 0f
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragOffsetX += dragAmount.x
                                    dragOffsetY += dragAmount.y
                                }
                            )
                        }
                        .padding(horizontal = 4.dp, vertical = 5.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        DesktopItemIconView(
                            item = item,
                            appEntry = appEntry,
                            appRepository = appRepository,
                            iconTheme = settings.iconTheme,
                            size = settings.desktopIconSizeDp.dp
                        )
                        if (settings.showDesktopIconLabels) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = item.title,
                                color = colors.desktopLabelFg,
                                fontSize = 11.sp,
                                lineHeight = 13.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                style = TextStyle(
                                    shadow = Shadow(
                                        color = colors.desktopLabelShadow,
                                        offset = Offset(1f, 1f),
                                        blurRadius = 3f
                                    )
                                )
                            )
                        }
                    }
                }
            }
        }

        // Desktop empty-space context menu (classic XFCE right-click menu)
        desktopMenuOffset?.let { pos ->
            val menuW = with(density) { 210.dp.toPx() }
            val menuH = with(density) { 260.dp.toPx() }
            val clampedX = pos.x.coerceIn(8f, (availWidthPx - menuW).coerceAtLeast(8f))
            val clampedY = pos.y.coerceIn(8f, (availHeightPx - menuH).coerceAtLeast(8f))

            GtkPopupCard(
                modifier = Modifier
                    .offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
                    .width(210.dp)
                    .zIndex(50f)
            ) {
                GtkMenuItem(
                    label = "Create URL Launcher...",
                    icon = Icons.Default.AddLink,
                    onClick = {
                        desktopMenuOffset = null
                        showCreateShortcut = true
                    }
                )
                GtkMenuItem(
                    label = "Open File Manager",
                    icon = Icons.Default.FolderOpen,
                    onClick = {
                        desktopMenuOffset = null
                        onOpenFileManager()
                    }
                )
                GtkMenuItem(
                    label = "Applications Menu",
                    icon = Icons.Default.Apps,
                    onClick = {
                        desktopMenuOffset = null
                        onOpenApplications()
                    }
                )
                HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)
                GtkMenuItem(
                    label = "Arrange Desktop Icons",
                    icon = Icons.Default.GridView,
                    onClick = {
                        desktopMenuOffset = null
                        onArrangeIcons(maxRows)
                    }
                )
                GtkMenuItem(
                    label = "Restore Default Icons",
                    icon = Icons.Default.Refresh,
                    onClick = {
                        desktopMenuOffset = null
                        onRestoreDefaults()
                    }
                )
                HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)
                GtkMenuItem(
                    label = "Change Wallpaper...",
                    icon = Icons.Default.Wallpaper,
                    onClick = {
                        desktopMenuOffset = null
                        onOpenWallpaperSettings()
                    }
                )
                GtkMenuItem(
                    label = "Desktop Settings...",
                    icon = Icons.Default.Settings,
                    onClick = {
                        desktopMenuOffset = null
                        onOpenDesktopSettings()
                    }
                )
            }
        }

        // Desktop icon context menu
        itemMenuState?.let { (item, pos) ->
            val menuW = with(density) { 195.dp.toPx() }
            val menuH = with(density) { 210.dp.toPx() }
            val clampedX = pos.x.coerceIn(8f, (availWidthPx - menuW).coerceAtLeast(8f))
            val clampedY = pos.y.coerceIn(8f, (availHeightPx - menuH).coerceAtLeast(8f))

            GtkPopupCard(
                modifier = Modifier
                    .offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
                    .width(195.dp)
                    .zIndex(50f)
            ) {
                GtkMenuItem(
                    label = "Open",
                    icon = Icons.Default.OpenInNew,
                    onClick = {
                        itemMenuState = null
                        onOpenItem(item)
                    }
                )
                GtkMenuItem(
                    label = "Rename...",
                    icon = Icons.Default.DriveFileRenameOutline,
                    onClick = {
                        itemMenuState = null
                        renameTarget = item
                    }
                )
                if (item.type == DesktopItemType.APP_SHORTCUT && item.target.contains("/")) {
                    GtkMenuItem(
                        label = "Android App Info",
                        icon = Icons.Default.Info,
                        onClick = {
                            itemMenuState = null
                            onOpenAppInfo(item.target.substringBefore("/"))
                        }
                    )
                }
                GtkMenuItem(
                    label = "Properties",
                    icon = Icons.Default.Info,
                    onClick = {
                        itemMenuState = null
                        propsTarget = item
                    }
                )
                HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)
                GtkMenuItem(
                    label = "Remove from Desktop",
                    icon = Icons.Default.Delete,
                    destructive = true,
                    onClick = {
                        itemMenuState = null
                        onDeleteItem(item.id)
                    }
                )
            }
        }
    }

    if (showCreateShortcut) {
        CreateShortcutDialog(
            onDismiss = { showCreateShortcut = false },
            onCreateWebShortcut = onCreateWebShortcut
        )
    }

    renameTarget?.let { item ->
        RenameDesktopItemDialog(
            item = item,
            onDismiss = { renameTarget = null },
            onConfirm = { newTitle -> onRenameItem(item.id, newTitle) }
        )
    }

    propsTarget?.let { item ->
        DesktopItemPropertiesDialog(
            item = item,
            onDismiss = { propsTarget = null }
        )
    }
}
