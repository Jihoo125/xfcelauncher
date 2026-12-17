package com.jihoo125.xfcelauncher.data.repo

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.LruCache
import com.jihoo125.xfcelauncher.data.model.AppCategory
import com.jihoo125.xfcelauncher.data.model.AppEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppRepository(
    private val context: Context,
    private val onPackageRemoved: ((String) -> Unit)? = null
) {
    private val pm: PackageManager = context.packageManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _apps = MutableStateFlow<List<AppEntry>>(emptyList())
    val apps: StateFlow<List<AppEntry>> = _apps.asStateFlow()

    private val maxCacheKb = (Runtime.getRuntime().maxMemory() / 1024L / 10L).toInt().coerceIn(4096, 24576)
    private val iconCache = object : LruCache<String, Bitmap>(maxCacheKb) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    private var receiverRegistered = false
    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            val pkg = intent.data?.schemeSpecificPart
            if (pkg != null) {
                evictPackageIcons(pkg)
                if (action == Intent.ACTION_PACKAGE_REMOVED &&
                    !intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)
                ) {
                    onPackageRemoved?.invoke(pkg)
                }
            }
            refreshAppsAsync()
        }
    }

    fun registerPackageReceiver() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(packageReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(packageReceiver, filter)
        }
        receiverRegistered = true
    }

    fun unregisterPackageReceiver() {
        if (!receiverRegistered) return
        runCatching { context.unregisterReceiver(packageReceiver) }
        receiverRegistered = false
    }

    fun refreshAppsAsync() {
        scope.launch {
            val loaded = queryLaunchableApps()
            _apps.value = loaded
        }
    }

    suspend fun queryLaunchableApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val myPkg = context.packageName
        resolveInfos
            .asSequence()
            .filter { it.activityInfo != null && it.activityInfo.packageName != myPkg }
            .mapNotNull { ri ->
                val ai = ri.activityInfo ?: return@mapNotNull null
                val appInfo = ai.applicationInfo
                val pkg = ai.packageName
                val act = ai.name
                val label = ri.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrEmpty() } ?: pkg
                val pkgInfo = runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                    } else {
                        @Suppress("DEPRECATION")
                        pm.getPackageInfo(pkg, 0)
                    }
                }.getOrNull()

                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                AppEntry(
                    packageName = pkg,
                    activityName = act,
                    label = label,
                    category = classifyApp(pkg, label, appInfo),
                    isSystemApp = isSystem,
                    versionName = pkgInfo?.versionName ?: "",
                    firstInstallTime = pkgInfo?.firstInstallTime ?: 0L
                )
            }
            .distinctBy { it.componentKey }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    suspend fun loadIconBitmap(entry: AppEntry, sizePx: Int = 96): Bitmap? {
        val cacheKey = "${entry.componentKey}@$sizePx"
        iconCache.get(cacheKey)?.let { return it }

        return withContext(Dispatchers.IO) {
            val bitmap = runCatching {
                val component = ComponentName(entry.packageName, entry.activityName)
                val drawable = runCatching { pm.getActivityIcon(component) }
                    .getOrElse { pm.getApplicationIcon(entry.packageName) }
                drawableToBitmap(drawable, sizePx)
            }.getOrNull()
            if (bitmap != null) {
                iconCache.put(cacheKey, bitmap)
            }
            bitmap
        }
    }

    fun getCachedIcon(entry: AppEntry, sizePx: Int = 96): Bitmap? =
        iconCache.get("${entry.componentKey}@$sizePx")

    private fun evictPackageIcons(packageName: String) {
        val snapshot = iconCache.snapshot()
        snapshot.keys.filter { it.startsWith("$packageName/") }.forEach { iconCache.remove(it) }
    }

    private fun drawableToBitmap(drawable: Drawable, targetSize: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val src = drawable.bitmap
            if (src.width <= targetSize && src.height <= targetSize) return src
            return Bitmap.createScaledBitmap(src, targetSize, targetSize, true)
        }
        val bmp = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, targetSize, targetSize)
        drawable.draw(canvas)
        return bmp
    }

    fun launchApp(entry: AppEntry): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(entry.packageName, entry.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
            true
        }.getOrElse {
            runCatching {
                val fallback = pm.getLaunchIntentForPackage(entry.packageName) ?: return false
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }

    fun launchByPackage(packageName: String): Boolean {
        val found = _apps.value.firstOrNull { it.packageName == packageName }
        if (found != null) return launchApp(found)
        return runCatching {
            val intent = pm.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun requestUninstall(packageName: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    private fun classifyApp(pkg: String, label: String, info: ApplicationInfo): AppCategory {
        val p = pkg.lowercase()
        val l = label.lowercase()

        // Explicit Linux/XFCE-style heuristics first for clear accuracy
        if (p.contains("settings") || l == "settings" || p.contains("config")) {
            return AppCategory.SETTINGS
        }
        if (p.contains("termux") || p.contains("github") || p.contains("gitlab") ||
            p.contains("vscode") || p.contains("ide") || p.contains("code") ||
            p.contains("terminal") || p.contains("ssh") || p.contains("adb") ||
            p.contains("dev") || l.contains("terminal") || l.contains("console")
        ) {
            return AppCategory.DEVELOPMENT
        }
        if (p.contains("browser") || p.contains("chrome") || p.contains("firefox") ||
            p.contains("opera") || p.contains("brave") || p.contains("vivaldi") ||
            p.contains("edge") || p.contains("mail") || p.contains("gmail") ||
            p.contains("telegram") || p.contains("whatsapp") || p.contains("discord") ||
            p.contains("slack") || p.contains("messenger") || p.contains("twitter") ||
            p.contains("reddit") || p.contains("signal") || p.contains("talk") ||
            l.contains("browser") || l.contains("mail")
        ) {
            return AppCategory.INTERNET
        }
        if (p.contains("camera") || p.contains("gallery") || p.contains("photos") ||
            p.contains("paint") || p.contains("draw") || p.contains("sketch") ||
            p.contains("gimp") || p.contains("lightroom") || p.contains("canva") ||
            p.contains("pixlr") || l.contains("gallery") || l.contains("photo")
        ) {
            return AppCategory.GRAPHICS
        }
        if (p.contains("office") || p.contains("docs") || p.contains("sheets") ||
            p.contains("slides") || p.contains("pdf") || p.contains("word") ||
            p.contains("excel") || p.contains("powerpoint") || p.contains("libreoffice") ||
            p.contains("calendar") || p.contains("notes") || p.contains("keep") ||
            p.contains("notion") || p.contains("obsidian") || l.contains("document")
        ) {
            return AppCategory.OFFICE
        }
        if (p.contains("edu") || p.contains("duolingo") || p.contains("khan") ||
            p.contains("anki") || p.contains("wikipedia") || p.contains("dictionary") ||
            p.contains("translate") || p.contains("learn") || p.contains("classroom") ||
            p.contains("coursera")
        ) {
            return AppCategory.EDUCATION
        }
        if (p.contains("music") || p.contains("spotify") || p.contains("youtube") ||
            p.contains("vlc") || p.contains("video") || p.contains("media") ||
            p.contains("audio") || p.contains("podcast") || p.contains("netflix") ||
            p.contains("twitch") || p.contains("recorder") || p.contains("player")
        ) {
            return AppCategory.MULTIMEDIA
        }
        if (p.contains("game") || p.contains("unity") || p.contains("minecraft") ||
            p.contains("roblox") || p.contains("chess") || p.contains("steam") ||
            p.contains("retroarch") || p.contains("ppsspp") || p.contains("dolphin")
        ) {
            return AppCategory.GAMES
        }
        if (p.contains("calculator") || p.contains("clock") || p.contains("deskclock") ||
            p.contains("compass") || p.contains("flashlight") || p.contains("contacts") ||
            p.contains("dialer") || p.contains("messaging") || p.contains("mms") ||
            p.contains("weather") || p.contains("archive") || p.contains("zip")
        ) {
            return AppCategory.ACCESSORIES
        }

        // Android native ApplicationInfo.category fallback
        when (info.category) {
            ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
            ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO -> return AppCategory.MULTIMEDIA
            ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.GRAPHICS
            ApplicationInfo.CATEGORY_SOCIAL, ApplicationInfo.CATEGORY_NEWS -> return AppCategory.INTERNET
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.OFFICE
            ApplicationInfo.CATEGORY_MAPS -> return AppCategory.INTERNET
            ApplicationInfo.CATEGORY_ACCESSIBILITY -> return AppCategory.SYSTEM
        }

        val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        return if (isSystem) AppCategory.SYSTEM else AppCategory.ACCESSORIES
    }
}
