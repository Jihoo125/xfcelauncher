package com.jihoo125.xfcelauncher.ui.panel

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jihoo125.xfcelauncher.data.repo.SystemStatus
import com.jihoo125.xfcelauncher.ui.theme.GtkButton
import com.jihoo125.xfcelauncher.ui.theme.GtkPopupCard
import com.jihoo125.xfcelauncher.ui.theme.GtkSliderRow
import com.jihoo125.xfcelauncher.ui.theme.LocalXfceColors
import com.jihoo125.xfcelauncher.viewmodel.PanelPopupType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun PanelSystemPopup(
    popupType: PanelPopupType,
    systemStatus: SystemStatus,
    onSetMediaVolume: (Int) -> Unit,
    onSetRingVolume: (Int) -> Unit,
    onOpenWifiSettings: () -> Unit,
    onOpenSoundSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onExpandNotifications: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (popupType == PanelPopupType.NONE) return

    GtkPopupCard(modifier = modifier.width(268.dp)) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (popupType) {
                PanelPopupType.CLOCK_CALENDAR -> CalendarPopupContent(systemStatus)
                PanelPopupType.VOLUME -> VolumePopupContent(
                    systemStatus = systemStatus,
                    onSetMediaVolume = onSetMediaVolume,
                    onSetRingVolume = onSetRingVolume,
                    onOpenSoundSettings = {
                        onDismiss()
                        onOpenSoundSettings()
                    }
                )
                PanelPopupType.WIFI -> WifiPopupContent(
                    systemStatus = systemStatus,
                    onOpenWifiSettings = {
                        onDismiss()
                        onOpenWifiSettings()
                    }
                )
                PanelPopupType.BATTERY -> BatteryPopupContent(
                    systemStatus = systemStatus,
                    onOpenBatterySettings = {
                        onDismiss()
                        onOpenBatterySettings()
                    }
                )
                PanelPopupType.NOTIFICATIONS -> NotificationsPopupContent(
                    onExpandNotifications = {
                        onDismiss()
                        onExpandNotifications()
                    },
                    onOpenNotificationSettings = {
                        onDismiss()
                        onOpenNotificationSettings()
                    }
                )
                PanelPopupType.NONE -> Unit
            }
        }
    }
}

@Composable
private fun CalendarPopupContent(status: SystemStatus) {
    val colors = LocalXfceColors.current
    var monthOffset by remember { mutableIntStateOf(0) }

    val todayCal = remember { Calendar.getInstance() }
    val displayCal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val monthTitle = remember(monthOffset) {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(displayCal.time)
    }
    val daysInMonth = displayCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = displayCal.get(Calendar.DAY_OF_WEEK) - 1 // 0 = Sun
    val isCurrentMonth = displayCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
        displayCal.get(Calendar.MONTH) == todayCal.get(Calendar.MONTH)
    val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = status.timeText,
                color = colors.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = status.dateText,
                color = colors.textSecondary,
                fontSize = 11.sp
            )
        }
        HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)

        // Month navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = Icons.Default.ChevronLeft,
                contentDescription = "Previous month",
                tint = colors.textPrimary,
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .clickable { monthOffset-- }
            )
            Text(
                text = monthTitle,
                color = colors.textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { monthOffset = 0 }
            )
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Next month",
                tint = colors.textPrimary,
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .clickable { monthOffset++ }
            )
        }

        val dayHeaders = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
        Row(modifier = Modifier.fillMaxWidth()) {
            dayHeaders.forEach { d ->
                Text(
                    text = d,
                    color = colors.textSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        val totalCells = firstDayOfWeek + daysInMonth
        val weeks = (totalCells + 6) / 7
        for (w in 0 until weeks) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (dow in 0 until 7) {
                    val dayNum = w * 7 + dow - firstDayOfWeek + 1
                    val valid = dayNum in 1..daysInMonth
                    val isToday = valid && isCurrentMonth && dayNum == todayDay
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(22.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (isToday) colors.accent else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        if (valid) {
                            Text(
                                text = dayNum.toString(),
                                color = if (isToday) colors.accentFg else colors.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VolumePopupContent(
    systemStatus: SystemStatus,
    onSetMediaVolume: (Int) -> Unit,
    onSetRingVolume: (Int) -> Unit,
    onOpenSoundSettings: () -> Unit
) {
    val colors = LocalXfceColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (systemStatus.isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
            contentDescription = null,
            tint = colors.accent,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text("PulseAudio / Volume Mixer", color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
    HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)
    GtkSliderRow(
        label = "Media Output",
        valueText = "${(systemStatus.mediaVolume * 100 / systemStatus.mediaMaxVolume)}%",
        value = systemStatus.mediaVolume.toFloat(),
        valueRange = 0f..systemStatus.mediaMaxVolume.toFloat(),
        onValueChange = { onSetMediaVolume(it.toInt()) }
    )
    GtkSliderRow(
        label = "Ring & Alerts",
        valueText = "${(systemStatus.ringVolume * 100 / systemStatus.ringMaxVolume)}%",
        value = systemStatus.ringVolume.toFloat(),
        valueRange = 0f..systemStatus.ringMaxVolume.toFloat(),
        onValueChange = { onSetRingVolume(it.toInt()) }
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        GtkButton(
            text = if (systemStatus.mediaVolume == 0) "Unmute" else "Mute",
            onClick = {
                if (systemStatus.mediaVolume == 0) onSetMediaVolume(systemStatus.mediaMaxVolume / 2)
                else onSetMediaVolume(0)
            }
        )
        GtkButton(
            text = "Audio Settings...",
            icon = Icons.Default.Settings,
            onClick = onOpenSoundSettings
        )
    }
}

@Composable
private fun WifiPopupContent(
    systemStatus: SystemStatus,
    onOpenWifiSettings: () -> Unit
) {
    val colors = LocalXfceColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Wifi, null, tint = colors.accent, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("Network Manager", color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
    HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)
    Text(
        text = if (systemStatus.wifiConnected) "Wi-Fi: ${systemStatus.wifiSsid}" else "Wi-Fi: Disconnected",
        color = colors.textPrimary,
        fontSize = 12.sp
    )
    Text(
        text = if (systemStatus.mobileConnected) "Cellular data: Active" else "Cellular data: Standby / Off",
        color = colors.textSecondary,
        fontSize = 11.sp
    )
    GtkButton(
        text = "Open Android Network Panel...",
        onClick = onOpenWifiSettings,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun BatteryPopupContent(
    systemStatus: SystemStatus,
    onOpenBatterySettings: () -> Unit
) {
    val colors = LocalXfceColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (systemStatus.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
            contentDescription = null,
            tint = colors.accent,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text("XFCE Power Manager", color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
    HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)
    Text(
        text = "Charge Level: ${systemStatus.batteryPercent}%",
        color = colors.textPrimary,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium
    )
    Text(
        text = if (systemStatus.isCharging) "Status: Charging / AC Connected" else "Status: Discharging on Battery",
        color = colors.textSecondary,
        fontSize = 11.sp
    )
    GtkButton(
        text = "Android Battery Usage...",
        onClick = onOpenBatterySettings,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun NotificationsPopupContent(
    onExpandNotifications: () -> Unit,
    onOpenNotificationSettings: () -> Unit
) {
    val colors = LocalXfceColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Notifications, null, tint = colors.accent, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("Notifications", color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
    HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)
    Text(
        text = "Android manages system notifications in the OS notification shade.",
        color = colors.textSecondary,
        fontSize = 11.sp
    )
    GtkButton(
        text = "Open Notification Shade",
        selected = true,
        onClick = onExpandNotifications,
        modifier = Modifier.fillMaxWidth()
    )
    GtkButton(
        text = "Notification Preferences...",
        onClick = onOpenNotificationSettings,
        modifier = Modifier.fillMaxWidth()
    )
}
