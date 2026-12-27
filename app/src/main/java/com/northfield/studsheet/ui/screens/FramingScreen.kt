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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.northfield.studsheet.WorkbenchUiState
import com.northfield.studsheet.domain.FramingMaterial
import com.northfield.studsheet.domain.FramingResult
import com.northfield.studsheet.domain.RoomSpec
import com.northfield.studsheet.domain.StudSpacing
import com.northfield.studsheet.domain.TopPlateMode
import com.northfield.studsheet.ui.theme.TabularMetricLarge
import com.northfield.studsheet.ui.theme.TabularMetricMedium
import java.util.Locale

@Composable
fun FramingScreen(
    uiState: WorkbenchUiState,
    onUpdateRoom: ((RoomSpec) -> RoomSpec) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected = uiState.selectedRoomResult
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (selected == null) {
            Text(
                "Add a room in Board & Grid to compute stud framing.",
                style = MaterialTheme.typography.bodyLarge,
            )
            return@Column
        }

        val room = selected.room
        FramingSpecSelectorCard(room = room, onUpdateRoom = onUpdateRoom)
        FramingBreakdownGrid(room = room, framing = selected.framing)
        JobFramingTotalsCard(uiState = uiState)
        Spacer(Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FramingSpecSelectorCard(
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
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Stud Framing Spec — ${room.name}", style = MaterialTheme.typography.titleMedium)

            Text("Material & Gauge", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FramingMaterial.entries.forEach { mat ->
                    FilterChip(
                        selected = room.framingMaterial == mat,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUpdateRoom {
                                it.copy(
                                    framingMaterial = mat,
                                    topPlateMode = if (mat.isSteel) {
                                        TopPlateMode.STEEL_TOP_TRACK
                                    } else if (it.topPlateMode == TopPlateMode.STEEL_TOP_TRACK) {
                                        TopPlateMode.DOUBLE_TOP_PLATE
                                    } else {
                                        it.topPlateMode
                                    },
                                )
                            }
                        },
                        label = { Text(mat.label) },
                        modifier = Modifier.testTag("framing_material_${mat.name}"),
                    )
                }
            }

            Text("On-Center Stud Spacing", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudSpacing.entries.forEach { spacing ->
                    FilterChip(
                        selected = room.studSpacing == spacing,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUpdateRoom { it.copy(studSpacing = spacing) }
                        },
                        label = { Text(spacing.label) },
                        modifier = Modifier.testTag("framing_spacing_${spacing.name}"),
                    )
                }
            }

            if (!room.framingMaterial.isSteel) {
                Text("Top Plate Configuration", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(TopPlateMode.DOUBLE_TOP_PLATE, TopPlateMode.SINGLE_TOP_PLATE).forEach { mode ->
                        FilterChip(
                            selected = room.topPlateMode == mode,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUpdateRoom { it.copy(topPlateMode = mode) }
                            },
                            label = { Text(mode.label) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FramingBreakdownGrid(
    room: RoomSpec,
    framing: FramingResult,
) {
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
            Text(
                text = "Room Stud & Plate Schedule (${room.framingMaterial.depthLabel})",
                style = MaterialTheme.typography.titleMedium,
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FramingCell("TOTAL STUDS", "${framing.totalStuds}", Modifier.weight(1f))
                FramingCell("COMMON + CORNERS", "${framing.commonStuds}", Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FramingCell("KING STUDS", "${framing.kingStuds}", Modifier.weight(1f))
                FramingCell("JACK / TRIMMER", "${framing.jackStuds}", Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FramingCell("CRIPPLE STUDS", "${framing.crippleStuds}", Modifier.weight(1f))
                FramingCell("10' PLATES/TRACK", "${framing.plateOrTrackSticks10Ft} sticks", Modifier.weight(1f))
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val btmLf = String.format(Locale.US, "%.1f", framing.bottomPlateOrTrackLf)
                    val topLf = String.format(Locale.US, "%.1f", framing.topPlateOrTrackLf)
                    val hdrLf = String.format(Locale.US, "%.1f", framing.headerLinearFt)
                    Text(
                        text = "Header Lumber / Box Track: $hdrLf lin ft",
                        style = TabularMetricMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Text(
                        text = "Bottom Plate/Track: $btmLf lf  •  Top Plate/Track: $topLf lf",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun JobFramingTotalsCard(uiState: WorkbenchUiState) {
    val summary = uiState.summary ?: return
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Whole-Job Framing Totals", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${summary.totalStuds} total studs  •  " +
                    "${summary.totalPlateSticks10Ft} x 10' plates/track  •  " +
                    "${String.format(Locale.US, "%.1f", summary.totalHeaderLf)} lf headers",
                style = TabularMetricMedium,
            )
            Text(
                text = "Estimated Framing Cost: $${String.format(Locale.US, "%.2f", summary.totalCost.framingCost)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FramingCell(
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
            Text(
                text = value,
                style = TabularMetricLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
