package com.jihoo125.xfcelauncher.ui.panel

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SignalWifiOff
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jihoo125.xfcelauncher.R
import com.jihoo125.xfcelauncher.data.model.AppEntry
import com.jihoo125.xfcelauncher.data.model.IconThemePreset
import com.jihoo125.xfcelauncher.data.model.PanelConfig
import com.jihoo125.xfcelauncher.data.model.PanelPosition
import com.jihoo125.xfcelauncher.data.model.PanelWidgetType
import com.jihoo125.xfcelauncher.data.repo.AppRepository
import com.jihoo125.xfcelauncher.data.repo.SystemStatus
import com.jihoo125.xfcelauncher.ui.components.AppIconBitmapView
import com.jihoo125.xfcelauncher.ui.theme.LocalXfceColors
import com.jihoo125.xfcelauncher.viewmodel.InternalWindow
import com.jihoo125.xfcelauncher.viewmodel.PanelPopupType
import com.jihoo125.xfcelauncher.viewmodel.WindowUiState

@Composable
fun XfcePanelBar(
    panel: PanelConfig,
    systemStatus: SystemStatus,
    uiState: WindowUiState,
    quickLaunchApps: List<AppEntry>,
    recentApps: List<AppEntry>,
    iconTheme: IconThemePreset,
    appRepository: AppRepository,
    onToggleWhisker: () -> Unit,
    onShowDesktop: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onFocusWindow: (InternalWindow) -> Unit,
    onOpenTaskSwitcher: () -> Unit,
    onTogglePopup: (PanelPopupType) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalXfceColors.current
    var autoHideRevealed by remember(panel.id, panel.autoHide) { mutableStateOf(!panel.autoHide) }

    val baseColor = if (panel.useCustomColor) Color(panel.customColorArgb.toInt()) else colors.panelBg
    val panelColor = baseColor.copy(alpha = (1f - panel.transparency).coerceIn(0.18f, 1f))
    val borderColor = colors.panelBorder

    // Auto-hide collapsed handle
    if (panel.autoHide && !autoHideRevealed) {
        val stripMod = when (panel.position) {
            PanelPosition.TOP, PanelPosition.BOTTOM -> modifier
                .fillMaxWidth()
                .height(8.dp)
            PanelPosition.LEFT, PanelPosition.RIGHT -> modifier
                .fillMaxHeight()
                .width(8.dp)
        }
        Box(
            modifier = stripMod
                .background(panelColor.copy(alpha = 0.55f))
                .clickable { autoHideRevealed = true },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = if (panel.position.isVertical) {
                    Modifier.width(3.dp).height(36.dp)
                } else {
                    Modifier.width(44.dp).height(3.dp)
                }
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.panelFg.copy(alpha = 0.65f))
            )
        }
        return
    }

    val isVertical = panel.position.isVertical
    val barModifier = if (isVertical) {
        modifier
            .fillMaxHeight()
            .width(panel.sizeDp.coerceAtLeast(36).dp)
            .background(panelColor)
            .border(0.75.dp, borderColor)
            .padding(vertical = 4.dp, horizontal = 3.dp)
    } else {
        modifier
            .fillMaxWidth()
            .height(panel.sizeDp.coerceAtLeast(30).dp)
            .background(panelColor)
            .border(0.75.dp, borderColor)
            .padding(horizontal = 4.dp, vertical = 2.dp)
    }

    val contentBlock: @Composable (PanelWidgetType) -> Unit = { widget ->
        when (widget) {
            PanelWidgetType.APPLICATIONS_MENU -> {
                PanelApplicationsButton(
                    isOpen = uiState.whiskerMenuOpen,
                    isVertical = isVertical,
                    onClick = {
                        onToggleWhisker()
                        if (panel.autoHide) autoHideRevealed = false
                    }
                )
            }
            PanelWidgetType.SHOW_DESKTOP -> {
                PanelIconButton(
                    icon = Icons.Default.DesktopWindows,
                    contentDescription = "Show Desktop",
                    active = false,
                    onClick = {
                        onShowDesktop()
                        if (panel.autoHide) autoHideRevealed = false
                    }
                )
            }
            PanelWidgetType.QUICK_LAUNCHERS -> {
                PanelQuickLaunchers(
                    apps = quickLaunchApps,
                    isVertical = isVertical,
                    iconTheme = iconTheme,
                    appRepository = appRepository,
                    onLaunch = {
                        onLaunchApp(it)
                        if (panel.autoHide) autoHideRevealed = false
                    }
                )
            }
            PanelWidgetType.WINDOW_BUTTONS -> {
                PanelWindowButtons(
                    uiState = uiState,
                    recentApps = recentApps.take(4),
                    isVertical = isVertical,
                    iconTheme = iconTheme,
                    appRepository = appRepository,
                    onFocusWindow = onFocusWindow,
                    onLaunchApp = onLaunchApp,
                    onOpenTaskSwitcher = onOpenTaskSwitcher
                )
            }
            PanelWidgetType.SPACER -> {
                // Handled directly inside Row/Column using weight
            }
            PanelWidgetType.NOTIFICATIONS -> {
                PanelIconButton(
                    icon = Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    active = uiState.activePanelPopup == PanelPopupType.NOTIFICATIONS,
                    onClick = { onTogglePopup(PanelPopupType.NOTIFICATIONS) }
                )
            }
            PanelWidgetType.WIFI -> {
                PanelIconButton(
                    icon = if (systemStatus.wifiConnected) Icons.Default.Wifi else Icons.Default.SignalWifiOff,
                    contentDescription = "Wi-Fi",
                    active = uiState.activePanelPopup == PanelPopupType.WIFI,
                    tintOverride = if (systemStatus.wifiConnected) colors.panelFg else colors.panelFgMuted,
                    onClick = { onTogglePopup(PanelPopupType.WIFI) }
                )
            }
            PanelWidgetType.BATTERY -> {
                PanelBatteryWidget(
                    percent = systemStatus.batteryPercent,
                    charging = systemStatus.isCharging,
                    isVertical = isVertical,
                    active = uiState.activePanelPopup == PanelPopupType.BATTERY,
                    onClick = { onTogglePopup(PanelPopupType.BATTERY) }
                )
            }
            PanelWidgetType.VOLUME -> {
                PanelIconButton(
                    icon = if (systemStatus.isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                    contentDescription = "Volume",
                    active = uiState.activePanelPopup == PanelPopupType.VOLUME,
                    onClick = { onTogglePopup(PanelPopupType.VOLUME) }
                )
            }
            PanelWidgetType.CLOCK -> {
                PanelClockWidget(
                    timeText = systemStatus.timeText,
                    isVertical = isVertical,
                    active = uiState.activePanelPopup == PanelPopupType.CLOCK_CALENDAR,
                    onClick = { onTogglePopup(PanelPopupType.CLOCK_CALENDAR) }
                )
            }
        }
    }

    if (isVertical) {
        Column(
            modifier = barModifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            panel.widgets.forEach { w ->
                if (w == PanelWidgetType.SPACER) {
                    Spacer(Modifier.weight(1f))
                } else {
                    contentBlock(w)
                }
            }
            if (panel.autoHide) {
                Text(
                    text = "—",
                    color = colors.panelFgMuted,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .clickable { autoHideRevealed = false }
                        .padding(2.dp)
                )
            }
        }
    } else {
        Row(
            modifier = barModifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            panel.widgets.forEach { w ->
                when (w) {
                    PanelWidgetType.SPACER -> Spacer(Modifier.weight(1f))
                    PanelWidgetType.WINDOW_BUTTONS -> {
                        Box(modifier = Modifier.weight(1f, fill = false)) {
                            contentBlock(w)
                        }
                    }
                    else -> contentBlock(w)
                }
            }
            if (panel.autoHide) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(2.dp))
                        .clickable { autoHideRevealed = false }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text("▾", color = colors.panelFgMuted, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun PanelApplicationsButton(
    isOpen: Boolean,
    isVertical: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalXfceColors.current
    val bg = if (isOpen) colors.accent else Color.Transparent
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(2.dp))
            .background(bg)
            .then(
                if (isOpen) Modifier.border(0.75.dp, colors.panelBorder, RoundedCornerShape(2.dp))
                else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = if (isVertical) 4.dp else 7.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.xfce_mouse_logo),
            contentDescription = "Applications",
            modifier = Modifier.size(18.dp)
        )
        if (!isVertical) {
            Spacer(Modifier.width(5.dp))
            Text(
                text = "Applications",
                color = if (isOpen) colors.accentFg else colors.panelFg,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PanelIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit,
    tintOverride: Color? = null
) {
    val colors = LocalXfceColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(2.dp))
            .background(if (active) colors.panelActiveBg else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 5.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tintOverride ?: colors.panelFg,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun PanelQuickLaunchers(
    apps: List<AppEntry>,
    isVertical: Boolean,
    iconTheme: IconThemePreset,
    appRepository: AppRepository,
    onLaunch: (AppEntry) -> Unit
) {
    if (apps.isEmpty()) return
    val shown = apps.take(5)
    if (isVertical) {
        Column(
            verticalArrangement = Arrangement.spacedBy(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            shown.forEach { entry ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(2.dp))
                        .clickable { onLaunch(entry) }
                        .padding(2.dp)
                ) {
                    AppIconBitmapView(entry, appRepository, iconTheme, size = 22.dp)
                }
            }
        }
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            shown.forEach { entry ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(2.dp))
                        .clickable { onLaunch(entry) }
                        .padding(horizontal = 3.dp, vertical = 2.dp)
                ) {
                    AppIconBitmapView(entry, appRepository, iconTheme, size = 20.dp)
                }
            }
        }
    }
}

@Composable
private fun PanelWindowButtons(
    uiState: WindowUiState,
    recentApps: List<AppEntry>,
    isVertical: Boolean,
    iconTheme: IconThemePreset,
    appRepository: AppRepository,
    onFocusWindow: (InternalWindow) -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenTaskSwitcher: () -> Unit
) {
    val colors = LocalXfceColors.current

    val itemsContent: @Composable () -> Unit = {
        // Task switcher quick button
        PanelTaskChip(
            label = if (isVertical) "" else "Tasks",
            active = uiState.activeWindow == InternalWindow.TASK_SWITCHER,
            isVertical = isVertical,
            icon = {
                Icon(
                    imageVector = Icons.Default.ViewCarousel,
                    contentDescription = "Task Switcher",
                    tint = colors.panelFg,
                    modifier = Modifier.size(15.dp)
                )
            },
            onClick = onOpenTaskSwitcher
        )

        // Open XFCE internal windows
        uiState.openWindows.filter { it != InternalWindow.TASK_SWITCHER }.forEach { win ->
            val isActive = uiState.activeWindow == win && win !in uiState.minimizedWindows
            val (label, iconVec) = when (win) {
                InternalWindow.FILE_MANAGER -> "Thunar" to Icons.Default.Folder
                InternalWindow.SETTINGS -> "Settings" to Icons.Default.Settings
                InternalWindow.TASK_SWITCHER -> "Tasks" to Icons.Default.ViewCarousel
            }
            PanelTaskChip(
                label = if (isVertical) "" else label,
                active = isActive,
                isVertical = isVertical,
                icon = {
                    Icon(
                        imageVector = iconVec,
                        contentDescription = label,
                        tint = if (isActive) colors.accentFg else colors.panelFg,
                        modifier = Modifier.size(14.dp)
                    )
                },
                onClick = { onFocusWindow(win) }
            )
        }

        // Recent Android app buttons
        recentApps.forEach { app ->
            PanelTaskChip(
                label = if (isVertical) "" else app.label,
                active = false,
                isVertical = isVertical,
                icon = {
                    AppIconBitmapView(app, appRepository, iconTheme, size = 16.dp)
                },
                onClick = { onLaunchApp(app) }
            )
        }
    }

    if (isVertical) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            itemsContent()
        }
    } else {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            itemsContent()
        }
    }
}

@Composable
private fun PanelTaskChip(
    label: String,
    active: Boolean,
    isVertical: Boolean,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    val colors = LocalXfceColors.current
    val bg = when {
        active -> colors.accent.copy(alpha = 0.85f)
        else -> colors.panelActiveBg.copy(alpha = 0.6f)
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(2.dp))
            .background(bg)
            .border(
                width = 0.75.dp,
                color = if (active) colors.accent else colors.panelBorder.copy(alpha = 0.7f),
                shape = RoundedCornerShape(2.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = if (isVertical) 5.dp else 6.dp, vertical = 4.dp)
            .then(if (!isVertical && label.isNotEmpty()) Modifier.widthIn(max = 112.dp) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        icon()
        if (!isVertical && label.isNotEmpty()) {
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                color = if (active) colors.accentFg else colors.panelFg,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PanelBatteryWidget(
    percent: Int,
    charging: Boolean,
    isVertical: Boolean,
    active: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalXfceColors.current
    val icon = when {
        charging -> Icons.Default.BatteryChargingFull
        percent >= 85 -> Icons.Default.BatteryFull
        else -> Icons.Default.BatteryStd
    }
    val tint = when {
        charging -> Color(0xFF7BE092)
        percent <= 15 -> Color(0xFFFF6B6B)
        else -> colors.panelFg
    }

    if (isVertical) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(2.dp))
                .background(if (active) colors.panelActiveBg else Color.Transparent)
                .clickable(onClick = onClick)
                .padding(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = "Battery", tint = tint, modifier = Modifier.size(15.dp))
            Text("$percent%", color = colors.panelFg, fontSize = 9.sp)
        }
    } else {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(2.dp))
                .background(if (active) colors.panelActiveBg else Color.Transparent)
                .clickable(onClick = onClick)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = "Battery", tint = tint, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(2.dp))
            Text("$percent%", color = colors.panelFg, fontSize = 11.sp)
        }
    }
}

@Composable
private fun PanelClockWidget(
    timeText: String,
    isVertical: Boolean,
    active: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalXfceColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(2.dp))
            .background(if (active) colors.panelActiveBg else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = if (isVertical) 3.dp else 7.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = timeText.ifBlank { "--:--" },
            color = colors.panelFg,
            fontSize = if (isVertical) 10.sp else 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}
