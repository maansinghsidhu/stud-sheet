package com.northfield.studsheet.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.studsheet.R
import com.northfield.studsheet.WorkbenchUiState
import com.northfield.studsheet.domain.CornerBeadStick
import com.northfield.studsheet.domain.FinishMaterialResult
import com.northfield.studsheet.domain.RoomSpec
import com.northfield.studsheet.domain.ScrewType
import com.northfield.studsheet.domain.TapeType
import com.northfield.studsheet.domain.UsgFinishLevel
import com.northfield.studsheet.ui.theme.TabularMetricLarge
import com.northfield.studsheet.ui.theme.TabularMetricMedium
import java.util.Locale

@Composable
fun FinishAndExportScreen(
    uiState: WorkbenchUiState,
    onUpdateRoom: ((RoomSpec) -> RoomSpec) -> Unit,
    onCopyClipboard: () -> Unit,
    onExportCsv: () -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportCsv: (String) -> Unit,
    onRestoreJson: (String) -> Unit,
    onExportPdfBid: () -> Unit,
    onOpenProUpgrade: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected = uiState.selectedRoomResult
    var showCsvDialog by rememberSaveable { mutableStateOf(false) }
    var showJsonDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (selected != null) {
            UsgFinishConfigCard(room = selected.room, onUpdateRoom = onUpdateRoom)
            FinishQuantitiesCard(room = selected.room, finish = selected.finish)
        }

        SupplyHouseExportCard(
            isPro = uiState.entitlement.isPro,
            onCopyClipboard = onCopyClipboard,
            onExportCsv = onExportCsv,
            onExportJsonBackup = onExportJsonBackup,
            onOpenCsvImport = { showCsvDialog = true },
            onOpenJsonRestore = { showJsonDialog = true },
            onExportPdfBid = onExportPdfBid,
            onOpenProUpgrade = onOpenProUpgrade,
        )

        Spacer(Modifier.height(16.dp))
    }

    if (showCsvDialog) {
        TextImportDialog(
            title = stringResource(R.string.dialog_import_csv_title),
            hint = stringResource(R.string.dialog_import_csv_hint),
            confirmLabel = stringResource(R.string.btn_import_rooms),
            onConfirm = {
                onImportCsv(it)
                showCsvDialog = false
            },
            onDismiss = { showCsvDialog = false },
        )
    }

    if (showJsonDialog) {
        TextImportDialog(
            title = stringResource(R.string.dialog_restore_json_title),
            hint = stringResource(R.string.dialog_restore_json_hint),
            confirmLabel = stringResource(R.string.btn_restore_job),
            onConfirm = {
                onRestoreJson(it)
                showJsonDialog = false
            },
            onDismiss = { showJsonDialog = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UsgFinishConfigCard(
    room: RoomSpec,
    onUpdateRoom: ((RoomSpec) -> RoomSpec) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.finish_title_fmt, room.name),
                style = MaterialTheme.typography.titleMedium,
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                UsgFinishLevel.entries.forEach { level ->
                    FilterChip(
                        selected = room.finishLevel == level,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUpdateRoom { it.copy(finishLevel = level) }
                        },
                        label = { Text(level.shortLabel) },
                        modifier = Modifier.testTag("finish_level_${level.level}"),
                    )
                }
            }
            Text(
                text = room.finishLevel.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TapeType.entries.forEach { tape ->
                    FilterChip(
                        selected = room.tapeType == tape,
                        onClick = { onUpdateRoom { it.copy(tapeType = tape) } },
                        label = { Text(tape.label) },
                    )
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CornerBeadStick.entries.forEach { stick ->
                    FilterChip(
                        selected = room.cornerBeadStick == stick,
                        onClick = { onUpdateRoom { it.copy(cornerBeadStick = stick) } },
                        label = { Text(stringResource(R.string.finish_bead_fmt, stick.label)) },
                    )
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ScrewType.entries.forEach { screw ->
                    FilterChip(
                        selected = room.screwType == screw,
                        onClick = { onUpdateRoom { it.copy(screwType = screw) } },
                        label = { Text(screw.label) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FinishQuantitiesCard(
    room: RoomSpec,
    finish: FinishMaterialResult,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.finish_takeoff_title), style = MaterialTheme.typography.titleMedium)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FinishMetricBox(
                    label = stringResource(R.string.finish_mud_label, finish.buckets45Gal),
                    value = "${String.format(Locale.US, "%.1f", finish.mudGallons)} gal",
                    modifier = Modifier.weight(1f),
                )
                FinishMetricBox(
                    label = stringResource(R.string.finish_tape_label, room.tapeType.label),
                    value = "${finish.tapeRolls} rolls",
                    modifier = Modifier.weight(1f),
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FinishMetricBox(
                    label = stringResource(R.string.finish_bead_label, room.cornerBeadStick.label),
                    value = "${finish.cornerBeadSticks} sticks",
                    modifier = Modifier.weight(1f),
                )
                FinishMetricBox(
                    label = stringResource(R.string.finish_screws_label, finish.screwBoxes5Lb),
                    value = "${finish.screwCount}",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun FinishMetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(2.dp))
            Text(text = value, style = TabularMetricLarge)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SupplyHouseExportCard(
    isPro: Boolean,
    onCopyClipboard: () -> Unit,
    onExportCsv: () -> Unit,
    onExportJsonBackup: () -> Unit,
    onOpenCsvImport: () -> Unit,
    onOpenJsonRestore: () -> Unit,
    onExportPdfBid: () -> Unit,
    onOpenProUpgrade: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.export_section_title), style = MaterialTheme.typography.titleMedium)

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onCopyClipboard,
                    modifier = Modifier.testTag("copy_picklist_btn"),
                ) {
                    Text(stringResource(R.string.btn_copy_picklist))
                }
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier.testTag("export_csv_btn"),
                ) {
                    Text(stringResource(R.string.btn_share_csv))
                }
                OutlinedButton(
                    onClick = onOpenCsvImport,
                    modifier = Modifier.testTag("import_csv_btn"),
                ) {
                    Text(stringResource(R.string.btn_import_csv))
                }
                OutlinedButton(onClick = onExportJsonBackup) {
                    Text(stringResource(R.string.btn_share_json))
                }
                OutlinedButton(onClick = onOpenJsonRestore) {
                    Text(stringResource(R.string.btn_restore_json))
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(
                            if (isPro) R.string.pdf_ready_title else R.string.pdf_locked_title,
                        ),
                        style = TabularMetricMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Button(
                        onClick = if (isPro) onExportPdfBid else onOpenProUpgrade,
                        modifier = Modifier.testTag("export_pdf_btn"),
                    ) {
                        Text(
                            stringResource(
                                if (isPro) R.string.btn_export_pdf else R.string.btn_unlock_pdf,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TextImportDialog(
    title: String,
    hint: String,
    confirmLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var inputText by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text(hint) },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(inputText) }) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        },
    )
}
