package com.taskmanager.pro.util

import java.util.Locale
import kotlin.math.abs

object Formatters {
    fun formatBytes(bytes: Long): String {
        val safe = bytes.coerceAtLeast(0L)
        return when {
            safe >= 1024L * 1024L * 1024L -> String.format(Locale.US, "%.2f GB", safe / (1024.0 * 1024.0 * 1024.0))
            safe >= 1024L * 1024L -> String.format(Locale.US, "%.0f MB", safe / (1024.0 * 1024.0))
            safe >= 1024L -> String.format(Locale.US, "%.0f KB", safe / 1024.0)
            else -> "$safe B"
        }
    }

    fun formatBytesCompact(bytes: Long): String {
        val safe = bytes.coerceAtLeast(0L)
        return when {
            safe >= 1024L * 1024L * 1024L -> String.format(Locale.US, "%.1fG", safe / (1024.0 * 1024.0 * 1024.0))
            safe >= 1024L * 1024L -> String.format(Locale.US, "%.0fM", safe / (1024.0 * 1024.0))
            safe >= 1024L -> String.format(Locale.US, "%.0fK", safe / 1024.0)
            else -> "${safe}B"
        }
    }

    fun formatSpeed(bytesPerSec: Long): String {
        val safe = bytesPerSec.coerceAtLeast(0L)
        return when {
            safe >= 1024L * 1024L -> String.format(Locale.US, "%.2f MB/s", safe / (1024.0 * 1024.0))
            safe >= 1024L -> String.format(Locale.US, "%.1f KB/s", safe / 1024.0)
            else -> "$safe B/s"
        }
    }

    fun formatSpeedCompact(bytesPerSec: Long): String {
        val safe = bytesPerSec.coerceAtLeast(0L)
        return when {
            safe >= 1024L * 1024L -> String.format(Locale.US, "%.1fM/s", safe / (1024.0 * 1024.0))
            safe >= 1024L -> String.format(Locale.US, "%.0fK/s", safe / 1024.0)
            else -> "${safe}B/s"
        }
    }

    fun formatFreq(mhz: Long): String {
        return if (mhz >= 1000L) {
            String.format(Locale.US, "%.2f GHz", mhz / 1000.0)
        } else {
            "$mhz MHz"
        }
    }

    fun formatTemp(celsius: Float): String {
        return String.format(Locale.US, "%.1f°C", celsius)
    }

    fun formatPercent(value: Float): String {
        return String.format(Locale.US, "%.1f%%", value.coerceIn(0f, 100f))
    }

    fun formatPercentInt(value: Float): String {
        return "${value.coerceIn(0f, 100f).toInt()}%"
    }

    fun formatUptime(elapsedMs: Long): String {
        val totalSeconds = (elapsedMs / 1000L).coerceAtLeast(0L)
        val days = totalSeconds / 86400L
        val hours = (totalSeconds % 86400L) / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        return when {
            days > 0 -> "${days}d ${hours}h ${minutes}m"
            hours > 0 -> "${hours}h ${minutes}m"
            else -> "${minutes}m"
        }
    }

    fun formatSignedMa(ma: Int): String {
        return if (ma > 0) "+$ma mA" else if (ma < 0) "-${abs(ma)} mA" else "0 mA"
    }
}
