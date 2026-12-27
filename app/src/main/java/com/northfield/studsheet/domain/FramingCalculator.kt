package com.northfield.studsheet.domain

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max

object FramingCalculator {
    private const val INCHES_PER_FOOT = 12.0
    private const val PLATE_STICK_LENGTH_FT = 10.0
    private const val WIDE_HEADER_THRESHOLD_FT = 6.0

    fun calculate(
        room: RoomSpec,
        wallLinearFt: Double,
    ): FramingResult {
        val linearFt = wallLinearFt.coerceAtLeast(0.0)
        val spacingIn = room.studSpacing.inches.toDouble()
        val cornerExtras = if (room.isSingleWallOnly) {
            0
        } else if (room.framingMaterial.isSteel) {
            4
        } else {
            8
        }

        val commonStuds = if (linearFt > 0.0) {
            ceil((linearFt * INCHES_PER_FOOT) / spacingIn).toInt() + 1 + cornerExtras
        } else {
            0
        }

        var kingStuds = 0
        var jackStuds = 0
        var crippleStuds = 0
        var headerLinearFt = 0.0

        for (opening in room.openings) {
            val widthFt = opening.widthFt.coerceAtLeast(0.0)
            if (widthFt <= 0.0) continue
            kingStuds += 2
            jackStuds += if (widthFt >= WIDE_HEADER_THRESHOLD_FT) 4 else 2
            val spansInsideOpening = max(0, floor((widthFt * INCHES_PER_FOOT) / spacingIn).toInt() - 1)
            crippleStuds += if (opening.type == OpeningType.WINDOW) {
                spansInsideOpening * 2
            } else {
                spansInsideOpening
            }
            headerLinearFt += (widthFt + 0.5) * 2.0
        }

        val totalStuds = commonStuds + kingStuds + jackStuds + crippleStuds
        val bottomLf = linearFt
        val topPlies = if (room.framingMaterial.isSteel) 1 else room.topPlateMode.topPlatePlies
        val topLf = linearFt * topPlies
        val plateSticks = if (bottomLf + topLf > 0.0) {
            ceil((bottomLf + topLf) / PLATE_STICK_LENGTH_FT).toInt()
        } else {
            0
        }

        return FramingResult(
            material = room.framingMaterial,
            spacing = room.studSpacing,
            commonStuds = commonStuds,
            kingStuds = kingStuds,
            jackStuds = jackStuds,
            crippleStuds = crippleStuds,
            totalStuds = totalStuds,
            bottomPlateOrTrackLf = bottomLf,
            topPlateOrTrackLf = topLf,
            plateOrTrackSticks10Ft = plateSticks,
            headerLinearFt = headerLinearFt,
        )
    }
}
