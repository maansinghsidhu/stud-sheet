package com.northfield.studsheet.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.studsheet.domain.HangOrientation
import com.northfield.studsheet.domain.OpeningType
import com.northfield.studsheet.domain.RoomSpec
import com.northfield.studsheet.domain.RoughOpening
import kotlin.math.ceil

enum class CanvasTapMode(val label: String) {
    INSPECT("Inspect / Remove"),
    PLACE_DOOR("+ Door (3x6'8\")"),
    PLACE_WINDOW("+ Window (4x4')"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WallElevationGridSection(
    room: RoomSpec,
    effectiveOrientation: HangOrientation,
    onPlaceOpening: (OpeningType, Double) -> Unit,
    onRemoveOpening: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var tapMode by remember { mutableStateOf(CanvasTapMode.PLACE_DOOR) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Wall Elevation & Sheet Grid",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "${room.lengthFt.toInt()}' W x ${room.ceilingHeightFt.toInt()}' H • " +
                            "${room.sheetSize.label} (${effectiveOrientation.label}) • ${room.studSpacing.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CanvasTapMode.entries.forEach { mode ->
                    FilterChip(
                        selected = tapMode == mode,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            tapMode = mode
                        },
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("canvas_mode_${mode.name}"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            WallElevationGridCanvas(
                room = room,
                effectiveOrientation = effectiveOrientation,
                onCanvasTapFt = { tapXFt ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    when (tapMode) {
                        CanvasTapMode.PLACE_DOOR -> onPlaceOpening(OpeningType.DOOR, tapXFt)
                        CanvasTapMode.PLACE_WINDOW -> onPlaceOpening(OpeningType.WINDOW, tapXFt)
                        CanvasTapMode.INSPECT -> {
                            val hit = findOpeningAt(room.openings, tapXFt)
                            if (hit != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onRemoveOpening(hit.id)
                            }
                        }
                    }
                },
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tap the wall grid above to place doors/windows or tap an opening in Inspect mode to remove it.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WallElevationGridCanvas(
    room: RoomSpec,
    effectiveOrientation: HangOrientation,
    onCanvasTapFt: (Double) -> Unit,
) {
    val gridBg = Color(0xFF0E1726)
    val gridLine = Color(0xFF1F334D)
    val studLineColor = Color(0xFF3E638E)
    val sheetSeamColor = Color(0xFF6FA8FF)
    val plateColor = Color(0xFFE67E22)
    val doorColor = Color(0xFF4FD1B8)
    val windowColor = Color(0xFFFFB74D)
    val borderColor = MaterialTheme.colorScheme.outline

    val wallLenFt = room.lengthFt.coerceIn(4.0, 120.0).toFloat()
    val wallHtFt = room.ceilingHeightFt.coerceIn(6.0, 24.0).toFloat()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .background(gridBg, RoundedCornerShape(12.dp))
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .semantics {
                contentDescription = "Interactive wall elevation blueprint grid for ${room.name}"
            }
            .testTag("wall_elevation_canvas")
            .pointerInput(room.id, wallLenFt) {
                detectTapGestures { offset ->
                    val pad = 28f
                    val drawableW = (size.width - pad * 2f).coerceAtLeast(1f)
                    val ratio = ((offset.x - pad) / drawableW).coerceIn(0f, 1f)
                    onCanvasTapFt((ratio * wallLenFt).toDouble())
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pad = 28f
            val availW = (size.width - pad * 2f).coerceAtLeast(1f)
            val availH = (size.height - pad * 2f).coerceAtLeast(1f)
            val scale = minOf(availW / wallLenFt, availH / wallHtFt)
            val drawW = wallLenFt * scale
            val drawH = wallHtFt * scale
            val left = (size.width - drawW) / 2f
            val top = (size.height - drawH) / 2f

            // 1. Blueprint 2ft background grid
            var gx = 0f
            while (gx <= wallLenFt + 0.01f) {
                val x = left + gx * scale
                drawLine(gridLine, Offset(x, top), Offset(x, top + drawH), strokeWidth = 1f)
                gx += 2f
            }
            var gy = 0f
            while (gy <= wallHtFt + 0.01f) {
                val y = top + gy * scale
                drawLine(gridLine, Offset(left, y), Offset(left + drawW, y), strokeWidth = 1f)
                gy += 2f
            }

            // 2. Stud bay lines (16" or 24" O.C.)
            val studStepFt = room.studSpacing.inches / 12f
            var sx = 0f
            while (sx <= wallLenFt + 0.01f) {
                val x = left + (sx.coerceAtMost(wallLenFt)) * scale
                drawLine(
                    color = studLineColor,
                    start = Offset(x, top),
                    end = Offset(x, top + drawH),
                    strokeWidth = 1.6f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
                )
                sx += studStepFt
            }

            // 3. Staggered drywall sheet seams
            val sheetW = room.sheetSize.widthFt.toFloat()
            val sheetL = room.sheetSize.lengthFt.toFloat()
            val seamStroke = Stroke(width = 2.2f)

            if (effectiveOrientation == HangOrientation.VERTICAL) {
                val cols = ceil(wallLenFt / sheetW).toInt().coerceAtLeast(1)
                val rows = ceil(wallHtFt / sheetL).toInt().coerceAtLeast(1)
                for (r in 0 until rows) {
                    val y0 = top + (r * sheetL).coerceAtMost(wallHtFt) * scale
                    val y1 = top + ((r + 1) * sheetL).coerceAtMost(wallHtFt) * scale
                    for (c in 0 until cols) {
                        val x0 = left + (c * sheetW).coerceAtMost(wallLenFt) * scale
                        val x1 = left + ((c + 1) * sheetW).coerceAtMost(wallLenFt) * scale
                        drawRect(
                            color = sheetSeamColor,
                            topLeft = Offset(x0, y0),
                            size = Size(x1 - x0, y1 - y0),
                            style = seamStroke,
                        )
                    }
                }
            } else {
                val courses = ceil(wallHtFt / sheetW).toInt().coerceAtLeast(1)
                for (course in 0 until courses) {
                    val y0 = top + (course * sheetW).coerceAtMost(wallHtFt) * scale
                    val y1 = top + ((course + 1) * sheetW).coerceAtMost(wallHtFt) * scale
                    val staggerFt = if (course % 2 == 1) sheetL / 2f else 0f
                    var curX = 0f
                    var firstSpan = if (staggerFt > 0f) staggerFt else sheetL
                    while (curX < wallLenFt - 0.01f) {
                        val nextX = (curX + firstSpan).coerceAtMost(wallLenFt)
                        val x0 = left + curX * scale
                        val x1 = left + nextX * scale
                        drawRect(
                            color = sheetSeamColor,
                            topLeft = Offset(x0, y0),
                            size = Size(x1 - x0, y1 - y0),
                            style = seamStroke,
                        )
                        curX = nextX
                        firstSpan = sheetL
                    }
                }
            }

            // 4. Top plate & bottom track/plate highlight bands
            drawLine(plateColor, Offset(left, top), Offset(left + drawW, top), strokeWidth = 4f)
            drawLine(plateColor, Offset(left, top + drawH), Offset(left + drawW, top + drawH), strokeWidth = 4f)

            // 5. Rough openings with king/jack framing edges
            room.openings.forEach { op ->
                val opW = op.widthFt.toFloat().coerceAtMost(wallLenFt)
                val opH = op.heightFt.toFloat().coerceAtMost(wallHtFt)
                val opX = op.offsetFromLeftFt.toFloat().coerceIn(0f, (wallLenFt - opW).coerceAtLeast(0f))
                val sill = op.sillHeightFt.toFloat().coerceIn(0f, (wallHtFt - opH).coerceAtLeast(0f))
                val rectLeft = left + opX * scale
                val rectWidth = opW * scale
                val rectBottom = top + drawH - sill * scale
                val rectTop = (rectBottom - opH * scale).coerceAtLeast(top)
                val opColor = if (op.type == OpeningType.WINDOW) windowColor else doorColor

                drawRect(
                    color = opColor.copy(alpha = 0.24f),
                    topLeft = Offset(rectLeft, rectTop),
                    size = Size(rectWidth, rectBottom - rectTop),
                )
                drawRect(
                    color = opColor,
                    topLeft = Offset(rectLeft, rectTop),
                    size = Size(rectWidth, rectBottom - rectTop),
                    style = Stroke(width = 3f),
                )
            }
        }
    }
}

private fun findOpeningAt(
    openings: List<RoughOpening>,
    tapXFt: Double,
): RoughOpening? =
    openings.lastOrNull { op ->
        tapXFt in op.offsetFromLeftFt..(op.offsetFromLeftFt + op.widthFt)
    }
