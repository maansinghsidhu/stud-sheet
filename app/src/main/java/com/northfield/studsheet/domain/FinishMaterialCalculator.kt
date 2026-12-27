package com.northfield.studsheet.domain

import kotlin.math.ceil

object FinishMaterialCalculator {
    private const val BUCKET_GALLONS = 4.5
    private const val TAPE_LF_PER_SQFT = 0.38
    private const val SCREWS_PER_SQFT = 1.25
    private const val SCREWS_PER_5LB_BOX = 725.0

    fun calculate(
        room: RoomSpec,
        drywall: DrywallResult,
    ): FinishMaterialResult {
        val boardSqFt = drywall.netBoardSqFt.coerceAtLeast(0.0)
        val mudGallons = boardSqFt * room.finishLevel.mudGalPerSqFt
        val buckets = if (mudGallons > 0.0) ceil(mudGallons / BUCKET_GALLONS).toInt() else 0

        val cornerSeams = (if (room.isSingleWallOnly) 0.0 else 4.0 * room.ceilingHeightFt) +
            if (room.includeCeiling && !room.isSingleWallOnly) drywall.wallLinearFt else 0.0
        val tapeLinearFt = (boardSqFt * TAPE_LF_PER_SQFT) + cornerSeams
        val tapeRolls = if (tapeLinearFt > 0.0) {
            ceil(tapeLinearFt / room.tapeType.rollLengthFt.toDouble()).toInt()
        } else {
            0
        }

        val outsideCornerLf = room.outsideCorners.coerceAtLeast(0) * room.ceilingHeightFt.coerceAtLeast(0.0)
        val windowReturnLf = room.openings
            .filter { it.type == OpeningType.WINDOW || it.type == OpeningType.ARCHWAY }
            .sumOf { (it.widthFt * 2.0) + (it.heightFt * 2.0) }
        val cornerBeadLinearFt = outsideCornerLf + windowReturnLf
        val cornerBeadSticks = if (cornerBeadLinearFt > 0.0) {
            ceil(cornerBeadLinearFt / room.cornerBeadStick.lengthFt.toDouble()).toInt()
        } else {
            0
        }

        val screwCount = if (boardSqFt > 0.0) ceil(boardSqFt * SCREWS_PER_SQFT).toInt() else 0
        val screwBoxes5Lb = if (screwCount > 0) ceil(screwCount / SCREWS_PER_5LB_BOX).toInt() else 0

        return FinishMaterialResult(
            finishLevel = room.finishLevel,
            mudGallons = mudGallons,
            buckets45Gal = buckets,
            tapeLinearFt = tapeLinearFt,
            tapeRolls = tapeRolls,
            cornerBeadLinearFt = cornerBeadLinearFt,
            cornerBeadSticks = cornerBeadSticks,
            screwCount = screwCount,
            screwBoxes5Lb = screwBoxes5Lb,
        )
    }
}
