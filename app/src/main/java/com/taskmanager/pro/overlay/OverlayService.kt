package com.taskmanager.pro.overlay

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.TrafficStats
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.taskmanager.pro.MainActivity
import com.taskmanager.pro.R
import com.taskmanager.pro.TaskManagerApp
import com.taskmanager.pro.data.AppSettings
import com.taskmanager.pro.data.SettingsRepository
import com.taskmanager.pro.util.Formatters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs

class OverlayService : Service() {

    companion object {
        const val ACTION_STOP = "com.taskmanager.pro.overlay.STOP"
        const val ACTION_REFRESH_SETTINGS = "com.taskmanager.pro.overlay.REFRESH_SETTINGS"
        private const val NOTIFICATION_ID = 4201

        @Volatile
        var isRunning: Boolean = false
            private set

        fun start(context: Context) {
            if (!Settings.canDrawOverlays(context)) return
            val intent = Intent(context, OverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, OverlayService::class.java))
        }

        fun refreshSettings(context: Context) {
            if (!isRunning) return
            val intent = Intent(context, OverlayService::class.java).apply {
                action = ACTION_REFRESH_SETTINGS
            }
            context.startService(intent)
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var windowManager: WindowManager
    private lateinit var settingsRepo: SettingsRepository
    private lateinit var activityManager: ActivityManager

    private var overlayView: View? = null
    private var textView: TextView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var updateJob: Job? = null
    private var currentSettings: AppSettings = AppSettings()

    private var prevRx = -1L
    private var prevTx = -1L
    private var prevTimeMs = 0L

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        settingsRepo = SettingsRepository(this)

        startForeground(NOTIFICATION_ID, buildNotification())
        scope.launch {
            currentSettings = settingsRepo.settingsFlow.first()
            if (!Settings.canDrawOverlays(this@OverlayService)) {
                stopSelf()
                return@launch
            }
            createOverlayView()
            startLoop()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                scope.launch {
                    settingsRepo.setOverlayEnabled(false)
                    stopSelf()
                }
                return START_NOT_STICKY
            }
            ACTION_REFRESH_SETTINGS -> {
                scope.launch {
                    currentSettings = settingsRepo.settingsFlow.first()
                    applyOverlayStyle()
                }
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        isRunning = false
        updateJob?.cancel()
        scope.cancel()
        overlayView?.let {
            runCatching { windowManager.removeView(it) }
        }
        overlayView = null
        super.onDestroy()
    }

    private fun buildNotification() = NotificationCompat.Builder(this, TaskManagerApp.CHANNEL_OVERLAY)
        .setSmallIcon(android.R.drawable.ic_menu_info_details)
        .setContentTitle(getString(R.string.overlay_notification_title))
        .setContentText(getString(R.string.overlay_notification_text))
        .setOngoing(true)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .setContentIntent(
            PendingIntent.getActivity(
                this,
                0,
                Intent(this, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )
        .addAction(
            android.R.drawable.ic_menu_close_clear_cancel,
            getString(R.string.overlay_stop),
            PendingIntent.getService(
                this,
                1,
                Intent(this, OverlayService::class.java).apply { action = ACTION_STOP },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )
        .build()

    @SuppressLint("ClickableViewAccessibility")
    private fun createOverlayView() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(7), dp(10), dp(7))
            elevation = dp(8).toFloat()
        }

        val metricsText = TextView(this).apply {
            setTextColor(Color.parseColor("#F1ECF5"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
            typeface = Typeface.create("monospace", Typeface.BOLD)
            text = "CPU --% • RAM --"
        }
        textView = metricsText

        val closeBtn = TextView(this).apply {
            text = "  ×"
            setTextColor(Color.parseColor("#C4A4EB"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            setOnClickListener {
                scope.launch {
                    settingsRepo.setOverlayEnabled(false)
                    stopSelf()
                }
            }
        }

        container.addView(metricsText)
        container.addView(closeBtn)

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(16)
            y = dp(90)
        }

        var initialX = 0
        var initialY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false

        container.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (abs(dx) > 6 || abs(dy) > 6) moved = true
                    params.x = (initialX + dx).coerceAtLeast(0)
                    params.y = (initialY + dy).coerceAtLeast(dp(24))
                    runCatching { windowManager.updateViewLayout(container, params) }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        val openIntent = Intent(this, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        startActivity(openIntent)
                    }
                    true
                }
                else -> false
            }
        }

        overlayView = container
        layoutParams = params
        applyOverlayStyle()
        runCatching { windowManager.addView(container, params) }
    }

    private fun applyOverlayStyle() {
        val alphaInt = (currentSettings.overlayOpacity.coerceIn(0.4f, 1f) * 255).toInt()
        val bg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(20).toFloat()
            setColor(Color.argb(alphaInt, 24, 18, 30))
            setStroke(dp(1), Color.argb(140, 196, 164, 235))
        }
        overlayView?.background = bg
    }

    private fun startLoop() {
        updateJob?.cancel()
        updateJob = scope.launch {
            while (isActive) {
                val line = withContext(Dispatchers.IO) { sampleOverlayLine() }
                textView?.text = line
                delay(currentSettings.refreshIntervalMs.coerceIn(750L, 5000L))
            }
        }
    }

    private fun sampleOverlayLine(): String {
        val parts = mutableListOf<String>()

        if (currentSettings.overlayShowCpu) {
            val pct = estimateCpuQuick()
            parts.add("CPU ${pct}%")
        }

        if (currentSettings.overlayShowRam) {
            val mi = ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(mi)
            val usedBytes = (mi.totalMem - mi.availMem).coerceAtLeast(0L)
            parts.add("RAM ${Formatters.formatBytesCompact(usedBytes)}")
        }

        if (currentSettings.overlayShowNet) {
            val rx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
            val tx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
            val now = SystemClock.elapsedRealtime()
            val downSpd = if (prevTimeMs > 0L && prevRx >= 0L) {
                val dt = ((now - prevTimeMs) / 1000.0).coerceAtLeast(0.4)
                ((rx - prevRx).coerceAtLeast(0L) / dt).toLong()
            } else 0L
            prevRx = rx
            prevTx = tx
            prevTimeMs = now
            parts.add("↓${Formatters.formatSpeedCompact(downSpd)}")
        }

        if (currentSettings.overlayShowTemp) {
            val intent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val tempC = (intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
            parts.add(Formatters.formatTemp(tempC))
        }

        return if (parts.isEmpty()) "TaskManager" else parts.joinToString("  •  ")
    }

    private fun estimateCpuQuick(): Int {
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        var sum = 0f
        var count = 0
        for (i in 0 until cores) {
            val cur = readLong("/sys/devices/system/cpu/cpu$i/cpufreq/scaling_cur_freq") ?: continue
            val max = readLong("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_max_freq") ?: continue
            if (max > 0L) {
                sum += (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
                count++
            }
        }
        return if (count > 0) ((sum / count) * 100f).toInt().coerceIn(1, 100) else 15
    }

    private fun readLong(path: String): Long? =
        runCatching { File(path).bufferedReader().use { it.readLine()?.trim()?.toLongOrNull() } }.getOrNull()

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()
}
