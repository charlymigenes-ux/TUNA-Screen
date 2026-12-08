package com.nopal.tunascreen.feature.machine.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nopal.tunascreen.core.model.Machine
import com.nopal.tunascreen.core.model.MachineType
import com.nopal.tunascreen.feature.machine.MachineCommand
import com.nopal.tunascreen.feature.machine.MachineViewModel
import com.nopal.tunascreen.ui.theme.NopalGreen
import com.nopal.tunascreen.ui.theme.NopalSurfaceElevated
import com.nopal.tunascreen.ui.theme.NopalTextPrimary
import com.nopal.tunascreen.ui.theme.NopalTextSecondary
import com.nopal.tunascreen.ui.theme.NopalWarning
import com.nopal.tunascreen.ui.i18n.LocalStrings
import kotlin.math.roundToInt

private val JOG_STEPS = listOf(0.1, 1.0, 10.0, 50.0)

// mm/min. El jog del láser y la CNC usa el modo de jog en tiempo real de GRBL
// ($J=): se puede soltar en cualquier momento y no deja nada en cola.
private val JOG_FEEDS = listOf(500.0, 1500.0, 3000.0, 6000.0)
private const val CNC_Z_MAX_FEED = 300.0

/**
 * Tablero horizontal de láser y CNC: barra de estado, menú lateral y tres
 * columnas -- trabajo y acciones / movimiento (jog) / posición y estado --.
 * Igual que el de impresora, solo muestra lo que `machine.actions` declara: la
 * potencia del láser y el husillo son de admin (ADR-006) y no se ofrecen aquí.
 */
@Composable
internal fun LaserLandscapeDashboard(
    machine: Machine,
    viewModel: MachineViewModel,
    isJobActive: Boolean,
    error: String?,
    onDismissError: () -> Unit,
    onBack: () -> Unit,
    onCancelRequest: () -> Unit,
    onCommand: (MachineCommand) -> Unit,
    modifier: Modifier = Modifier,
) {
    val host by viewModel.serverHost.collectAsState()
    val connection by viewModel.connection.collectAsState()

    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(ColumnGap)) {
        PrinterStatusBar(machine, host, connection, null)
        error?.let { ErrorStrip(it, onDismissError) }
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(ColumnGap),
        ) {
            SideNav(machine, onBack, onCommand)
            ScrollColumn(Modifier.weight(1.15f)) {
                LaserJobPanel(machine)
                LaserQuickActions(machine, viewModel, isJobActive, onCancelRequest, onCommand)
            }
            ScrollColumn(Modifier.weight(1.1f)) {
                LaserJogPanel(machine, viewModel)
            }
            ScrollColumn(Modifier.weight(0.85f)) {
                ReadoutsPanel(machine)
            }
        }
    }
}

@Composable
private fun LaserJobPanel(machine: Machine) {
    val strings = LocalStrings.current
    val look = statusLook(machine)
    val job = machine.status.job
    val percent = (job?.percent ?: 0).coerceIn(0, 100)
    Panel(strings.machine.jobPanelTitle) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(look.icon, null, tint = look.color, modifier = Modifier.size(30.dp))
            Column(modifier = Modifier.padding(start = 10.dp)) {
                Text(look.label, color = look.color, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (look.hint.isNotEmpty()) {
                    Text(look.hint, color = NopalTextSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Text(
            job?.filename ?: strings.machine.noActiveJob,
            color = NopalTextPrimary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            LinearProgressIndicator(
                progress = { percent / 100f },
                modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape),
                color = NopalGreen,
                trackColor = NopalSurfaceElevated,
            )
            Text(
                "$percent%",
                color = NopalGreen,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        Surface(color = NopalSurfaceElevated, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TimeBlock(strings.machine.elapsedUpper, job?.elapsedS)
                TimeBlock(strings.machine.remainingUpper, job?.remainingS)
            }
        }
    }
}

@Composable
private fun LaserQuickActions(
    machine: Machine,
    viewModel: MachineViewModel,
    isJobActive: Boolean,
    onCancelRequest: () -> Unit,
    onCommand: (MachineCommand) -> Unit,
) {
    val strings = LocalStrings.current
    val paused = machine.status.state == "paused"
    val airOn = machine.status.airAssist == true
    val coolantOn = machine.status.coolant == true
    Panel(strings.machine.actionsTitle) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ActionTile(
                label = if (paused) strings.machine.resume else strings.machine.pause,
                icon = if (paused) Icons.Default.PlayArrow else Icons.Default.Pause,
                tint = PauseNeon,
                enabled = isJobActive && machine.supports(if (paused) "resume" else "pause"),
                modifier = Modifier.weight(1f),
            ) { if (paused) viewModel.resume() else viewModel.pause() }
            ActionTile(
                label = strings.machine.cancel,
                icon = Icons.Default.Stop,
                tint = CancelNeon,
                enabled = isJobActive && machine.supports("cancel"),
                modifier = Modifier.weight(1f),
                onClick = onCancelRequest,
            )
            if (machine.actions.contains("set_air_assist")) {
                ActionTile(
                    label = "${strings.machine.airShort}: ${if (airOn) strings.common.on else strings.common.off}",
                    icon = Icons.Default.Air,
                    tint = if (airOn) HeatNeon else CoolColor,
                    enabled = machine.online,
                    modifier = Modifier.weight(1f),
                ) { viewModel.setAirAssist(!airOn) }
            }
            if (machine.actions.contains("set_coolant")) {
                ActionTile(
                    label = "${strings.machine.coolantShort}: ${if (coolantOn) strings.common.on else strings.common.off}",
                    icon = Icons.Default.WaterDrop,
                    tint = if (coolantOn) HeatNeon else CoolColor,
                    enabled = machine.online,
                    modifier = Modifier.weight(1f),
                ) { viewModel.setCoolant(!coolantOn) }
            }
            if (machine.actions.contains("set_work_zero")) {
                ActionTile(
                    label = strings.machine.workZero,
                    icon = Icons.Default.MyLocation,
                    tint = HomeColor,
                    enabled = machine.online,
                    modifier = Modifier.weight(1f),
                ) { onCommand(MachineCommand.WORK_ZERO) }
            }
        }
    }
}

@Composable
private fun LaserJogPanel(machine: Machine, viewModel: MachineViewModel) {
    if (!machine.actions.contains("move") && !machine.actions.contains("home")) return
    val strings = LocalStrings.current
    val isCnc = machine.type == MachineType.CNC
    var step by remember { mutableStateOf(10.0) }
    var feed by remember { mutableStateOf(if (isCnc) 1000.0 else 3000.0) }
    // GRBL no acepta jog en pleno trabajo ni en pausa (feed hold).
    val busy = machine.status.state in PRINTING_STATES || machine.status.state == "paused"
    val canMove = machine.supports("move") && !busy
    val canHome = machine.supports("home") && !busy
    val zFeed = minOf(feed, CNC_Z_MAX_FEED)

    Panel(strings.machine.movementTitle) {
        Text(strings.machine.distanceLabel, color = NopalTextSecondary, style = MaterialTheme.typography.labelSmall)
        StepChips(JOG_STEPS, step) { step = it }
        Text(strings.machine.jogSpeedLabel, color = NopalTextSecondary, style = MaterialTheme.typography.labelSmall)
        StepChips(JOG_FEEDS, feed, unit = "") { feed = it }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                JogButton(Icons.Default.KeyboardArrowUp, strings.machine.jogYPositive, canMove) { viewModel.move("Y", step, feed) }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    JogButton(Icons.Default.KeyboardArrowLeft, strings.machine.jogXNegative, canMove) { viewModel.move("X", -step, feed) }
                    JogButton(Icons.Default.Home, strings.common.home, canHome) { viewModel.home() }
                    JogButton(Icons.Default.KeyboardArrowRight, strings.machine.jogXPositive, canMove) { viewModel.move("X", step, feed) }
                }
                JogButton(Icons.Default.KeyboardArrowDown, strings.machine.jogYNegative, canMove) { viewModel.move("Y", -step, feed) }
            }
            if (isCnc) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    JogLabelButton("Z+", canMove) { viewModel.move("Z", step, zFeed) }
                    JogLabelButton("Z−", canMove) { viewModel.move("Z", -step, zFeed) }
                }
            }
        }
        if (machine.actions.contains("home")) {
            // GRBL hace home de todos los ejes a la vez ($H); no hay home por eje.
            OutlinedButton(
                onClick = { viewModel.home() },
                enabled = canHome,
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier.fillMaxWidth().height(34.dp),
            ) {
                Icon(Icons.Default.Home, null, modifier = Modifier.size(16.dp))
                Text(" ${strings.machine.homeAllAxes}", fontSize = 11.sp)
            }
        }
        if (busy) {
            Text(
                strings.machine.busyCannotMove,
                color = NopalWarning,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun ReadoutsPanel(machine: Machine) {
    val strings = LocalStrings.current
    val position = machine.status.position
    val isCnc = machine.type == MachineType.CNC
    Panel(strings.machine.position) {
        listOf(
            "X" to position?.x,
            "Y" to position?.y,
            "Z" to position?.z,
        ).filter { (axis, _) -> axis != "Z" || isCnc || position?.z != null }.forEach { (axis, value) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(axis, color = NopalTextSecondary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    value?.let { "%.2f mm".format(it) } ?: "-- mm",
                    color = NopalTextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        MetricLine(strings.machine.feed, machine.status.feed?.let { "${it.roundToInt()} mm/min" })
        if (isCnc) {
            MetricLine(strings.machine.spindle, machine.status.spindleRpm?.let { "${it.roundToInt()} rpm" })
        } else {
            MetricLine(strings.machine.power, machine.status.laserPower?.let { "S${it.roundToInt()}" })
        }
    }
}
