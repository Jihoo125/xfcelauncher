package com.jihoo125.xfcelauncher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jihoo125.xfcelauncher.data.model.AppEntry
import com.jihoo125.xfcelauncher.data.model.BuiltInWallpaper
import com.jihoo125.xfcelauncher.data.model.FileManagerMode
import com.jihoo125.xfcelauncher.data.model.GestureAction
import com.jihoo125.xfcelauncher.data.model.GtkThemePreset
import com.jihoo125.xfcelauncher.data.model.IconThemePreset
import com.jihoo125.xfcelauncher.data.model.LauncherSettings
import com.jihoo125.xfcelauncher.data.model.PanelConfig
import com.jihoo125.xfcelauncher.data.model.PanelPosition
import com.jihoo125.xfcelauncher.data.model.PanelWidgetType
import com.jihoo125.xfcelauncher.data.model.WallpaperMode
import com.jihoo125.xfcelauncher.data.model.WhiskerSection
import com.jihoo125.xfcelauncher.ui.theme.AccentPresets
import com.jihoo125.xfcelauncher.ui.theme.GtkButton
import com.jihoo125.xfcelauncher.ui.theme.GtkCheckRow
import com.jihoo125.xfcelauncher.ui.theme.GtkSectionBox
import com.jihoo125.xfcelauncher.ui.theme.GtkSliderRow
import com.jihoo125.xfcelauncher.ui.theme.GtkWindowFrame
import com.jihoo125.xfcelauncher.ui.theme.LocalXfceColors
import kotlin.math.roundToInt

private val SolidWallpaperSwatches = listOf(
    0xFF1D3557L, 0xFF28435CL, 0xFF233D4DL, 0xFF1F3B36L,
    0xFF2F343FL, 0xFF3E3A47L, 0xFF4A332DL, 0xFF1A1E24L
)

private val PanelColorSwatches = listOf(
    0xFF2B3038L, 0xFF1A1D22L, 0xFF1D3247L, 0xFF233834L,
    0xFF3B2F3EL, 0xFFDADAD8L
)

@Composable
fun SettingsWindow(
    initialTab: Int,
    settings: LauncherSettings,
    installedApps: List<AppEntry>,
    isDefaultHome: Boolean,
    onRequestHomeRole: () -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onAddPanel: () -> Unit,
    onUpdatePanel: (PanelConfig) -> Unit,
    onRemovePanel: (String) -> Unit,
    onMovePanelWidget: (panelId: String, from: Int, to: Int) -> Unit,
    onTogglePanelWidget: (panelId: String, widget: PanelWidgetType) -> Unit,
    onRestoreDesktopIcons: () -> Unit,
    onArrangeDesktopIcons: () -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalXfceColors.current
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }

    val tabs: List<Pair<String, ImageVector>> = listOf(
        "Appearance" to Icons.Default.Palette,
        "Desktop" to Icons.Default.DesktopWindows,
        "Panel" to Icons.Default.ViewAgenda,
        "Behavior" to Icons.Default.Tune
    )

    GtkWindowFrame(
        title = "XFCE Settings Manager",
        icon = Icons.Default.Settings,
        onClose = onClose,
        onMinimize = onMinimize,
        modifier = modifier.fillMaxSize(0.92f)
    ) {
        // Classic GTK Notebook Tab Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.windowSidebarBg)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEachIndexed { idx, (label, icon) ->
                val selected = activeTab == idx
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(colors.cornerRadius))
                        .background(if (selected) colors.windowSurface else colors.buttonBg)
                        .border(
                            1.dp,
                            if (selected) colors.accent else colors.buttonBorder,
                            RoundedCornerShape(colors.cornerRadius)
                        )
                        .clickable { activeTab = idx }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) colors.accent else colors.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = label,
                        color = if (selected) colors.textPrimary else colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)

        // Tab Body
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeTab) {
                0 -> AppearanceSettingsTab(
                    settings = settings,
                    onPickCustomWallpaper = onPickCustomWallpaper,
                    onUpdateSettings = onUpdateSettings
                )
                1 -> DesktopSettingsTab(
                    settings = settings,
                    onUpdateSettings = onUpdateSettings,
                    onRestoreDesktopIcons = onRestoreDesktopIcons,
                    onArrangeDesktopIcons = onArrangeDesktopIcons
                )
                2 -> PanelSettingsTab(
                    settings = settings,
                    onAddPanel = onAddPanel,
                    onUpdatePanel = onUpdatePanel,
                    onRemovePanel = onRemovePanel,
                    onMovePanelWidget = onMovePanelWidget,
                    onTogglePanelWidget = onTogglePanelWidget
                )
                3 -> BehaviorSettingsTab(
                    settings = settings,
                    installedApps = installedApps,
                    isDefaultHome = isDefaultHome,
                    onRequestHomeRole = onRequestHomeRole,
                    onUpdateSettings = onUpdateSettings
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceSettingsTab(
    settings: LauncherSettings,
    onPickCustomWallpaper: () -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    val colors = LocalXfceColors.current

    GtkSectionBox(title = "GTK Style & Mode") {
        GtkThemePreset.entries.forEach { preset ->
            val selected = settings.themePreset == preset
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (selected) colors.selectionBg else Color.Transparent)
                    .clickable {
                        onUpdateSettings { it.copy(themePreset = preset, darkMode = preset.isDark) }
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = preset.displayName,
                    color = colors.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.weight(1f)
                )
                if (selected) {
                    Icon(Icons.Default.Check, null, tint = colors.accent, modifier = Modifier.size(15.dp))
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)
        GtkCheckRow(
            label = "Force Dark Variant",
            subtitle = "Use dark GTK surfaces for light themes",
            checked = settings.darkMode,
            onCheckedChange = { dark -> onUpdateSettings { it.copy(darkMode = dark) } }
        )
    }

    GtkSectionBox(title = "Accent Color") {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AccentPresets.forEach { (name, argb) ->
                val selected = settings.accentColorArgb == argb
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (selected) colors.selectionBg else colors.buttonBg)
                        .border(1.dp, if (selected) colors.accent else colors.buttonBorder, RoundedCornerShape(3.dp))
                        .clickable { onUpdateSettings { it.copy(accentColorArgb = argb) } }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(argb.toInt()))
                            .border(0.75.dp, Color(0x55000000), RoundedCornerShape(2.dp))
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(name, color = colors.textPrimary, fontSize = 11.sp)
                }
            }
        }
    }

    GtkSectionBox(title = "Icon Theme") {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconThemePreset.entries.forEach { iconTheme ->
                GtkButton(
                    text = iconTheme.displayName,
                    selected = settings.iconTheme == iconTheme,
                    onClick = { onUpdateSettings { it.copy(iconTheme = iconTheme) } }
                )
            }
        }
    }

    GtkSectionBox(title = "Desktop Wallpaper") {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WallpaperMode.entries.forEach { mode ->
                GtkButton(
                    text = mode.displayName,
                    selected = settings.wallpaperMode == mode,
                    onClick = { onUpdateSettings { it.copy(wallpaperMode = mode) } }
                )
            }
        }

        when (settings.wallpaperMode) {
            WallpaperMode.BUILT_IN_XFCE -> {
                Spacer(Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BuiltInWallpaper.entries.forEach { wp ->
                        GtkButton(
                            text = wp.displayName,
                            selected = settings.builtInWallpaper == wp,
                            onClick = { onUpdateSettings { it.copy(builtInWallpaper = wp) } }
                        )
                    }
                }
            }
            WallpaperMode.SOLID_COLOR -> {
                Spacer(Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SolidWallpaperSwatches.forEach { argb ->
                        val selected = settings.solidWallpaperColorArgb == argb
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(argb.toInt()))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) colors.accent else colors.windowBorder,
                                    shape = RoundedCornerShape(3.dp)
                                )
                                .clickable { onUpdateSettings { it.copy(solidWallpaperColorArgb = argb) } },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
            WallpaperMode.CUSTOM_IMAGE -> {
                Spacer(Modifier.height(4.dp))
                GtkButton(
                    text = "Choose Image from Device...",
                    icon = Icons.Default.Image,
                    selected = true,
                    onClick = onPickCustomWallpaper
                )
            }
            WallpaperMode.ANDROID_SYSTEM -> {
                Text(
                    text = "Displays your current Android system or live wallpaper behind the desktop.",
                    color = colors.textSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }

    GtkSectionBox(title = "Global Panel Transparency") {
        GtkSliderRow(
            label = "Panel Transparency",
            valueText = "${(settings.globalPanelTransparency * 100).roundToInt()}%",
            value = settings.globalPanelTransparency,
            valueRange = 0f..0.75f,
            onValueChange = { alpha ->
                onUpdateSettings { s ->
                    s.copy(
                        globalPanelTransparency = alpha,
                        panels = s.panels.map { it.copy(transparency = alpha) }
                    )
                }
            }
        )
    }
}

@Composable
private fun DesktopSettingsTab(
    settings: LauncherSettings,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onRestoreDesktopIcons: () -> Unit,
    onArrangeDesktopIcons: () -> Unit
) {
    GtkSectionBox(title = "Desktop Icons & Grid") {
        GtkCheckRow(
            label = "Show Desktop Icons",
            checked = settings.showDesktopIcons,
            onCheckedChange = { v -> onUpdateSettings { it.copy(showDesktopIcons = v) } }
        )
        GtkCheckRow(
            label = "Show Icon Labels",
            checked = settings.showDesktopIconLabels,
            onCheckedChange = { v -> onUpdateSettings { it.copy(showDesktopIconLabels = v) } }
        )
        GtkCheckRow(
            label = "Snap Icons to Grid",
            checked = settings.snapToGrid,
            onCheckedChange = { v -> onUpdateSettings { it.copy(snapToGrid = v) } }
        )
        GtkCheckRow(
            label = "Show Default XFCE Icons",
            subtitle = "Home, Applications, File Manager, Downloads, Settings",
            checked = settings.showDefaultShortcuts,
            onCheckedChange = { v -> onUpdateSettings { it.copy(showDefaultShortcuts = v) } }
        )

        GtkSliderRow(
            label = "Icon Size",
            valueText = "${settings.desktopIconSizeDp} dp",
            value = settings.desktopIconSizeDp.toFloat(),
            valueRange = 32f..64f,
            onValueChange = { v -> onUpdateSettings { it.copy(desktopIconSizeDp = v.roundToInt()) } }
        )
        GtkSliderRow(
            label = "Grid Spacing",
            valueText = "${settings.desktopGridSpacingDp} dp",
            value = settings.desktopGridSpacingDp.toFloat(),
            valueRange = 4f..24f,
            onValueChange = { v -> onUpdateSettings { it.copy(desktopGridSpacingDp = v.roundToInt()) } }
        )
    }

    GtkSectionBox(title = "Desktop Shortcuts Maintenance") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GtkButton(text = "Auto-Arrange Icons", onClick = onArrangeDesktopIcons)
            GtkButton(text = "Restore Default Icons", onClick = onRestoreDesktopIcons)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PanelSettingsTab(
    settings: LauncherSettings,
    onAddPanel: () -> Unit,
    onUpdatePanel: (PanelConfig) -> Unit,
    onRemovePanel: (String) -> Unit,
    onMovePanelWidget: (String, Int, Int) -> Unit,
    onTogglePanelWidget: (String, PanelWidgetType) -> Unit
) {
    val colors = LocalXfceColors.current
    var selectedPanelId by remember(settings.panels) {
        mutableStateOf(settings.panels.firstOrNull()?.id ?: "")
    }
    val selectedPanel = settings.panels.firstOrNull { it.id == selectedPanelId }
        ?: settings.panels.firstOrNull()

    GtkSectionBox(title = "Panels (${settings.panels.size})") {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            settings.panels.forEach { panel ->
                GtkButton(
                    text = panel.name,
                    selected = panel.id == selectedPanel?.id,
                    onClick = { selectedPanelId = panel.id }
                )
            }
            GtkButton(text = "Add Panel", icon = Icons.Default.Add, onClick = onAddPanel)
            if (selectedPanel != null && settings.panels.size > 1) {
                GtkButton(
                    text = "Remove",
                    icon = Icons.Default.Delete,
                    onClick = { onRemovePanel(selectedPanel.id) }
                )
            }
        }
    }

    if (selectedPanel != null) {
        GtkSectionBox(title = "Layout & Appearance — ${selectedPanel.name}") {
            Text("Position & Orientation:", color = colors.textPrimary, fontSize = 12.sp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PanelPosition.entries.forEach { pos ->
                    GtkButton(
                        text = pos.label,
                        selected = selectedPanel.position == pos,
                        onClick = {
                            onUpdatePanel(
                                selectedPanel.copy(
                                    position = pos,
                                    name = selectedPanel.name.substringBefore(" (") + " (${pos.label})"
                                )
                            )
                        }
                    )
                }
            }

            GtkSliderRow(
                label = if (selectedPanel.position.isVertical) "Panel Width" else "Panel Height",
                valueText = "${selectedPanel.sizeDp} dp",
                value = selectedPanel.sizeDp.toFloat(),
                valueRange = 28f..56f,
                onValueChange = { v -> onUpdatePanel(selectedPanel.copy(sizeDp = v.roundToInt())) }
            )

            GtkSliderRow(
                label = "Transparency",
                valueText = "${(selectedPanel.transparency * 100).roundToInt()}%",
                value = selectedPanel.transparency,
                valueRange = 0f..0.75f,
                onValueChange = { v -> onUpdatePanel(selectedPanel.copy(transparency = v)) }
            )

            GtkCheckRow(
                label = "Auto-Hide Panel",
                subtitle = "Collapse to a thin edge strip until tapped",
                checked = selectedPanel.autoHide,
                onCheckedChange = { v -> onUpdatePanel(selectedPanel.copy(autoHide = v)) }
            )

            GtkCheckRow(
                label = "Use Custom Background Color",
                checked = selectedPanel.useCustomColor,
                onCheckedChange = { v -> onUpdatePanel(selectedPanel.copy(useCustomColor = v)) }
            )
            if (selectedPanel.useCustomColor) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PanelColorSwatches.forEach { argb ->
                        val active = selectedPanel.customColorArgb == argb
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(argb.toInt()))
                                .border(
                                    if (active) 2.dp else 1.dp,
                                    if (active) colors.accent else colors.windowBorder,
                                    RoundedCornerShape(2.dp)
                                )
                                .clickable { onUpdatePanel(selectedPanel.copy(customColorArgb = argb)) }
                        )
                    }
                }
            }
        }

        GtkSectionBox(title = "Panel Widgets (Reorder & Toggle)") {
            Text(
                text = "Active Widgets (use arrows to move left/right or up/down):",
                color = colors.textSecondary,
                fontSize = 11.sp
            )
            selectedPanel.widgets.forEachIndexed { idx, w ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(2.dp))
                        .background(colors.windowBg)
                        .border(0.75.dp, colors.windowDivider, RoundedCornerShape(2.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${idx + 1}. ${w.label}",
                        color = colors.textPrimary,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = "Move earlier",
                        tint = if (idx > 0) colors.textPrimary else colors.textSecondary.copy(alpha = 0.35f),
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(enabled = idx > 0) {
                                onMovePanelWidget(selectedPanel.id, idx, idx - 1)
                            }
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = "Move later",
                        tint = if (idx < selectedPanel.widgets.lastIndex) colors.textPrimary else colors.textSecondary.copy(alpha = 0.35f),
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(enabled = idx < selectedPanel.widgets.lastIndex) {
                                onMovePanelWidget(selectedPanel.id, idx, idx + 1)
                            }
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove widget",
                        tint = colors.textSecondary,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { onTogglePanelWidget(selectedPanel.id, w) }
                    )
                }
            }

            val availableToAdd = PanelWidgetType.entries.filter { it !in selectedPanel.widgets }
            if (availableToAdd.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text("Add Widget:", color = colors.textSecondary, fontSize = 11.sp)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableToAdd.forEach { w ->
                        GtkButton(
                            text = "+ ${w.label}",
                            onClick = { onTogglePanelWidget(selectedPanel.id, w) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BehaviorSettingsTab(
    settings: LauncherSettings,
    installedApps: List<AppEntry>,
    isDefaultHome: Boolean,
    onRequestHomeRole: () -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    val colors = LocalXfceColors.current

    GtkSectionBox(title = "Default Home Launcher") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isDefaultHome) "XFCE Launcher is your default Home app" else "Not currently set as default Home app",
                    color = colors.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Uses Android RoleManager (ROLE_HOME)",
                    color = colors.textSecondary,
                    fontSize = 10.sp
                )
            }
            Spacer(Modifier.width(8.dp))
            GtkButton(
                text = if (isDefaultHome) "Change..." else "Set as Default",
                icon = Icons.Default.Home,
                selected = !isDefaultHome,
                onClick = onRequestHomeRole
            )
        }
    }

    GtkSectionBox(title = "Default Applications") {
        Text("File Manager:", color = colors.textPrimary, fontSize = 12.sp)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FileManagerMode.entries.forEach { mode ->
                GtkButton(
                    text = mode.displayName,
                    selected = settings.fileManagerMode == mode,
                    onClick = { onUpdateSettings { it.copy(fileManagerMode = mode) } }
                )
            }
        }

        Spacer(Modifier.height(4.dp))
        Text("Preferred Browser for URL Shortcuts:", color = colors.textPrimary, fontSize = 12.sp)
        val browsers = remember(installedApps) {
            installedApps.filter {
                val p = it.packageName.lowercase()
                p.contains("chrome") || p.contains("firefox") || p.contains("browser") ||
                    p.contains("brave") || p.contains("edge") || p.contains("opera") || p.contains("vivaldi")
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GtkButton(
                text = "System Default",
                selected = settings.defaultBrowserPackage.isBlank(),
                onClick = { onUpdateSettings { it.copy(defaultBrowserPackage = "") } }
            )
            browsers.forEach { b ->
                GtkButton(
                    text = b.label,
                    selected = settings.defaultBrowserPackage == b.packageName,
                    onClick = { onUpdateSettings { it.copy(defaultBrowserPackage = b.packageName) } }
                )
            }
        }
    }

    GtkSectionBox(title = "Desktop Gestures") {
        GesturePickerRow("Swipe Up", settings.gestureSwipeUp) { act ->
            onUpdateSettings { it.copy(gestureSwipeUp = act) }
        }
        GesturePickerRow("Swipe Down", settings.gestureSwipeDown) { act ->
            onUpdateSettings { it.copy(gestureSwipeDown = act) }
        }
        GesturePickerRow("Double-Tap Desktop", settings.gestureDoubleTap) { act ->
            onUpdateSettings { it.copy(gestureDoubleTap = act) }
        }
    }

    GtkSectionBox(title = "Whisker Menu & Display") {
        Text("Default Menu Section:", color = colors.textPrimary, fontSize = 12.sp)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(WhiskerSection.ALL, WhiskerSection.FAVORITES, WhiskerSection.RECENT).forEach { sec ->
                GtkButton(
                    text = sec.displayName,
                    selected = settings.whiskerDefaultSection == sec,
                    onClick = { onUpdateSettings { it.copy(whiskerDefaultSection = sec) } }
                )
            }
        }
        GtkCheckRow(
            label = "Close Whisker Menu after launching app",
            checked = settings.whiskerCloseOnLaunch,
            onCheckedChange = { v -> onUpdateSettings { it.copy(whiskerCloseOnLaunch = v) } }
        )
        GtkCheckRow(
            label = "Show Android package ID in Whisker Menu",
            checked = settings.whiskerShowPackageSubtitle,
            onCheckedChange = { v -> onUpdateSettings { it.copy(whiskerShowPackageSubtitle = v) } }
        )
        GtkCheckRow(
            label = "Enable Subtle UI Animations",
            subtitle = "Disabled by default for classic instant XFCE responsiveness",
            checked = settings.animationsEnabled,
            onCheckedChange = { v -> onUpdateSettings { it.copy(animationsEnabled = v) } }
        )
        GtkCheckRow(
            label = "Show Android System Status Bar",
            subtitle = "Uncheck for fullscreen Linux desktop immersion",
            checked = settings.showAndroidStatusBar,
            onCheckedChange = { v -> onUpdateSettings { it.copy(showAndroidStatusBar = v) } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GesturePickerRow(
    label: String,
    current: GestureAction,
    onSelect: (GestureAction) -> Unit
) {
    val colors = LocalXfceColors.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("$label:", color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            GestureAction.entries.forEach { action ->
                GtkButton(
                    text = action.displayName,
                    selected = current == action,
                    onClick = { onSelect(action) }
                )
            }
        }
    }
}
