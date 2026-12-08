package com.nopal.tunascreen.feature.machine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.nopal.tunascreen.ui.i18n.LocalStrings

internal enum class MachineCommand {
    MOVE,
    EXTRUDE,
    PREHEAT,
    LASER_POWER,
    AIR_ASSIST,
    WORK_ZERO,
    SPINDLE,
    COOLANT,
    FAN,
    SPEED_FACTOR,
    FLOW_FACTOR,
    Z_OFFSET,
    MACROS,
    CONSOLE,
    ENDSTOPS,
}

@Composable
internal fun MachineActionDialog(
    command: MachineCommand,
    viewModel: MachineViewModel,
    onDismiss: () -> Unit,
) {
    val strings = LocalStrings.current
    when (command) {
        MachineCommand.MOVE -> MoveDialog(viewModel, onDismiss)
        MachineCommand.EXTRUDE -> ExtrudeDialog(viewModel, onDismiss)
        MachineCommand.PREHEAT -> PreheatDialog(viewModel, onDismiss)
        MachineCommand.LASER_POWER -> PowerDialog(
            title = strings.dialogs.laserPower,
            label = strings.dialogs.laserPowerRange,
            initial = "500",
            safetyText = strings.dialogs.laserPowerWarn,
            onEnable = { viewModel.setLaserPower(true, it) },
            onDisable = { viewModel.setLaserPower(false, 0.0) },
            onDismiss = onDismiss,
        )
        MachineCommand.AIR_ASSIST -> ToggleDialog(
            title = strings.dialogs.airAssist,
            body = strings.dialogs.airAssistHint,
            onEnable = { viewModel.setAirAssist(true) },
            onDisable = { viewModel.setAirAssist(false) },
            onDismiss = onDismiss,
        )
        MachineCommand.WORK_ZERO -> ConfirmDialog(
            title = strings.dialogs.workZero,
            body = strings.dialogs.workZeroHint,
            confirmLabel = strings.dialogs.set,
            onConfirm = { viewModel.setWorkZero() },
            onDismiss = onDismiss,
        )
        MachineCommand.SPINDLE -> PowerDialog(
            title = strings.dialogs.cncSpindle,
            label = strings.dialogs.rpm,
            initial = "10000",
            safetyText = strings.dialogs.spindleWarn,
            onEnable = { viewModel.setSpindle(true, it) },
            onDisable = { viewModel.setSpindle(false, 0.0) },
            onDismiss = onDismiss,
        )
        MachineCommand.COOLANT -> ToggleDialog(
            title = strings.dialogs.coolant,
            body = strings.dialogs.coolantHint,
            onEnable = { viewModel.setCoolant(true) },
            onDisable = { viewModel.setCoolant(false) },
            onDismiss = onDismiss,
        )
        MachineCommand.FAN -> ValueDialog(
            title = strings.dialogs.layerFan,
            label = strings.dialogs.fanRange,
            initial = "100",
            range = 0.0..100.0,
            confirmLabel = strings.common.apply,
            onConfirm = viewModel::setFan,
            onDismiss = onDismiss,
        )
        MachineCommand.SPEED_FACTOR -> ValueDialog(
            title = strings.dialogs.printSpeed,
            label = strings.dialogs.factorRange,
            initial = "100",
            range = 10.0..300.0,
            confirmLabel = strings.common.apply,
            onConfirm = viewModel::setSpeedFactor,
            onDismiss = onDismiss,
        )
        MachineCommand.FLOW_FACTOR -> ValueDialog(
            title = strings.dialogs.materialFlow,
            label = strings.dialogs.factorRange,
            initial = "100",
            range = 10.0..300.0,
            confirmLabel = strings.common.apply,
            onConfirm = viewModel::setFlowFactor,
            onDismiss = onDismiss,
        )
        MachineCommand.Z_OFFSET -> ValueDialog(
            title = strings.dialogs.zOffset,
            label = strings.dialogs.zOffsetRange,
            initial = "0.00",
            range = -10.0..10.0,
            confirmLabel = strings.dialogs.moveZ,
            onConfirm = viewModel::setZOffset,
            onDismiss = onDismiss,
        )
        MachineCommand.MACROS -> MacrosDialog(viewModel, onDismiss)
        MachineCommand.CONSOLE -> ConsoleDialog(viewModel, onDismiss)
        MachineCommand.ENDSTOPS -> EndstopsDialog(viewModel, onDismiss)
    }
}

@Composable
private fun MoveDialog(viewModel: MachineViewModel, onDismiss: () -> Unit) {
    var axis by remember { mutableStateOf("X") }
    var distance by remember { mutableStateOf("10") }
    var feed by remember { mutableStateOf("1000") }
    val strings = LocalStrings.current
    val distanceValue = distance.toDoubleOrNull()
    val feedValue = feed.toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.dialogs.moveAxis) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("X", "Y", "Z").forEach {
                        FilterChip(selected = axis == it, onClick = { axis = it }, label = { Text(it) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("X", "Y", "Z").forEach { homeAxis ->
                        TextButton(onClick = { viewModel.home(homeAxis) }) {
                            Text(strings.dialogs.homeAxis(homeAxis))
                        }
                    }
                }
                NumberField(distance, { distance = it }, strings.dialogs.distanceMm)
                NumberField(feed, { feed = it }, strings.dialogs.speedMmMin)
            }
        },
        confirmButton = {
            Button(
                enabled = distanceValue != null && feedValue != null,
                onClick = {
                    viewModel.move(axis, distanceValue ?: return@Button, feedValue ?: return@Button)
                    onDismiss()
                },
            ) { Text(strings.dialogs.move) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.dialogs.cancel) } },
    )
}

@Composable
private fun ValueDialog(
    title: String,
    label: String,
    initial: String,
    range: ClosedFloatingPointRange<Double>,
    confirmLabel: String,
    onConfirm: (Double) -> Unit,
    onDismiss: () -> Unit,
) {
    var value by remember { mutableStateOf(initial) }
    val strings = LocalStrings.current
    val numeric = value.toDoubleOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { NumberField(value, { value = it }, label) },
        confirmButton = {
            Button(
                enabled = numeric != null && numeric in range,
                onClick = {
                    onConfirm(numeric ?: return@Button)
                    onDismiss()
                },
            ) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.dialogs.cancel) } },
    )
}

@Composable
private fun ConsoleDialog(viewModel: MachineViewModel, onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    val messages by viewModel.console.collectAsState()
    var command by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { viewModel.loadConsole() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.dialogs.gcodeConsole) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 240.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (messages.isEmpty()) Text(strings.dialogs.noMessages)
                    messages.takeLast(30).forEach { message ->
                        Text(message.message.ifBlank { message.type?.let { "($it)" } ?: strings.dialogs.event })
                    }
                }
                OutlinedTextField(
                    value = command,
                    onValueChange = { command = it },
                    label = { Text(strings.dialogs.command) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                enabled = command.isNotBlank(),
                onClick = {
                    viewModel.sendConsoleCommand(command.trim())
                    command = ""
                },
            ) { Text(strings.dialogs.send) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { viewModel.loadConsole() }) { Text(strings.dialogs.refresh) }
                TextButton(onClick = onDismiss) { Text(strings.dialogs.close) }
            }
        },
    )
}

@Composable
private fun ExtrudeDialog(viewModel: MachineViewModel, onDismiss: () -> Unit) {
    var distance by remember { mutableStateOf("10") }
    var feed by remember { mutableStateOf("300") }
    val strings = LocalStrings.current
    val distanceValue = distance.toDoubleOrNull()
    val feedValue = feed.toDoubleOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.dialogs.extrudeTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.dialogs.extrudeHint)
                NumberField(distance, { distance = it }, strings.dialogs.distanceMm)
                NumberField(feed, { feed = it }, strings.dialogs.speedMmMin)
            }
        },
        confirmButton = {
            Button(
                enabled = distanceValue != null && feedValue != null,
                onClick = {
                    viewModel.extrude(distanceValue ?: return@Button, feedValue ?: return@Button)
                    onDismiss()
                },
            ) { Text(strings.dialogs.extrudeRun) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.dialogs.cancel) } },
    )
}

@Composable
private fun PowerDialog(
    title: String,
    label: String,
    initial: String,
    safetyText: String,
    onEnable: (Double) -> Unit,
    onDisable: () -> Unit,
    onDismiss: () -> Unit,
) {
    var value by remember { mutableStateOf(initial) }
    val strings = LocalStrings.current
    val numeric = value.toDoubleOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(safetyText)
                NumberField(value, { value = it }, label)
            }
        },
        confirmButton = {
            Button(
                enabled = numeric != null,
                onClick = {
                    onEnable(numeric ?: return@Button)
                    onDismiss()
                },
            ) { Text(strings.dialogs.turnOn) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = {
                    onDisable()
                    onDismiss()
                }) { Text(strings.dialogs.turnOff) }
                TextButton(onClick = onDismiss) { Text(strings.dialogs.cancel) }
            }
        },
    )
}

@Composable
private fun ToggleDialog(
    title: String,
    body: String,
    onEnable: () -> Unit,
    onDisable: () -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = {
            Button(onClick = {
                onEnable()
                onDismiss()
            }) { Text(strings.dialogs.turnOn) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = {
                    onDisable()
                    onDismiss()
                }) { Text(strings.dialogs.turnOff) }
                TextButton(onClick = onDismiss) { Text(strings.dialogs.cancel) }
            }
        },
    )
}

@Composable
private fun ConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = {
            Button(onClick = {
                onConfirm()
                onDismiss()
            }) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.dialogs.cancel) } },
    )
}

@Composable
private fun NumberField(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}
