package com.jihoo125.xfcelauncher.ui.files

import android.net.Uri
import android.os.Environment
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.jihoo125.xfcelauncher.data.model.FileEntry
import com.jihoo125.xfcelauncher.data.repo.FileRepository
import com.jihoo125.xfcelauncher.ui.theme.GtkButton
import com.jihoo125.xfcelauncher.ui.theme.GtkMenuItem
import com.jihoo125.xfcelauncher.ui.theme.GtkTextField
import com.jihoo125.xfcelauncher.ui.theme.GtkWindowFrame
import com.jihoo125.xfcelauncher.ui.theme.LocalXfceColors
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed class FileLocation(val displayName: String) {
    data class LocalDir(val dir: File, val label: String = dir.name.ifBlank { "/" }) : FileLocation(label)
    data class SafDir(val uriString: String, val label: String) : FileLocation(label)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileManagerWindow(
    initialPlace: String,
    savedSafTreeUris: List<String>,
    fileRepository: FileRepository,
    onRequestSafTree: () -> Unit,
    onRemoveSafUri: (String) -> Unit,
    onPinFolderToDesktop: (title: String, target: String) -> Unit,
    onShowStatus: (String) -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalXfceColors.current
    val scope = rememberCoroutineScope()

    val homeDir = remember { fileRepository.getAppHomeDir() }
    val desktopDir = remember { File(homeDir, "Desktop") }
    val documentsDir = remember { File(homeDir, "Documents") }
    val downloadsDir = remember {
        fileRepository.getPublicDirIfReadable(Environment.DIRECTORY_DOWNLOADS) ?: File(homeDir, "Downloads")
    }
    val picturesDir = remember { File(homeDir, "Pictures") }

    val breadcrumbs = remember { mutableStateListOf<FileLocation>() }
    var entries by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var isGridView by remember { mutableStateOf(false) }
    var clipboardEntry by remember { mutableStateOf<FileEntry?>(null) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var renameEntryTarget by remember { mutableStateOf<FileEntry?>(null) }
    var propsEntryTarget by remember { mutableStateOf<FileEntry?>(null) }

    fun loadLocation(loc: FileLocation) {
        scope.launch {
            isLoading = true
            entries = when (loc) {
                is FileLocation.LocalDir -> fileRepository.listLocalDirectory(loc.dir)
                is FileLocation.SafDir -> fileRepository.listSafDirectory(Uri.parse(loc.uriString)).second
            }
            isLoading = false
        }
    }

    fun navigateRoot(loc: FileLocation) {
        breadcrumbs.clear()
        breadcrumbs.add(loc)
        loadLocation(loc)
    }

    fun navigateInto(loc: FileLocation) {
        breadcrumbs.add(loc)
        loadLocation(loc)
    }

    fun navigateUp() {
        if (breadcrumbs.size > 1) {
            breadcrumbs.removeAt(breadcrumbs.lastIndex)
            loadLocation(breadcrumbs.last())
        } else {
            val current = breadcrumbs.firstOrNull()
            if (current is FileLocation.LocalDir) {
                val parent = current.dir.parentFile
                if (parent != null && parent.canRead()) {
                    navigateRoot(FileLocation.LocalDir(parent))
                }
            }
        }
    }

    LaunchedEffect(initialPlace) {
        val start = when {
            initialPlace.startsWith("content://") -> FileLocation.SafDir(initialPlace, "Mounted Folder")
            initialPlace == "DOWNLOADS" -> FileLocation.LocalDir(downloadsDir, "Downloads")
            initialPlace == "DOCUMENTS" -> FileLocation.LocalDir(documentsDir, "Documents")
            initialPlace == "PICTURES" -> FileLocation.LocalDir(picturesDir, "Pictures")
            initialPlace == "HOME" || initialPlace.isBlank() -> FileLocation.LocalDir(homeDir, "Home")
            File(initialPlace).exists() -> FileLocation.LocalDir(File(initialPlace))
            else -> FileLocation.LocalDir(homeDir, "Home")
        }
        navigateRoot(start)
    }

    val currentLocation = breadcrumbs.lastOrNull()

    GtkWindowFrame(
        title = "Thunar - ${currentLocation?.displayName ?: "File Manager"}",
        icon = Icons.Default.Folder,
        onClose = onClose,
        onMinimize = onMinimize,
        modifier = modifier.fillMaxSize(0.92f)
    ) {
        // Toolbar & Breadcrumbs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.windowBg)
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ThunarToolIcon(Icons.Default.ArrowUpward, "Up") { navigateUp() }
            ThunarToolIcon(Icons.Default.Refresh, "Refresh") { currentLocation?.let { loadLocation(it) } }
            ThunarToolIcon(Icons.Default.CreateNewFolder, "New Folder") { showNewFolderDialog = true }
            if (clipboardEntry != null) {
                ThunarToolIcon(Icons.Default.ContentPaste, "Paste") {
                    val clip = clipboardEntry ?: return@ThunarToolIcon
                    val loc = currentLocation ?: return@ThunarToolIcon
                    scope.launch {
                        val ok = when (loc) {
                            is FileLocation.LocalDir -> fileRepository.copyEntryToLocal(clip, loc.dir)
                            is FileLocation.SafDir -> fileRepository.copyEntryToSaf(clip, Uri.parse(loc.uriString))
                        }
                        if (ok) {
                            onShowStatus("Copied ${clip.name}")
                            loadLocation(loc)
                        } else {
                            onShowStatus("Copy failed (only files can be pasted)")
                        }
                    }
                }
            }

            // Breadcrumb bar
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(26.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.inputBg)
                    .border(1.dp, colors.inputBorder, RoundedCornerShape(2.dp))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                breadcrumbs.forEachIndexed { idx, crumb ->
                    if (idx > 0) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = crumb.displayName,
                        color = if (idx == breadcrumbs.lastIndex) colors.accent else colors.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = if (idx == breadcrumbs.lastIndex) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier
                            .clip(RoundedCornerShape(2.dp))
                            .clickable {
                                while (breadcrumbs.size > idx + 1) {
                                    breadcrumbs.removeAt(breadcrumbs.lastIndex)
                                }
                                loadLocation(crumb)
                            }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }

            ThunarToolIcon(
                icon = if (isGridView) Icons.Default.ViewList else Icons.Default.GridView,
                contentDescription = if (isGridView) "List View" else "Grid View"
            ) { isGridView = !isGridView }
        }
        HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)

        // Main Split Pane: Places Sidebar + Directory Contents
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Places Sidebar
            Column(
                modifier = Modifier
                    .width(122.dp)
                    .fillMaxHeight()
                    .background(colors.windowSidebarBg)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "PLACES",
                    color = colors.textSecondary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
                PlaceSidebarItem("Home", Icons.Default.Home, currentLocation is FileLocation.LocalDir && currentLocation.dir == homeDir) {
                    navigateRoot(FileLocation.LocalDir(homeDir, "Home"))
                }
                PlaceSidebarItem("Desktop", Icons.Default.DesktopWindows, currentLocation is FileLocation.LocalDir && currentLocation.dir == desktopDir) {
                    navigateRoot(FileLocation.LocalDir(desktopDir, "Desktop"))
                }
                PlaceSidebarItem("Documents", Icons.Default.Description, currentLocation is FileLocation.LocalDir && currentLocation.dir == documentsDir) {
                    navigateRoot(FileLocation.LocalDir(documentsDir, "Documents"))
                }
                PlaceSidebarItem("Downloads", Icons.Default.Download, currentLocation is FileLocation.LocalDir && currentLocation.dir == downloadsDir) {
                    navigateRoot(FileLocation.LocalDir(downloadsDir, "Downloads"))
                }
                PlaceSidebarItem("Pictures", Icons.Default.Photo, currentLocation is FileLocation.LocalDir && currentLocation.dir == picturesDir) {
                    navigateRoot(FileLocation.LocalDir(picturesDir, "Pictures"))
                }

                HorizontalDivider(thickness = 1.dp, color = colors.windowDivider, modifier = Modifier.padding(vertical = 5.dp))

                Text(
                    text = "SAF STORAGE",
                    color = colors.textSecondary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
                savedSafTreeUris.forEachIndexed { i, uriStr ->
                    val name = remember(uriStr) {
                        Uri.decode(uriStr).substringAfterLast(':').substringAfterLast('/').ifBlank { "Drive ${i + 1}" }
                    }
                    val active = currentLocation is FileLocation.SafDir && currentLocation.uriString == uriStr
                    PlaceSidebarItem(
                        label = name,
                        icon = Icons.Default.Storage,
                        selected = active,
                        onLongClick = { onRemoveSafUri(uriStr) }
                    ) {
                        navigateRoot(FileLocation.SafDir(uriStr, name))
                    }
                }

                Spacer(Modifier.height(4.dp))
                GtkButton(
                    text = "+ Mount SAF",
                    onClick = onRequestSafTree,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp)
                )
                Spacer(Modifier.height(4.dp))
                GtkButton(
                    text = "System Files",
                    onClick = { fileRepository.openSystemFilesApp() },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp)
                )
            }

            VerticalDivider(thickness = 1.dp, color = colors.windowDivider)

            // File Pane
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(colors.windowSurface)
            ) {
                if (isLoading) {
                    Text(
                        text = "Loading directory...",
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else if (entries.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.FolderOpen, null, tint = colors.textSecondary, modifier = Modifier.size(32.dp))
                        Text(
                            text = "This folder is empty",
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Use '+ Mount SAF' to access device storage folders via Android's Storage Access Framework.",
                            color = colors.textSecondary,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else if (isGridView) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 86.dp),
                        contentPadding = PaddingValues(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(entries, key = { it.uriString }) { entry ->
                            FileEntryCell(
                                entry = entry,
                                isGrid = true,
                                onOpen = {
                                    if (entry.isDirectory) {
                                        val next = if (entry.isSafDocument) {
                                            FileLocation.SafDir(entry.uriString, entry.name)
                                        } else {
                                            FileLocation.LocalDir(File(entry.path), entry.name)
                                        }
                                        navigateInto(next)
                                    } else {
                                        if (!fileRepository.openFileExternally(entry)) {
                                            onShowStatus("No app found to open ${entry.name}")
                                        }
                                    }
                                },
                                onCopy = {
                                    clipboardEntry = entry
                                    onShowStatus("Copied ${entry.name} to clipboard")
                                },
                                onRename = { renameEntryTarget = entry },
                                onDelete = {
                                    scope.launch {
                                        if (fileRepository.deleteEntry(entry)) {
                                            onShowStatus("Deleted ${entry.name}")
                                            currentLocation?.let { loadLocation(it) }
                                        } else {
                                            onShowStatus("Unable to delete ${entry.name}")
                                        }
                                    }
                                },
                                onProperties = { propsEntryTarget = entry },
                                onPinDesktop = {
                                    onPinFolderToDesktop(entry.name, if (entry.isSafDocument) entry.uriString else entry.path)
                                    onShowStatus("Pinned ${entry.name} to Desktop")
                                }
                            )
                        }
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(entries, key = { it.uriString }) { entry ->
                            FileEntryCell(
                                entry = entry,
                                isGrid = false,
                                onOpen = {
                                    if (entry.isDirectory) {
                                        val next = if (entry.isSafDocument) {
                                            FileLocation.SafDir(entry.uriString, entry.name)
                                        } else {
                                            FileLocation.LocalDir(File(entry.path), entry.name)
                                        }
                                        navigateInto(next)
                                    } else {
                                        if (!fileRepository.openFileExternally(entry)) {
                                            onShowStatus("No app found to open ${entry.name}")
                                        }
                                    }
                                },
                                onCopy = {
                                    clipboardEntry = entry
                                    onShowStatus("Copied ${entry.name} to clipboard")
                                },
                                onRename = { renameEntryTarget = entry },
                                onDelete = {
                                    scope.launch {
                                        if (fileRepository.deleteEntry(entry)) {
                                            onShowStatus("Deleted ${entry.name}")
                                            currentLocation?.let { loadLocation(it) }
                                        } else {
                                            onShowStatus("Unable to delete ${entry.name}")
                                        }
                                    }
                                },
                                onProperties = { propsEntryTarget = entry },
                                onPinDesktop = {
                                    onPinFolderToDesktop(entry.name, if (entry.isSafDocument) entry.uriString else entry.path)
                                    onShowStatus("Pinned ${entry.name} to Desktop")
                                }
                            )
                            HorizontalDivider(thickness = 0.5.dp, color = colors.windowDivider)
                        }
                    }
                }
            }
        }

        // Bottom Status Bar
        HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.windowBg)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${entries.size} items" + (clipboardEntry?.let { " • Clipboard: ${it.name}" } ?: ""),
                color = colors.textSecondary,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Long-press item for actions",
                color = colors.textSecondary,
                fontSize = 10.sp
            )
        }
    }

    if (showNewFolderDialog && currentLocation != null) {
        var folderName by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showNewFolderDialog = false }) {
            GtkWindowFrame(
                title = "Create Folder",
                icon = Icons.Default.CreateNewFolder,
                onClose = { showNewFolderDialog = false },
                modifier = Modifier.widthIn(min = 260.dp, max = 340.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Folder name:", color = colors.textPrimary, fontSize = 12.sp)
                    GtkTextField(
                        value = folderName,
                        onValueChange = { folderName = it },
                        placeholder = "New Folder"
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        GtkButton("Cancel", onClick = { showNewFolderDialog = false })
                        Spacer(Modifier.width(8.dp))
                        GtkButton(
                            text = "Create",
                            selected = true,
                            enabled = folderName.isNotBlank(),
                            onClick = {
                                val loc = currentLocation
                                scope.launch {
                                    val ok = when (loc) {
                                        is FileLocation.LocalDir -> fileRepository.createLocalFolder(loc.dir, folderName)
                                        is FileLocation.SafDir -> fileRepository.createSafFolder(Uri.parse(loc.uriString), folderName)
                                    }
                                    if (ok) loadLocation(loc) else onShowStatus("Could not create folder")
                                }
                                showNewFolderDialog = false
                            }
                        )
                    }
                }
            }
        }
    }

    renameEntryTarget?.let { entry ->
        var nextName by remember(entry.uriString) { mutableStateOf(entry.name) }
        Dialog(onDismissRequest = { renameEntryTarget = null }) {
            GtkWindowFrame(
                title = "Rename",
                icon = Icons.Default.DriveFileRenameOutline,
                onClose = { renameEntryTarget = null },
                modifier = Modifier.widthIn(min = 260.dp, max = 340.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GtkTextField(value = nextName, onValueChange = { nextName = it }, placeholder = "New name")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        GtkButton("Cancel", onClick = { renameEntryTarget = null })
                        Spacer(Modifier.width(8.dp))
                        GtkButton(
                            text = "Rename",
                            selected = true,
                            enabled = nextName.isNotBlank(),
                            onClick = {
                                scope.launch {
                                    if (fileRepository.renameEntry(entry, nextName)) {
                                        currentLocation?.let { loadLocation(it) }
                                    } else {
                                        onShowStatus("Rename not permitted here")
                                    }
                                }
                                renameEntryTarget = null
                            }
                        )
                    }
                }
            }
        }
    }

    propsEntryTarget?.let { entry ->
        val dateStr = remember(entry.lastModified) {
            if (entry.lastModified > 0L) SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(entry.lastModified))
            else "Unknown"
        }
        Dialog(onDismissRequest = { propsEntryTarget = null }) {
            GtkWindowFrame(
                title = "Properties - ${entry.name}",
                icon = Icons.Default.Info,
                onClose = { propsEntryTarget = null },
                modifier = Modifier.widthIn(min = 280.dp, max = 380.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    FilePropLine("Name", entry.name)
                    FilePropLine("Type", if (entry.isDirectory) "Directory" else entry.mimeType)
                    FilePropLine("Size", if (entry.isDirectory) "--" else formatFileSize(entry.sizeBytes))
                    FilePropLine("Modified", dateStr)
                    FilePropLine("Source", if (entry.isSafDocument) "Android SAF Document" else "Local Storage")
                    FilePropLine("Writable", if (entry.canWrite) "Yes" else "Read-only")
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        GtkButton("Close", selected = true, onClick = { propsEntryTarget = null })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PlaceSidebarItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val colors = LocalXfceColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(2.dp))
            .background(if (selected) colors.accent else Color.Transparent)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) colors.accentFg else colors.textSecondary,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            color = if (selected) colors.accentFg else colors.textPrimary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ThunarToolIcon(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val colors = LocalXfceColors.current
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(colors.buttonBg)
            .border(1.dp, colors.buttonBorder, RoundedCornerShape(2.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription, tint = colors.textPrimary, modifier = Modifier.size(15.dp))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileEntryCell(
    entry: FileEntry,
    isGrid: Boolean,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onProperties: () -> Unit,
    onPinDesktop: () -> Unit
) {
    val colors = LocalXfceColors.current
    var menuOpen by remember { mutableStateOf(false) }
    val (icon, tint) = fileIconAndTint(entry)

    Box {
        if (isGrid) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(3.dp))
                    .combinedClickable(onClick = onOpen, onLongClick = { menuOpen = true })
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(34.dp))
                Spacer(Modifier.height(4.dp))
                Text(
                    text = entry.name,
                    color = colors.textPrimary,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(onClick = onOpen, onLongClick = { menuOpen = true })
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.name,
                        color = colors.textPrimary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = if (entry.isDirectory) "Folder" else formatFileSize(entry.sizeBytes),
                    color = colors.textSecondary,
                    fontSize = 10.sp
                )
            }
        }

        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false },
            modifier = Modifier
                .background(colors.menuBg)
                .border(1.dp, colors.menuBorder)
                .width(180.dp)
        ) {
            GtkMenuItem("Open", Icons.Default.OpenInNew, onClick = { menuOpen = false; onOpen() })
            if (!entry.isDirectory) {
                GtkMenuItem("Copy", Icons.Default.ContentCopy, onClick = { menuOpen = false; onCopy() })
            } else {
                GtkMenuItem("Send to Desktop", Icons.Default.AddToHomeScreen, onClick = { menuOpen = false; onPinDesktop() })
            }
            GtkMenuItem("Rename...", Icons.Default.DriveFileRenameOutline, onClick = { menuOpen = false; onRename() })
            GtkMenuItem("Properties", Icons.Default.Info, onClick = { menuOpen = false; onProperties() })
            HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)
            GtkMenuItem("Delete", Icons.Default.Delete, destructive = true, onClick = { menuOpen = false; onDelete() })
        }
    }
}

@Composable
private fun FilePropLine(k: String, v: String) {
    val colors = LocalXfceColors.current
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$k:",
            color = colors.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(78.dp)
        )
        Text(text = v, color = colors.textPrimary, fontSize = 11.sp, modifier = Modifier.weight(1f))
    }
}

private fun fileIconAndTint(entry: FileEntry): Pair<ImageVector, Color> = when {
    entry.isDirectory -> Icons.Default.Folder to Color(0xFFDFA53A)
    entry.mimeType.startsWith("image/") -> Icons.Default.Image to Color(0xFF4CA87A)
    entry.mimeType.startsWith("audio/") -> Icons.Default.AudioFile to Color(0xFF8A65C9)
    entry.mimeType.startsWith("video/") -> Icons.Default.VideoFile to Color(0xFFD65A5A)
    entry.mimeType.startsWith("text/") || entry.mimeType.contains("pdf") -> Icons.Default.Description to Color(0xFF3584E4)
    else -> Icons.Default.InsertDriveFile to Color(0xFF7B8591)
}

private fun formatFileSize(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.getDefault(), "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format(Locale.getDefault(), "%.1f MB", mb)
    return String.format(Locale.getDefault(), "%.2f GB", mb / 1024.0)
}
