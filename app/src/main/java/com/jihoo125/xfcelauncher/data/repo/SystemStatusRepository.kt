package com.jihoo125.xfcelauncher.data.repo

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Immutable
data class SystemStatus(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val wifiConnected: Boolean = false,
    val wifiSsid: String = "",
    val wifiSignalLevel: Int = 0, // 0..4
    val mobileConnected: Boolean = false,
    val mediaVolume: Int = 5,
    val mediaMaxVolume: Int = 15,
    val ringVolume: Int = 5,
    val ringMaxVolume: Int = 7,
    val isMuted: Boolean = false,
    val timeText: String = "",
    val dateText: String = "",
    val hasUsageStatsPermission: Boolean = false
)

class SystemStatusRepository(private val context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

    private val _status = MutableStateFlow(SystemStatus())
    val status: StateFlow<SystemStatus> = _status.asStateFlow()

    private val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateFmt = SimpleDateFormat("EEE, MMM d", Locale.getDefault())

    private var registered = false

    private val systemReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_BATTERY_CHANGED -> updateBatteryFromIntent(intent)
                Intent.ACTION_TIME_TICK, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> updateClock()
                "android.media.VOLUME_CHANGED_ACTION", AudioManager.RINGER_MODE_CHANGED_ACTION -> updateAudio()
            }
        }
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = updateNetwork()
        override fun onLost(network: Network) = updateNetwork()
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = updateNetwork()
    }

    fun start() {
        if (registered) return
        registered = true

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction("android.media.VOLUME_CHANGED_ACTION")
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
        }
        val stickyBattery = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(systemReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(systemReceiver, filter)
        }
        if (stickyBattery != null) updateBatteryFromIntent(stickyBattery)

        runCatching {
            val req = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            connectivityManager.registerNetworkCallback(req, networkCallback)
        }

        refreshAll()
    }

    fun stop() {
        if (!registered) return
        registered = false
        runCatching { context.unregisterReceiver(systemReceiver) }
        runCatching { connectivityManager.unregisterNetworkCallback(networkCallback) }
    }

    fun refreshAll() {
        updateClock()
        updateAudio()
        updateNetwork()
        updateUsageStatsPermission()
    }

    private fun updateBatteryFromIntent(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else _status.value.batteryPercent
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        _status.update { it.copy(batteryPercent = pct, isCharging = charging) }
    }

    private fun updateClock() {
        val now = Date()
        _status.update {
            it.copy(
                timeText = timeFmt.format(now),
                dateText = dateFmt.format(now)
            )
        }
    }

    fun updateAudio() {
        val media = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val mediaMax = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val ring = audioManager.getStreamVolume(AudioManager.STREAM_RING)
        val ringMax = audioManager.getStreamMaxVolume(AudioManager.STREAM_RING).coerceAtLeast(1)
        val muted = media == 0 || audioManager.ringerMode == AudioManager.RINGER_MODE_SILENT
        _status.update {
            it.copy(
                mediaVolume = media,
                mediaMaxVolume = mediaMax,
                ringVolume = ring,
                ringMaxVolume = ringMax,
                isMuted = muted
            )
        }
    }

    fun setMediaVolume(value: Int) {
        val clamped = value.coerceIn(0, _status.value.mediaMaxVolume)
        runCatching {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, clamped, 0)
        }
        updateAudio()
    }

    fun setRingVolume(value: Int) {
        val clamped = value.coerceIn(0, _status.value.ringMaxVolume)
        runCatching {
            audioManager.setStreamVolume(AudioManager.STREAM_RING, clamped, 0)
        }
        updateAudio()
    }

    private fun updateNetwork() {
        val active = connectivityManager.activeNetwork
        val caps = active?.let { connectivityManager.getNetworkCapabilities(it) }
        val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val isMobile = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        var signal = 0
        var ssid = ""
        if (isWifi) {
            runCatching {
                @Suppress("DEPRECATION")
                val info = wifiManager.connectionInfo
                @Suppress("DEPRECATION")
                signal = WifiManager.calculateSignalLevel(info.rssi, 5)
                val rawSsid = info.ssid?.removeSurrounding("\"") ?: ""
                ssid = if (rawSsid == "<unknown ssid>") "Wi-Fi Connected" else rawSsid
            }
            if (signal == 0) signal = 3
        }
        _status.update {
            it.copy(
                wifiConnected = isWifi,
                wifiSsid = if (isWifi) ssid.ifBlank { "Wi-Fi" } else "Disconnected",
                wifiSignalLevel = signal,
                mobileConnected = isMobile
            )
        }
    }

    fun updateUsageStatsPermission(): Boolean {
        val granted = hasUsageAccess()
        _status.update { it.copy(hasUsageStatsPermission = granted) }
        return granted
    }

    fun hasUsageAccess(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun queryRecentlyUsedPackages(limit: Int = 16): List<String> {
        if (!hasUsageAccess()) return emptyList()
        return runCatching {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val end = System.currentTimeMillis()
            val start = end - 1000L * 60 * 60 * 24 * 3 // last 3 days
            val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
            stats
                .filter { it.lastTimeUsed > 0L && it.packageName != context.packageName }
                .groupBy { it.packageName }
                .mapValues { (_, list) -> list.maxOf { it.lastTimeUsed } }
                .entries
                .sortedByDescending { it.value }
                .take(limit)
                .map { it.key }
        }.getOrDefault(emptyList())
    }

    fun openUsageAccessSettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openWifiSettings() {
        runCatching {
            val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Settings.Panel.ACTION_INTERNET_CONNECTIVITY
            } else {
                Settings.ACTION_WIFI_SETTINGS
            }
            context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    fun openSystemSoundSettings() {
        runCatching {
            context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    fun openBatterySettings() {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_POWER_USAGE_SUMMARY).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    fun openNotificationSettings() {
        runCatching {
            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_ASSISTANT_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }
}
