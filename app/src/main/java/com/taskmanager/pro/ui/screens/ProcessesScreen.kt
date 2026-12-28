package com.taskmanager.pro.ui.screens

import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskmanager.pro.data.ProcessFilter
import com.taskmanager.pro.data.ProcessItem
import com.taskmanager.pro.data.ProcessSort
import com.taskmanager.pro.data.ShizukuStatus
import com.taskmanager.pro.data.SystemMonitorState
import com.taskmanager.pro.ui.components.AppIconImage
import com.taskmanager.pro.ui.components.PillBadge
import com.taskmanager.pro.ui.components.SpecRow
import com.taskmanager.pro.ui.components.StatusDot
import com.taskmanager.pro.ui.i18n.LocalStrings
import com.taskmanager.pro.ui.theme.LocalExtraColors
import com.taskmanager.pro.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProcessesScreen(
    state: SystemMonitorState,
    searchQuery: String,
    sort: ProcessSort,
    filter: ProcessFilter,
    showSystemApps: Boolean,
    selectedProcess: ProcessItem?,
    onSearchChange: (String) -> Unit,
    onSortChange: (ProcessSort) -> Unit,
    onFilterChange: (ProcessFilter) -> Unit,
    onToggleShowSystem: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onStopProcess: (ProcessItem) -> Unit,
    onKillAllBackground: () -> Unit,
    onSelectProcess: (ProcessItem?) -> Unit,
    onToggleFreeze: (ProcessItem) -> Unit,
    onClearCache: (ProcessItem) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onLaunchApp: (String) -> Unit,
    onGrantUsageAccess: () -> Unit,
    iconLoader: (String) -> Drawable?
) {
    val strings = LocalStrings.current
    val extra = LocalExtraColors.current
    var menuExpanded by remember { mutableStateOf(false) }

    val filtered = remember(state.processes, searchQuery, sort, filter, showSystemApps) {
        val q = searchQuery.trim().lowercase()
        state.processes
            .filter { item ->
                val matchesSearch = q.isEmpty() ||
                    item.appName.lowercase().contains(q) ||
                    item.packageName.lowercase().contains(q)
                if (!matchesSearch) return@filter false

                when (filter) {
                    ProcessFilter.ALL -> showSystemApps || !item.isSystem
                    ProcessFilter.RUNNING -> item.isRunning && (showSystemApps || !item.isSystem)
                    ProcessFilter.USER -> !item.isSystem
                    ProcessFilter.SYSTEM -> item.isSystem
                    ProcessFilter.FROZEN -> item.isFrozen
                }
            }
            .let { list ->
                when (sort) {
                    ProcessSort.RAM_DESC -> list.sortedWith(compareByDescending<ProcessItem> { it.ramBytes }.thenByDescending { it.isRunning }.thenBy { it.appName.lowercase() })
                    ProcessSort.CPU_DESC -> list.sortedWith(compareByDescending<ProcessItem> { it.cpuPercent }.thenByDescending { it.ramBytes }.thenBy { it.appName.lowercase() })
                    ProcessSort.NET_DESC -> list.sortedWith(compareByDescending<ProcessItem> { it.netBytes }.thenByDescending { it.ramBytes }.thenBy { it.appName.lowercase() })
                    ProcessSort.NAME_ASC -> list.sortedBy { it.appName.lowercase() }
                }
            }
    }

    val totalShownRam = remember(filtered) { filtered.sumOf { it.ramBytes } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Rounded pill Search Bar matching Screenshot 1
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .height(54.dp),
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, extra.cardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(12.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = strings.searchHint,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.close,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Menu",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(strings.sortRam) },
                            leadingIcon = { Icon(Icons.Rounded.Sort, null) },
                            onClick = { onSortChange(ProcessSort.RAM_DESC); menuExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.sortCpu) },
                            leadingIcon = { Icon(Icons.Rounded.DeveloperBoard, null) },
                            onClick = { onSortChange(ProcessSort.CPU_DESC); menuExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.sortNet) },
                            leadingIcon = { Icon(Icons.Rounded.NetworkCheck, null) },
                            onClick = { onSortChange(ProcessSort.NET_DESC); menuExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.sortName) },
                            leadingIcon = { Icon(Icons.Rounded.Sort, null) },
                            onClick = { onSortChange(ProcessSort.NAME_ASC); menuExpanded = false }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text(if (showSystemApps) "✓ ${strings.showSystemApps}" else strings.showSystemApps) },
                            onClick = { onToggleShowSystem(!showSystemApps); menuExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.killAllBackground) },
                            leadingIcon = { Icon(Icons.Outlined.CleaningServices, null) },
                            onClick = { onKillAllBackground(); menuExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.refresh) },
                            leadingIcon = { Icon(Icons.Rounded.Refresh, null) },
                            onClick = { onRefresh(); menuExpanded = false }
                        )
                    }
                }
            }
        }

        // Quick filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                ProcessFilter.ALL to strings.filterAll,
                ProcessFilter.RUNNING to strings.filterRunning,
                ProcessFilter.USER to strings.filterUser,
                ProcessFilter.SYSTEM to strings.filterSystem,
                ProcessFilter.FROZEN to strings.filterFrozen
            ).forEach { (f, label) ->
                FilterChip(
                    selected = filter == f,
                    onClick = { onFilterChange(f) },
                    label = { Text(label, fontSize = 12.sp) },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        // Live summary strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = strings.appsCount(filtered.size, Formatters.formatBytes(totalShownRam)),
                style = MaterialTheme.typography.labelMedium,
                color = extra.mutedText
            )
            val isShizuku = state.shizukuStatus == ShizukuStatus.CONNECTED
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusDot(color = if (isShizuku) extra.positive else extra.mutedText, size = 6.dp)
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (isShizuku) strings.shizukuActive else strings.standardMode,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isShizuku) extra.positive else extra.mutedText
                )
            }
        }

        // Optional Usage Access helper banner
        if (!state.hasUsageStatsPermission) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.usageBannerTitle,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.usageBannerBody,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.mutedText,
                            maxLines = 2
                        )
                    }
                    TextButton(onClick = onGrantUsageAccess) {
                        Text(strings.grant, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Process list
        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = strings.noProcesses,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.mutedText
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(items = filtered, key = { it.packageName }) { item ->
                    ProcessRow(
                        item = item,
                        iconLoader = iconLoader,
                        onRowClick = { onSelectProcess(item) },
                        onStopClick = { onStopProcess(item) }
                    )
                }
            }
        }
    }

    // Rich App Detail Bottom Sheet
    if (selectedProcess != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val isShizuku = state.shizukuStatus == ShizukuStatus.CONNECTED

        ModalBottomSheet(
            onDismissRequest = { onSelectProcess(null) },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIconImage(selectedProcess.packageName, selectedProcess.appName, iconLoader, size = 54.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedProcess.appName,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = selectedProcess.packageName,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (selectedProcess.isFrozen) {
                        PillBadge(strings.badgeFrozen, extra.downloadColor.copy(alpha = 0.2f), extra.downloadColor)
                    } else if (selectedProcess.isRunning) {
                        PillBadge(strings.badgeActive, extra.positive.copy(alpha = 0.2f), extra.positive)
                    }
                }

                // Live stat pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DetailMetricBox(
                        label = "RAM",
                        value = if (selectedProcess.ramBytes > 0) Formatters.formatBytes(selectedProcess.ramBytes) else "—",
                        modifier = Modifier.weight(1f)
                    )
                    DetailMetricBox(
                        label = "CPU",
                        value = if (selectedProcess.cpuPercent > 0) Formatters.formatPercent(selectedProcess.cpuPercent) else "0.0%",
                        modifier = Modifier.weight(1f)
                    )
                    DetailMetricBox(
                        label = "NET",
                        value = if (selectedProcess.netBytes > 0) Formatters.formatBytesCompact(selectedProcess.netBytes) else "—",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Metadata
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (selectedProcess.versionName.isNotBlank()) {
                            SpecRow(strings.versionLabel, selectedProcess.versionName)
                        }
                        SpecRow(strings.uidLabel, "${selectedProcess.uid}")
                        if (selectedProcess.pid > 0) SpecRow(strings.pidLabel, "${selectedProcess.pid}")
                        SpecRow("Target SDK", "API ${selectedProcess.targetSdk}")
                    }
                }

                // Primary Actions: Force Stop & Freeze/Unfreeze
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onStopProcess(selectedProcess)
                            onSelectProcess(null)
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extra.danger.copy(alpha = 0.2f),
                            contentColor = extra.danger
                        )
                    ) {
                        Icon(Icons.Outlined.StopCircle, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.forceStop, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = { onToggleFreeze(selectedProcess) },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        enabled = true
                    ) {
                        Icon(
                            if (selectedProcess.isFrozen) Icons.Rounded.WbSunny else Icons.Outlined.AcUnit,
                            null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (selectedProcess.isFrozen) strings.unfreeze else strings.freeze,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }

                // Secondary Actions: Clear Cache, App Info, Launch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onClearCache(selectedProcess) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Outlined.CleaningServices, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.clearCache, fontSize = 12.sp, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            onOpenAppInfo(selectedProcess.packageName)
                            onSelectProcess(null)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Outlined.Info, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.appInfo, fontSize = 12.sp, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            onLaunchApp(selectedProcess.packageName)
                            onSelectProcess(null)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Outlined.OpenInNew, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.openApp, fontSize = 12.sp, maxLines = 1)
                    }
                }

                if (!isShizuku) {
                    Text(
                        text = strings.actionNeedsShizuku,
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.mutedText
                    )
                }
            }
        }
    }
}

@Composable
private fun ProcessRow(
    item: ProcessItem,
    iconLoader: (String) -> Drawable?,
    onRowClick: () -> Unit,
    onStopClick: () -> Unit
) {
    val strings = LocalStrings.current
    val extra = LocalExtraColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onRowClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIconImage(item.packageName, item.appName, iconLoader, size = 44.dp)
        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.appName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (item.isFrozen) extra.mutedText else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (item.isFrozen) {
                    Spacer(Modifier.width(6.dp))
                    PillBadge(strings.badgeFrozen, extra.downloadColor.copy(alpha = 0.16f), extra.downloadColor)
                } else if (item.isSystem) {
                    Spacer(Modifier.width(6.dp))
                    PillBadge(strings.badgeSystem, MaterialTheme.colorScheme.surfaceContainerHighest, extra.mutedText)
                }
            }
            Spacer(Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Storage,
                        contentDescription = null,
                        tint = extra.mutedText,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (item.ramBytes > 0L) Formatters.formatBytes(item.ramBytes) else "0 MB",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.mutedText
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.DeveloperBoard,
                        contentDescription = null,
                        tint = if (item.cpuPercent >= 5f) extra.warning else extra.mutedText,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = Formatters.formatPercent(item.cpuPercent),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (item.cpuPercent >= 5f) extra.warning else extra.mutedText
                    )
                }
                if (item.netBytes > 1024L * 100L) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.NetworkCheck,
                            contentDescription = null,
                            tint = extra.downloadColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = Formatters.formatBytesCompact(item.netBytes),
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.downloadColor
                        )
                    }
                }
            }
        }

        IconButton(onClick = onStopClick) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = strings.forceStop,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun DetailMetricBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = LocalExtraColors.current.mutedText
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
