package com.nopal.tunascreen.feature.machine.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HotTub
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardDoubleArrowDown
import androidx.compose.material.icons.filled.KeyboardDoubleArrowUp
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nopal.tunascreen.core.model.Capability
import com.nopal.tunascreen.core.model.Machine
import com.nopal.tunascreen.core.model.HomePhase
import com.nopal.tunascreen.core.model.TempPair
import com.nopal.tunascreen.core.model.ThermalPhase
import com.nopal.tunascreen.core.model.thermalPhaseOf
import com.nopal.tunascreen.core.repository.ConnectionState
import com.nopal.tunascreen.feature.machine.MachineCommand
import com.nopal.tunascreen.feature.machine.MachineViewModel
import com.nopal.tunascreen.ui.theme.NopalBorder
import com.nopal.tunascreen.ui.theme.NopalChrome
import com.nopal.tunascreen.ui.theme.NopalDanger
import com.nopal.tunascreen.ui.theme.NopalGreen
import com.nopal.tunascreen.ui.theme.NopalSurface
import com.nopal.tunascreen.ui.theme.NopalSurfaceElevated
import com.nopal.tunascreen.ui.theme.NopalTextPrimary
import com.nopal.tunascreen.ui.theme.NopalTextSecondary
import com.nopal.tunascreen.ui.theme.NopalWarning
import com.nopal.tunascreen.ui.i18n.AppStrings
import com.nopal.tunascreen.ui.i18n.LocalStrings
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

internal val PRINTING_STATES = setOf("printing", "running", "working")

// Klipper rechaza extruir por debajo de min_extrude_temp (170 °C por defecto);
// solo sirve para avisar antes de mandar la orden, el firmware decide.
private const val MIN_EXTRUDE_TEMP_C = 170.0

private const val HOTEND_MAX_C = 300.0
private const val BED_MAX_C = 120.0
private const val XY_FEED = 1500.0
private const val Z_FEED = 600.0
private const val EXTRUDE_FEED = 300.0
private const val CONSOLE_REFRESH_MS = 5_000L

// Tonos de estado: caliente (naranja), enfriando (azul), listo (verde).
internal val HeatColor = Color(0xFFFF8A3D)
internal val CoolColor = Color(0xFF27BDEB)
internal val PauseNeon = Color(0xFFFFB020)
internal val CancelNeon = Color(0xFFFF4D5E)
internal val HeatNeon = Color(0xFF3DDC84)
internal val HomeColor = Color(0xFFB794F6)

internal val PanelGap = 6.dp
internal val ColumnGap = 8.dp

/**
 * Tablero horizontal de impresora (5″ a PC): barra de estado arriba, menú
 * lateral y tres columnas -- estado y trabajo / temperaturas, extrusión y
 * ventilador / movimiento y consola --, todo en una pantalla sin diálogos para
 * lo de uso frecuente. Solo se muestra lo que `machine.actions` declara; lo que
 * NOPAL no reporta (capa, miniatura, ventiladores del hotend y de la cámara,
 * clima) no se simula.
 */
@Composable
internal fun PrinterLandscapeDashboard(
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
    val printing = machine.status.state in PRINTING_STATES
    val host by viewModel.serverHost.collectAsState()
    val connection by viewModel.connection.collectAsState()
    val homePhase by viewModel.homePhase.collectAsState()

    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(ColumnGap)) {
        PrinterStatusBar(machine, host, connection, homePhase)
        error?.let { ErrorStrip(it, onDismissError) }
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(ColumnGap),
        ) {
            SideNav(machine, onBack, onCommand)
            ScrollColumn(Modifier.weight(1.15f)) {
                JobPanel(machine)
                QuickActions(machine, viewModel, isJobActive, onCancelRequest, onCommand)
            }
            ScrollColumn(Modifier.weight(1f)) {
                TemperaturesPanel(machine, viewModel)
                ExtrusionPanel(machine, viewModel, printing)
                FanPanel(machine, viewModel)
            }
            ScrollColumn(Modifier.weight(1f)) {
                val hasMovement = machine.actions.contains("move") || machine.actions.contains("home")
                val hasConsole = machine.actions.contains("send_console_command")
                // Movimiento y consola comparten el espacio: se abre uno y el otro
                // se contrae a su encabezado, con transición.
                var open by remember { mutableStateOf(RightSection.MOVEMENT) }
                MovementPanel(
                    machine, viewModel, printing,
                    expanded = open == RightSection.MOVEMENT || !hasConsole,
                    onHeaderClick = if (hasConsole) ({ open = RightSection.MOVEMENT }) else null,
                )
                ConsolePanel(
                    machine, viewModel,
                    expanded = open == RightSection.CONSOLE || !hasMovement,
                    onHeaderClick = if (hasMovement) ({ open = RightSection.CONSOLE }) else null,
                )
            }
        }
    }
}

private enum class RightSection { MOVEMENT, CONSOLE }

@Composable
internal fun ScrollColumn(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier.fillMaxHeight().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(ColumnGap),
        content = content,
    )
}

// ── Estado térmico ──

@Composable
private fun phaseColor(phase: ThermalPhase): Color = when (phase) {
    ThermalPhase.HEATING -> HeatColor
    ThermalPhase.COOLING -> CoolColor
    ThermalPhase.READY -> NopalGreen
    ThermalPhase.IDLE -> NopalTextSecondary
}

private data class ThermalSummary(val phase: ThermalPhase, val text: String)

private fun thermalSummary(machine: Machine, strings: AppStrings): ThermalSummary? {
    val heaters = listOf(strings.common.extruder to machine.status.hotend, strings.common.bed to machine.status.bed)
        .map { (name, temp) -> Triple(name, temp, thermalPhaseOf(temp)) }

    fun detail(phase: ThermalPhase): String =
        heaters.filter { it.third == phase }.joinToString(" · ") { (name, temp, _) ->
            val current = temp?.current?.roundToInt()
            val target = temp?.target?.takeIf { it > 0 }?.roundToInt()
            if (target != null) "$name $current→$target°C" else "$name $current°C"
        }

    return when {
        heaters.any { it.third == ThermalPhase.HEATING } ->
            ThermalSummary(ThermalPhase.HEATING, "${strings.workshop.heating} · ${detail(ThermalPhase.HEATING)}")
        heaters.any { it.third == ThermalPhase.COOLING } ->
            ThermalSummary(ThermalPhase.COOLING, "${strings.workshop.cooling} · ${detail(ThermalPhase.COOLING)}")
        heaters.any { it.third == ThermalPhase.READY } ->
            ThermalSummary(ThermalPhase.READY, strings.workshop.tempReady)
        else -> null
    }
}

private data class ChipData(val text: String, val color: Color, val icon: ImageVector, val pulse: Boolean)

@Composable
private fun chipFor(machine: Machine, homePhase: HomePhase?): ChipData? {
    val strings = LocalStrings.current
    when (homePhase) {
        HomePhase.HOMING -> return ChipData(strings.machine.homing, HomeColor, Icons.Default.Home, true)
        HomePhase.DONE -> return ChipData(strings.machine.homeDone, NopalGreen, Icons.Default.CheckCircle, false)
        null -> Unit
    }
    val summary = thermalSummary(machine, strings) ?: return null
    return ChipData(
        summary.text,
        phaseColor(summary.phase),
        when (summary.phase) {
            ThermalPhase.HEATING -> Icons.Default.LocalFireDepartment
            ThermalPhase.COOLING -> Icons.Default.AcUnit
            else -> Icons.Default.CheckCircle
        },
        summary.phase == ThermalPhase.HEATING || summary.phase == ThermalPhase.COOLING,
    )
}

@Composable
private fun StatusChip(machine: Machine, homePhase: HomePhase?) {
    val chip = chipFor(machine, homePhase) ?: return
    val pulse by rememberInfiniteTransition(label = "chip").animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "chipPulse",
    )
    Surface(
        color = chip.color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, chip.color.copy(alpha = 0.7f)),
        modifier = Modifier.height(24.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                chip.icon,
                null,
                tint = chip.color,
                modifier = Modifier.size(14.dp).alpha(if (chip.pulse) pulse else 1f),
            )
            Text(
                chip.text,
                color = chip.color,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

// ── Barra de estado ──

@Composable
internal fun PrinterStatusBar(machine: Machine, host: String?, connection: ConnectionState, homePhase: HomePhase?) {
    val strings = LocalStrings.current
    val look = statusLook(machine)
    val time by produceState(initialValue = clockNow()) {
        while (true) {
            value = clockNow()
            delay(30_000)
        }
    }
    val date = remember(time) {
        LocalDate.now().format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale("es", "MX")))
    }
    val linked = connection == ConnectionState.LIVE
    Surface(
        color = NopalChrome,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, NopalBorder),
        modifier = Modifier.fillMaxWidth().height(32.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                if (linked) Icons.Default.Wifi else Icons.Default.WifiOff,
                if (linked) strings.machine.connectedToNopal else strings.machine.noConnectionToNopal,
                tint = if (linked) NopalGreen else NopalWarning,
                modifier = Modifier.size(16.dp),
            )
            Text(host ?: "--", color = NopalTextPrimary, style = MaterialTheme.typography.labelMedium)
            Box(Modifier.width(1.dp).height(14.dp).background(NopalBorder))
            Icon(Icons.Default.Print, null, tint = look.color, modifier = Modifier.size(16.dp))
            Text(
                "${machine.name} · ${look.label.lowercase().replaceFirstChar { it.uppercase() }}",
                color = look.color,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { StatusChip(machine, homePhase) }
            Text(time, color = NopalTextPrimary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text(date, color = NopalTextSecondary, style = MaterialTheme.typography.labelSmall)
        }
    }
}

private fun clockNow(): String = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))

@Composable
internal fun ErrorStrip(message: String, onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    Surface(color = NopalDanger.copy(alpha = 0.18f), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(message, color = NopalTextPrimary, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            TextButton(onClick = onDismiss) { Text(strings.common.ok, color = NopalGreen) }
        }
    }
}

// ── Menú lateral ──

@Composable
internal fun SideNav(machine: Machine, onBack: () -> Unit, onCommand: (MachineCommand) -> Unit) {
    val strings = LocalStrings.current
    var showAdjustments by remember { mutableStateOf(false) }
    val adjustments = listOf(
        Triple("set_speed_factor", "${strings.machine.speedLabel} ${machine.status.speedFactor?.roundToInt() ?: 100}%", Icons.Default.Speed) to MachineCommand.SPEED_FACTOR,
        Triple("set_flow_factor", "${strings.machine.flowLabel} ${machine.status.flowFactor?.roundToInt() ?: 100}%", Icons.Default.Tune) to MachineCommand.FLOW_FACTOR,
        Triple("set_z_offset", "${strings.machine.zOffsetLabel} ${"%.2f".format(machine.status.zOffset ?: 0.0)} mm", Icons.Default.KeyboardArrowDown) to MachineCommand.Z_OFFSET,
    ).filter { (spec, _) -> machine.actions.contains(spec.first) }
    val hasEndstops = machine.has(Capability.ENDSTOPS)

    if (showAdjustments) {
        AlertDialog(
            onDismissRequest = { showAdjustments = false },
            title = { Text(strings.machine.printAdjustments) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (hasEndstops) {
                        QuickActionButton(
                            label = strings.machine.checkEndstops,
                            icon = Icons.Default.LinearScale,
                            onClick = {
                                showAdjustments = false
                                onCommand(MachineCommand.ENDSTOPS)
                            },
                            enabled = machine.online,
                        )
                    }
                    adjustments.forEach { (spec, command) ->
                        QuickActionButton(
                            label = spec.second,
                            icon = spec.third,
                            onClick = {
                                showAdjustments = false
                                onCommand(command)
                            },
                            enabled = machine.online,
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAdjustments = false }) { Text(strings.common.closeUpper) } },
        )
    }

    Surface(
        color = NopalChrome,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, NopalBorder),
        modifier = Modifier.width(76.dp).fillMaxHeight(),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(6.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            NavItem(strings.machine.sideNavDashboard, Icons.Default.Home, selected = true) {}
            NavItem(strings.machine.sideNavWorkshop, Icons.Default.GridView, selected = false, onClick = onBack)
            if (machine.actions.contains("run_macro")) {
                NavItem(strings.machine.sideNavMacros, Icons.Default.Apps, selected = false) { onCommand(MachineCommand.MACROS) }
            }
            if (adjustments.isNotEmpty() || hasEndstops) {
                NavItem(strings.machine.sideNavAdjustments, Icons.Default.Settings, selected = false) { showAdjustments = true }
            }
        }
    }
}

@Composable
private fun NavItem(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (selected) NopalSurfaceElevated else Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        border = if (selected) BorderStroke(1.dp, NopalGreen) else null,
        modifier = Modifier.fillMaxWidth().height(52.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, null, tint = if (selected) NopalGreen else NopalTextPrimary, modifier = Modifier.size(22.dp))
            Text(
                label,
                color = if (selected) NopalGreen else NopalTextPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

// ── Paneles ──

@Composable
internal fun Panel(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    expanded: Boolean = true,
    onHeaderClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val strings = LocalStrings.current
    Surface(
        color = NopalSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (onHeaderClick != null && expanded) NopalGreen.copy(alpha = 0.6f) else NopalBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 36.dp)
                    .then(if (onHeaderClick != null) Modifier.clickable(onClick = onHeaderClick) else Modifier),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, color = NopalTextPrimary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    trailing?.invoke()
                    if (onHeaderClick != null) {
                        Icon(
                            if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            if (expanded) "${strings.machine.collapse} $title" else "${strings.machine.expand} $title",
                            tint = NopalTextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(280)) + fadeIn(tween(280)),
                exit = shrinkVertically(tween(280)) + fadeOut(tween(180)),
            ) {
                Column(
                    modifier = Modifier.padding(top = 2.dp, bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(PanelGap),
                    content = content,
                )
            }
        }
    }
}

internal data class StatusLook(val label: String, val hint: String, val color: Color, val icon: ImageVector)

@Composable
internal fun statusLook(machine: Machine): StatusLook {
    val strings = LocalStrings.current
    return when {
        !machine.online -> StatusLook(strings.machine.statusNoConnection, strings.machine.statusNoMachineHint, NopalDanger, Icons.Default.Warning)
        else -> when (machine.status.state) {
            "printing", "running", "working" ->
                StatusLook(strings.machine.statusPrinting, strings.machine.statusPrintingHint, NopalGreen, Icons.Default.CheckCircle)
            "paused" -> StatusLook(strings.machine.statusPaused, strings.machine.statusPausedHint, NopalWarning, Icons.Default.PauseCircle)
            "error" -> StatusLook(strings.machine.statusError, strings.machine.statusErrorHint, NopalDanger, Icons.Default.Warning)
            "completed" -> StatusLook(strings.machine.statusCompleted, strings.machine.statusCompletedHint, NopalGreen, Icons.Default.CheckCircle)
            "idle", "ready", "standby" -> StatusLook(strings.machine.statusIdle, strings.machine.statusIdleHint, NopalGreen, Icons.Default.CheckCircle)
            else -> StatusLook(machine.status.state.uppercase(), "", NopalTextSecondary, Icons.Default.CheckCircle)
        }
    }
}

@Composable
private fun JobPanel(machine: Machine) {
    val strings = LocalStrings.current
    val job = machine.status.job
    val percent = (job?.percent ?: 0).coerceIn(0, 100)
    Panel(strings.machine.jobPanelTitle) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)).background(NopalSurfaceElevated),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.ViewInAr, null, tint = NopalTextSecondary.copy(alpha = 0.5f), modifier = Modifier.size(32.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
                MetricLine(strings.machine.zHeightLabel, machine.status.position?.z?.let { "%.1f mm".format(it) })
                MetricLine(strings.machine.speedControl, machine.status.speedFactor?.let { "${it.roundToInt()}%" })
                MetricLine(strings.machine.flowControl, machine.status.flowFactor?.let { "${it.roundToInt()}%" })
            }
        }
        Surface(color = NopalSurfaceElevated, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TimeBlock(strings.machine.elapsedUpper, job?.elapsedS)
                Icon(Icons.Default.Schedule, null, tint = NopalTextSecondary, modifier = Modifier.size(18.dp))
                TimeBlock(strings.machine.remainingUpper, job?.remainingS)
            }
        }
    }
}

@Composable
internal fun MetricLine(label: String, value: String?) {
    if (value == null) return
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = NopalTextSecondary, style = MaterialTheme.typography.labelSmall)
        Text(value, color = NopalTextPrimary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun TimeBlock(label: String, seconds: Long?) {
    Column {
        Text(label, color = NopalTextSecondary, style = MaterialTheme.typography.labelSmall)
        Text(clock(seconds), color = NopalTextPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

internal fun clock(seconds: Long?): String {
    if (seconds == null) return "--:--:--"
    return "%02d:%02d:%02d".format(seconds / 3600, (seconds % 3600) / 60, seconds % 60)
}

@Composable
private fun QuickActions(
    machine: Machine,
    viewModel: MachineViewModel,
    isJobActive: Boolean,
    onCancelRequest: () -> Unit,
    onCommand: (MachineCommand) -> Unit,
) {
    val strings = LocalStrings.current
    val paused = machine.status.state == "paused"
    Panel(strings.machine.quickActionsTitle) {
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
            ActionTile(
                label = strings.machine.heat,
                icon = Icons.Default.DeviceThermostat,
                tint = HeatNeon,
                enabled = machine.supports("set_temperature"),
                modifier = Modifier.weight(1f),
            ) { onCommand(MachineCommand.PREHEAT) }
            ActionTile(
                label = strings.dialogs.cool,
                icon = Icons.Default.AcUnit,
                tint = CoolColor,
                enabled = machine.supports("set_temperature"),
                modifier = Modifier.weight(1f),
            ) {
                viewModel.setTemperature("hotend", 0.0)
                viewModel.setTemperature("bed", 0.0)
            }
        }
    }
}

@Composable
internal fun ActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    enabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    // Cada acción conserva su color aunque esté deshabilitada (solo se atenúa),
    // para que se reconozcan de un vistazo; habilitada lleva brillo neón.
    val color = if (enabled) tint else tint.copy(alpha = 0.38f)
    val shape = RoundedCornerShape(10.dp)
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = tint.copy(alpha = if (enabled) 0.12f else 0.05f),
        shape = shape,
        border = BorderStroke(1.dp, color.copy(alpha = if (enabled) 0.85f else 0.45f)),
        modifier = modifier
            .height(56.dp)
            .then(if (enabled) Modifier.shadow(6.dp, shape, ambientColor = tint, spotColor = tint) else Modifier),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            Text(label, color = color, fontSize = 8.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            Box(
                Modifier
                    .padding(top = 3.dp)
                    .width(28.dp)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
private fun TemperaturesPanel(machine: Machine, viewModel: MachineViewModel) {
    val strings = LocalStrings.current
    val canSet = machine.supports("set_temperature")
    Panel(strings.machine.temperatures) {
        TemperatureRow(strings.machine.extruder, Icons.Default.Thermostat, machine.status.hotend, HOTEND_MAX_C, canSet) {
            viewModel.setTemperature("hotend", it)
        }
        TemperatureRow(strings.machine.bed, Icons.Default.HotTub, machine.status.bed, BED_MAX_C, canSet) {
            viewModel.setTemperature("bed", it)
        }
    }
}

private const val TARGET_STEP_C = 5

@Composable
private fun TemperatureRow(
    label: String,
    icon: ImageVector,
    temp: TempPair?,
    maxC: Double,
    editable: Boolean,
    onTarget: (Double) -> Unit,
) {
    val strings = LocalStrings.current
    val current = temp?.current
    val tone = phaseColor(thermalPhaseOf(temp))
    val reported = temp?.target?.roundToInt() ?: 0
    // Objetivo que el usuario va tecleando con − y +: se junta en una sola orden
    // y se envía cuando deja de tocar; si NOPAL no lo confirma, vuelve a lo reportado.
    var pending by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(reported) { if (pending == reported) pending = null }
    LaunchedEffect(pending) {
        val value = pending ?: return@LaunchedEffect
        delay(700)
        onTarget(value.toDouble())
        delay(5_000)
        if (pending == value) pending = null
    }
    val shown = pending ?: reported
    val maxTarget = maxC.roundToInt()

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, null, tint = tone, modifier = Modifier.size(26.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(label, color = NopalTextSecondary, style = MaterialTheme.typography.labelSmall)
                Text(
                    current?.let { "${it.roundToInt()}°C" } ?: "--°C",
                    color = tone,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(strings.machine.target, color = NopalTextSecondary, style = MaterialTheme.typography.labelSmall)
                if (editable) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TargetStepButton(Icons.Default.Remove, strings.machine.lowerTarget(label), shown > 0) {
                            pending = (shown - TARGET_STEP_C).coerceAtLeast(0)
                        }
                        Text(
                            if (shown == 0) strings.common.off else "$shown°C",
                            color = if (pending != null) NopalWarning else NopalTextPrimary,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.widthIn(min = 44.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                        TargetStepButton(Icons.Default.Add, strings.machine.raiseTarget(label), shown < maxTarget) {
                            pending = (shown + TARGET_STEP_C).coerceAtMost(maxTarget)
                        }
                    }
                } else {
                    Text(
                        temp?.target?.let { "${it.roundToInt()}°C" } ?: "--",
                        color = NopalTextPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        LinearProgressIndicator(
            progress = { ((current ?: 0.0) / maxC).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
            color = tone,
            trackColor = NopalSurfaceElevated,
        )
    }
}

@Composable
private fun TargetStepButton(icon: ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.size(34.dp),
    ) { Icon(icon, description, modifier = Modifier.size(18.dp)) }
}

@Composable
internal fun StepChips(
    options: List<Double>,
    selected: Double,
    unit: String = "mm",
    onSelect: (Double) -> Unit,
) {
    // Fichas compactas que se reparten el ancho: con 4 opciones en una columna
    // angosta los FilterChip estándar se aplastan.
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEach { step ->
            val isSelected = selected == step
            Surface(
                onClick = { onSelect(step) },
                color = if (isSelected) NopalGreen.copy(alpha = 0.18f) else NopalSurfaceElevated,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, if (isSelected) NopalGreen else NopalBorder),
                modifier = Modifier.weight(1f).height(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(
                        "${if (step % 1.0 == 0.0) step.toInt().toString() else step.toString()}${if (unit.isEmpty()) "" else " $unit"}",
                        color = if (isSelected) NopalGreen else NopalTextPrimary,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun ExtrusionPanel(machine: Machine, viewModel: MachineViewModel, printing: Boolean) {
    if (!machine.actions.contains("extrude")) return
    val strings = LocalStrings.current
    var length by remember { mutableStateOf(10.0) }
    val hotend = machine.status.hotend?.current
    val cold = hotend != null && hotend < MIN_EXTRUDE_TEMP_C
    val enabled = machine.supports("extrude") && !printing && !cold

    Panel(strings.machine.extrusionTitle) {
        StepChips(listOf(1.0, 5.0, 10.0, 25.0), length) { length = it }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(
                onClick = { viewModel.extrude(-length, EXTRUDE_FEED) },
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier.weight(1f).height(40.dp),
            ) {
                Icon(Icons.Default.KeyboardDoubleArrowUp, null, modifier = Modifier.size(18.dp))
                Text(" ${strings.machine.retract}", fontSize = 12.sp)
            }
            Button(
                onClick = { viewModel.extrude(length, EXTRUDE_FEED) },
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier.weight(1f).height(40.dp),
            ) {
                Icon(Icons.Default.KeyboardDoubleArrowDown, null, modifier = Modifier.size(18.dp))
                Text(" ${strings.machine.extrude}", fontSize = 12.sp)
            }
        }
        val hint = when {
            printing -> strings.machine.pauseToExtrude
            cold -> strings.machine.coldExtrudeHint(MIN_EXTRUDE_TEMP_C.roundToInt(), hotend?.roundToInt() ?: 0)
            else -> null
        }
        hint?.let { Text(it, color = NopalWarning, style = MaterialTheme.typography.labelSmall) }
    }
}

@Composable
private fun FanPanel(machine: Machine, viewModel: MachineViewModel) {
    if (!machine.actions.contains("set_fan")) return
    val strings = LocalStrings.current
    val reported = (machine.status.fanPercent ?: 0.0).toFloat().coerceIn(0f, 100f)
    var dragged by remember { mutableFloatStateOf(Float.NaN) }
    // El valor local vive hasta que NOPAL reporta un porcentaje nuevo; así el
    // slider no salta al valor viejo durante los ~2 s del siguiente snapshot.
    LaunchedEffect(reported) { dragged = Float.NaN }
    val shown = if (dragged.isNaN()) reported else dragged

    Panel(strings.machine.fanPanelTitle) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Air, null, tint = NopalTextSecondary, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                Text(strings.machine.partFan, color = NopalTextSecondary, style = MaterialTheme.typography.labelSmall)
                Slider(
                    value = shown,
                    onValueChange = { dragged = it },
                    onValueChangeFinished = {
                        if (!dragged.isNaN()) viewModel.setFan(dragged.roundToInt().toDouble())
                    },
                    valueRange = 0f..100f,
                    enabled = machine.online,
                    modifier = Modifier.height(28.dp),
                )
            }
            Text(
                "${shown.roundToInt()}%",
                color = NopalTextPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}

@Composable
private fun MovementPanel(
    machine: Machine,
    viewModel: MachineViewModel,
    printing: Boolean,
    expanded: Boolean,
    onHeaderClick: (() -> Unit)?,
) {
    if (!machine.actions.contains("move") && !machine.actions.contains("home")) return
    val strings = LocalStrings.current
    var step by remember { mutableStateOf(10.0) }
    val canMove = machine.supports("move") && !printing
    val canHome = machine.supports("home") && !printing
    val jobActive = printing || machine.status.state == "paused"
    val canDisableMotors = machine.supports("disable_motors") && !jobActive
    var confirmMotorsOff by remember { mutableStateOf(false) }
    val pos = machine.status.position

    if (confirmMotorsOff) {
        AlertDialog(
            onDismissRequest = { confirmMotorsOff = false },
            title = { Text(strings.dialogs.motorsOffQuestion) },
            text = { Text(strings.dialogs.motorsOffHint) },
            confirmButton = {
                Button(onClick = {
                    confirmMotorsOff = false
                    viewModel.disableMotors()
                }) { Text(strings.dialogs.motorsOffConfirm) }
            },
            dismissButton = { TextButton(onClick = { confirmMotorsOff = false }) { Text(strings.dialogs.motorsOffKeep) } },
        )
    }

    Panel(
        strings.machine.movementTitle,
        expanded = expanded,
        onHeaderClick = onHeaderClick,
        trailing = {
            Text(
                "X ${pos?.x?.let { "%.1f".format(it) } ?: "--"}  Y ${pos?.y?.let { "%.1f".format(it) } ?: "--"}  Z ${pos?.z?.let { "%.1f".format(it) } ?: "--"}",
                color = NopalTextSecondary,
                style = MaterialTheme.typography.labelSmall,
            )
        },
    ) {
        StepChips(listOf(0.1, 1.0, 10.0, 50.0), step) { step = it }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                JogButton(Icons.Default.KeyboardArrowUp, strings.machine.jogYPositive, canMove) { viewModel.move("Y", step, XY_FEED) }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    JogButton(Icons.Default.KeyboardArrowLeft, strings.machine.jogXNegative, canMove) { viewModel.move("X", -step, XY_FEED) }
                    JogButton(Icons.Default.Home, strings.machine.jogHomeAll, canHome) { viewModel.home() }
                    JogButton(Icons.Default.KeyboardArrowRight, strings.machine.jogXPositive, canMove) { viewModel.move("X", step, XY_FEED) }
                }
                JogButton(Icons.Default.KeyboardArrowDown, strings.machine.jogYNegative, canMove) { viewModel.move("Y", -step, XY_FEED) }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                JogLabelButton("Z+", canMove) { viewModel.move("Z", step, Z_FEED) }
                JogLabelButton("Z−", canMove) { viewModel.move("Z", -step, Z_FEED) }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("X", "Y", "Z").forEach { axis ->
                OutlinedButton(
                    onClick = { viewModel.home(axis) },
                    enabled = canHome,
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    modifier = Modifier.weight(1f).height(32.dp),
                ) { Text(strings.dialogs.homeAxis(axis), fontSize = 11.sp) }
            }
        }
        if (machine.actions.contains("disable_motors")) {
            OutlinedButton(
                onClick = { confirmMotorsOff = true },
                enabled = canDisableMotors,
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier.fillMaxWidth().height(34.dp),
            ) {
                Icon(Icons.Default.PowerSettingsNew, null, modifier = Modifier.size(16.dp))
                Text(" ${strings.dialogs.motorsOffConfirm}", fontSize = 11.sp)
            }
        }
        if (printing) {
            Text(strings.machine.pauseToMove, color = NopalWarning, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
internal fun JogButton(icon: ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.size(44.dp),
    ) { Icon(icon, description) }
}

@Composable
internal fun JogLabelButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.size(44.dp),
    ) { Text(label, fontWeight = FontWeight.Bold) }
}

@Composable
private fun ConsolePanel(
    machine: Machine,
    viewModel: MachineViewModel,
    expanded: Boolean,
    onHeaderClick: (() -> Unit)?,
) {
    if (!machine.actions.contains("send_console_command")) return
    val strings = LocalStrings.current
    val messages by viewModel.console.collectAsState()
    var command by remember { mutableStateOf("") }
    // Solo consulta la consola mientras está abierta.
    LaunchedEffect(machine.id, expanded) {
        if (!expanded) return@LaunchedEffect
        while (true) {
            viewModel.loadConsole()
            delay(CONSOLE_REFRESH_MS)
        }
    }

    Panel(strings.machine.consoleTitle, expanded = expanded, onHeaderClick = onHeaderClick) {
        Surface(
            color = NopalSurfaceElevated,
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp, max = 140.dp),
        ) {
            Column(
                modifier = Modifier.padding(6.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                if (messages.isEmpty()) {
                    Text(strings.dialogs.noMessages, color = NopalTextSecondary, style = MaterialTheme.typography.labelSmall)
                }
                messages.takeLast(30).forEach { message ->
                    Text(
                        message.message.ifBlank { message.type?.let { "($it)" } ?: strings.dialogs.event },
                        color = NopalTextPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            OutlinedTextField(
                value = command,
                onValueChange = { command = it },
                placeholder = { Text(strings.machine.consolePlaceholder, fontSize = 12.sp) },
                singleLine = true,
                enabled = machine.online,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            )
            IconButton(
                onClick = {
                    viewModel.sendConsoleCommand(command.trim())
                    command = ""
                },
                enabled = machine.online && command.isNotBlank(),
            ) { Icon(Icons.AutoMirrored.Filled.Send, strings.machine.sendCommandDesc, tint = NopalGreen) }
        }
    }
}
