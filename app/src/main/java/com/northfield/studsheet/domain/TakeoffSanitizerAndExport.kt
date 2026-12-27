package com.northfield.studsheet.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Locale
import java.util.UUID

object TakeoffSanitizerAndExport {
    private const val MAX_IMPORT_BYTES = 512 * 1024
    private const val MAX_IMPORT_ROOMS = 200
    private val FORMULA_PREFIXES = charArrayOf('=', '+', '-', '@', '\t', '\r')

    private val jsonCodec = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun sanitizeCsvCell(raw: String): String {
        val normalized = raw.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ')
        val firstNonSpace = normalized.trimStart().firstOrNull()
        val firstRaw = normalized.firstOrNull()
        val needsPrefix = (firstRaw != null && firstRaw in FORMULA_PREFIXES) ||
            (firstNonSpace != null && firstNonSpace in FORMULA_PREFIXES)
        val neutralized = if (needsPrefix) "'$normalized" else normalized
        val needsQuotes = neutralized.contains(',') ||
            neutralized.contains('"') ||
            neutralized.contains('\r') ||
            neutralized.contains('\n')
        return if (needsQuotes) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    fun formatPickListCsv(summary: JobTakeoffSummary): String {
        val sb = StringBuilder()
        sb.appendLine(
            "Job,Room,Size_Ft,Sheet_Type,Hang,Net_SqFt,Sheets,Finish_Level," +
                "Mud_Gal,Tape_Rolls,Bead_Sticks,Screws,Stud_Spec,Spacing,Total_Studs,Plate_10ft,Est_Cost",
        )
        summary.roomResults.forEach { r ->
            val dim = String.format(
                Locale.US,
                "%.1fx%.1fx%.1f",
                r.room.lengthFt,
                r.room.widthFt,
                r.room.ceilingHeightFt,
            )
            val row = listOf(
                summary.jobName,
                r.room.name,
                dim,
                r.room.sheetSize.label,
                r.drywall.effectiveOrientation.label,
                String.format(Locale.US, "%.1f", r.drywall.netBoardSqFt),
                r.drywall.totalSheets.toString(),
                r.finish.finishLevel.shortLabel,
                String.format(Locale.US, "%.1f", r.finish.mudGallons),
                r.finish.tapeRolls.toString(),
                r.finish.cornerBeadSticks.toString(),
                r.finish.screwCount.toString(),
                r.framing.material.label,
                r.framing.spacing.label,
                r.framing.totalStuds.toString(),
                r.framing.plateOrTrackSticks10Ft.toString(),
                String.format(Locale.US, "%.2f", r.cost.totalCost),
            ).joinToString(",") { sanitizeCsvCell(it) }
            sb.appendLine(row)
        }
        return sb.toString()
    }

    fun formatClipboardSummary(summary: JobTakeoffSummary): String {
        val sb = StringBuilder()
        sb.appendLine("STUDSHEET PICK LIST — ${summary.jobName}")
        if (summary.clientName.isNotBlank()) {
            sb.appendLine("Client: ${summary.clientName}")
        }
        sb.appendLine("----------------------------------------")
        val areaStr = String.format(Locale.US, "%.0f", summary.totalNetSqFt)
        val mudStr = String.format(Locale.US, "%.1f", summary.totalMudGallons)
        val costStr = String.format(Locale.US, "%.2f", summary.totalCost.totalCost)
        sb.appendLine("Total Drywall Sheets: ${summary.totalSheets} ($areaStr sq ft)")
        sb.appendLine("Joint Compound: $mudStr gal (${summary.totalMudBuckets45Gal} x 4.5gal buckets)")
        sb.appendLine("Tape Rolls: ${summary.totalTapeRolls} | Corner Bead: ${summary.totalCornerBeadSticks}")
        sb.appendLine("Drywall Screws: ${summary.totalScrews} (${summary.totalScrewBoxes5Lb} x 5lb boxes)")
        sb.appendLine("Framing Studs: ${summary.totalStuds} | Track/Plate 10': ${summary.totalPlateSticks10Ft}")
        sb.appendLine("Estimated Material Cost: $$costStr")
        sb.appendLine("----------------------------------------")
        summary.roomResults.forEach { r ->
            val roomMud = String.format(Locale.US, "%.1f", r.finish.mudGallons)
            sb.appendLine(
                "- ${r.room.name}: ${r.drywall.totalSheets} ${r.room.sheetSize.label} " +
                    "(${r.drywall.effectiveOrientation.label}), ${r.framing.totalStuds} studs, " +
                    "$roomMud gal mud",
            )
        }
        return sb.toString().trimEnd()
    }

    fun importRoomsFromCsv(csvText: String): CsvImportResult {
        val bytes = csvText.toByteArray(Charsets.UTF_8)
        if (bytes.size > MAX_IMPORT_BYTES) {
            return CsvImportResult.Error("CSV exceeds 512 KB import limit.")
        }
        val lines = csvText.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(MAX_IMPORT_ROOMS + 1)
            .toList()
        if (lines.isEmpty()) {
            return CsvImportResult.Error("CSV input is empty.")
        }

        val parsed = mutableListOf<RoomSpec>()
        for ((idx, line) in lines.withIndex()) {
            if (parsed.size >= MAX_IMPORT_ROOMS) break
            val cells = splitCsvLine(line)
            val isHeader = idx == 0 && cells.firstOrNull()?.contains("room", ignoreCase = true) == true
            if (!isHeader) {
                parseCsvRoomRow(cells, parsed.size + 1)?.let { parsed += it }
            }
        }

        return if (parsed.isEmpty()) {
            CsvImportResult.Error("No valid room rows found. Expected: Room,LengthFt,WidthFt,CeilingFt")
        } else {
            CsvImportResult.Success(parsed)
        }
    }

    private fun parseCsvRoomRow(
        cells: List<String>,
        fallbackIndex: Int,
    ): RoomSpec? {
        if (cells.size < 4) return null
        val len = cells[1].trim().toDoubleOrNull()?.coerceIn(1.0, 500.0) ?: return null
        val wid = cells[2].trim().toDoubleOrNull()?.coerceIn(0.0, 500.0) ?: return null
        val ht = cells[3].trim().toDoubleOrNull()?.coerceIn(4.0, 40.0) ?: return null
        val name = cells[0].trim().take(60).ifBlank { "Room $fallbackIndex" }
        val doorCount = cells.getOrNull(4)?.trim()?.toIntOrNull()?.coerceIn(0, 12) ?: 1
        val openings = List(doorCount) { i ->
            RoughOpening(
                id = UUID.randomUUID().toString(),
                label = "Door ${i + 1}",
                type = OpeningType.DOOR,
                widthFt = 3.0,
                heightFt = 6.67,
                offsetFromLeftFt = 2.0 + (i * 4.5),
            )
        }
        return RoomSpec(
            id = UUID.randomUUID().toString(),
            name = name,
            lengthFt = len,
            widthFt = wid,
            ceilingHeightFt = ht,
            isSingleWallOnly = wid == 0.0,
            openings = openings,
        )
    }

    fun encodeBackup(payload: JobBackupPayload): String = jsonCodec.encodeToString(payload)

    fun decodeBackup(rawJson: String): JobBackupPayload? {
        if (rawJson.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES * 2) return null
        return runCatching {
            val decoded = jsonCodec.decodeFromString<JobBackupPayload>(rawJson)
            decoded.copy(rooms = decoded.rooms.take(MAX_IMPORT_ROOMS))
        }.getOrNull()
    }

    private fun splitCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    result += current.toString()
                    current.clear()
                }
                else -> current.append(ch)
            }
        }
        result += current.toString()
        return result
    }
}

@Serializable
data class JobBackupPayload(
    val schemaVersion: Int = 1,
    val jobName: String,
    val clientName: String,
    val rooms: List<RoomSpec>,
    val priceBook: MaterialPriceBook = MaterialPriceBook(),
)

sealed interface CsvImportResult {
    data class Success(val rooms: List<RoomSpec>) : CsvImportResult
    data class Error(val message: String) : CsvImportResult
}
