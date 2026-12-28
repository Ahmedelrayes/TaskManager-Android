package com.taskmanager.pro.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskmanager.pro.data.BatterySnapshot
import com.taskmanager.pro.data.CpuSnapshot
import com.taskmanager.pro.data.GpuSnapshot
import com.taskmanager.pro.data.NetworkSnapshot
import com.taskmanager.pro.data.ProcessItem
import com.taskmanager.pro.data.RamSnapshot
import com.taskmanager.pro.data.ResourceSection
import com.taskmanager.pro.data.ShizukuStatus
import com.taskmanager.pro.data.SystemMonitorState
import com.taskmanager.pro.ui.components.AppIconImage
import com.taskmanager.pro.ui.components.ArcGauge
import com.taskmanager.pro.ui.components.DualNetworkChart
import com.taskmanager.pro.ui.components.LiveAreaChart
import com.taskmanager.pro.ui.components.MetricCard
import com.taskmanager.pro.ui.components.PillBadge
import com.taskmanager.pro.ui.components.ProgressStatBar
import com.taskmanager.pro.ui.components.SpecRow
import com.taskmanager.pro.ui.components.StatusDot
import com.taskmanager.pro.ui.i18n.LocalStrings
import com.taskmanager.pro.ui.theme.LocalExtraColors
import com.taskmanager.pro.util.Formatters

@Composable
fun ResourcesScreen(
    state: SystemMonitorState,
    currentSection: ResourceSection,
    onSelectSection: (ResourceSection) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAlerts: () -> Unit,
    onCleanRam: () -> Unit,
    onGrantUsageAccess: () -> Unit,
    onProcessClick: (ProcessItem) -> Unit,
    iconLoader: (String) -> android.graphics.drawable.Drawable?
) {
    val strings = LocalStrings.current
    val extra = LocalExtraColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Bar inspired by screenshot 2 with upgraded live Shizuku pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.appName,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.width(10.dp))
            val isShizuku = state.shizukuStatus == ShizukuStatus.CONNECTED
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isShizuku) extra.positive.copy(alpha = 0.16f)
                else MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusDot(
                        color = if (isShizuku) extra.positive else extra.mutedText,
                        size = 6.dp
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (isShizuku) strings.shizukuActive else strings.standardMode,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (isShizuku) extra.positive else extra.mutedText
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onOpenAlerts) {
                Box {
                    Icon(
                        imageVector = if (state.alerts.isNotEmpty()) Icons.Rounded.Notifications
                        else Icons.Outlined.Notifications,
                        contentDescription = strings.alerts,
                        tint = if (state.alerts.isNotEmpty()) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (state.alerts.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .align(Alignment.TopEnd)
                                .clip(CircleShape)
                                .background(extra.danger)
                        )
                    }
                }
            }
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = strings.settings,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider(color = extra.cardBorder, thickness = 1.dp)

        // Main Body: Vertical Rail + Active Detail Content
        Row(modifier = Modifier.fillMaxSize()) {
            // Left Vertical Rail (auto-mirrored to Right in RTL Arabic!)
            Column(
                modifier = Modifier
                    .width(74.dp)
                    .fillMaxHeight()
                    .background(extra.railBackground)
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RailItem(
                    label = strings.railCpu,
                    icon = Icons.Rounded.DeveloperBoard,
                    selected = currentSection == ResourceSection.CPU,
                    badgeText = Formatters.formatPercentInt(state.cpu.usagePercent),
                    onClick = { onSelectSection(ResourceSection.CPU) }
                )
                RailItem(
                    label = strings.railRam,
                    icon = Icons.Rounded.Storage,
                    selected = currentSection == ResourceSection.RAM,
                    badgeText = Formatters.formatPercentInt(state.ram.usagePercent),
                    onClick = { onSelectSection(ResourceSection.RAM) }
                )
                RailItem(
                    label = strings.railGpu,
                    icon = Icons.Rounded.Memory,
                    selected = currentSection == ResourceSection.GPU,
                    badgeText = Formatters.formatPercentInt(state.gpu.estimatedLoadPercent),
                    onClick = { onSelectSection(ResourceSection.GPU) }
                )
                RailItem(
                    label = strings.railNet,
                    icon = Icons.Rounded.NetworkCheck,
                    selected = currentSection == ResourceSection.NET,
                    badgeText = if (state.network.isConnected) Formatters.formatSpeedCompact(state.network.downSpeedBytesPerSec) else "Off",
                    onClick = { onSelectSection(ResourceSection.NET) }
                )
                RailItem(
                    label = strings.railBat,
                    icon = if (state.battery.isCharging) Icons.Outlined.BatteryChargingFull else Icons.Rounded.BatteryFull,
                    selected = currentSection == ResourceSection.BAT,
                    badgeText = "${state.battery.levelPercent}%",
                    onClick = { onSelectSection(ResourceSection.BAT) }
                )
            }

            VerticalDivider(color = extra.cardBorder, thickness = 1.dp)

            // Animated section content
            AnimatedContent(
                targetState = currentSection,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(1f),
                label = "resourceSection"
            ) { section ->
                when (section) {
                    ResourceSection.CPU -> CpuSection(
                        cpu = state.cpu,
                        topApps = state.processes.filter { it.isRunning && it.cpuPercent > 0f }
                            .sortedByDescending { it.cpuPercent }
                            .take(4),
                        onProcessClick = onProcessClick,
                        iconLoader = iconLoader
                    )
                    ResourceSection.RAM -> RamSection(
                        ram = state.ram,
                        topApps = state.processes.filter { it.ramBytes > 0L }
                            .sortedByDescending { it.ramBytes }
                            .take(5),
                        onCleanRam = onCleanRam,
                        onProcessClick = onProcessClick,
                        iconLoader = iconLoader
                    )
                    ResourceSection.GPU -> GpuSection(gpu = state.gpu)
                    ResourceSection.NET -> NetSection(
                        net = state.network,
                        onGrantUsageAccess = onGrantUsageAccess,
                        iconLoader = iconLoader
                    )
                    ResourceSection.BAT -> BatterySection(bat = state.battery)
                }
            }
        }
    }
}

@Composable
private fun RailItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badgeText: String,
    onClick: () -> Unit
) {
    val activeBg = MaterialTheme.colorScheme.primaryContainer
    val activeFg = MaterialTheme.colorScheme.onPrimaryContainer
    val inactiveFg = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(54.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(50))
                .background(if (selected) activeBg else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) activeFg else inactiveFg,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp
            ),
            color = if (selected) MaterialTheme.colorScheme.primary else inactiveFg,
            maxLines = 1
        )
        Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
            color = LocalExtraColors.current.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String, trailing: @Composable (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = LocalExtraColors.current.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
private fun MiniStatPill(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = LocalExtraColors.current.mutedText,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CpuSection(
    cpu: CpuSnapshot,
    topApps: List<ProcessItem>,
    onProcessClick: (ProcessItem) -> Unit,
    iconLoader: (String) -> android.graphics.drawable.Drawable?
) {
    val strings = LocalStrings.current
    val extra = LocalExtraColors.current
    val loadColor = when {
        cpu.usagePercent >= 85f -> extra.danger
        cpu.usagePercent >= 60f -> extra.warning
        else -> MaterialTheme.colorScheme.primary
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = strings.cpuTitle,
                subtitle = strings.cpuSubtitle,
                trailing = {
                    PillBadge(
                        text = cpu.sourceLabel,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            )
        }

        // Hero gauge + Live chart card
        item {
            MetricCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ArcGauge(
                            percent = cpu.usagePercent,
                            color = loadColor,
                            centerLabel = Formatters.formatPercentInt(cpu.usagePercent),
                            subtitle = "${cpu.activeCores}/${cpu.coreCount} ${strings.cores}",
                            size = 104.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStatPill(
                                label = strings.frequency,
                                value = if (cpu.currentMaxMhz > 0) Formatters.formatFreq(cpu.currentMaxMhz) else "—",
                                modifier = Modifier.fillMaxWidth()
                            )
                            MiniStatPill(
                                label = strings.temperature,
                                value = cpu.cpuTempCelsius?.let { Formatters.formatTemp(it) } ?: "—",
                                valueColor = cpu.cpuTempCelsius?.let {
                                    when {
                                        it >= 70f -> extra.danger
                                        it >= 55f -> extra.warning
                                        else -> extra.positive
                                    }
                                } ?: MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    LiveAreaChart(
                        values = cpu.history,
                        lineColor = loadColor,
                        maxValue = 100f
                    )
                }
            }
        }

        // Core frequencies grid
        if (cpu.coreFreqs.isNotEmpty()) {
            item {
                MetricCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = strings.coreFrequencies,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(10.dp))
                        val rows = cpu.coreFreqs.chunked(2)
                        rows.forEachIndexed { rIdx, pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { core ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        ProgressStatBar(
                                            label = "CPU ${core.coreIndex}",
                                            valueText = if (core.online && core.currentMhz > 0) "${core.currentMhz} MHz" else "Off",
                                            progress = if (core.online) core.ratio else 0f,
                                            color = if (core.ratio > 0.8f) extra.warning else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                            if (rIdx < rows.lastIndex) Spacer(Modifier.height(10.dp))
                        }
                    }
                }
            }
        }

        // Hardware details
        item {
            MetricCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    SpecRow(strings.hardware, cpu.hardware)
                    SpecRow(strings.architecture, cpu.abi)
                    SpecRow(strings.governor, cpu.governor)
                    SpecRow(strings.loadAverage, cpu.loadAverage)
                    SpecRow(strings.uptime, cpu.uptimeFormatted)
                }
            }
        }

        // Thermal sensors
        if (cpu.thermals.isNotEmpty()) {
            item {
                MetricCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Thermostat,
                                contentDescription = null,
                                tint = extra.warning,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.thermals,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        cpu.thermals.take(6).forEach { zone ->
                            val tColor = when {
                                zone.tempCelsius >= 65f -> extra.danger
                                zone.tempCelsius >= 48f -> extra.warning
                                else -> extra.positive
                            }
                            SpecRow(zone.name, Formatters.formatTemp(zone.tempCelsius), valueColor = tColor)
                        }
                    }
                }
            }
        }

        // Top CPU apps
        if (topApps.isNotEmpty()) {
            item {
                MetricCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = strings.topCpuApps,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        topApps.forEach { app ->
                            QuickAppRow(
                                item = app,
                                trailingValue = Formatters.formatPercent(app.cpuPercent),
                                iconLoader = iconLoader,
                                onClick = { onProcessClick(app) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RamSection(
    ram: RamSnapshot,
    topApps: List<ProcessItem>,
    onCleanRam: () -> Unit,
    onProcessClick: (ProcessItem) -> Unit,
    iconLoader: (String) -> android.graphics.drawable.Drawable?
) {
    val strings = LocalStrings.current
    val extra = LocalExtraColors.current
    val ramColor = when {
        ram.usagePercent >= 88f -> extra.danger
        ram.usagePercent >= 72f -> extra.warning
        else -> MaterialTheme.colorScheme.primary
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = strings.ramTitle,
                subtitle = "${Formatters.formatBytes(ram.usedBytes)} / ${Formatters.formatBytes(ram.totalBytes)}",
                trailing = {
                    PillBadge(
                        text = if (ram.isLowMemory) strings.lowMemory else strings.normalMemory,
                        containerColor = if (ram.isLowMemory) extra.danger.copy(alpha = 0.2f) else extra.positive.copy(alpha = 0.16f),
                        contentColor = if (ram.isLowMemory) extra.danger else extra.positive
                    )
                }
            )
        }

        item {
            MetricCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ArcGauge(
                            percent = ram.usagePercent,
                            color = ramColor,
                            centerLabel = Formatters.formatPercentInt(ram.usagePercent),
                            subtitle = Formatters.formatBytesCompact(ram.usedBytes),
                            size = 104.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStatPill(
                                label = strings.ramFree,
                                value = Formatters.formatBytes(ram.availableBytes),
                                valueColor = extra.positive,
                                modifier = Modifier.fillMaxWidth()
                            )
                            MiniStatPill(
                                label = strings.ramTotal,
                                value = Formatters.formatBytes(ram.totalBytes),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    LiveAreaChart(values = ram.history, lineColor = ramColor, maxValue = 100f)
                }
            }
        }

        // One-tap clean button
        item {
            Button(
                onClick = onCleanRam,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Icon(Icons.Outlined.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.trimMemory, fontWeight = FontWeight.SemiBold)
            }
        }

        // Memory breakdown bars
        item {
            val total = ram.totalBytes.coerceAtLeast(1L).toFloat()
            MetricCard {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProgressStatBar(
                        label = strings.ramActive,
                        valueText = Formatters.formatBytes(ram.activeBytes),
                        progress = ram.activeBytes / total,
                        color = MaterialTheme.colorScheme.primary
                    )
                    ProgressStatBar(
                        label = strings.ramCached,
                        valueText = Formatters.formatBytes(ram.cachedBytes),
                        progress = ram.cachedBytes / total,
                        color = extra.downloadColor
                    )
                    ProgressStatBar(
                        label = strings.ramBuffers,
                        valueText = Formatters.formatBytes(ram.buffersBytes),
                        progress = ram.buffersBytes / total,
                        color = extra.positive
                    )
                    if (ram.swapTotalBytes > 0L) {
                        ProgressStatBar(
                            label = strings.swapZram,
                            valueText = "${Formatters.formatBytes(ram.swapUsedBytes)} / ${Formatters.formatBytes(ram.swapTotalBytes)}",
                            progress = ram.swapUsedBytes.toFloat() / ram.swapTotalBytes.toFloat(),
                            color = extra.warning
                        )
                    }
                }
            }
        }

        if (topApps.isNotEmpty()) {
            item {
                MetricCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = strings.topRamApps,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        topApps.forEach { app ->
                            QuickAppRow(
                                item = app,
                                trailingValue = Formatters.formatBytes(app.ramBytes),
                                iconLoader = iconLoader,
                                onClick = { onProcessClick(app) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GpuSection(gpu: GpuSnapshot) {
    val strings = LocalStrings.current
    val extra = LocalExtraColors.current
    val gpuColor = extra.accentSecondary

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = strings.gpuTitle, subtitle = strings.gpuSubtitle)
        }

        item {
            MetricCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ArcGauge(
                            percent = gpu.estimatedLoadPercent,
                            color = gpuColor,
                            centerLabel = Formatters.formatPercentInt(gpu.estimatedLoadPercent),
                            subtitle = strings.estimatedLoad,
                            size = 104.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStatPill(
                                label = strings.refreshRate,
                                value = "${gpu.refreshRateHz.toInt()} Hz",
                                valueColor = gpuColor,
                                modifier = Modifier.fillMaxWidth()
                            )
                            MiniStatPill(
                                label = strings.frequency,
                                value = gpu.gpuFreqMhz?.let { "$it MHz" }
                                    ?: gpu.gpuTempCelsius?.let { Formatters.formatTemp(it) }
                                    ?: "Dynamic",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    LiveAreaChart(values = gpu.history, lineColor = gpuColor, maxValue = 100f)
                }
            }
        }

        item {
            MetricCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Memory, contentDescription = null, tint = gpuColor, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "OpenGL ES",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    SpecRow(strings.renderer, gpu.renderer)
                    SpecRow(strings.vendor, gpu.vendor)
                    SpecRow(strings.glVersion, gpu.glVersion)
                    SpecRow(strings.extensions, "${gpu.extensionsCount}")
                }
            }
        }

        item {
            MetricCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.displaySpecs,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    SpecRow(strings.resolution, gpu.resolution)
                    SpecRow(strings.density, "${gpu.densityDpi} dpi")
                    SpecRow(strings.refreshRate, "${gpu.refreshRateHz.toInt()} / ${gpu.maxRefreshRateHz.toInt()} Hz")
                    gpu.gpuTempCelsius?.let {
                        SpecRow(strings.temperature, Formatters.formatTemp(it))
                    }
                }
            }
        }
    }
}

@Composable
private fun NetSection(
    net: NetworkSnapshot,
    onGrantUsageAccess: () -> Unit,
    iconLoader: (String) -> android.graphics.drawable.Drawable?
) {
    val strings = LocalStrings.current
    val extra = LocalExtraColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = strings.netTitle,
                subtitle = when {
                    net.isWifi && net.networkName.isNotBlank() -> "${strings.wifi} • ${net.networkName}"
                    net.isWifi -> strings.wifi
                    net.isMobile -> strings.mobileData
                    net.isConnected -> net.connectionType
                    else -> strings.offline
                },
                trailing = {
                    PillBadge(
                        text = strings.netUnlockedBadge,
                        containerColor = extra.positive.copy(alpha = 0.16f),
                        contentColor = extra.positive
                    )
                }
            )
        }

        // Download / Upload live hero cards + dual chart
        item {
            MetricCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = extra.downloadColor.copy(alpha = 0.12f)
                        ) {
                            Column(modifier = Modifier.padding(11.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Download, null, tint = extra.downloadColor, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.download, style = MaterialTheme.typography.labelSmall, color = extra.downloadColor)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = Formatters.formatSpeed(net.downSpeedBytesPerSec),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${strings.sessionTotal}: ${Formatters.formatBytes(net.sessionDownBytes)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = extra.mutedText,
                                    maxLines = 1
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = extra.uploadColor.copy(alpha = 0.12f)
                        ) {
                            Column(modifier = Modifier.padding(11.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Upload, null, tint = extra.uploadColor, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.upload, style = MaterialTheme.typography.labelSmall, color = extra.uploadColor)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = Formatters.formatSpeed(net.upSpeedBytesPerSec),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${strings.sessionTotal}: ${Formatters.formatBytes(net.sessionUpBytes)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = extra.mutedText,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    DualNetworkChart(
                        downValues = net.downHistory,
                        upValues = net.upHistory,
                        downColor = extra.downloadColor,
                        upColor = extra.uploadColor
                    )
                }
            }
        }

        // Connection details card
        item {
            MetricCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (net.isConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                            contentDescription = null,
                            tint = if (net.isConnected) extra.downloadColor else extra.danger,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.connectionType,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    SpecRow(strings.connectionType, net.connectionType)
                    if (net.linkSpeedMbps > 0) SpecRow(strings.linkSpeed, "${net.linkSpeedMbps} Mbps")
                    net.signalDbm?.let { SpecRow(strings.signalStrength, "$it dBm") }
                    SpecRow(strings.ipAddress, net.ipAddress)
                    SpecRow(strings.dnsServers, net.dnsServers)
                    SpecRow(strings.bootTotal, "↓ ${Formatters.formatBytes(net.totalDownBytes)} • ↑ ${Formatters.formatBytes(net.totalUpBytes)}")
                }
            }
        }

        // Per-App Network Usage Card
        item {
            MetricCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.perAppUsage,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.last24Hours,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.mutedText
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    if (!net.hasUsagePermission) {
                        Text(
                            text = strings.perAppUsageHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText
                        )
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = onGrantUsageAccess) {
                            Text(strings.grant, fontWeight = FontWeight.Bold)
                        }
                    } else if (net.topApps.isEmpty()) {
                        Text(
                            text = strings.noNetData,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText
                        )
                    } else {
                        val maxTotal = net.topApps.maxOf { it.totalBytes }.coerceAtLeast(1L).toFloat()
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            net.topApps.take(8).forEach { usage ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AppIconImage(usage.packageName, usage.appName, iconLoader, size = 34.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        ProgressStatBar(
                                            label = usage.appName,
                                            valueText = Formatters.formatBytes(usage.totalBytes),
                                            progress = usage.totalBytes / maxTotal,
                                            color = extra.downloadColor
                                        )
                                        Text(
                                            text = "Wi-Fi ${Formatters.formatBytesCompact(usage.wifiBytes)} • Cell ${Formatters.formatBytesCompact(usage.mobileBytes)}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = extra.mutedText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BatterySection(bat: BatterySnapshot) {
    val strings = LocalStrings.current
    val extra = LocalExtraColors.current

    val batColor = when {
        bat.isCharging -> extra.positive
        bat.levelPercent <= 20 -> extra.danger
        bat.levelPercent <= 40 -> extra.warning
        else -> MaterialTheme.colorScheme.primary
    }

    val tempColor = when {
        bat.temperatureCelsius >= 41f -> extra.danger
        bat.temperatureCelsius >= 37f -> extra.warning
        else -> extra.positive
    }

    val tempBadge = when {
        bat.temperatureCelsius >= 41f -> strings.batHot
        bat.temperatureCelsius >= 37f -> strings.batWarm
        else -> strings.batGood
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = strings.batTitle,
                subtitle = if (bat.isCharging) "${strings.charging} • ${bat.plugType}" else strings.discharging,
                trailing = {
                    PillBadge(
                        text = "$tempBadge • ${Formatters.formatTemp(bat.temperatureCelsius)}",
                        containerColor = tempColor.copy(alpha = 0.16f),
                        contentColor = tempColor
                    )
                }
            )
        }

        // Level gauge + key electrical stats
        item {
            MetricCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ArcGauge(
                            percent = bat.levelPercent.toFloat(),
                            color = batColor,
                            centerLabel = "${bat.levelPercent}%",
                            subtitle = if (bat.isCharging) strings.charging else bat.healthText,
                            size = 104.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStatPill(
                                label = strings.temperature,
                                value = Formatters.formatTemp(bat.temperatureCelsius),
                                valueColor = tempColor,
                                modifier = Modifier.fillMaxWidth()
                            )
                            MiniStatPill(
                                label = strings.power,
                                value = if (bat.powerWatts > 0.01f) String.format(java.util.Locale.US, "%.2f W", bat.powerWatts) else "—",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniStatPill(
                            label = strings.voltage,
                            value = "${bat.voltageMv} mV",
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatPill(
                            label = strings.current,
                            value = Formatters.formatSignedMa(bat.currentMa),
                            valueColor = if (bat.currentMa > 0) extra.positive else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Temperature live trend
        item {
            MetricCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Thermostat, null, tint = tempColor, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.tempTrend,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LiveAreaChart(
                        values = bat.tempHistory,
                        lineColor = tempColor,
                        minValue = 20f,
                        maxValue = 50f,
                        modifier = Modifier.fillMaxWidth().height(98.dp)
                    )
                }
            }
        }

        // Current flow chart
        if (bat.currentHistory.any { it != 0f }) {
            item {
                MetricCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Bolt, null, tint = extra.warning, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.currentTrend,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        val absVals = bat.currentHistory.map { kotlin.math.abs(it) }
                        val maxAbs = (absVals.maxOrNull() ?: 500f).coerceAtLeast(300f) * 1.2f
                        LiveAreaChart(
                            values = absVals,
                            lineColor = extra.warning,
                            minValue = 0f,
                            maxValue = maxAbs,
                            modifier = Modifier.fillMaxWidth().height(92.dp)
                        )
                    }
                }
            }
        }

        // Detailed battery specs
        item {
            MetricCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = extra.positive, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.batTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    SpecRow(strings.health, bat.healthText, valueColor = extra.positive)
                    SpecRow(strings.technology, bat.technology)
                    SpecRow(strings.powerSource, bat.plugType)
                    if (bat.chargeCounterMah > 0L) SpecRow(strings.chargeCounter, "${bat.chargeCounterMah} mAh")
                    if (bat.estimatedCapacityMah > 0L) SpecRow(strings.estimatedCapacity, "${bat.estimatedCapacityMah} mAh")
                }
            }
        }
    }
}

@Composable
private fun QuickAppRow(
    item: ProcessItem,
    trailingValue: String,
    iconLoader: (String) -> android.graphics.drawable.Drawable?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIconImage(item.packageName, item.appName, iconLoader, size = 34.dp)
        Spacer(Modifier.width(10.dp))
        Text(
            text = item.appName,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = trailingValue,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary
        )
    }
}
