package com.taskmanager.pro.system

import android.content.Context
import android.content.pm.PackageManager
import com.taskmanager.pro.data.ShizukuStatus
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader
import java.lang.reflect.Method

data class ShellResult(
    val success: Boolean,
    val output: String,
    val exitCode: Int = -1
)

object ShizukuHelper {

    private const val REQUEST_CODE = 10042

    private val newProcessMethod: Method? by lazy {
        runCatching {
            Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            ).apply { isAccessible = true }
        }.getOrNull()
    }

    fun isShizukuInstalled(context: Context): Boolean {
        val pm = context.packageManager
        val candidates = listOf("moe.shizuku.privileged.api", "moe.shizuku.next")
        return candidates.any { pkg ->
            try {
                pm.getPackageInfo(pkg, 0)
                true
            } catch (_: PackageManager.NameNotFoundException) {
                false
            }
        }
    }

    fun getStatus(context: Context): ShizukuStatus {
        return try {
            if (!Shizuku.pingBinder()) {
                if (isShizukuInstalled(context)) ShizukuStatus.NOT_RUNNING
                else ShizukuStatus.NOT_INSTALLED
            } else {
                if (Shizuku.isPreV11()) {
                    ShizukuStatus.NOT_RUNNING
                } else if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                    ShizukuStatus.CONNECTED
                } else {
                    ShizukuStatus.UNAUTHORIZED
                }
            }
        } catch (_: Throwable) {
            if (isShizukuInstalled(context)) ShizukuStatus.NOT_RUNNING
            else ShizukuStatus.NOT_INSTALLED
        }
    }

    fun getVersion(): Int {
        return try {
            if (Shizuku.pingBinder()) Shizuku.getVersion() else 0
        } catch (_: Throwable) {
            0
        }
    }

    fun isConnected(): Boolean {
        return try {
            Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Throwable) {
            false
        }
    }

    fun requestPermission() {
        try {
            if (Shizuku.pingBinder() && Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Shizuku.requestPermission(REQUEST_CODE)
            }
        } catch (_: Throwable) {
            // Ignore when binder is unavailable
        }
    }

    fun exec(command: String): ShellResult {
        if (!isConnected()) return ShellResult(false, "Shizuku not connected")
        val method = newProcessMethod ?: return ShellResult(false, "Shizuku newProcess unavailable")
        return try {
            val process = method.invoke(
                null,
                arrayOf("sh", "-c", command),
                null,
                null
            ) as? Process ?: return ShellResult(false, "Failed to spawn process")

            val output = BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                reader.readText()
            }
            val err = BufferedReader(InputStreamReader(process.errorStream)).use { reader ->
                reader.readText()
            }
            val exitCode = process.waitFor()
            ShellResult(
                success = exitCode == 0,
                output = if (output.isNotBlank()) output else err,
                exitCode = exitCode
            )
        } catch (t: Throwable) {
            ShellResult(false, t.message ?: "Shizuku execution failed")
        }
    }

    fun forceStop(packageName: String): Boolean {
        val safePkg = sanitizePackageName(packageName) ?: return false
        return exec("am force-stop $safePkg").success
    }

    fun freezeApp(packageName: String): Boolean {
        val safePkg = sanitizePackageName(packageName) ?: return false
        return exec("pm disable-user --user 0 $safePkg").success
    }

    fun unfreezeApp(packageName: String): Boolean {
        val safePkg = sanitizePackageName(packageName) ?: return false
        return exec("pm enable $safePkg").success
    }

    fun clearCache(packageName: String): Boolean {
        val safePkg = sanitizePackageName(packageName) ?: return false
        return exec("pm clear --cache-only $safePkg").success ||
            exec("rm -rf /data/data/$safePkg/cache/* /sdcard/Android/data/$safePkg/cache/*").success
    }

    fun killAllBackground(): Boolean {
        return exec("am kill-all").success
    }

    private fun sanitizePackageName(pkg: String): String? {
        return if (pkg.matches(Regex("^[a-zA-Z0-9._]+$"))) pkg else null
    }
}
