package com.taskmanager.pro.ui

import android.app.ActivityManager
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.taskmanager.pro.R
import com.taskmanager.pro.TaskManagerApp
import com.taskmanager.pro.data.AccentPreset
import com.taskmanager.pro.data.AlertType
import com.taskmanager.pro.data.AppLanguage
import com.taskmanager.pro.data.AppSettings
import com.taskmanager.pro.data.MainTab
import com.taskmanager.pro.data.PerformanceAlert
import com.taskmanager.pro.data.ProcessFilter
import com.taskmanager.pro.data.ProcessItem
import com.taskmanager.pro.data.ProcessSort
import com.taskmanager.pro.data.ResourceSection
import com.taskmanager.pro.data.SettingsRepository
import com.taskmanager.pro.data.ShizukuStatus
import com.taskmanager.pro.data.SystemMonitorState
import com.taskmanager.pro.data.ThemeMode
import com.taskmanager.pro.overlay.OverlayService
import com.taskmanager.pro.system.ShizukuHelper
import com.taskmanager.pro.system.SystemMonitorEngine
import com.taskmanager.pro.ui.i18n.ArabicStrings
import com.taskmanager.pro.ui.i18n.EnglishStrings
import com.taskmanager.pro.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val settingsRepo = SettingsRepository(context)
    private val engine = SystemMonitorEngine(context)
    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager

    val settings: StateFlow<AppSettings> = settingsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppSettings()
    )

    private val _monitorState = MutableStateFlow(SystemMonitorState())
    val monitorState: StateFlow<SystemMonitorState> = _monitorState.asStateFlow()

    private val _currentTab = MutableStateFlow(MainTab.RESOURCES)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _currentSection = MutableStateFlow(ResourceSection.CPU)
    val currentSection: StateFlow<ResourceSection> = _currentSection.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _processSort = MutableStateFlow(ProcessSort.RAM_DESC)
    val processSort: StateFlow<ProcessSort> = _processSort.asStateFlow()

    private val _processFilter = MutableStateFlow(ProcessFilter.ALL)
    val processFilter: StateFlow<ProcessFilter> = _processFilter.asStateFlow()

    private val _showSettings = MutableStateFlow(false)
    val showSettings: StateFlow<Boolean> = _showSettings.asStateFlow()

    private val _showAlertsSheet = MutableStateFlow(false)
    val showAlertsSheet: StateFlow<Boolean> = _showAlertsSheet.asStateFlow()

    private val _selectedProcess = MutableStateFlow<ProcessItem?>(null)
    val selectedProcess: StateFlow<ProcessItem?> = _selectedProcess.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    private var pollingJob: Job? = null
    private val alertCooldowns = mutableMapOf<AlertType, Long>()

    private val shizukuBinderListener = Shizuku.OnBinderReceivedListener {
        refreshPermissionsAndShizuku()
    }
    private val shizukuDeadListener = Shizuku.OnBinderDeadListener {
        refreshPermissionsAndShizuku()
    }
    private val shizukuPermissionListener = Shizuku.OnRequestPermissionResultListener { _, result ->
        refreshPermissionsAndShizuku()
        if (result == PackageManager.PERMISSION_GRANTED) {
            refreshNow(forceProcesses = true)
        }
    }

    init {
        runCatching {
            Shizuku.addBinderReceivedListener(shizukuBinderListener)
            Shizuku.addBinderDeadListener(shizukuDeadListener)
            Shizuku.addRequestPermissionResultListener(shizukuPermissionListener)
        }
        startMonitoringLoop()
    }

    override fun onCleared() {
        pollingJob?.cancel()
        runCatching {
            Shizuku.removeBinderReceivedListener(shizukuBinderListener)
            Shizuku.removeBinderDeadListener(shizukuDeadListener)
            Shizuku.removeRequestPermissionResultListener(shizukuPermissionListener)
        }
        super.onCleared()
    }

    private fun startMonitoringLoop() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (isActive) {
                sampleOnce(forceProcesses = false)
                val interval = settings.value.refreshIntervalMs.coerceIn(500L, 5000L)
                delay(interval)
            }
        }
    }

    fun refreshNow(forceProcesses: Boolean = true) {
        viewModelScope.launch {
            sampleOnce(forceProcesses = forceProcesses)
        }
    }

    fun refreshPermissionsAndShizuku() {
        _monitorState.update {
            it.copy(
                shizukuStatus = ShizukuHelper.getStatus(context),
                shizukuVersion = ShizukuHelper.getVersion(),
                hasUsageStatsPermission = engine.hasUsageStatsPermission(),
                hasOverlayPermission = engine.hasOverlayPermission(),
                hasNotificationPermission = engine.hasNotificationPermission()
            )
        }
    }

    private suspend fun sampleOnce(forceProcesses: Boolean) {
        val shizukuStatus = ShizukuHelper.getStatus(context)
        val shizukuVersion = ShizukuHelper.getVersion()
        val hasUsage = engine.hasUsageStatsPermission()
        val hasOverlay = engine.hasOverlayPermission()
        val hasNotif = engine.hasNotificationPermission()

        val snapshot = withContext(Dispatchers.IO) {
            val cpu = engine.readCpu(shizukuStatus)
            val ram = engine.readRam()
            val gpu = engine.readGpu(cpu.usagePercent, cpu.thermals)
            val net = engine.readNetwork(forceAppStats = forceProcesses)
            val bat = engine.readBattery()
            val procs = engine.readProcesses(shizukuStatus, forceRefresh = forceProcesses)
            Triple(Triple(cpu, ram, gpu), Triple(net, bat, procs), System.currentTimeMillis())
        }

        val (cpu, ram, gpu) = snapshot.first
        val (net, bat, procs) = snapshot.second
        val ts = snapshot.third

        val newAlerts = evaluateAlerts(cpu.usagePercent, ram.usagePercent, bat.temperatureCelsius)

        _monitorState.update { current ->
            val mergedAlerts = (newAlerts + current.alerts)
                .distinctBy { it.type }
                .take(12)
            current.copy(
                cpu = cpu,
                ram = ram,
                gpu = gpu,
                network = net,
                battery = bat,
                processes = procs,
                shizukuStatus = shizukuStatus,
                shizukuVersion = shizukuVersion,
                hasUsageStatsPermission = hasUsage,
                hasOverlayPermission = hasOverlay,
                hasNotificationPermission = hasNotif,
                alerts = mergedAlerts,
                lastUpdatedMs = ts
            )
        }
    }

    private fun evaluateAlerts(cpuPct: Float, ramPct: Float, tempC: Float): List<PerformanceAlert> {
        val cfg = settings.value
        if (!cfg.alertsEnabled) return emptyList()
        val now = System.currentTimeMillis()
        val cooldownMs = 60_000L * 3L
        val strings = currentStrings()
        val created = mutableListOf<PerformanceAlert>()

        fun maybeAlert(type: AlertType, title: String, body: String) {
            val last = alertCooldowns[type] ?: 0L
            if (now - last > cooldownMs) {
                alertCooldowns[type] = now
                val alert = PerformanceAlert(
                    id = "${type.name}_$now",
                    type = type,
                    title = title,
                    message = body,
                    timestampMs = now
                )
                created.add(alert)
                postAlertNotification(type.ordinal + 500, title, body)
            }
        }

        if (cpuPct >= cfg.alertCpuThreshold) {
            maybeAlert(AlertType.CPU_HIGH, strings.highCpuTitle, strings.highCpuBody(cpuPct.toInt()))
        }
        if (ramPct >= cfg.alertRamThreshold) {
            maybeAlert(AlertType.RAM_HIGH, strings.highRamTitle, strings.highRamBody(ramPct.toInt()))
        }
        if (tempC >= cfg.alertTempThreshold) {
            maybeAlert(AlertType.TEMP_HIGH, strings.highTempTitle, strings.highTempBody(String.format(Locale.US, "%.1f", tempC)))
        }
        return created
    }

    private fun postAlertNotification(id: Int, title: String, body: String) {
        if (!engine.hasNotificationPermission()) return
        runCatching {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            val notif = NotificationCompat.Builder(context, TaskManagerApp.CHANNEL_ALERTS)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
            nm.notify(id, notif)
        }
    }

    private fun currentStrings() = when (settings.value.language) {
        AppLanguage.ARABIC -> ArabicStrings
        AppLanguage.ENGLISH -> EnglishStrings
        AppLanguage.SYSTEM -> if (Locale.getDefault().language == "ar") ArabicStrings else EnglishStrings
    }

    fun getAppIcon(packageName: String): Drawable? = engine.getAppIcon(packageName)

    // Navigation & UI state setters
    fun selectTab(tab: MainTab) { _currentTab.value = tab }
    fun selectSection(section: ResourceSection) { _currentSection.value = section }
    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setProcessSort(sort: ProcessSort) { _processSort.value = sort }
    fun setProcessFilter(filter: ProcessFilter) { _processFilter.value = filter }
    fun setShowSettings(show: Boolean) { _showSettings.value = show }
    fun setShowAlertsSheet(show: Boolean) { _showAlertsSheet.value = show }
    fun selectProcess(item: ProcessItem?) { _selectedProcess.value = item }
    fun clearAlerts() { _monitorState.update { it.copy(alerts = emptyList()) } }

    // Actions on processes
    fun stopProcess(item: ProcessItem) {
        viewModelScope.launch {
            val strings = currentStrings()
            val shizukuStatus = ShizukuHelper.getStatus(context)
            val msg = withContext(Dispatchers.IO) {
                if (shizukuStatus == ShizukuStatus.CONNECTED && ShizukuHelper.forceStop(item.packageName)) {
                    strings.stoppedWithShizuku(item.appName)
                } else {
                    runCatching { activityManager.killBackgroundProcesses(item.packageName) }
                    strings.stoppedBackground(item.appName)
                }
            }
            _snackbarMessage.emit(msg)
            sampleOnce(forceProcesses = true)
        }
    }

    fun toggleFreezeProcess(item: ProcessItem) {
        viewModelScope.launch {
            val strings = currentStrings()
            if (ShizukuHelper.getStatus(context) != ShizukuStatus.CONNECTED) {
                _snackbarMessage.emit(strings.actionNeedsShizuku)
                return@launch
            }
            val ok = withContext(Dispatchers.IO) {
                if (item.isFrozen) ShizukuHelper.unfreezeApp(item.packageName)
                else ShizukuHelper.freezeApp(item.packageName)
            }
            if (ok) {
                _snackbarMessage.emit(
                    if (item.isFrozen) strings.unfrozenSuccess(item.appName)
                    else strings.frozenSuccess(item.appName)
                )
                _selectedProcess.value = null
                sampleOnce(forceProcesses = true)
            } else {
                _snackbarMessage.emit(strings.actionNeedsShizuku)
            }
        }
    }

    fun clearAppCache(item: ProcessItem) {
        viewModelScope.launch {
            val strings = currentStrings()
            if (ShizukuHelper.getStatus(context) != ShizukuStatus.CONNECTED) {
                _snackbarMessage.emit(strings.actionNeedsShizuku)
                return@launch
            }
            val ok = withContext(Dispatchers.IO) { ShizukuHelper.clearCache(item.packageName) }
            _snackbarMessage.emit(if (ok) strings.cacheCleared(item.appName) else strings.actionNeedsShizuku)
        }
    }

    fun cleanBackgroundRam() {
        viewModelScope.launch {
            val strings = currentStrings()
            val (count, freed) = withContext(Dispatchers.IO) {
                engine.cleanBackgroundRam(ShizukuHelper.getStatus(context))
            }
            _snackbarMessage.emit(strings.killedAllSuccess(count, Formatters.formatBytes(freed)))
            sampleOnce(forceProcesses = true)
        }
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

    fun launchApp(packageName: String) {
        runCatching {
            val launch = context.packageManager.getLaunchIntentForPackage(packageName) ?: return
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launch)
        }
    }

    fun openUsageAccessSettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
    }

    fun openOverlaySettings() {
        runCatching {
            context.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            )
        }
    }

    fun requestShizukuPermission() {
        ShizukuHelper.requestPermission()
    }

    // Settings mutations
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { settingsRepo.setLanguage(language) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepo.setThemeMode(mode) }
    }

    fun setAccentPreset(preset: AccentPreset) {
        viewModelScope.launch { settingsRepo.setAccentPreset(preset) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setDynamicColor(enabled) }
    }

    fun setRefreshInterval(ms: Long) {
        viewModelScope.launch {
            settingsRepo.setRefreshInterval(ms)
            OverlayService.refreshSettings(context)
        }
    }

    fun setShowSystemApps(show: Boolean) {
        viewModelScope.launch { settingsRepo.setShowSystemApps(show) }
    }

    fun setOverlayEnabled(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled && !engine.hasOverlayPermission()) {
                openOverlaySettings()
                return@launch
            }
            settingsRepo.setOverlayEnabled(enabled)
            if (enabled) OverlayService.start(context)
            else OverlayService.stop(context)
        }
    }

    fun setOverlayMetric(cpu: Boolean? = null, ram: Boolean? = null, net: Boolean? = null, temp: Boolean? = null) {
        viewModelScope.launch {
            settingsRepo.setOverlayMetric(cpu, ram, net, temp)
            OverlayService.refreshSettings(context)
        }
    }

    fun setOverlayOpacity(opacity: Float) {
        viewModelScope.launch {
            settingsRepo.setOverlayOpacity(opacity)
            OverlayService.refreshSettings(context)
        }
    }

    fun setAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setAlertsEnabled(enabled) }
    }

    fun setAlertThresholds(cpu: Int? = null, ram: Int? = null, temp: Float? = null) {
        viewModelScope.launch { settingsRepo.setAlertThresholds(cpu, ram, temp) }
    }
}
