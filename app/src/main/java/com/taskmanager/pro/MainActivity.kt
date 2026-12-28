package com.taskmanager.pro

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.taskmanager.pro.data.MainTab
import com.taskmanager.pro.ui.MainViewModel
import com.taskmanager.pro.ui.i18n.LocalStrings
import com.taskmanager.pro.ui.screens.AlertsSheet
import com.taskmanager.pro.ui.screens.ProcessesScreen
import com.taskmanager.pro.ui.screens.ResourcesScreen
import com.taskmanager.pro.ui.screens.SettingsScreen
import com.taskmanager.pro.ui.theme.TaskManagerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val state by viewModel.monitorState.collectAsStateWithLifecycle()
            val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
            val currentSection by viewModel.currentSection.collectAsStateWithLifecycle()
            val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
            val sort by viewModel.processSort.collectAsStateWithLifecycle()
            val filter by viewModel.processFilter.collectAsStateWithLifecycle()
            val showSettings by viewModel.showSettings.collectAsStateWithLifecycle()
            val showAlerts by viewModel.showAlertsSheet.collectAsStateWithLifecycle()
            val selectedProcess by viewModel.selectedProcess.collectAsStateWithLifecycle()

            val snackbarHostState = remember { SnackbarHostState() }

            val notifLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) {
                viewModel.refreshPermissionsAndShizuku()
            }

            LaunchedEffect(Unit) {
                viewModel.snackbarMessage.collect { msg ->
                    snackbarHostState.showSnackbar(msg)
                }
            }

            TaskManagerTheme(
                themeMode = settings.themeMode,
                accentPreset = settings.accentPreset,
                dynamicColor = settings.dynamicColor,
                language = settings.language
            ) {
                val strings = LocalStrings.current

                BackHandler(enabled = showSettings) {
                    viewModel.setShowSettings(false)
                }

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!showSettings) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                tonalElevation = 0.dp
                            ) {
                                NavigationBarItem(
                                    selected = currentTab == MainTab.RESOURCES,
                                    onClick = { viewModel.selectTab(MainTab.RESOURCES) },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentTab == MainTab.RESOURCES) Icons.Rounded.Speed
                                            else Icons.Outlined.Speed,
                                            contentDescription = strings.tabResources
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = strings.tabResources,
                                            fontWeight = if (currentTab == MainTab.RESOURCES) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                                NavigationBarItem(
                                    selected = currentTab == MainTab.PROCESSES,
                                    onClick = { viewModel.selectTab(MainTab.PROCESSES) },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentTab == MainTab.PROCESSES) Icons.Rounded.PlayArrow
                                            else Icons.Outlined.PlayArrow,
                                            contentDescription = strings.tabProcesses
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = strings.tabProcesses,
                                            fontWeight = if (currentTab == MainTab.PROCESSES) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = Pair(showSettings, currentTab),
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "mainNavigation"
                        ) { (inSettings, tab) ->
                            when {
                                inSettings -> SettingsScreen(
                                    settings = settings,
                                    state = state,
                                    onBack = { viewModel.setShowSettings(false) },
                                    onLanguageChange = viewModel::setLanguage,
                                    onThemeModeChange = viewModel::setThemeMode,
                                    onAccentChange = viewModel::setAccentPreset,
                                    onDynamicColorChange = viewModel::setDynamicColor,
                                    onRefreshIntervalChange = viewModel::setRefreshInterval,
                                    onOverlayToggle = viewModel::setOverlayEnabled,
                                    onOverlayMetricToggle = viewModel::setOverlayMetric,
                                    onOverlayOpacityChange = viewModel::setOverlayOpacity,
                                    onAlertsToggle = viewModel::setAlertsEnabled,
                                    onAlertThresholdsChange = viewModel::setAlertThresholds,
                                    onRequestShizuku = viewModel::requestShizukuPermission,
                                    onOpenUsageAccess = viewModel::openUsageAccessSettings,
                                    onOpenOverlaySettings = viewModel::openOverlaySettings,
                                    onRequestNotificationPermission = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    }
                                )
                                tab == MainTab.RESOURCES -> ResourcesScreen(
                                    state = state,
                                    currentSection = currentSection,
                                    onSelectSection = viewModel::selectSection,
                                    onOpenSettings = { viewModel.setShowSettings(true) },
                                    onOpenAlerts = { viewModel.setShowAlertsSheet(true) },
                                    onCleanRam = viewModel::cleanBackgroundRam,
                                    onGrantUsageAccess = viewModel::openUsageAccessSettings,
                                    onProcessClick = { proc ->
                                        viewModel.selectTab(MainTab.PROCESSES)
                                        viewModel.selectProcess(proc)
                                    },
                                    iconLoader = viewModel::getAppIcon
                                )
                                else -> ProcessesScreen(
                                    state = state,
                                    searchQuery = searchQuery,
                                    sort = sort,
                                    filter = filter,
                                    showSystemApps = settings.showSystemApps,
                                    selectedProcess = selectedProcess,
                                    onSearchChange = viewModel::setSearchQuery,
                                    onSortChange = viewModel::setProcessSort,
                                    onFilterChange = viewModel::setProcessFilter,
                                    onToggleShowSystem = viewModel::setShowSystemApps,
                                    onRefresh = { viewModel.refreshNow(forceProcesses = true) },
                                    onStopProcess = viewModel::stopProcess,
                                    onKillAllBackground = viewModel::cleanBackgroundRam,
                                    onSelectProcess = viewModel::selectProcess,
                                    onToggleFreeze = viewModel::toggleFreezeProcess,
                                    onClearCache = viewModel::clearAppCache,
                                    onOpenAppInfo = viewModel::openAppInfo,
                                    onLaunchApp = viewModel::launchApp,
                                    onGrantUsageAccess = viewModel::openUsageAccessSettings,
                                    iconLoader = viewModel::getAppIcon
                                )
                            }
                        }

                        if (showAlerts) {
                            AlertsSheet(
                                alerts = state.alerts,
                                onDismiss = { viewModel.setShowAlertsSheet(false) },
                                onClearAll = viewModel::clearAlerts,
                                onCleanRam = viewModel::cleanBackgroundRam
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissionsAndShizuku()
    }
}
