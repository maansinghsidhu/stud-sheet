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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.studsheet.R
import com.northfield.studsheet.domain.HangOrientation
import com.northfield.studsheet.domain.OpeningType
import com.northfield.studsheet.domain.RoomSpec
import com.northfield.studsheet.domain.RoughOpening
import kotlin.math.ceil

private enum class CanvasTapMode(val labelRes: Int) {
    INSPECT(R.string.canvas_tap_inspect),
    PLACE_DOOR(R.string.canvas_tap_door),
    PLACE_WINDOW(R.string.canvas_tap_window),
}

private data class CanvasGeometry(
    val left: Float,
    val top: Float,
    val drawW: Float,
    val drawH: Float,
    val scale: Float,
    val wallLenFt: Float,
    val wallHtFt: Float,
)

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
    var tapMode by rememberSaveable { mutableStateOf(CanvasTapMode.PLACE_DOOR) }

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
                    Text(stringResource(R.string.canvas_title), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${room.lengthFt.toInt()}' W x ${room.ceilingHeightFt.toInt()}' H • " +
                            "${room.sheetSize.label} (${effectiveOrientation.label}) • ${room.studSpacing.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            CanvasTapModeSelector(
                tapMode = tapMode,
                onSelect = { mode ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    tapMode = mode
                },
            )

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
                text = stringResource(R.string.canvas_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CanvasTapModeSelector(
    tapMode: CanvasTapMode,
    onSelect: (CanvasTapMode) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CanvasTapMode.entries.forEach { mode ->
            FilterChip(
                selected = tapMode == mode,
                onClick = { onSelect(mode) },
                label = { Text(stringResource(mode.labelRes)) },
                modifier = Modifier.testTag("canvas_mode_${mode.name}"),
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
    val borderColor = MaterialTheme.colorScheme.outline
    val wallLenFt = room.lengthFt.coerceIn(4.0, 120.0).toFloat()
    val wallHtFt = room.ceilingHeightFt.coerceIn(6.0, 24.0).toFloat()

    val canvasDesc = stringResource(R.string.canvas_cd_template, room.name)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .background(gridBg, RoundedCornerShape(12.dp))
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .semantics {
                contentDescription = canvasDesc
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
            val geom = computeCanvasGeometry(size.width, size.height, wallLenFt, wallHtFt)
            drawBlueprintGridAndStuds(geom, room.studSpacing.inches / 12f)
            drawDrywallSheetSeams(geom, room, effectiveOrientation)
            drawPlatesAndOpenings(geom, room.openings)
        }
    }
}

private fun computeCanvasGeometry(
    width: Float,
    height: Float,
    wallLenFt: Float,
    wallHtFt: Float,
): CanvasGeometry {
    val pad = 28f
    val availW = (width - pad * 2f).coerceAtLeast(1f)
    val availH = (height - pad * 2f).coerceAtLeast(1f)
    val scale = minOf(availW / wallLenFt, availH / wallHtFt)
    val drawW = wallLenFt * scale
    val drawH = wallHtFt * scale
    return CanvasGeometry(
        left = (width - drawW) / 2f,
        top = (height - drawH) / 2f,
        drawW = drawW,
        drawH = drawH,
        scale = scale,
        wallLenFt = wallLenFt,
        wallHtFt = wallHtFt,
    )
}

private fun DrawScope.drawBlueprintGridAndStuds(
    geom: CanvasGeometry,
    studStepFt: Float,
) {
    val gridLine = Color(0xFF1F334D)
    val studLineColor = Color(0xFF3E638E)

    var gx = 0f
    while (gx <= geom.wallLenFt + 0.01f) {
        val x = geom.left + gx * geom.scale
        drawLine(gridLine, Offset(x, geom.top), Offset(x, geom.top + geom.drawH), strokeWidth = 1f)
        gx += 2f
    }
    var gy = 0f
    while (gy <= geom.wallHtFt + 0.01f) {
        val y = geom.top + gy * geom.scale
        drawLine(gridLine, Offset(geom.left, y), Offset(geom.left + geom.drawW, y), strokeWidth = 1f)
        gy += 2f
    }

    var sx = 0f
    while (sx <= geom.wallLenFt + 0.01f) {
        val x = geom.left + sx.coerceAtMost(geom.wallLenFt) * geom.scale
        drawLine(
            color = studLineColor,
            start = Offset(x, geom.top),
            end = Offset(x, geom.top + geom.drawH),
            strokeWidth = 1.6f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
        )
        sx += studStepFt
    }
}

private fun DrawScope.drawDrywallSheetSeams(
    geom: CanvasGeometry,
    room: RoomSpec,
    effectiveOrientation: HangOrientation,
) {
    val sheetSeamColor = Color(0xFF6FA8FF)
    val sheetW = room.sheetSize.widthFt.toFloat()
    val sheetL = room.sheetSize.lengthFt.toFloat()
    val seamStroke = Stroke(width = 2.2f)

    if (effectiveOrientation == HangOrientation.VERTICAL) {
        val cols = ceil(geom.wallLenFt / sheetW).toInt().coerceAtLeast(1)
        val rows = ceil(geom.wallHtFt / sheetL).toInt().coerceAtLeast(1)
        for (r in 0 until rows) {
            val y0 = geom.top + (r * sheetL).coerceAtMost(geom.wallHtFt) * geom.scale
            val y1 = geom.top + ((r + 1) * sheetL).coerceAtMost(geom.wallHtFt) * geom.scale
            for (c in 0 until cols) {
                val x0 = geom.left + (c * sheetW).coerceAtMost(geom.wallLenFt) * geom.scale
                val x1 = geom.left + ((c + 1) * sheetW).coerceAtMost(geom.wallLenFt) * geom.scale
                drawRect(sheetSeamColor, Offset(x0, y0), Size(x1 - x0, y1 - y0), style = seamStroke)
            }
        }
        return
    }

    val courses = ceil(geom.wallHtFt / sheetW).toInt().coerceAtLeast(1)
    for (course in 0 until courses) {
        val y0 = geom.top + (course * sheetW).coerceAtMost(geom.wallHtFt) * geom.scale
        val y1 = geom.top + ((course + 1) * sheetW).coerceAtMost(geom.wallHtFt) * geom.scale
        var curX = 0f
        var firstSpan = if (course % 2 == 1) sheetL / 2f else sheetL
        while (curX < geom.wallLenFt - 0.01f) {
            val nextX = (curX + firstSpan).coerceAtMost(geom.wallLenFt)
            val x0 = geom.left + curX * geom.scale
            val x1 = geom.left + nextX * geom.scale
            drawRect(sheetSeamColor, Offset(x0, y0), Size(x1 - x0, y1 - y0), style = seamStroke)
            curX = nextX
            firstSpan = sheetL
        }
    }
}

private fun DrawScope.drawPlatesAndOpenings(
    geom: CanvasGeometry,
    openings: List<RoughOpening>,
) {
    val plateColor = Color(0xFFE67E22)
    val doorColor = Color(0xFF4FD1B8)
    val windowColor = Color(0xFFFFB74D)

    drawLine(plateColor, Offset(geom.left, geom.top), Offset(geom.left + geom.drawW, geom.top), strokeWidth = 4f)
    val bottomY = geom.top + geom.drawH
    drawLine(plateColor, Offset(geom.left, bottomY), Offset(geom.left + geom.drawW, bottomY), strokeWidth = 4f)

    openings.forEach { op ->
        val opW = op.widthFt.toFloat().coerceAtMost(geom.wallLenFt)
        val opH = op.heightFt.toFloat().coerceAtMost(geom.wallHtFt)
        val opX = op.offsetFromLeftFt.toFloat().coerceIn(0f, (geom.wallLenFt - opW).coerceAtLeast(0f))
        val sill = op.sillHeightFt.toFloat().coerceIn(0f, (geom.wallHtFt - opH).coerceAtLeast(0f))
        val rectLeft = geom.left + opX * geom.scale
        val rectBottom = bottomY - sill * geom.scale
        val rectTop = (rectBottom - opH * geom.scale).coerceAtLeast(geom.top)
        val opColor = if (op.type == OpeningType.WINDOW) windowColor else doorColor
        val boxSize = Size(opW * geom.scale, rectBottom - rectTop)

        drawRect(opColor.copy(alpha = 0.24f), Offset(rectLeft, rectTop), boxSize)
        drawRect(opColor, Offset(rectLeft, rectTop), boxSize, style = Stroke(width = 3f))
    }
}

private fun findOpeningAt(
    openings: List<RoughOpening>,
    tapXFt: Double,
): RoughOpening? =
    openings.lastOrNull { op ->
        tapXFt in op.offsetFromLeftFt..(op.offsetFromLeftFt + op.widthFt)
    }
