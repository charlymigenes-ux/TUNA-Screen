package com.nopal.tunascreen.feature.machine

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nopal.tunascreen.core.model.Machine
import com.nopal.tunascreen.core.model.MachineType
import com.nopal.tunascreen.feature.machine.components.NopalTopBar
import com.nopal.tunascreen.ui.theme.*
import com.nopal.tunascreen.ui.i18n.LocalStrings
import com.nopal.tunascreen.ui.i18n.machineTypeName

@Composable
fun AdvancedMachineScreen(
    machineId: String,
    onBack: () -> Unit,
    viewModel: MachineViewModel = hiltViewModel(),
) {
    val machine by viewModel.machine.collectAsState()
    val error by viewModel.actionError.collectAsState()
    val strings = LocalStrings.current
    val current = machine ?: return
    var command by remember { mutableStateOf<MachineCommand?>(null) }

    command?.let { selected ->
        MachineActionDialog(selected, viewModel) { command = null }
    }

    Scaffold(
        topBar = {
            NopalTopBar(
                machineName = current.name,
                machineSubtitle = "${machineTypeName(current.type, strings)} · ${strings.machine.advancedMode}",
                status = if (current.online) current.status.state else strings.common.offline,
                online = current.online,
                onListClick = onBack,
            )
        },
        containerColor = NopalBackground,
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(12.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            error?.let {
                Snackbar(action = { TextButton(onClick = viewModel::dismissError) { Text(strings.common.ok) } }) { Text(it) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdvancedPanel(strings.machine.telemetry, Modifier.weight(1f)) { Telemetry(current) }
                AdvancedPanel(strings.machine.fineControl, Modifier.weight(1.45f)) {
                    CommandGrid(current, viewModel) { command = it }
                }
                AdvancedPanel(strings.machine.system, Modifier.weight(1f)) {
                    SystemControls(current) { command = it }
                }
            }
            AdvancedPanel(strings.machine.currentJob, Modifier.fillMaxWidth()) {
                val job = current.status.job
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(job?.filename ?: strings.machine.noActiveJob, color = NopalTextPrimary, fontWeight = FontWeight.Bold)
                        Text("${strings.machine.stateLabel}${current.status.state}", color = NopalTextSecondary)
                    }
                    if (job != null) {
                        LinearProgressIndicator(
                            progress = { (job.percent ?: 0) / 100f },
                            color = NopalGreen,
                            trackColor = NopalSurfaceElevated,
                            modifier = Modifier.weight(1.5f).padding(horizontal = 16.dp),
                        )
                        Text("${job.percent ?: 0}%", color = NopalGreen, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdvancedPanel(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = NopalSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, NopalBorder),
        modifier = modifier,
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = NopalGreen, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun Telemetry(machine: Machine) {
    val strings = LocalStrings.current
    when (machine.type) {
        MachineType.PRINTER -> {
            Metric(strings.common.hotend, machine.status.hotend?.current?.let { "%.1f °C".format(it) } ?: "--")
            Metric(strings.common.bed, machine.status.bed?.current?.let { "%.1f °C".format(it) } ?: "--")
            Metric(strings.common.fan, machine.status.fanPercent?.let { "%.0f %%".format(it) } ?: "--")
            Metric(strings.common.speed, machine.status.speedFactor?.let { "%.0f %%".format(it) } ?: "--")
            Metric(strings.common.flow, machine.status.flowFactor?.let { "%.0f %%".format(it) } ?: "--")
            Metric(strings.machine.zOffsetLabel, machine.status.zOffset?.let { "%.3f mm".format(it) } ?: "--")
        }
        MachineType.LASER -> {
            Metric(strings.common.power, machine.status.laserPower?.let { "%.0f".format(it) } ?: "--")
            Metric(strings.common.feed, machine.status.feed?.let { "%.0f mm/min".format(it) } ?: "--")
            Metric(strings.machine.airAssistLabel, machine.status.airAssist?.let { if (it) strings.common.on else strings.common.off } ?: "--")
        }
        MachineType.CNC -> {
            Metric(strings.common.spindle, machine.status.spindleRpm?.let { "%.0f rpm".format(it) } ?: "--")
            Metric(strings.common.feed, machine.status.feed?.let { "%.0f mm/min".format(it) } ?: "--")
            Metric(strings.machine.coolantLabel, machine.status.coolant?.let { if (it) strings.common.on else strings.common.off } ?: "--")
        }
    }
    val pos = machine.status.position
    Metric(strings.machine.positionLabel, "X ${pos?.x ?: "--"}  Y ${pos?.y ?: "--"}  Z ${pos?.z ?: "--"}")
}

@Composable
private fun Metric(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = NopalTextSecondary)
        Text(value, color = NopalTextPrimary, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun CommandGrid(machine: Machine, viewModel: MachineViewModel, open: (MachineCommand) -> Unit) {
    val strings = LocalStrings.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        AdvancedButton(strings.machine.home, Icons.Default.Home, machine.supports("home"), { viewModel.home() }, Modifier.weight(1f))
        AdvancedButton(strings.machine.move, Icons.Default.OpenWith, machine.supports("move"), { open(MachineCommand.MOVE) }, Modifier.weight(1f))
        when (machine.type) {
            MachineType.PRINTER -> AdvancedButton(strings.machine.extrude, Icons.Default.ArrowDownward, machine.supports("extrude"), { open(MachineCommand.EXTRUDE) }, Modifier.weight(1f))
            MachineType.LASER -> AdvancedButton(strings.machine.laserControl, Icons.Default.LightMode, machine.supports("set_laser_power"), { open(MachineCommand.LASER_POWER) }, Modifier.weight(1f))
            MachineType.CNC -> AdvancedButton(strings.machine.spindleControl, Icons.Default.PrecisionManufacturing, machine.supports("set_spindle"), { open(MachineCommand.SPINDLE) }, Modifier.weight(1f))
        }
    }
    if (machine.type == MachineType.PRINTER) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AdvancedButton(strings.machine.fanControl, Icons.Default.Air, machine.supports("set_fan"), { open(MachineCommand.FAN) }, Modifier.weight(1f))
            AdvancedButton(strings.machine.speedControl, Icons.Default.Speed, machine.supports("set_speed_factor"), { open(MachineCommand.SPEED_FACTOR) }, Modifier.weight(1f))
            AdvancedButton(strings.machine.flowControl, Icons.Default.WaterDrop, machine.supports("set_flow_factor"), { open(MachineCommand.FLOW_FACTOR) }, Modifier.weight(1f))
            AdvancedButton(strings.machine.zOffsetControl, Icons.Default.Height, machine.supports("set_z_offset"), { open(MachineCommand.Z_OFFSET) }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun SystemControls(machine: Machine, open: (MachineCommand) -> Unit) {
    val strings = LocalStrings.current
    if (machine.supports("run_macro")) AdvancedWideButton(strings.machine.klipperMacros, Icons.Default.Bolt) { open(MachineCommand.MACROS) }
    if (machine.supports("send_console_command")) AdvancedWideButton(strings.machine.gcodeConsole, Icons.Default.Terminal) { open(MachineCommand.CONSOLE) }
    if (machine.supports("set_air_assist")) AdvancedWideButton(strings.machine.airAssistAction, Icons.Default.Air) { open(MachineCommand.AIR_ASSIST) }
    if (machine.supports("set_work_zero")) AdvancedWideButton(strings.machine.workZeroAction, Icons.Default.MyLocation) { open(MachineCommand.WORK_ZERO) }
    if (machine.supports("set_coolant")) AdvancedWideButton(strings.machine.coolantAction, Icons.Default.WaterDrop) { open(MachineCommand.COOLANT) }
    if (machine.capabilities.any { it.name == "SPOOL" }) Metric(strings.machine.material, strings.machine.spoolmanLinked)
    if (machine.capabilities.any { it.name == "CAMERA" }) Metric(strings.machine.camera, machine.status.camera?.name ?: strings.machine.available)
}

@Composable
private fun AdvancedButton(label: String, icon: ImageVector, enabled: Boolean, onClick: () -> Unit, modifier: Modifier) {
    OutlinedButton(onClick = onClick, enabled = enabled, modifier = modifier.heightIn(min = 56.dp), contentPadding = PaddingValues(6.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, modifier = Modifier.size(20.dp))
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun AdvancedWideButton(label: String, icon: ImageVector, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Icon(icon, null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label)
    }
}

private fun MachineType.advancedName() = when (this) {
    MachineType.PRINTER -> "Impresora 3D"
    MachineType.LASER -> "Láser"
    MachineType.CNC -> "CNC"
}
