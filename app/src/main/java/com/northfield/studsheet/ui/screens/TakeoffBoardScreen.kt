package com.northfield.studsheet.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.studsheet.R
import com.northfield.studsheet.WorkbenchUiState
import com.northfield.studsheet.domain.HangOrientation
import com.northfield.studsheet.domain.OpeningType
import com.northfield.studsheet.domain.RoomSpec
import com.northfield.studsheet.domain.RoomTakeoffResult
import com.northfield.studsheet.domain.SheetSize
import com.northfield.studsheet.ui.components.WallElevationGridSection
import com.northfield.studsheet.ui.theme.TabularMetricMedium
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun TakeoffBoardScreen(
    uiState: WorkbenchUiState,
    onSelectRoom: (String) -> Unit,
    onAddRoom: () -> Unit,
    onUpdateRoom: ((RoomSpec) -> RoomSpec) -> Unit,
    onDeleteRoom: (String) -> Unit,
    onPlaceOpening: (OpeningType, Double) -> Unit,
    onRemoveOpening: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedResult = uiState.selectedRoomResult
    val rooms = uiState.summary?.roomResults.orEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RoomStripRow(
            rooms = rooms,
            selectedRoomId = selectedResult?.room?.id.orEmpty(),
            onSelectRoom = onSelectRoom,
            onAddRoom = onAddRoom,
        )

        if (selectedResult == null) {
            EmptyRoomCard(onAddRoom = onAddRoom)
            return@Column
        }

        val room = selectedResult.room
        WallElevationGridSection(
            room = room,
            effectiveOrientation = selectedResult.drywall.effectiveOrientation,
            onPlaceOpening = onPlaceOpening,
            onRemoveOpening = onRemoveOpening,
        )

        RoomDimensionsCard(
            room = room,
            canDelete = rooms.size > 1,
            onUpdateRoom = onUpdateRoom,
            onDeleteRoom = { onDeleteRoom(room.id) },
        )

        SheetAndHangConfigCard(
            result = selectedResult,
            onUpdateRoom = onUpdateRoom,
        )

        OpeningsListCard(
            room = room,
            deductedSqFt = selectedResult.drywall.deductedOpeningSqFt,
            onPlaceOpening = onPlaceOpening,
            onRemoveOpening = onRemoveOpening,
            onUpdateRoom = onUpdateRoom,
        )

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun RoomStripRow(
    rooms: List<RoomTakeoffResult>,
    selectedRoomId: String,
    onSelectRoom: (String) -> Unit,
    onAddRoom: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        rooms.forEach { item ->
            val selected = item.room.id == selectedRoomId
            FilterChip(
                selected = selected,
                onClick = { onSelectRoom(item.room.id) },
                label = { Text("${item.room.name} (${item.drywall.totalSheets})") },
                modifier = Modifier.testTag("room_chip_${item.room.id}"),
            )
        }
        OutlinedButton(onClick = onAddRoom) {
            Text(stringResource(R.string.btn_add_room_chip))
        }
    }
}

@Composable
private fun EmptyRoomCard(onAddRoom: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.empty_rooms_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.empty_rooms_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(onClick = onAddRoom) {
                Text(stringResource(R.string.btn_add_first_room))
            }
        }
    }
}

@Composable
private fun RoomDimensionsCard(
    room: RoomSpec,
    canDelete: Boolean,
    onUpdateRoom: ((RoomSpec) -> RoomSpec) -> Unit,
    onDeleteRoom: () -> Unit,
) {
    var nameText by remember(room.id, room.name) { mutableStateOf(room.name) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { updated ->
                        nameText = updated
                        onUpdateRoom { it.copy(name = updated.take(60)) }
                    },
                    label = { Text(stringResource(R.string.label_room_wall)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                if (canDelete) {
                    Spacer(Modifier.width(8.dp))
                    IconButton(onClick = onDeleteRoom) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_room),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            RoomDimensionFieldsRow(room = room, onUpdateRoom = onUpdateRoom)
            RoomOptionSwitches(room = room, onUpdateRoom = onUpdateRoom)
        }
    }
}

@Composable
private fun RoomDimensionFieldsRow(
    room: RoomSpec,
    onUpdateRoom: ((RoomSpec) -> RoomSpec) -> Unit,
) {
    var lengthText by remember(room.id, room.lengthFt) {
        mutableStateOf(formatCleanNumber(room.lengthFt))
    }
    var widthText by remember(room.id, room.widthFt) {
        mutableStateOf(formatCleanNumber(room.widthFt))
    }
    var heightText by remember(room.id, room.ceilingHeightFt) {
        mutableStateOf(formatCleanNumber(room.ceilingHeightFt))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DimensionField(
            value = lengthText,
            label = stringResource(R.string.label_length_ft),
            tag = "room_length_input",
            modifier = Modifier.weight(1f),
        ) { next ->
            lengthText = next
            next.toDoubleOrNull()?.let { v ->
                onUpdateRoom { it.copy(lengthFt = v.coerceIn(1.0, 500.0)) }
            }
        }
        DimensionField(
            value = widthText,
            label = stringResource(
                if (room.isSingleWallOnly) R.string.label_width_off else R.string.label_width_ft,
            ),
            tag = "room_width_input",
            enabled = !room.isSingleWallOnly,
            modifier = Modifier.weight(1f),
        ) { next ->
            widthText = next
            next.toDoubleOrNull()?.let { v ->
                onUpdateRoom { it.copy(widthFt = v.coerceIn(1.0, 500.0)) }
            }
        }
        DimensionField(
            value = heightText,
            label = stringResource(R.string.label_ceiling_ft),
            tag = "room_height_input",
            modifier = Modifier.weight(1f),
        ) { next ->
            heightText = next
            next.toDoubleOrNull()?.let { v ->
                onUpdateRoom { it.copy(ceilingHeightFt = v.coerceIn(4.0, 40.0)) }
            }
        }
    }
}

@Composable
private fun RoomOptionSwitches(
    room: RoomSpec,
    onUpdateRoom: ((RoomSpec) -> RoomSpec) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.toggle_single_wall), style = MaterialTheme.typography.bodyMedium)
        Switch(
            checked = room.isSingleWallOnly,
            onCheckedChange = { single ->
                onUpdateRoom {
                    it.copy(
                        isSingleWallOnly = single,
                        widthFt = if (single) {
                            0.0
                        } else if (it.widthFt < 1.0) {
                            10.0
                        } else {
                            it.widthFt
                        },
                        includeCeiling = if (single) false else it.includeCeiling,
                    )
                }
            },
        )
    }

    if (!room.isSingleWallOnly) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.toggle_include_ceiling), style = MaterialTheme.typography.bodyMedium)
            Switch(
                checked = room.includeCeiling,
                onCheckedChange = { inc ->
                    onUpdateRoom { it.copy(includeCeiling = inc) }
                },
            )
        }
    }
}

@Composable
private fun DimensionField(
    value: String,
    label: String,
    tag: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier.testTag(tag),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SheetAndHangConfigCard(
    result: RoomTakeoffResult,
    onUpdateRoom: ((RoomSpec) -> RoomSpec) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val room = result.room
    val drywall = result.drywall

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.section_board_hang), style = MaterialTheme.typography.titleMedium)

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SheetSize.entries.forEach { size ->
                    FilterChip(
                        selected = room.sheetSize == size,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUpdateRoom { it.copy(sheetSize = size) }
                        },
                        label = { Text(size.label) },
                        modifier = Modifier.testTag("sheet_size_${size.label}"),
                    )
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HangOrientation.entries.forEach { orient ->
                    FilterChip(
                        selected = room.hangOrientation == orient,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUpdateRoom { it.copy(hangOrientation = orient) }
                        },
                        label = { Text(orient.label) },
                        modifier = Modifier.testTag("hang_${orient.name}"),
                    )
                }
            }

            Column {
                Text(
                    text = stringResource(
                        R.string.waste_allowance_fmt,
                        room.wastePercent.roundToInt(),
                        drywall.rawSheets,
                        drywall.wasteAllowanceSheets,
                        drywall.totalSheets,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                )
                Slider(
                    value = room.wastePercent.toFloat(),
                    onValueChange = { pct ->
                        onUpdateRoom { it.copy(wastePercent = pct.roundToInt().toDouble()) }
                    },
                    valueRange = 0f..25f,
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                HangComparisonContent(comp = drywall.comparison)
            }
        }
    }
}

@Composable
private fun HangComparisonContent(comp: com.northfield.studsheet.domain.OrientationComparison) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.horiz_vs_vert_fmt, comp.horizontalSheets, comp.verticalSheets),
            style = TabularMetricMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
            text = comp.buttJointReductionNote,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OpeningsListCard(
    room: RoomSpec,
    deductedSqFt: Double,
    onPlaceOpening: (OpeningType, Double) -> Unit,
    onRemoveOpening: (String) -> Unit,
    onUpdateRoom: ((RoomSpec) -> RoomSpec) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.section_openings_fmt, room.openings.size),
                    style = MaterialTheme.typography.titleMedium,
                )
                val dedStr = String.format(Locale.US, "%.1f", deductedSqFt)
                Text(
                    text = stringResource(R.string.deducted_sqft_fmt, dedStr),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val thresh = room.openingDeductionThresholdSqFt.toInt()
                Text(
                    text = stringResource(R.string.toggle_deduct_all_fmt, thresh),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = room.deductAllOpenings,
                    onCheckedChange = { all -> onUpdateRoom { it.copy(deductAllOpenings = all) } },
                )
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onPlaceOpening(OpeningType.DOOR, room.lengthFt * 0.25) },
                    modifier = Modifier.testTag("add_opening_door_btn"),
                ) {
                    Text(stringResource(R.string.btn_add_door))
                }
                OutlinedButton(
                    onClick = { onPlaceOpening(OpeningType.WINDOW, room.lengthFt * 0.55) },
                    modifier = Modifier.testTag("add_opening_window_btn"),
                ) {
                    Text(stringResource(R.string.btn_add_window))
                }
            }

            room.openings.forEach { op ->
                OpeningRowItem(
                    label = op.label,
                    dimensionsText = "${formatCleanNumber(op.widthFt)}' x ${formatCleanNumber(op.heightFt)}' " +
                        "(${String.format(Locale.US, "%.1f", op.areaSqFt)} sq ft)",
                    onRemove = { onRemoveOpening(op.id) },
                )
            }
        }
    }
}

@Composable
private fun OpeningRowItem(
    label: String,
    dimensionsText: String,
    onRemove: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = dimensionsText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_remove_opening, label),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

private fun formatCleanNumber(value: Double): String =
    if (value % 1.0 == 0.0) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
