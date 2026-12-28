package com.taskmanager.pro.data

import android.graphics.drawable.Drawable

enum class ThemeMode(val key: String) {
    DARK_VIOLET("dark_violet"),
    AMOLED("amoled"),
    LIGHT("light"),
    SYSTEM("system");

    companion object {
        fun fromKey(key: String?) = entries.find { it.key == key } ?: DARK_VIOLET
    }
}

enum class AccentPreset(val key: String) {
    VIOLET("violet"),
    CYAN("cyan"),
    EMERALD("emerald"),
    AMBER("amber"),
    ROSE("rose");

    companion object {
        fun fromKey(key: String?) = entries.find { it.key == key } ?: VIOLET
    }
}

enum class AppLanguage(val key: String) {
    SYSTEM("system"),
    ENGLISH("en"),
    ARABIC("ar");

    companion object {
        fun fromKey(key: String?) = entries.find { it.key == key } ?: SYSTEM
    }
}

enum class ResourceSection {
    CPU, RAM, GPU, NET, BAT
}

enum class MainTab {
    RESOURCES, PROCESSES
}

enum class ProcessSort {
    RAM_DESC, CPU_DESC, NET_DESC, NAME_ASC
}

enum class ProcessFilter {
    ALL, RUNNING, USER, SYSTEM, FROZEN
}

enum class ShizukuStatus {
    NOT_INSTALLED,
    NOT_RUNNING,
    UNAUTHORIZED,
    CONNECTED
}

data class AppSettings(
    val language: AppLanguage = AppLanguage.SYSTEM,
    val themeMode: ThemeMode = ThemeMode.DARK_VIOLET,
    val accentPreset: AccentPreset = AccentPreset.VIOLET,
    val dynamicColor: Boolean = false,
    val refreshIntervalMs: Long = 1000L,
    val showSystemApps: Boolean = false,
    val overlayEnabled: Boolean = false,
    val overlayShowCpu: Boolean = true,
    val overlayShowRam: Boolean = true,
    val overlayShowNet: Boolean = true,
    val overlayShowTemp: Boolean = true,
    val overlayOpacity: Float = 0.88f,
    val alertsEnabled: Boolean = true,
    val alertCpuThreshold: Int = 85,
    val alertRamThreshold: Int = 88,
    val alertTempThreshold: Float = 42f
)

data class CoreFreqInfo(
    val coreIndex: Int,
    val currentMhz: Long,
    val minMhz: Long,
    val maxMhz: Long,
    val online: Boolean = true
) {
    val ratio: Float
        get() = if (maxMhz > minMhz) {
            ((currentMhz - minMhz).toFloat() / (maxMhz - minMhz).toFloat()).coerceIn(0f, 1f)
        } else if (maxMhz > 0L) {
            (currentMhz.toFloat() / maxMhz.toFloat()).coerceIn(0f, 1f)
        } else 0f
}

data class ThermalZoneInfo(
    val name: String,
    val tempCelsius: Float
)

data class CpuSnapshot(
    val usagePercent: Float = 0f,
    val history: List<Float> = emptyList(),
    val coreCount: Int = 0,
    val activeCores: Int = 0,
    val hardware: String = "",
    val abi: String = "",
    val governor: String = "",
    val loadAverage: String = "",
    val uptimeFormatted: String = "",
    val currentMaxMhz: Long = 0L,
    val avgMhz: Long = 0L,
    val coreFreqs: List<CoreFreqInfo> = emptyList(),
    val thermals: List<ThermalZoneInfo> = emptyList(),
    val cpuTempCelsius: Float? = null,
    val sourceLabel: String = "System"
)

data class RamSnapshot(
    val totalBytes: Long = 0L,
    val usedBytes: Long = 0L,
    val availableBytes: Long = 0L,
    val cachedBytes: Long = 0L,
    val buffersBytes: Long = 0L,
    val activeBytes: Long = 0L,
    val swapTotalBytes: Long = 0L,
    val swapUsedBytes: Long = 0L,
    val zramTotalBytes: Long = 0L,
    val usagePercent: Float = 0f,
    val isLowMemory: Boolean = false,
    val history: List<Float> = emptyList()
)

data class GpuSnapshot(
    val renderer: String = "Unknown GPU",
    val vendor: String = "",
    val glVersion: String = "",
    val estimatedLoadPercent: Float = 0f,
    val refreshRateHz: Float = 60f,
    val maxRefreshRateHz: Float = 60f,
    val resolution: String = "",
    val densityDpi: Int = 0,
    val gpuTempCelsius: Float? = null,
    val gpuFreqMhz: Long? = null,
    val history: List<Float> = emptyList(),
    val extensionsCount: Int = 0
)

data class AppNetworkUsage(
    val packageName: String,
    val appName: String,
    val uid: Int,
    val wifiBytes: Long,
    val mobileBytes: Long,
    val rxBytes: Long,
    val txBytes: Long
) {
    val totalBytes: Long get() = wifiBytes + mobileBytes
}

data class NetworkSnapshot(
    val connectionType: String = "Offline",
    val isConnected: Boolean = false,
    val isWifi: Boolean = false,
    val isMobile: Boolean = false,
    val networkName: String = "",
    val linkSpeedMbps: Int = 0,
    val signalDbm: Int? = null,
    val ipAddress: String = "",
    val dnsServers: String = "",
    val downSpeedBytesPerSec: Long = 0L,
    val upSpeedBytesPerSec: Long = 0L,
    val sessionDownBytes: Long = 0L,
    val sessionUpBytes: Long = 0L,
    val totalDownBytes: Long = 0L,
    val totalUpBytes: Long = 0L,
    val downHistory: List<Float> = emptyList(),
    val upHistory: List<Float> = emptyList(),
    val topApps: List<AppNetworkUsage> = emptyList(),
    val hasUsagePermission: Boolean = false
)

data class BatterySnapshot(
    val levelPercent: Int = 0,
    val isCharging: Boolean = false,
    val statusText: String = "",
    val plugType: String = "",
    val healthText: String = "",
    val technology: String = "",
    val temperatureCelsius: Float = 0f,
    val voltageMv: Int = 0,
    val currentMa: Int = 0,
    val powerWatts: Float = 0f,
    val chargeCounterMah: Long = 0L,
    val estimatedCapacityMah: Long = 0L,
    val energyNwh: Long = 0L,
    val tempHistory: List<Float> = emptyList(),
    val currentHistory: List<Float> = emptyList(),
    val levelHistory: List<Float> = emptyList()
)

data class ProcessItem(
    val packageName: String,
    val appName: String,
    val uid: Int,
    val pid: Int = 0,
    val ramBytes: Long = 0L,
    val cpuPercent: Float = 0f,
    val netBytes: Long = 0L,
    val isSystem: Boolean = false,
    val isRunning: Boolean = false,
    val isFrozen: Boolean = false,
    val versionName: String = "",
    val targetSdk: Int = 0,
    val icon: Drawable? = null
)

data class PerformanceAlert(
    val id: String,
    val type: AlertType,
    val title: String,
    val message: String,
    val timestampMs: Long = System.currentTimeMillis()
)

enum class AlertType {
    CPU_HIGH, RAM_HIGH, TEMP_HIGH, INFO
}

data class SystemMonitorState(
    val cpu: CpuSnapshot = CpuSnapshot(),
    val ram: RamSnapshot = RamSnapshot(),
    val gpu: GpuSnapshot = GpuSnapshot(),
    val network: NetworkSnapshot = NetworkSnapshot(),
    val battery: BatterySnapshot = BatterySnapshot(),
    val processes: List<ProcessItem> = emptyList(),
    val shizukuStatus: ShizukuStatus = ShizukuStatus.NOT_INSTALLED,
    val shizukuVersion: Int = 0,
    val hasUsageStatsPermission: Boolean = false,
    val hasOverlayPermission: Boolean = false,
    val hasNotificationPermission: Boolean = false,
    val alerts: List<PerformanceAlert> = emptyList(),
    val lastUpdatedMs: Long = 0L
)
