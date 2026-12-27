package com.northfield.studsheet.domain

import kotlin.math.ceil

object JobTakeoffEngine {
    private const val BUCKET_GALLONS = 4.5
    private const val SCREWS_PER_5LB_BOX = 725.0

    fun calculateRoom(
        room: RoomSpec,
        priceBook: MaterialPriceBook = MaterialPriceBook(),
    ): RoomTakeoffResult {
        val drywall = DrywallCalculator.calculate(room)
        val finish = FinishMaterialCalculator.calculate(room, drywall)
        val framing = FramingCalculator.calculate(room, drywall.wallLinearFt)

        val drywallCost = drywall.totalSheets * priceBook.pricePerSheet
        val finishCost = (finish.buckets45Gal * priceBook.pricePerMudBucket45Gal) +
            (finish.tapeRolls * priceBook.pricePerTapeRoll) +
            (finish.cornerBeadSticks * priceBook.pricePerCornerBeadStick) +
            (finish.screwBoxes5Lb * priceBook.pricePerScrewBox5Lb)
        val studUnitPrice = if (framing.material.isSteel) {
            priceBook.pricePerSteelStud
        } else {
            priceBook.pricePerWoodStud
        }
        val framingCost = (framing.totalStuds * studUnitPrice) +
            (framing.plateOrTrackSticks10Ft * priceBook.pricePerPlateOrTrackStick10Ft) +
            (framing.headerLinearFt * priceBook.pricePerHeaderLf)

        return RoomTakeoffResult(
            room = room,
            drywall = drywall,
            finish = finish,
            framing = framing,
            cost = CostBreakdown(
                drywallCost = drywallCost,
                finishCost = finishCost,
                framingCost = framingCost,
            ),
        )
    }

    fun calculateJob(
        jobId: String,
        jobName: String,
        clientName: String,
        rooms: List<RoomSpec>,
        priceBook: MaterialPriceBook = MaterialPriceBook(),
    ): JobTakeoffSummary {
        val results = rooms.map { calculateRoom(it, priceBook) }
        val totalSheets = results.sumOf { it.drywall.totalSheets }
        val totalNetSqFt = results.sumOf { it.drywall.netBoardSqFt }
        val totalMudGallons = results.sumOf { it.finish.mudGallons }
        val totalMudBuckets = if (totalMudGallons > 0.0) ceil(totalMudGallons / BUCKET_GALLONS).toInt() else 0
        val totalTapeRolls = results.sumOf { it.finish.tapeRolls }
        val totalBeadSticks = results.sumOf { it.finish.cornerBeadSticks }
        val totalScrews = results.sumOf { it.finish.screwCount }
        val totalScrewBoxes = if (totalScrews > 0) ceil(totalScrews / SCREWS_PER_5LB_BOX).toInt() else 0
        val totalStuds = results.sumOf { it.framing.totalStuds }
        val totalPlateSticks = results.sumOf { it.framing.plateOrTrackSticks10Ft }
        val totalHeaderLf = results.sumOf { it.framing.headerLinearFt }

        val drywallCost = results.sumOf { it.cost.drywallCost }
        val finishCost = results.sumOf { it.cost.finishCost }
        val framingCost = results.sumOf { it.cost.framingCost }

        return JobTakeoffSummary(
            jobId = jobId,
            jobName = jobName,
            clientName = clientName,
            roomResults = results,
            totalSheets = totalSheets,
            totalNetSqFt = totalNetSqFt,
            totalMudGallons = totalMudGallons,
            totalMudBuckets45Gal = totalMudBuckets,
            totalTapeRolls = totalTapeRolls,
            totalCornerBeadSticks = totalBeadSticks,
            totalScrews = totalScrews,
            totalScrewBoxes5Lb = totalScrewBoxes,
            totalStuds = totalStuds,
            totalPlateSticks10Ft = totalPlateSticks,
            totalHeaderLf = totalHeaderLf,
            totalCost = CostBreakdown(
                drywallCost = drywallCost,
                finishCost = finishCost,
                framingCost = framingCost,
            ),
        )
    }
}
