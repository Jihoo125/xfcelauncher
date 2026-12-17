package com.jihoo125.xfcelauncher.ui.switcher

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jihoo125.xfcelauncher.data.model.AppEntry
import com.jihoo125.xfcelauncher.data.model.IconThemePreset
import com.jihoo125.xfcelauncher.data.repo.AppRepository
import com.jihoo125.xfcelauncher.ui.components.AppIconBitmapView
import com.jihoo125.xfcelauncher.ui.theme.GtkButton
import com.jihoo125.xfcelauncher.ui.theme.GtkSectionBox
import com.jihoo125.xfcelauncher.ui.theme.GtkWindowFrame
import com.jihoo125.xfcelauncher.ui.theme.LocalXfceColors
import com.jihoo125.xfcelauncher.viewmodel.InternalWindow
import com.jihoo125.xfcelauncher.viewmodel.WindowUiState

@Composable
fun TaskSwitcherWindow(
    uiState: WindowUiState,
    recentApps: List<AppEntry>,
    hasUsageAccess: Boolean,
    iconTheme: IconThemePreset,
    appRepository: AppRepository,
    onFocusWindow: (InternalWindow) -> Unit,
    onCloseInternalWindow: (InternalWindow) -> Unit,
    onSwitchApp: (AppEntry) -> Unit,
    onLaunchSplitScreen: (AppEntry) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onOpenUsageAccess: () -> Unit,
    onRefresh: () -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalXfceColors.current

    GtkWindowFrame(
        title = "Window & Task Switcher",
        icon = Icons.Default.ViewCarousel,
        onClose = onClose,
        onMinimize = onMinimize,
        modifier = modifier
            .widthIn(min = 310.dp, max = 520.dp)
            .heightIn(min = 260.dp, max = 520.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Usage Access advisory (honest Android API notice)
            if (!hasUsageAccess) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(colors.cornerRadius))
                        .background(colors.selectionBg)
                        .border(1.dp, colors.accent.copy(alpha = 0.5f), RoundedCornerShape(colors.cornerRadius))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Grant Usage Access to include apps opened outside XFCE Launcher.",
                        color = colors.textPrimary,
                        fontSize = 11.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    GtkButton(text = "Enable", selected = true, onClick = onOpenUsageAccess)
                }
            }

            // Internal XFCE Desktop Windows
            val desktopWins = uiState.openWindows.filter { it != InternalWindow.TASK_SWITCHER }
            if (desktopWins.isNotEmpty()) {
                GtkSectionBox(title = "Desktop Windows (${desktopWins.size})") {
                    desktopWins.forEach { win ->
                        val isMinimized = win in uiState.minimizedWindows
                        val (title, icon) = when (win) {
                            InternalWindow.FILE_MANAGER -> "Thunar File Manager" to Icons.Default.Folder
                            InternalWindow.SETTINGS -> "XFCE Settings Manager" to Icons.Default.Settings
                            InternalWindow.TASK_SWITCHER -> "Task Switcher" to Icons.Default.ViewCarousel
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(2.dp))
                                .clickable { onFocusWindow(win) }
                                .padding(horizontal = 6.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, null, tint = colors.accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    if (isMinimized) "Minimized" else "Open",
                                    color = colors.textSecondary,
                                    fontSize = 10.sp
                                )
                            }
                            GtkButton(text = if (isMinimized) "Restore" else "Focus", onClick = { onFocusWindow(win) })
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = colors.textSecondary,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { onCloseInternalWindow(win) }
                            )
                        }
                    }
                }
            }

            // Recent Android Applications
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Android Tasks (${recentApps.size})",
                    color = colors.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                GtkButton(text = "Refresh", icon = Icons.Default.Refresh, onClick = onRefresh)
            }

            if (recentApps.isEmpty()) {
                Text(
                    text = "Launch applications from the desktop or Whisker Menu to populate the task list.",
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 270.dp)
                        .clip(RoundedCornerShape(colors.cornerRadius))
                        .background(colors.windowSurface)
                        .border(1.dp, colors.windowDivider, RoundedCornerShape(colors.cornerRadius))
                ) {
                    items(recentApps, key = { it.componentKey }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSwitchApp(app) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIconBitmapView(app, appRepository, iconTheme, size = 28.dp)
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.label,
                                    color = colors.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = app.category.displayName,
                                    color = colors.textSecondary,
                                    fontSize = 10.sp
                                )
                            }
                            GtkButton(
                                text = "Split",
                                icon = Icons.Default.Splitscreen,
                                onClick = { onLaunchSplitScreen(app) }
                            )
                            Spacer(Modifier.width(4.dp))
                            GtkButton(
                                text = "Switch",
                                icon = Icons.Default.OpenInNew,
                                selected = true,
                                onClick = { onSwitchApp(app) }
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove from list",
                                tint = colors.textSecondary,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { onRemoveRecent(app.componentKey) }
                            )
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = colors.windowDivider)
                    }
                }
            }

            Spacer(Modifier.height(2.dp))
            Text(
                text = "Note: Android controls native app windows; Split launches adjacent where supported by your device's multi-window mode.",
                color = colors.textSecondary,
                fontSize = 10.sp
            )
        }
    }
}
