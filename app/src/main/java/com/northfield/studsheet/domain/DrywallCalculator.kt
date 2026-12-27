package com.northfield.studsheet.domain

import kotlin.math.ceil
import kotlin.math.max

object DrywallCalculator {
    private const val MAX_OPENING_DEDUCT_RATIO = 0.75
    private const val MIN_DIM_FT = 0.5
    private const val MAX_DIM_FT = 500.0
    private const val MIN_SLOPE_FACTOR = 1.0
    private const val MAX_SLOPE_FACTOR = 1.65

    fun calculate(room: RoomSpec): DrywallResult {
        val length = room.lengthFt.coerceIn(MIN_DIM_FT, MAX_DIM_FT)
        val width = if (room.isSingleWallOnly) 0.0 else room.widthFt.coerceIn(MIN_DIM_FT, MAX_DIM_FT)
        val height = room.ceilingHeightFt.coerceIn(MIN_DIM_FT, MAX_DIM_FT)
        val slope = room.ceilingSlopeFactor.coerceIn(MIN_SLOPE_FACTOR, MAX_SLOPE_FACTOR)
        val wasteRatio = room.wastePercent.coerceIn(0.0, 50.0) / 100.0

        val wallLinearFt = if (room.isSingleWallOnly) length else 2.0 * (length + width)
        val wallGrossSqFt = wallLinearFt * height
        val ceilingSqFt = if (room.includeCeiling && !room.isSingleWallOnly) {
            length * width * slope
        } else {
            0.0
        }

        val rawDeductibleSqFt = room.openings.sumOf { opening ->
            val area = opening.areaSqFt
            val qualifies = room.deductAllOpenings || area >= room.openingDeductionThresholdSqFt
            if (qualifies) area else 0.0
        }
        val deductedOpeningSqFt = rawDeductibleSqFt.coerceAtMost(wallGrossSqFt * MAX_OPENING_DEDUCT_RATIO)
        val netWallSqFt = (wallGrossSqFt - deductedOpeningSqFt).coerceAtLeast(0.0)
        val netBoardSqFt = netWallSqFt + ceilingSqFt

        val sheet = room.sheetSize
        val horizontalWallSheets = estimateWallSheets(
            wallSegments = wallSegmentsFor(length, width, room.isSingleWallOnly),
            wallHeightFt = height,
            deductedSqFt = deductedOpeningSqFt,
            sheet = sheet,
            orientation = HangOrientation.HORIZONTAL,
        )
        val verticalWallSheets = estimateWallSheets(
            wallSegments = wallSegmentsFor(length, width, room.isSingleWallOnly),
            wallHeightFt = height,
            deductedSqFt = deductedOpeningSqFt,
            sheet = sheet,
            orientation = HangOrientation.VERTICAL,
        )

        val ceilingRawSheets = if (ceilingSqFt > 0.0) ceil(ceilingSqFt / sheet.areaSqFt).toInt() else 0
        val horizTotalRaw = horizontalWallSheets + ceilingRawSheets
        val vertTotalRaw = verticalWallSheets + ceilingRawSheets

        val horizWasteSqFt = (horizTotalRaw * sheet.areaSqFt - netBoardSqFt).coerceAtLeast(0.0)
        val vertWasteSqFt = (vertTotalRaw * sheet.areaSqFt - netBoardSqFt).coerceAtLeast(0.0)

        val recommended = if (horizTotalRaw <= vertTotalRaw) {
            HangOrientation.HORIZONTAL
        } else {
            HangOrientation.VERTICAL
        }

        val comparison = OrientationComparison(
            horizontalSheets = horizTotalRaw,
            verticalSheets = vertTotalRaw,
            horizontalWasteSqFt = horizWasteSqFt,
            verticalWasteSqFt = vertWasteSqFt,
            recommended = recommended,
            buttJointReductionNote = buildOrientationNote(height, sheet, recommended),
        )

        val effectiveOrientation = when (room.hangOrientation) {
            HangOrientation.AUTO_OPTIMAL -> recommended
            else -> room.hangOrientation
        }

        val chosenWallRaw = if (effectiveOrientation == HangOrientation.HORIZONTAL) {
            horizontalWallSheets
        } else {
            verticalWallSheets
        }
        val rawSheets = chosenWallRaw + ceilingRawSheets
        val totalWithWaste = ceil(rawSheets * (1.0 + wasteRatio)).toInt()
        val wasteSheets = (totalWithWaste - rawSheets).coerceAtLeast(0)

        return DrywallResult(
            wallLinearFt = wallLinearFt,
            wallGrossSqFt = wallGrossSqFt,
            ceilingSqFt = ceilingSqFt,
            deductedOpeningSqFt = deductedOpeningSqFt,
            netBoardSqFt = netBoardSqFt,
            rawSheets = rawSheets,
            wasteAllowanceSheets = wasteSheets,
            totalSheets = totalWithWaste,
            wallSheets = chosenWallRaw,
            ceilingSheets = ceilingRawSheets,
            effectiveOrientation = effectiveOrientation,
            comparison = comparison,
        )
    }

    private fun wallSegmentsFor(
        length: Double,
        width: Double,
        isSingleWallOnly: Boolean,
    ): List<Double> =
        if (isSingleWallOnly) {
            listOf(length)
        } else {
            listOf(length, width, length, width)
        }

    private fun estimateWallSheets(
        wallSegments: List<Double>,
        wallHeightFt: Double,
        deductedSqFt: Double,
        sheet: SheetSize,
        orientation: HangOrientation,
    ): Int {
        val grossArea = wallSegments.sumOf { it * wallHeightFt }
        val netFactor = if (grossArea > 0.0) ((grossArea - deductedSqFt) / grossArea).coerceIn(0.25, 1.0) else 1.0
        val sheetsPerWallSum = wallSegments.sumOf { segmentLen ->
            when (orientation) {
                HangOrientation.HORIZONTAL, HangOrientation.AUTO_OPTIMAL -> {
                    val courses = ceil(wallHeightFt / sheet.widthFt).toInt().coerceAtLeast(1)
                    val cols = ceil(segmentLen / sheet.lengthFt).toInt().coerceAtLeast(1)
                    courses * cols
                }
                HangOrientation.VERTICAL -> {
                    val cols = ceil(segmentLen / sheet.widthFt).toInt().coerceAtLeast(1)
                    val tiers = ceil(wallHeightFt / sheet.lengthFt).toInt().coerceAtLeast(1)
                    cols * tiers
                }
            }
        }
        val areaFloor = ceil((grossArea * netFactor) / sheet.areaSqFt).toInt()
        val adjusted = ceil(sheetsPerWallSum * netFactor).toInt()
        return max(areaFloor, adjusted)
    }

    private fun buildOrientationNote(
        heightFt: Double,
        sheet: SheetSize,
        recommended: HangOrientation,
    ): String =
        if (recommended == HangOrientation.HORIZONTAL) {
            "Horizontal hang fits ${heightFt.toInt()}' wall with fewer butt joints using ${sheet.label}."
        } else {
            "Vertical hang lowers offcut waste on ${heightFt.toInt()}' wall with ${sheet.label}."
        }
}
