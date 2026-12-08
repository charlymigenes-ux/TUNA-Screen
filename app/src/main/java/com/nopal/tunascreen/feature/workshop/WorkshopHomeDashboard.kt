package com.nopal.tunascreen.feature.workshop

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nopal.tunascreen.core.model.Capability
import com.nopal.tunascreen.core.model.Machine
import com.nopal.tunascreen.core.model.MachineType
import com.nopal.tunascreen.core.model.ThermalPhase
import com.nopal.tunascreen.core.model.thermalPhaseOf
import com.nopal.tunascreen.core.model.MaterialsResponse
import com.nopal.tunascreen.core.model.AccessoriesResponse
import com.nopal.tunascreen.core.repository.ConnectionState
import com.nopal.tunascreen.ui.theme.NopalBorder
import com.nopal.tunascreen.ui.theme.NopalDanger
import com.nopal.tunascreen.ui.theme.NopalGreen
import com.nopal.tunascreen.ui.theme.NopalSurface
import com.nopal.tunascreen.ui.theme.NopalSurfaceElevated
import com.nopal.tunascreen.ui.theme.NopalTextPrimary
import com.nopal.tunascreen.ui.theme.NopalTextSecondary
import com.nopal.tunascreen.ui.theme.NopalWarning
import com.nopal.tunascreen.feature.machine.components.ConfirmCancelJobDialog
import com.nopal.tunascreen.feature.workshop.components.CameraStreamView
import com.nopal.tunascreen.ui.i18n.LocalStrings
import com.nopal.tunascreen.ui.i18n.connectionStateLabel
import com.nopal.tunascreen.ui.i18n.machineTypeName
import com.nopal.tunascreen.ui.i18n.AppStrings

@Composable
internal fun WorkshopHomeDashboard(
    machines: List<Machine>,
    connection: ConnectionState,
    onMachineSelected: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onPause: (String) -> Unit,
    onCancel: (String) -> Unit,
    cameraBaseUrl: String?,
    cameraToken: String?,
    materials: MaterialsResponse,
    accessories: AccessoriesResponse,
) {
    val activeMachine = remember(machines) {
        machines.firstOrNull { it.status.state in setOf("printing", "running", "working", "paused") }
    }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        WorkshopOverview(machines, connection)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(machines, key = { it.id }) { machine ->
                HomeMachineCard(machine, onClick = { onMachineSelected(machine.id) })
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(230.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ActiveJobPanel(
                machine = activeMachine,
                onOpen = { activeMachine?.let { onMachineSelected(it.id) } },
                onPause = { activeMachine?.let { onPause(it.id) } },
                onCancel = { activeMachine?.let { onCancel(it.id) } },
                modifier = Modifier.weight(1f),
            )
            CameraOverview(
                machine = machines.firstOrNull { it.has(Capability.CAMERA) },
                onOpen = { onNavigate("cameras") },
                baseUrl = cameraBaseUrl,
                token = cameraToken,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(145.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MaterialOverview(activeMachine, materials, { onNavigate("materials") }, modifier = Modifier.weight(1f))
            AccessoriesOverview(accessories, { onNavigate("accessories") }, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun WorkshopOverview(machines: List<Machine>, connection: ConnectionState) {
    val strings = LocalStrings.current
    val printing = machines.count { it.status.state in setOf("printing", "running", "working") }
    val paused = machines.count { it.status.state == "paused" }
    val errors = machines.count { it.status.state == "error" }
    val ready = machines.count { it.online && it.status.state in setOf("idle", "ready", "standby") }
    DashboardPanel(title = strings.workshop.summaryTitle, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text("${machines.size}", color = NopalGreen, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(strings.workshop.machinesRegistered, color = NopalTextPrimary)
            SummaryValue(printing.toString(), strings.workshop.working, Color(0xFF27BDEB))
            SummaryValue(ready.toString(), strings.workshop.ready, NopalGreen)
            SummaryValue(paused.toString(), strings.workshop.paused, NopalWarning)
            SummaryValue(errors.toString(), strings.workshop.error, NopalDanger)
            Spacer(Modifier.weight(1f))
            Text(
                if (connection == ConnectionState.LIVE) strings.workshop.nopalConnected else connectionStateLabel(connection, strings).uppercase(),
                color = if (connection == ConnectionState.LIVE) NopalGreen else NopalWarning,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun SummaryValue(value: String, label: String, color: Color) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(value, color = color, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(" $label", color = NopalTextSecondary)
    }
}

@Composable
private fun HomeMachineCard(machine: Machine, onClick: () -> Unit) {
    val strings = LocalStrings.current
    val color = homeStatusColor(machine)
    Surface(
        onClick = onClick,
        color = NopalSurface,
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(1.dp, NopalBorder),
        modifier = Modifier.width(260.dp).height(112.dp),
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            Box(Modifier.width(7.dp).fillMaxHeight().background(color))
            Column(Modifier.padding(10.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Power, null, tint = color, modifier = Modifier.size(20.dp))
                    Text("  ${machine.name}", color = NopalTextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text(if (machine.online) machine.status.state.uppercase() else strings.common.offline, color = color, style = MaterialTheme.typography.labelSmall)
                }
                Text(machineTypeName(machine.type, strings), color = NopalTextSecondary, style = MaterialTheme.typography.labelSmall)
                machine.status.job?.let { job ->
                    LinearProgressIndicator(
                        progress = { (job.percent ?: 0).coerceIn(0, 100) / 100f },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                        color = color,
                        trackColor = NopalSurfaceElevated,
                    )
                    Text("${job.percent ?: 0}%  ${job.filename.orEmpty()}", color = color, style = MaterialTheme.typography.labelSmall)
                } ?: MachineIdleLine(machine)
            }
        }
    }
}

@Composable
private fun ActiveJobPanel(
    machine: Machine?,
    onOpen: () -> Unit,
    onPause: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier,
) {
    var confirmCancel by remember { mutableStateOf(false) }
    val strings = LocalStrings.current
    DashboardPanel(strings.workshop.activeJobTitle, modifier) {
        if (machine?.status?.job == null) {
            EmptyDashboardMessage(strings.common.noActiveJobs)
            return@DashboardPanel
        }
        val job = machine.status.job
        if (confirmCancel) {
            ConfirmCancelJobDialog(
                jobName = job.filename,
                onConfirm = onCancel,
                onDismiss = { confirmCancel = false },
            )
        }
        Text(machine.name, color = NopalTextPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(job.filename ?: strings.common.job, color = NopalTextSecondary)
        Text("${job.percent ?: 0}%", color = Color(0xFF27BDEB), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(
            progress = { (job.percent ?: 0).coerceIn(0, 100) / 100f },
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
            color = Color(0xFF27BDEB),
            trackColor = NopalSurfaceElevated,
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${strings.common.elapsed} ${formatJobTime(job.elapsedS)}", color = NopalTextSecondary, style = MaterialTheme.typography.bodySmall)
            Text("${strings.common.remaining} ${formatJobTime(job.remainingS)}", color = NopalTextSecondary, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onPause, enabled = machine.supports("pause")) { Icon(Icons.Default.Pause, null); Text(strings.workshop.pausar) }
            OutlinedButton(onClick = { confirmCancel = true }, enabled = machine.supports("cancel")) { Icon(Icons.Default.Stop, null); Text(strings.workshop.cancelar) }
            OutlinedButton(onClick = onOpen) { Text(strings.workshop.open) }
        }
    }
}

@Composable
private fun CameraOverview(
    machine: Machine?,
    onOpen: () -> Unit,
    baseUrl: String?,
    token: String?,
    modifier: Modifier,
) {
    val strings = LocalStrings.current
    DashboardPanel(strings.workshop.cameraTitle, modifier) {
        CameraStreamView(
            streamUrl = machine?.status?.camera?.streamUrl,
            baseUrl = baseUrl,
            token = token,
            modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(8.dp)),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(if (machine?.online == true) NopalGreen else NopalDanger))
            Text("  ${machine?.status?.camera?.name ?: machine?.name ?: strings.workshop.noCameraLinked}", color = NopalTextPrimary, modifier = Modifier.weight(1f))
            OutlinedButton(onClick = onOpen, enabled = machine != null) { Icon(Icons.Default.CameraAlt, null); Text(strings.workshop.view) }
        }
    }
}

@Composable
private fun MaterialOverview(machine: Machine?, response: MaterialsResponse, onOpen: () -> Unit, modifier: Modifier) {
    val strings = LocalStrings.current
    DashboardPanel(strings.workshop.materialTitle, modifier) {
        Icon(Icons.Default.Inventory2, null, tint = NopalGreen, modifier = Modifier.size(32.dp))
        val spoolId = machine?.let { response.links[it.id] }
        val spool = response.spools.firstOrNull { it.id == spoolId }
        Text(spool?.let { "${it.material} · ${it.name}" } ?: (response.reason ?: strings.workshop.noMaterialLinked), color = NopalTextPrimary, fontWeight = FontWeight.Bold)
        Text(spool?.let { "${it.availableG.toInt()}${strings.workshop.gramsAvailable}" } ?: "${response.spools.size}${strings.workshop.spoolsInInventory}", color = NopalTextSecondary, style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = onOpen, enabled = response.available) { Text(strings.workshop.viewMaterials) }
    }
}

@Composable
private fun AccessoriesOverview(response: AccessoriesResponse, onOpen: () -> Unit, modifier: Modifier) {
    val strings = LocalStrings.current
    DashboardPanel(strings.workshop.accessoriesTitle, modifier) {
        Icon(Icons.Default.Power, null, tint = if (response.available) NopalGreen else NopalWarning, modifier = Modifier.size(30.dp))
        Text(if (response.available) "${response.accessories.count { it.on == true }}${strings.workshop.accessoriesOn}" else (response.reason ?: strings.workshop.accessoriesUnavailable), color = NopalTextPrimary, fontWeight = FontWeight.Bold)
        Text(strings.workshop.devicesScenes(response.accessories.size, response.scenes.size), color = NopalTextSecondary, style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = onOpen, enabled = response.available) { Text(strings.workshop.control) }
    }
}

@Composable
private fun DashboardPanel(title: String, modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = NopalSurface, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, NopalBorder), modifier = modifier) {
        Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(title, color = NopalGreen, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun EmptyDashboardMessage(message: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(message, color = NopalTextSecondary) }
}

@Composable
private fun homeStatusColor(machine: Machine): Color = when {
    !machine.online || machine.status.state == "error" -> NopalDanger
    machine.status.state == "paused" -> NopalWarning
    machine.status.state in setOf("printing", "running", "working") -> Color(0xFF27BDEB)
    else -> NopalGreen
}

private fun formatJobTime(seconds: Long?): String {
    if (seconds == null) return "--:--:--"
    return "%02d:%02d:%02d".format(seconds / 3600, (seconds % 3600) / 60, seconds % 60)
}

private fun machineSummary(machine: Machine, strings: AppStrings): String = when (machine.type) {
    MachineType.PRINTER -> {
        val hotend = machine.status.hotend
        val bed = machine.status.bed
        val hot = hotend?.current?.toInt()
        val hotTarget = hotend?.target?.takeIf { it > 0 }?.toInt()
        val hotText = if (hotTarget != null && (hot ?: 0) < hotTarget - 2) "$hot→$hotTarget°" else "${hot ?: "--"}°"
        "$hotText / ${bed?.current?.toInt() ?: "--"}°"
    }
    MachineType.LASER -> "${strings.workshop.powerMetric}${machine.status.laserPower?.toInt() ?: "--"}"
    MachineType.CNC -> "${strings.workshop.spindleMetric}${machine.status.spindleRpm?.toInt() ?: "--"}${strings.workshop.rpmSuffix}"
}

/** Fase térmica relevante de una máquina, o `null` si no está calentando ni lista. */
private fun heatingPhase(machine: Machine): ThermalPhase? {
    if (machine.type != MachineType.PRINTER) return null
    val phases = listOf(thermalPhaseOf(machine.status.hotend), thermalPhaseOf(machine.status.bed))
    return when {
        ThermalPhase.HEATING in phases -> ThermalPhase.HEATING
        ThermalPhase.READY in phases -> ThermalPhase.READY
        else -> null
    }
}

@Composable
private fun MachineIdleLine(machine: Machine) {
    val strings = LocalStrings.current
    val heat = heatingPhase(machine)
    if (heat != null && machine.online) {
        val heating = heat == ThermalPhase.HEATING
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.LocalFireDepartment,
                null,
                tint = if (heating) NopalWarning else NopalGreen,
                modifier = Modifier.size(14.dp),
            )
            Text(
                "  ${if (heating) strings.workshop.heating else strings.workshop.tempReady} · ${machineSummary(machine, strings)}",
                color = if (heating) NopalWarning else NopalGreen,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
    } else {
        Text(machineSummary(machine, strings), color = NopalTextSecondary, style = MaterialTheme.typography.bodySmall)
    }
}
