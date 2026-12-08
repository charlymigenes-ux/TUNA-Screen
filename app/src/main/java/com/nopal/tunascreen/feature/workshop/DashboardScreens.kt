package com.nopal.tunascreen.feature.workshop

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import com.nopal.tunascreen.core.notifications.AlertEvent
import com.nopal.tunascreen.core.notifications.NotificationPrefs
import com.nopal.tunascreen.ui.theme.NopalWarning
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.window.Dialog
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nopal.tunascreen.core.model.Capability
import com.nopal.tunascreen.core.model.Machine
import com.nopal.tunascreen.core.model.MachineType
import com.nopal.tunascreen.feature.workshop.components.CameraStreamView
import com.nopal.tunascreen.feature.workshop.components.MachineListCard
import com.nopal.tunascreen.feature.workshop.components.WorkshopBottomNav
import com.nopal.tunascreen.feature.workshop.components.WorkshopTopBar
import com.nopal.tunascreen.ui.theme.NopalBackground
import com.nopal.tunascreen.ui.theme.NopalDanger
import com.nopal.tunascreen.ui.theme.NopalGreen
import com.nopal.tunascreen.ui.theme.NopalSurface
import com.nopal.tunascreen.ui.theme.NopalTextPrimary
import com.nopal.tunascreen.ui.theme.NopalTextSecondary
import com.nopal.tunascreen.ui.theme.TunaThemeMode
import com.nopal.tunascreen.ui.theme.DisplayModeOverride
import com.nopal.tunascreen.ui.theme.LocalDisplayProfile
import com.nopal.tunascreen.ui.i18n.AppLanguage
import com.nopal.tunascreen.ui.i18n.LocalStrings
import com.nopal.tunascreen.ui.i18n.connectionStateLabel
import com.nopal.tunascreen.ui.i18n.machineTypeName

@Composable
fun MachinesScreen(
    onMachineSelected: (String) -> Unit,
    onNavigate: (String) -> Unit,
    viewModel: WorkshopViewModel = hiltViewModel(),
) {
    val machines by viewModel.machines.collectAsState()
    val connection by viewModel.connectionState.collectAsState()
    val strings = LocalStrings.current
    var filter by remember { mutableStateOf<MachineType?>(null) }
    val visibleMachines = remember(machines, filter) {
        filter?.let { type -> machines.filter { it.type == type } } ?: machines
    }

    DashboardScaffold(
        title = strings.machines.title,
        selectedTab = "machines",
        connectionStatus = connectionStateLabel(connection, strings),
        onNavigate = onNavigate,
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MachineFilterChip(strings.machines.all, filter == null) { filter = null }
                MachineFilterChip(strings.machines.printers, filter == MachineType.PRINTER) { filter = MachineType.PRINTER }
                MachineFilterChip(strings.machines.laser, filter == MachineType.LASER) { filter = MachineType.LASER }
                MachineFilterChip(strings.machines.cnc, filter == MachineType.CNC) { filter = MachineType.CNC }
            }

            if (visibleMachines.isEmpty()) {
                EmptyDashboardState(
                    title = strings.machines.emptyCategory,
                    detail = strings.machines.emptyCategoryDetail,
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(visibleMachines, key = { it.id }) { machine ->
                        MachineListCard(
                            name = machine.name,
                            type = machineTypeName(machine.type, strings),
                            status = if (machine.online) machine.status.state else strings.common.offline.lowercase(),
                            percent = machine.status.job?.percent,
                            online = machine.online,
                            onClick = { onMachineSelected(machine.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CamerasScreen(
    onNavigate: (String) -> Unit,
    viewModel: WorkshopViewModel = hiltViewModel(),
) {
    val machines by viewModel.machines.collectAsState()
    val connection by viewModel.connectionState.collectAsState()
    val session by viewModel.session.collectAsState()
    val strings = LocalStrings.current
    val cameraMachines = remember(machines) { machines.filter { it.has(Capability.CAMERA) } }

    DashboardScaffold(
        title = strings.cameras.title,
        selectedTab = "cameras",
        connectionStatus = connectionStateLabel(connection, strings),
        onNavigate = onNavigate,
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                color = NopalSurface,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = strings.cameras.info,
                    color = NopalTextSecondary,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            if (cameraMachines.isEmpty()) {
                EmptyDashboardState(
                    title = strings.cameras.empty,
                    detail = strings.cameras.emptyDetail,
                )
            } else {
                var expandedCamera by remember { mutableStateOf<Machine?>(null) }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(cameraMachines, key = { it.id }) { machine ->
                        Surface(
                            onClick = { expandedCamera = machine },
                            color = NopalSurface,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column {
                                CameraStreamView(
                                    streamUrl = machine.status.camera?.streamUrl,
                                    baseUrl = session.baseUrl,
                                    token = session.token,
                                    modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)
                                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)),
                                )
                                Text(
                                    text = machine.status.camera?.name ?: machine.name,
                                    color = NopalTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = 8.dp, top = 8.dp, end = 8.dp),
                                )
                                Text(
                                    machine.name,
                                    color = NopalTextSecondary,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = 8.dp, top = 2.dp, bottom = 8.dp, end = 8.dp),
                                )
                            }
                        }
                    }
                }

                expandedCamera?.let { machine ->
                    Dialog(onDismissRequest = { expandedCamera = null }) {
                        Surface(
                            color = NopalSurface,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.8f),
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = machine.status.camera?.name ?: machine.name,
                                        color = NopalTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f).padding(start = 8.dp),
                                    )
                                    IconButton(onClick = { expandedCamera = null }) {
                                        Icon(Icons.Default.Close, contentDescription = strings.cameras.close)
                                    }
                                }
                                CameraStreamView(
                                    streamUrl = machine.status.camera?.streamUrl,
                                    baseUrl = session.baseUrl,
                                    token = session.token,
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class SettingsTab { CONNECTION, APPEARANCE, SCREEN, LANGUAGE, NOTIFICATIONS }

@Composable
private fun SettingsTab.title(): String {
    val s = LocalStrings.current.settings
    return when (this) {
        SettingsTab.CONNECTION -> s.tabConnection
        SettingsTab.APPEARANCE -> s.tabAppearance
        SettingsTab.SCREEN -> s.tabScreen
        SettingsTab.LANGUAGE -> s.tabLanguage
        SettingsTab.NOTIFICATIONS -> s.tabNotifications
    }
}

@Composable
fun SettingsScreen(
    onNavigate: (String) -> Unit,
    onPairingRemoved: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val session by viewModel.session.collectAsState()
    val connection by viewModel.connectionState.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val displayMode by viewModel.displayMode.collectAsState()
    val notificationPrefs by viewModel.notificationPrefs.collectAsState()
    val language by viewModel.language.collectAsState()
    val detectedProfile = LocalDisplayProfile.current
    val strings = LocalStrings.current
    var confirmForget by remember { mutableStateOf(false) }
    var tab by rememberSaveable { mutableStateOf(SettingsTab.CONNECTION) }

    DashboardScaffold(
        title = strings.settings.title,
        selectedTab = "settings",
        connectionStatus = connectionStateLabel(connection, strings),
        onNavigate = onNavigate,
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            ScrollableTabRow(
                selectedTabIndex = tab.ordinal,
                containerColor = NopalBackground,
                contentColor = NopalGreen,
                edgePadding = 8.dp,
            ) {
                SettingsTab.entries.forEach { option ->
                    Tab(
                        selected = tab == option,
                        onClick = { tab = option },
                        text = {
                            Text(
                                option.title(),
                                fontWeight = FontWeight.Bold,
                                color = if (tab == option) NopalGreen else NopalTextSecondary,
                            )
                        },
                    )
                }
            }
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (tab) {
                    SettingsTab.CONNECTION -> {
                        SettingsCard {
                            SettingRow(strings.settings.state, connectionStateLabel(connection, strings))
                            SettingRow(strings.settings.server, session.baseUrl ?: strings.settings.notConfigured)
                            SettingRow(strings.settings.device, session.deviceId?.takeIf { it.isNotBlank() } ?: strings.settings.noIdentifier)
                        }
                        OutlinedButton(
                            onClick = { confirmForget = true },
                            enabled = session.isPaired,
                        ) {
                            androidx.compose.material3.Icon(Icons.Default.LinkOff, null, tint = NopalDanger)
                            Text(strings.settings.unlink, color = NopalDanger, modifier = Modifier.padding(start = 8.dp))
                        }
                    }

                    SettingsTab.APPEARANCE -> SettingsCard {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(TunaThemeMode.entries) { option ->
                                FilterChip(
                                    selected = themeMode == option,
                                    onClick = { viewModel.setThemeMode(option) },
                                    label = { Text(option.displayName) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = NopalSurface,
                                        labelColor = NopalTextSecondary,
                                        selectedContainerColor = NopalGreen.copy(alpha = 0.18f),
                                        selectedLabelColor = NopalTextPrimary,
                                    ),
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier.size(12.dp)
                                                .clip(CircleShape)
                                                .background(option.previewColor),
                                        )
                                    },
                                )
                            }
                        }
                    }

                    SettingsTab.SCREEN -> SettingsCard {
                        Text(
                            text = strings.settings.detected + detectedProfile.profile.name.replace('_', ' ') +
                                detectedProfile.estimatedDiagonalInches?.let { " · %.1f″".format(it) }.orEmpty(),
                            color = NopalTextSecondary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(DisplayModeOverride.entries) { option ->
                                FilterChip(
                                    selected = displayMode == option,
                                    onClick = { viewModel.setDisplayMode(option) },
                                    label = { Text(option.displayName) },
                                )
                            }
                        }
                    }

                    SettingsTab.LANGUAGE -> SettingsCard {
                        Text(
                            text = strings.settings.language,
                            color = NopalGreen,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(AppLanguage.entries) { option ->
                                FilterChip(
                                    selected = language == option,
                                    onClick = { viewModel.setLanguage(option) },
                                    label = { Text(option.displayName) },
                                )
                            }
                        }
                    }

                    SettingsTab.NOTIFICATIONS -> NotificationsTab(notificationPrefs, viewModel)
                }
            }
        }
    }

    if (confirmForget) {
        AlertDialog(
            onDismissRequest = { confirmForget = false },
            title = { Text(strings.settings.unlinkQuestion) },
            text = { Text(strings.settings.unlinkBody) },
            confirmButton = {
                Button(
                    onClick = {
                        confirmForget = false
                        viewModel.forgetPairing(onPairingRemoved)
                    },
                ) { Text(strings.settings.unlinkConfirm) }
            },
            dismissButton = {
                TextButton(onClick = { confirmForget = false }) { Text(strings.common.cancel) }
            },
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = NopalSurface,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

@Composable
private fun NotificationsTab(prefs: NotificationPrefs, viewModel: SettingsViewModel) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    var permissionGranted by remember { mutableStateOf(viewModel.hasNotificationPermission()) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionGranted = granted
    }

    if (!permissionGranted) {
        SettingsCard {
            Text(
                strings.settings.permissionNeeded,
                color = NopalWarning,
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
            ) { Text(strings.settings.allowNotifications) }
        }
    }

    SettingsCard {
        CheckRow(
            title = strings.settings.enableNotifications,
            detail = strings.settings.enableNotificationsDetail,
            checked = prefs.enabled,
            onCheckedChange = viewModel::setNotificationsEnabled,
        )
    }

    Text(strings.settings.howNotify, color = NopalGreen, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    SettingsCard {
        CheckRow(strings.settings.visual, strings.settings.visualDetail, prefs.visual, viewModel::setVisual, enabled = prefs.enabled)
        CheckRow(strings.settings.sound, strings.settings.soundDetail, prefs.sound, viewModel::setSound, enabled = prefs.enabled)
        CheckRow(strings.settings.vibrate, strings.settings.vibrateDetail, prefs.vibrate, viewModel::setVibrate, enabled = prefs.enabled)
    }

    Text(strings.settings.notifyWhen, color = NopalGreen, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    SettingsCard {
        AlertEvent.entries.forEach { event ->
            val (title, detail) = alertEventLabel(event)
            CheckRow(
                title = title,
                detail = detail,
                checked = event in prefs.events,
                onCheckedChange = { viewModel.setEvent(event, it) },
                enabled = prefs.enabled,
            )
        }
    }

    OutlinedButton(onClick = { viewModel.sendTestNotification() }, enabled = prefs.enabled) {
        Text(strings.settings.sendTest)
    }
    Text(
        strings.settings.notifyFooter,
        color = NopalTextSecondary,
        style = MaterialTheme.typography.bodySmall,
    )
}

@Composable
private fun alertEventLabel(event: AlertEvent): Pair<String, String> {
    val n = LocalStrings.current.notifications
    return when (event) {
        AlertEvent.HEATING_READY -> n.eventHeatingTitle to n.eventHeatingDetail
        AlertEvent.COOLED_DOWN -> n.eventCooledTitle to n.eventCooledDetail
        AlertEvent.HOME_DONE -> n.eventHomeTitle to n.eventHomeDetail
        AlertEvent.JOB_FINISHED -> n.eventJobDoneTitle to n.eventJobDoneDetail
        AlertEvent.JOB_PAUSED -> n.eventJobPausedTitle to n.eventJobPausedDetail
        AlertEvent.JOB_ERROR -> n.eventErrorTitle to n.eventErrorDetail
        AlertEvent.MACHINE_OFFLINE -> n.eventOfflineTitle to n.eventOfflineDetail
    }
}

@Composable
private fun CheckRow(
    title: String,
    detail: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = CheckboxDefaults.colors(checkedColor = NopalGreen),
        )
        Column(modifier = Modifier.padding(start = 8.dp)) {
            Text(title, color = if (enabled) NopalTextPrimary else NopalTextSecondary, fontWeight = FontWeight.Medium)
            Text(detail, color = NopalTextSecondary, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
internal fun DashboardScaffold(
    title: String,
    selectedTab: String,
    connectionStatus: String,
    onNavigate: (String) -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = {
            WorkshopTopBar(
                title = title,
                connectionStatus = connectionStatus,
                onSettingsClick = if (selectedTab == "settings") null else ({ onNavigate("settings") }),
            )
        },
        bottomBar = {
            WorkshopBottomNav(selectedTab = selectedTab, onTabSelected = onNavigate)
        },
        containerColor = NopalBackground,
        content = content,
    )
}

@Composable
private fun MachineFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
    )
}

@Composable
internal fun EmptyDashboardState(title: String, detail: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, color = NopalTextPrimary, style = MaterialTheme.typography.titleMedium)
            Text(detail, color = NopalTextSecondary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun SettingRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = NopalTextSecondary)
        Text(value, color = NopalTextPrimary, fontWeight = FontWeight.Medium)
    }
}
