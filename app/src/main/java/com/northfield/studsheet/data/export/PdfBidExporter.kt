package com.northfield.studsheet.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.studsheet.domain.JobTakeoffSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object PdfBidExporter {
    private const val PAGE_WIDTH = 612
    private const val PAGE_HEIGHT = 792
    private const val MARGIN = 40f

    suspend fun exportBidPdf(
        context: Context,
        summary: JobTakeoffSummary,
    ): File =
        withContext(Dispatchers.IO) {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeName = summary.jobName
                .replace(Regex("[^A-Za-z0-9_-]"), "_")
                .take(32)
                .ifBlank { "takeoff" }
            val outFile = File(exportDir, "StudSheet_Bid_$safeName.pdf")

            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val headerPaint = Paint().apply {
                color = Color.parseColor("#0F62FE")
                style = Paint.Style.FILL
            }
            val titlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 18f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val subTitlePaint = Paint().apply {
                color = Color.parseColor("#DCE8FF")
                textSize = 11f
                typeface = Typeface.SANS_SERIF
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#0F1724")
                textSize = 11f
                typeface = Typeface.SANS_SERIF
            }
            val monoPaint = Paint().apply {
                color = Color.parseColor("#0F1724")
                textSize = 10f
                typeface = Typeface.MONOSPACE
            }
            val sectionPaint = Paint().apply {
                color = Color.parseColor("#0F62FE")
                textSize = 13f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }

            canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 84f, headerPaint)
            canvas.drawText("STUDSHEET — DRYWALL & FRAMING BID PROPOSAL", MARGIN, 38f, titlePaint)
            val client = summary.clientName.ifBlank { "Standard Bid" }
            canvas.drawText("Job: ${summary.jobName}  |  Client: $client", MARGIN, 60f, subTitlePaint)

            var y = 114f
            canvas.drawText("JOB MATERIAL SUMMARY", MARGIN, y, sectionPaint)
            y += 20f
            val totalCost = String.format(Locale.US, "$%.2f", summary.totalCost.totalCost)
            val areaText = String.format(Locale.US, "%.0f sq ft", summary.totalNetSqFt)
            val mudText = String.format(Locale.US, "%.1f gal", summary.totalMudGallons)
            canvas.drawText("Total Board: ${summary.totalSheets} sheets ($areaText)", MARGIN, y, monoPaint)
            y += 16f
            val mudLine = "Compound & Tape: $mudText (${summary.totalMudBuckets45Gal} buckets)" +
                " | ${summary.totalTapeRolls} tape rolls"
            canvas.drawText(mudLine, MARGIN, y, monoPaint)
            y += 16f
            val frameLine = "Framing: ${summary.totalStuds} studs" +
                " | ${summary.totalPlateSticks10Ft}x10' plates | ${summary.totalScrews} screws"
            canvas.drawText(frameLine, MARGIN, y, monoPaint)
            y += 18f
            canvas.drawText("Estimated Material Total: $totalCost", MARGIN, y, bodyPaint)
            y += 28f

            canvas.drawText("ROOM-BY-ROOM BREAKDOWN", MARGIN, y, sectionPaint)
            y += 18f
            summary.roomResults.take(16).forEach { result ->
                if (y > PAGE_HEIGHT - 60f) return@forEach
                val costStr = String.format(Locale.US, "$%.2f", result.cost.totalCost)
                val matName = result.framing.material.label.take(14)
                val line = "${result.room.name.take(20)} | ${result.drywall.totalSheets} " +
                    "${result.room.sheetSize.label} | ${result.framing.totalStuds} $matName | $costStr"
                canvas.drawText(line, MARGIN, y, monoPaint)
                y += 16f
            }

            document.finishPage(page)
            FileOutputStream(outFile).use { stream ->
                document.writeTo(stream)
            }
            document.close()
            outFile
        }
}
