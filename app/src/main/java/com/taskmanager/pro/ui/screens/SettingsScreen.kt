package com.taskmanager.pro.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskmanager.pro.data.AccentPreset
import com.taskmanager.pro.data.AppLanguage
import com.taskmanager.pro.data.AppSettings
import com.taskmanager.pro.data.ShizukuStatus
import com.taskmanager.pro.data.SystemMonitorState
import com.taskmanager.pro.data.ThemeMode
import com.taskmanager.pro.ui.components.MetricCard
import com.taskmanager.pro.ui.components.PillBadge
import com.taskmanager.pro.ui.components.StatusDot
import com.taskmanager.pro.ui.i18n.LocalStrings
import com.taskmanager.pro.ui.theme.LocalExtraColors
import com.taskmanager.pro.ui.theme.accentPrimaryColor

@Composable
fun SettingsScreen(
    settings: AppSettings,
    state: SystemMonitorState,
    onBack: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAccentChange: (AccentPreset) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onRefreshIntervalChange: (Long) -> Unit,
    onOverlayToggle: (Boolean) -> Unit,
    onOverlayMetricToggle: (cpu: Boolean?, ram: Boolean?, net: Boolean?, temp: Boolean?) -> Unit,
    onOverlayOpacityChange: (Float) -> Unit,
    onAlertsToggle: (Boolean) -> Unit,
    onAlertThresholdsChange: (cpu: Int?, ram: Int?, temp: Float?) -> Unit,
    onRequestShizuku: () -> Unit,
    onOpenUsageAccess: () -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    val strings = LocalStrings.current
    val extra = LocalExtraColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.back,
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = strings.settings,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        HorizontalDivider(color = extra.cardBorder)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Shizuku Integration Card
            item {
                val (statusText, statusColor) = when (state.shizukuStatus) {
                    ShizukuStatus.CONNECTED -> "${strings.shizukuConnected} (v${state.shizukuVersion})" to extra.positive
                    ShizukuStatus.UNAUTHORIZED -> strings.shizukuUnauthorized to extra.warning
                    ShizukuStatus.NOT_RUNNING -> strings.shizukuNotRunning to extra.danger
                    ShizukuStatus.NOT_INSTALLED -> strings.shizukuNotInstalled to extra.mutedText
                }
                MetricCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Security, null, tint = statusColor, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.shizukuTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            PillBadge(statusText, statusColor.copy(alpha = 0.16f), statusColor)
                        }
                        Text(
                            text = strings.shizukuDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText
                        )
                        if (state.shizukuStatus == ShizukuStatus.UNAUTHORIZED) {
                            Button(
                                onClick = onRequestShizuku,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(strings.requestPermission)
                            }
                        }
                    }
                }
            }

            // Appearance & Language
            item {
                SettingsSectionCard(title = strings.settingsAppearance, icon = Icons.Rounded.Palette) {
                    // Language selector
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Translate, null, tint = extra.mutedText, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.settingsLanguage,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            AppLanguage.SYSTEM to strings.langSystem,
                            AppLanguage.ENGLISH to strings.langEnglish,
                            AppLanguage.ARABIC to strings.langArabic
                        ).forEach { (lang, label) ->
                            FilterChip(
                                selected = settings.language == lang,
                                onClick = { onLanguageChange(lang) },
                                label = { Text(label, maxLines = 1) },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    HorizontalDivider(color = extra.cardBorder)

                    // Theme mode
                    Text(
                        text = strings.settingsTheme,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            ThemeMode.DARK_VIOLET to strings.themeDarkViolet,
                            ThemeMode.AMOLED to strings.themeAmoled,
                            ThemeMode.LIGHT to strings.themeLight,
                            ThemeMode.SYSTEM to strings.themeSystem
                        ).forEach { (mode, label) ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                label = { Text(label, maxLines = 1) },
                                shape = RoundedCornerShape(50)
                            )
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.settingsDynamicColor,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = strings.settingsDynamicColorDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.mutedText
                                )
                            }
                            Switch(
                                checked = settings.dynamicColor,
                                onCheckedChange = onDynamicColorChange
                            )
                        }
                    }

                    if (!settings.dynamicColor) {
                        Text(
                            text = strings.settingsAccentColor,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AccentPreset.entries.forEach { preset ->
                                val swatch = accentPrimaryColor(preset)
                                val selected = settings.accentPreset == preset
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable { onAccentChange(preset) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                Icons.Rounded.Check,
                                                null,
                                                tint = Color(0xFF151018),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = when (preset) {
                                            AccentPreset.VIOLET -> strings.accentViolet
                                            AccentPreset.CYAN -> strings.accentCyan
                                            AccentPreset.EMERALD -> strings.accentEmerald
                                            AccentPreset.AMBER -> strings.accentAmber
                                            AccentPreset.ROSE -> strings.accentRose
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (selected) MaterialTheme.colorScheme.primary else extra.mutedText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Refresh Rate
            item {
                SettingsSectionCard(title = strings.settingsPerformance, icon = Icons.Rounded.Speed) {
                    Text(
                        text = strings.settingsRefreshRate,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(500L to "0.5s", 1000L to "1s", 2000L to "2s", 3000L to "3s", 5000L to "5s").forEach { (ms, label) ->
                            FilterChip(
                                selected = settings.refreshIntervalMs == ms,
                                onClick = { onRefreshIntervalChange(ms) },
                                label = { Text(label) },
                                shape = RoundedCornerShape(50)
                            )
                        }
                    }
                }
            }

            // Floating Overlay
            item {
                SettingsSectionCard(title = strings.settingsOverlay, icon = Icons.Rounded.Layers) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.settingsOverlay,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.settingsOverlayDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.mutedText
                            )
                        }
                        Switch(
                            checked = settings.overlayEnabled,
                            onCheckedChange = onOverlayToggle
                        )
                    }

                    Text(
                        text = strings.settingsOverlayMetrics,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = settings.overlayShowCpu,
                            onClick = { onOverlayMetricToggle(!settings.overlayShowCpu, null, null, null) },
                            label = { Text("CPU") },
                            shape = RoundedCornerShape(50)
                        )
                        FilterChip(
                            selected = settings.overlayShowRam,
                            onClick = { onOverlayMetricToggle(null, !settings.overlayShowRam, null, null) },
                            label = { Text("RAM") },
                            shape = RoundedCornerShape(50)
                        )
                        FilterChip(
                            selected = settings.overlayShowNet,
                            onClick = { onOverlayMetricToggle(null, null, !settings.overlayShowNet, null) },
                            label = { Text("NET") },
                            shape = RoundedCornerShape(50)
                        )
                        FilterChip(
                            selected = settings.overlayShowTemp,
                            onClick = { onOverlayMetricToggle(null, null, null, !settings.overlayShowTemp) },
                            label = { Text("°C") },
                            shape = RoundedCornerShape(50)
                        )
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(strings.settingsOverlayOpacity, style = MaterialTheme.typography.labelMedium, color = extra.mutedText)
                            Text("${(settings.overlayOpacity * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = settings.overlayOpacity,
                            onValueChange = onOverlayOpacityChange,
                            valueRange = 0.45f..1f
                        )
                    }
                }
            }

            // Permissions Hub
            item {
                SettingsSectionCard(title = strings.settingsPermissions, icon = Icons.Rounded.Security) {
                    PermissionRow(
                        title = strings.permUsageAccess,
                        desc = strings.permUsageAccessDesc,
                        granted = state.hasUsageStatsPermission,
                        onGrant = onOpenUsageAccess
                    )
                    HorizontalDivider(color = extra.cardBorder)
                    PermissionRow(
                        title = strings.permOverlay,
                        desc = strings.permOverlayDesc,
                        granted = state.hasOverlayPermission,
                        onGrant = onOpenOverlaySettings
                    )
                    HorizontalDivider(color = extra.cardBorder)
                    PermissionRow(
                        title = strings.permNotifications,
                        desc = strings.permNotificationsDesc,
                        granted = state.hasNotificationPermission,
                        onGrant = onRequestNotificationPermission
                    )
                }
            }

            // Smart Alerts
            item {
                SettingsSectionCard(title = strings.settingsAlerts, icon = Icons.Rounded.NotificationsActive) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.settingsAlerts,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.settingsAlertsDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.mutedText
                            )
                        }
                        Switch(checked = settings.alertsEnabled, onCheckedChange = onAlertsToggle)
                    }

                    if (settings.alertsEnabled) {
                        ThresholdSlider(
                            label = strings.alertCpuLabel,
                            valueLabel = "${settings.alertCpuThreshold}%",
                            value = settings.alertCpuThreshold.toFloat(),
                            range = 60f..98f,
                            onChange = { onAlertThresholdsChange(it.toInt(), null, null) }
                        )
                        ThresholdSlider(
                            label = strings.alertRamLabel,
                            valueLabel = "${settings.alertRamThreshold}%",
                            value = settings.alertRamThreshold.toFloat(),
                            range = 65f..98f,
                            onChange = { onAlertThresholdsChange(null, it.toInt(), null) }
                        )
                        ThresholdSlider(
                            label = strings.alertTempLabel,
                            valueLabel = "${settings.alertTempThreshold.toInt()}°C",
                            value = settings.alertTempThreshold,
                            range = 36f..52f,
                            onChange = { onAlertThresholdsChange(null, null, it) }
                        )
                    }
                }
            }

            // About
            item {
                MetricCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Verified, null, tint = extra.positive, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.settingsAbout,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = strings.aboutDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PillBadge(strings.aboutUnlocked, extra.positive.copy(alpha = 0.16f), extra.positive)
                            PillBadge(strings.aboutVersion, MaterialTheme.colorScheme.surfaceContainerHigh, extra.mutedText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    MetricCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            content()
        }
    }
}

@Composable
private fun PermissionRow(
    title: String,
    desc: String,
    granted: Boolean,
    onGrant: () -> Unit
) {
    val strings = LocalStrings.current
    val extra = LocalExtraColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatusDot(color = if (granted) extra.positive else extra.warning, size = 8.dp)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = extra.mutedText
            )
        }
        if (granted) {
            PillBadge(strings.permGranted, extra.positive.copy(alpha = 0.16f), extra.positive)
        } else {
            TextButton(onClick = onGrant) {
                Text(strings.grant, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ThresholdSlider(
    label: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = LocalExtraColors.current.mutedText)
            Text(valueLabel, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}
