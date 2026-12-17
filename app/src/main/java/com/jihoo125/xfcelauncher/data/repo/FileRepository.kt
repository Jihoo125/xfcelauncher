package com.jihoo125.xfcelauncher.data.repo

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.webkit.MimeTypeMap
import androidx.documentfile.provider.DocumentFile
import com.jihoo125.xfcelauncher.data.model.FileEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class FileRepository(private val context: Context) {

    fun getAppHomeDir(): File {
        val dir = File(context.getExternalFilesDir(null) ?: context.filesDir, "Home")
        if (!dir.exists()) dir.mkdirs()
        listOf("Desktop", "Documents", "Downloads", "Pictures").forEach { sub ->
            val f = File(dir, sub)
            if (!f.exists()) f.mkdirs()
        }
        return dir
    }

    fun getPublicDirIfReadable(type: String?): File? {
        val dir = if (type == null) {
            Environment.getExternalStorageDirectory()
        } else {
            Environment.getExternalStoragePublicDirectory(type)
        }
        return if (dir != null && dir.exists() && dir.canRead()) dir else null
    }

    suspend fun listLocalDirectory(dir: File): List<FileEntry> = withContext(Dispatchers.IO) {
        val children = runCatching { dir.listFiles() }.getOrNull() ?: return@withContext emptyList()
        children
            .filter { !it.name.startsWith(".") }
            .map { file ->
                val ext = file.extension.lowercase()
                val mime = if (file.isDirectory) "inode/directory"
                else MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
                FileEntry(
                    name = file.name,
                    uriString = Uri.fromFile(file).toString(),
                    path = file.absolutePath,
                    isDirectory = file.isDirectory,
                    sizeBytes = if (file.isDirectory) 0L else file.length(),
                    lastModified = file.lastModified(),
                    mimeType = mime,
                    isSafDocument = false,
                    canWrite = file.canWrite()
                )
            }
            .sortedWith(compareByDescending<FileEntry> { it.isDirectory }.thenBy { it.name.lowercase() })
    }

    suspend fun listSafDirectory(treeOrDocUri: Uri): Pair<String, List<FileEntry>> = withContext(Dispatchers.IO) {
        val doc = DocumentFile.fromTreeUri(context, treeOrDocUri)
            ?: DocumentFile.fromSingleUri(context, treeOrDocUri)
            ?: return@withContext ("Storage" to emptyList())

        val title = doc.name ?: treeOrDocUri.lastPathSegment ?: "Folder"
        val entries = doc.listFiles()
            .filter { it.name != null }
            .map { child ->
                FileEntry(
                    name = child.name ?: "Unnamed",
                    uriString = child.uri.toString(),
                    path = child.uri.toString(),
                    isDirectory = child.isDirectory,
                    sizeBytes = if (child.isDirectory) 0L else child.length(),
                    lastModified = child.lastModified(),
                    mimeType = child.type ?: if (child.isDirectory) "inode/directory" else "application/octet-stream",
                    isSafDocument = true,
                    canWrite = child.canWrite()
                )
            }
            .sortedWith(compareByDescending<FileEntry> { it.isDirectory }.thenBy { it.name.lowercase() })
        title to entries
    }

    suspend fun createLocalFolder(parent: File, name: String): Boolean = withContext(Dispatchers.IO) {
        if (name.isBlank() || name.contains("/") || name.contains("\\")) return@withContext false
        runCatching { File(parent, name.trim()).mkdir() }.getOrDefault(false)
    }

    suspend fun createSafFolder(parentUri: Uri, name: String): Boolean = withContext(Dispatchers.IO) {
        if (name.isBlank()) return@withContext false
        runCatching {
            val parent = DocumentFile.fromTreeUri(context, parentUri) ?: return@withContext false
            parent.createDirectory(name.trim()) != null
        }.getOrDefault(false)
    }

    suspend fun renameEntry(entry: FileEntry, newName: String): Boolean = withContext(Dispatchers.IO) {
        val clean = newName.trim()
        if (clean.isEmpty() || clean.contains("/")) return@withContext false
        runCatching {
            if (entry.isSafDocument) {
                val doc = DocumentFile.fromSingleUri(context, Uri.parse(entry.uriString))
                    ?: DocumentFile.fromTreeUri(context, Uri.parse(entry.uriString))
                doc?.renameTo(clean) == true
            } else {
                val src = File(entry.path)
                val dst = File(src.parentFile, clean)
                src.renameTo(dst)
            }
        }.getOrDefault(false)
    }

    suspend fun deleteEntry(entry: FileEntry): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            if (entry.isSafDocument) {
                val doc = DocumentFile.fromSingleUri(context, Uri.parse(entry.uriString))
                    ?: DocumentFile.fromTreeUri(context, Uri.parse(entry.uriString))
                doc?.delete() == true
            } else {
                val file = File(entry.path)
                if (file.isDirectory) file.deleteRecursively() else file.delete()
            }
        }.getOrDefault(false)
    }

    suspend fun copyEntryToLocal(entry: FileEntry, targetDir: File): Boolean = withContext(Dispatchers.IO) {
        if (entry.isDirectory) return@withContext false
        runCatching {
            val destFile = uniqueLocalFile(targetDir, entry.name)
            if (entry.isSafDocument) {
                context.contentResolver.openInputStream(Uri.parse(entry.uriString))?.use { input ->
                    destFile.outputStream().use { output -> input.copyTo(output) }
                } ?: return@withContext false
            } else {
                File(entry.path).copyTo(destFile, overwrite = false)
            }
            true
        }.getOrDefault(false)
    }

    suspend fun copyEntryToSaf(entry: FileEntry, targetParentUri: Uri): Boolean = withContext(Dispatchers.IO) {
        if (entry.isDirectory) return@withContext false
        runCatching {
            val parent = DocumentFile.fromTreeUri(context, targetParentUri) ?: return@withContext false
            val created = parent.createFile(entry.mimeType, entry.name) ?: return@withContext false
            val inputStream = if (entry.isSafDocument) {
                context.contentResolver.openInputStream(Uri.parse(entry.uriString))
            } else {
                File(entry.path).inputStream()
            } ?: return@withContext false
            inputStream.use { input ->
                context.contentResolver.openOutputStream(created.uri)?.use { out ->
                    input.copyTo(out)
                } ?: return@withContext false
            }
            true
        }.getOrDefault(false)
    }

    private fun uniqueLocalFile(dir: File, name: String): File {
        var candidate = File(dir, name)
        var counter = 1
        val dot = name.lastIndexOf('.')
        val base = if (dot > 0) name.substring(0, dot) else name
        val ext = if (dot > 0) name.substring(dot) else ""
        while (candidate.exists()) {
            candidate = File(dir, "$base ($counter)$ext")
            counter++
        }
        return candidate
    }

    fun openFileExternally(entry: FileEntry): Boolean {
        if (entry.isDirectory) return false
        return runCatching {
            val uri = Uri.parse(entry.uriString)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, entry.mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Open with").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        }.getOrDefault(false)
    }

    fun openSystemFilesApp(): Boolean {
        val intents = listOf(
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse("content://com.android.externalstorage.documents/root/primary"), "vnd.android.document/root")
            },
            Intent("android.intent.action.VIEW_DOWNLOADS"),
            Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
        )
        for (i in intents) {
            val ok = runCatching {
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(i)
                true
            }.getOrDefault(false)
            if (ok) return true
        }
        return false
    }
}
