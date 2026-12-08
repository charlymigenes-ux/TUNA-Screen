package com.nopal.tunascreen.feature.machine

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nopal.tunascreen.core.model.MachineMacro
import com.nopal.tunascreen.ui.theme.NopalBorder
import com.nopal.tunascreen.ui.theme.NopalGreen
import com.nopal.tunascreen.ui.theme.NopalSurface
import com.nopal.tunascreen.ui.theme.NopalSurfaceElevated
import com.nopal.tunascreen.ui.theme.NopalTextPrimary
import com.nopal.tunascreen.ui.theme.NopalTextSecondary
import com.nopal.tunascreen.ui.theme.NopalWarning
import com.nopal.tunascreen.ui.i18n.AppStrings
import com.nopal.tunascreen.ui.i18n.DialogStrings
import com.nopal.tunascreen.ui.i18n.LocalStrings

/** Mismo criterio que la web de NOPAL: "PRINT_START" se lee "Print Start". */
internal fun macroLabel(name: String): String =
    name.replace('_', ' ').lowercase().split(' ').joinToString(" ") { word ->
        word.replaceFirstChar { it.uppercase() }
    }

// Descripciones por patrón de nombre (las mismas que muestra la web de NOPAL
// cuando el macro no trae `description:` en el printer.cfg).
private val MACRO_DESCRIPTIONS: List<Pair<Regex, DialogStrings.() -> String>> = listOf(
    Regex("^PAUSE$") to { macroPause },
    Regex("^RESUME$") to { macroResume },
    Regex("CANCEL_PRINT") to { macroCancel },
    Regex("UNLOAD_FILAMENT") to { macroUnload },
    Regex("LOAD_FILAMENT") to { macroLoad },
    Regex("FILAMENT_CHANGE|^M600$") to { macroFilamentChange },
    Regex("PID_(TUNE|CALIBRATE)") to { macroPidCalibrate },
    Regex("BED_MESH") to { macroBedMesh },
    Regex("Z_TILT") to { macroZtilt },
    Regex("QUAD_GANTRY_LEVEL|^G32$") to { macroGantry },
    Regex("^(HOME_ALL|G28)$") to { macroHomeAll },
    Regex("PARK") to { macroPark },
    Regex("PREHEAT") to { macroPreheat },
    Regex("COOL_?DOWN") to { macroCooldown },
    Regex("CLEAN_NOZZLE|NOZZLE_CLEAN") to { macroCleanNozzle },
    Regex("START_PRINT|PRINT_START") to { macroStartPrint },
    Regex("END_PRINT|PRINT_END") to { macroEndPrint },
    Regex("^BEEP$") to { macroBeep },
    Regex("LIGHT") to { macroToggleLight },
    Regex("SAVE_CONFIG") to { macroSaveConfig },
    Regex("TEST_SPEED") to { macroSpeedTest },
    Regex("CALIBRATE") to { macroCalibration },
)

internal fun macroDescription(macro: MachineMacro, strings: AppStrings): String =
    macro.description.takeIf { it.isNotBlank() }
        ?: MACRO_DESCRIPTIONS.firstOrNull { (pattern, _) -> pattern.containsMatchIn(macro.name.uppercase()) }?.second?.invoke(strings.dialogs)
        ?: strings.dialogs.macroFallback

/**
 * Macros de la impresora, los mismos que lista la web de NOPAL (los
 * `gcode_macro` de Klipper sin guion bajo inicial), en fichas con nombre y
 * descripción. Un macro puede mover o calentar la máquina, así que tocar una
 * ficha pide confirmar antes de ejecutarla.
 */
@Composable
internal fun MacrosDialog(viewModel: MachineViewModel, onDismiss: () -> Unit) {
    val macros by viewModel.macros.collectAsState()
    val loading by viewModel.macrosLoading.collectAsState()
    val failed by viewModel.macrosFailed.collectAsState()
    val machine by viewModel.machine.collectAsState()
    val strings = LocalStrings.current
    var pending by remember { mutableStateOf<MachineMacro?>(null) }
    LaunchedEffect(Unit) { viewModel.loadMacros() }

    pending?.let { macro ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(strings.dialogs.runMacroQuestion(macroLabel(macro.name))) },
            text = { Text(macroDescription(macro, strings) + "\n\n" + strings.dialogs.runMacroHint) },
            confirmButton = {
                Button(onClick = {
                    viewModel.runMacro(macro.name)
                    pending = null
                    onDismiss()
                }) { Text(strings.dialogs.runMacroRun) }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text(strings.dialogs.runMacroNo) } },
        )
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            color = NopalSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, NopalGreen.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 720.dp).fillMaxHeight(0.92f),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            strings.dialogs.macros,
                            color = NopalTextPrimary,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            strings.dialogs.macrosAvailable(machine?.name ?: strings.dialogs.printerFallback, macros.size),
                            color = NopalTextSecondary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    IconButton(onClick = viewModel::loadMacros, enabled = !loading) {
                        Icon(Icons.Default.Refresh, strings.dialogs.refreshMacros, tint = NopalGreen)
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp).background(NopalWarning, CircleShape),
                    ) { Icon(Icons.Default.Close, strings.common.close, tint = NopalSurface, modifier = Modifier.size(18.dp)) }
                }
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                    when {
                        loading && macros.isEmpty() -> CircularProgressIndicator(color = NopalGreen)
                        failed && macros.isEmpty() -> Text(
                            strings.dialogs.macrosError,
                            color = NopalWarning,
                        )
                        macros.isEmpty() -> Text(
                            strings.dialogs.macrosEmpty,
                            color = NopalTextSecondary,
                        )
                        else -> Column(
                            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            macros.chunked(2).forEach { row ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    row.forEach { macro ->
                                        MacroTile(macro, Modifier.weight(1f)) { pending = macro }
                                    }
                                    if (row.size == 1) Box(Modifier.weight(1f))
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
private fun MacroTile(macro: MachineMacro, modifier: Modifier, onClick: () -> Unit) {
    val strings = LocalStrings.current
    Surface(
        onClick = onClick,
        color = NopalSurfaceElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, NopalBorder),
        modifier = modifier.heightIn(min = 72.dp),
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Bolt, null, tint = NopalGreen, modifier = Modifier.size(16.dp))
                Text(
                    macroLabel(macro.name),
                    color = NopalTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                macroDescription(macro, strings),
                color = NopalTextSecondary,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
