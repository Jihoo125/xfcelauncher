package com.jihoo125.xfcelauncher.ui.menu

import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jihoo125.xfcelauncher.data.model.AppEntry
import com.jihoo125.xfcelauncher.data.model.LauncherSettings
import com.jihoo125.xfcelauncher.data.model.WhiskerSection
import com.jihoo125.xfcelauncher.data.repo.AppRepository
import com.jihoo125.xfcelauncher.ui.components.AppIconBitmapView
import com.jihoo125.xfcelauncher.ui.theme.GtkMenuItem
import com.jihoo125.xfcelauncher.ui.theme.GtkTextField
import com.jihoo125.xfcelauncher.ui.theme.LocalXfceColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WhiskerMenuOverlay(
    allApps: List<AppEntry>,
    recentApps: List<AppEntry>,
    settings: LauncherSettings,
    appRepository: AppRepository,
    onLaunchApp: (AppEntry) -> Unit,
    onLaunchSplitScreen: (AppEntry) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToDesktop: (AppEntry) -> Unit,
    onTogglePinPanel: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstallApp: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFileManager: () -> Unit,
    onRefreshApps: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalXfceColors.current
    var selectedSection by remember(settings.whiskerDefaultSection) {
        mutableStateOf(settings.whiskerDefaultSection)
    }
    var searchQuery by remember { mutableStateOf("") }

    val filteredApps = remember(allApps, recentApps, settings.favoriteApps, selectedSection, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isNotEmpty()) {
            allApps.filter {
                it.label.lowercase().contains(q) ||
                    it.packageName.lowercase().contains(q) ||
                    it.category.displayName.lowercase().contains(q)
            }.sortedBy { it.label.lowercase() }
        } else {
            when (selectedSection) {
                WhiskerSection.FAVORITES -> allApps
                    .filter { it.componentKey in settings.favoriteApps }
                    .sortedBy { it.label.lowercase() }
                WhiskerSection.RECENT -> recentApps
                WhiskerSection.ALL -> allApps
                else -> {
                    val cat = selectedSection.toAppCategoryOrNull()
                    if (cat != null) allApps.filter { it.category == cat } else allApps
                }
            }
        }
    }

    val shape = RoundedCornerShape(colors.cornerRadius)
    Surface(
        modifier = modifier
            .widthIn(min = 310.dp, max = 460.dp)
            .heightIn(min = 360.dp, max = 520.dp)
            .shadow(10.dp, shape)
            .border(1.dp, colors.menuBorder, shape),
        shape = shape,
        color = colors.menuBg
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Classic Whisker Menu Top Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.windowTitleBarBg)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = colors.windowTitleBarFg,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${Build.MODEL} — XFCE 4",
                    color = colors.windowTitleBarFg,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                WhiskerHeaderAction(Icons.Default.Folder, "File Manager", onOpenFileManager)
                WhiskerHeaderAction(Icons.Default.Settings, "Settings", onOpenSettings)
                WhiskerHeaderAction(Icons.Default.Refresh, "Reload Apps", onRefreshApps)
                WhiskerHeaderAction(Icons.Default.Close, "Close Menu", onDismiss)
            }
            HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)

            // Search bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.windowBg)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GtkTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Search applications...",
                    leadingIcon = Icons.Default.Search,
                    trailingContent = if (searchQuery.isNotEmpty()) {
                        {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = colors.textSecondary,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { searchQuery = "" }
                            )
                        }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)

            // Two-column Whisker Body: Apps (left) + Categories (right)
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                // Applications list
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(colors.windowSurface)
                ) {
                    if (filteredApps.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = when {
                                    searchQuery.isNotBlank() -> "No matching applications"
                                    selectedSection == WhiskerSection.FAVORITES -> "No favorites yet.\nLong-press an app to add it."
                                    selectedSection == WhiskerSection.RECENT -> "No recently used applications yet."
                                    else -> "No applications in ${selectedSection.displayName}"
                                },
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(vertical = 3.dp)
                        ) {
                            items(filteredApps, key = { it.componentKey }) { app ->
                                var menuExpanded by remember { mutableStateOf(false) }
                                val isFav = app.componentKey in settings.favoriteApps
                                val isPinned = app.componentKey in settings.pinnedPanelApps

                                Box {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .combinedClickable(
                                                onClick = { onLaunchApp(app) },
                                                onLongClick = { menuExpanded = true }
                                            )
                                            .padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AppIconBitmapView(
                                            entry = app,
                                            appRepository = appRepository,
                                            iconTheme = settings.iconTheme,
                                            size = 26.dp
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = app.label,
                                                color = colors.textPrimary,
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (settings.whiskerShowPackageSubtitle) {
                                                Text(
                                                    text = app.packageName,
                                                    color = colors.textSecondary,
                                                    fontSize = 10.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        if (isFav) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = "Favorite",
                                                tint = colors.accent,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = { menuExpanded = false },
                                        modifier = Modifier
                                            .background(colors.menuBg)
                                            .border(1.dp, colors.menuBorder)
                                            .width(196.dp)
                                    ) {
                                        GtkMenuItem(
                                            label = "Launch",
                                            icon = Icons.Default.OpenInNew,
                                            onClick = {
                                                menuExpanded = false
                                                onLaunchApp(app)
                                            }
                                        )
                                        GtkMenuItem(
                                            label = if (isFav) "Remove from Favorites" else "Add to Favorites",
                                            icon = if (isFav) Icons.Default.StarBorder else Icons.Default.Star,
                                            onClick = {
                                                menuExpanded = false
                                                onToggleFavorite(app.componentKey)
                                            }
                                        )
                                        GtkMenuItem(
                                            label = "Add to Desktop",
                                            icon = Icons.Default.AddToHomeScreen,
                                            onClick = {
                                                menuExpanded = false
                                                onAddToDesktop(app)
                                            }
                                        )
                                        GtkMenuItem(
                                            label = if (isPinned) "Unpin from Panel" else "Add to Panel",
                                            icon = Icons.Default.PushPin,
                                            onClick = {
                                                menuExpanded = false
                                                onTogglePinPanel(app.componentKey)
                                            }
                                        )
                                        GtkMenuItem(
                                            label = "Open in Split-Screen",
                                            icon = Icons.Default.Splitscreen,
                                            onClick = {
                                                menuExpanded = false
                                                onLaunchSplitScreen(app)
                                            }
                                        )
                                        HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)
                                        GtkMenuItem(
                                            label = "App Info",
                                            icon = Icons.Default.Info,
                                            onClick = {
                                                menuExpanded = false
                                                onOpenAppInfo(app.packageName)
                                            }
                                        )
                                        if (!app.isSystemApp) {
                                            GtkMenuItem(
                                                label = "Uninstall...",
                                                icon = Icons.Default.Delete,
                                                destructive = true,
                                                onClick = {
                                                    menuExpanded = false
                                                    onUninstallApp(app.packageName)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                VerticalDivider(thickness = 1.dp, color = colors.windowDivider)

                // Categories Sidebar (right side, classic Whisker Menu layout)
                Column(
                    modifier = Modifier
                        .width(136.dp)
                        .fillMaxHeight()
                        .background(colors.windowSidebarBg)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 4.dp, horizontal = 3.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    WhiskerSection.entries.forEachIndexed { idx, section ->
                        if (idx == 3) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = colors.windowDivider,
                                modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp)
                            )
                        }
                        val isSelected = searchQuery.isBlank() && selectedSection == section
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (isSelected) colors.accent else Color.Transparent)
                                .clickable {
                                    searchQuery = ""
                                    selectedSection = section
                                }
                                .padding(horizontal = 7.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = sectionIcon(section),
                                contentDescription = null,
                                tint = if (isSelected) colors.accentFg else colors.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = section.displayName,
                                color = if (isSelected) colors.accentFg else colors.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Bottom status strip
            HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.windowBg)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${filteredApps.size} applications • Long-press for menu",
                    color = colors.textSecondary,
                    fontSize = 10.sp
                )
                Text(
                    text = if (searchQuery.isNotBlank()) "Search" else selectedSection.displayName,
                    color = colors.textSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun WhiskerHeaderAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val colors = LocalXfceColors.current
    Box(
        modifier = Modifier
            .padding(start = 3.dp)
            .size(24.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(colors.buttonBg.copy(alpha = 0.7f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = colors.textPrimary,
            modifier = Modifier.size(14.dp)
        )
    }
}

private fun sectionIcon(section: WhiskerSection): ImageVector = when (section) {
    WhiskerSection.FAVORITES -> Icons.Default.Star
    WhiskerSection.RECENT -> Icons.Default.History
    WhiskerSection.ALL -> Icons.Default.Apps
    WhiskerSection.ACCESSORIES -> Icons.Default.Build
    WhiskerSection.DEVELOPMENT -> Icons.Default.Code
    WhiskerSection.EDUCATION -> Icons.Default.School
    WhiskerSection.GAMES -> Icons.Default.SportsEsports
    WhiskerSection.GRAPHICS -> Icons.Default.Palette
    WhiskerSection.INTERNET -> Icons.Default.Public
    WhiskerSection.MULTIMEDIA -> Icons.Default.Movie
    WhiskerSection.OFFICE -> Icons.Default.Description
    WhiskerSection.SETTINGS -> Icons.Default.Settings
    WhiskerSection.SYSTEM -> Icons.Default.Memory
}
