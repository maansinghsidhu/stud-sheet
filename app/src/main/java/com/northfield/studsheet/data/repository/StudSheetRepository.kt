package com.northfield.studsheet.data.repository

import com.northfield.studsheet.data.local.AiHistoryEntity
import com.northfield.studsheet.data.local.JobEntity
import com.northfield.studsheet.data.local.PriceBookEntity
import com.northfield.studsheet.data.local.RoomEntity
import com.northfield.studsheet.data.local.StudSheetDatabase
import com.northfield.studsheet.data.local.StudSheetPreferences
import com.northfield.studsheet.domain.FramingMaterial
import com.northfield.studsheet.domain.HangOrientation
import com.northfield.studsheet.domain.JobBackupPayload
import com.northfield.studsheet.domain.MaterialPriceBook
import com.northfield.studsheet.domain.OpeningType
import com.northfield.studsheet.domain.RoomSpec
import com.northfield.studsheet.domain.RoughOpening
import com.northfield.studsheet.domain.SheetSize
import com.northfield.studsheet.domain.StudSpacing
import com.northfield.studsheet.domain.TopPlateMode
import com.northfield.studsheet.domain.UsgFinishLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.util.UUID

class StudSheetRepository(
    private val db: StudSheetDatabase,
    private val preferences: StudSheetPreferences,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val jobsFlow: Flow<List<JobEntity>> = db.jobDao().observeAll()

    val priceBookFlow: Flow<MaterialPriceBook> = db.priceBookDao().observeById().map { entity ->
        entity?.let { runCatching { json.decodeFromString<MaterialPriceBook>(it.json) }.getOrNull() }
            ?: MaterialPriceBook()
    }

    val aiHistoryFlow: Flow<List<AiHistoryEntity>> = db.aiHistoryDao().observeRecent()

    fun observeRoomsForJob(jobId: String): Flow<List<RoomSpec>> =
        db.roomDao().observeForJob(jobId).map { entities ->
            entities.mapNotNull { entity ->
                runCatching { json.decodeFromString<RoomSpec>(entity.specJson) }.getOrNull()
            }
        }

    suspend fun ensureSeededAndGetActiveJobId(): String {
        val existingJobs = db.jobDao().getAllOnce()
        val prefs = preferences.getSnapshot()
        if (existingJobs.isNotEmpty()) {
            val active = existingJobs.firstOrNull { it.id == prefs.activeJobId } ?: existingJobs.first()
            if (active.id != prefs.activeJobId) {
                preferences.setActiveJobId(active.id)
            }
            return active.id
        }

        val now = System.currentTimeMillis()
        val starterJobId = "job-basement-suite"
        db.jobDao().upsert(
            JobEntity(
                id = starterJobId,
                name = "Basement Suite Framing & Board",
                clientName = "Northfield Remodel",
                updatedAtEpochMs = now,
            ),
        )
        val livingRoom = RoomSpec(
            id = "room-main-living",
            name = "Main Living Room",
            lengthFt = 16.0,
            widthFt = 14.0,
            ceilingHeightFt = 9.0,
            includeCeiling = true,
            sheetSize = SheetSize.SHEET_4X12,
            hangOrientation = HangOrientation.AUTO_OPTIMAL,
            finishLevel = UsgFinishLevel.LEVEL_4,
            framingMaterial = FramingMaterial.WOOD_2X4,
            studSpacing = StudSpacing.OC_16,
            topPlateMode = TopPlateMode.DOUBLE_TOP_PLATE,
            openings = listOf(
                RoughOpening(
                    id = "op-entry-door",
                    label = "Entry Door",
                    type = OpeningType.DOOR,
                    widthFt = 3.0,
                    heightFt = 6.67,
                    offsetFromLeftFt = 2.0,
                ),
                RoughOpening(
                    id = "op-egress-win",
                    label = "Egress Window",
                    type = OpeningType.WINDOW,
                    widthFt = 4.0,
                    heightFt = 4.0,
                    sillHeightFt = 3.0,
                    offsetFromLeftFt = 8.5,
                ),
            ),
        )
        val partitionWall = RoomSpec(
            id = "room-hall-partition",
            name = "Hallway Steel Partition",
            lengthFt = 12.0,
            widthFt = 0.0,
            ceilingHeightFt = 9.0,
            includeCeiling = false,
            isSingleWallOnly = true,
            outsideCorners = 1,
            sheetSize = SheetSize.SHEET_4X10,
            hangOrientation = HangOrientation.HORIZONTAL,
            finishLevel = UsgFinishLevel.LEVEL_4,
            framingMaterial = FramingMaterial.STEEL_358_25GA,
            studSpacing = StudSpacing.OC_16,
            topPlateMode = TopPlateMode.STEEL_TOP_TRACK,
            openings = listOf(
                RoughOpening(
                    id = "op-hall-door",
                    label = "36\" Pass Door",
                    type = OpeningType.DOOR,
                    widthFt = 3.0,
                    heightFt = 6.67,
                    offsetFromLeftFt = 4.0,
                ),
            ),
        )
        db.roomDao().upsertAll(
            listOf(
                roomToEntity(starterJobId, livingRoom, 0, now),
                roomToEntity(starterJobId, partitionWall, 1, now),
            ),
        )
        db.priceBookDao().upsert(
            PriceBookEntity(
                id = "default",
                name = "Standard Supply House",
                json = json.encodeToString(MaterialPriceBook()),
                updatedAtEpochMs = now,
            ),
        )
        preferences.setActiveJobId(starterJobId)
        return starterJobId
    }

    suspend fun createJob(
        name: String,
        clientName: String,
    ): String {
        val id = "job-${UUID.randomUUID()}"
        val now = System.currentTimeMillis()
        db.jobDao().upsert(
            JobEntity(
                id = id,
                name = name.trim().ifBlank { "Untitled Takeoff" },
                clientName = clientName.trim(),
                updatedAtEpochMs = now,
            ),
        )
        val defaultRoom = RoomSpec(
            id = "room-${UUID.randomUUID()}",
            name = "Room 1",
            lengthFt = 12.0,
            widthFt = 10.0,
            ceilingHeightFt = 8.0,
        )
        db.roomDao().upsert(roomToEntity(id, defaultRoom, 0, now))
        preferences.setActiveJobId(id)
        return id
    }

    suspend fun selectJob(jobId: String) {
        preferences.setActiveJobId(jobId)
    }

    suspend fun deleteJob(jobId: String) {
        db.jobDao().deleteById(jobId)
        ensureSeededAndGetActiveJobId()
    }

    suspend fun upsertRoom(
        jobId: String,
        room: RoomSpec,
    ) {
        val existing = db.roomDao().getForJobOnce(jobId)
        val idx = existing.indexOfFirst { it.id == room.id }
        val sortOrder = if (idx >= 0) existing[idx].sortOrder else existing.size
        db.roomDao().upsert(roomToEntity(jobId, room, sortOrder, System.currentTimeMillis()))
    }

    suspend fun appendRooms(
        jobId: String,
        rooms: List<RoomSpec>,
    ) {
        val startOrder = db.roomDao().getForJobOnce(jobId).size
        val now = System.currentTimeMillis()
        val entities = rooms.mapIndexed { index, spec ->
            roomToEntity(jobId, spec, startOrder + index, now)
        }
        db.roomDao().upsertAll(entities)
    }

    suspend fun deleteRoom(roomId: String) {
        db.roomDao().deleteById(roomId)
    }

    suspend fun savePriceBook(book: MaterialPriceBook) {
        db.priceBookDao().upsert(
            PriceBookEntity(
                id = "default",
                name = book.name,
                json = json.encodeToString(book),
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun logAiExtraction(
        jobId: String,
        sourceLabel: String,
        summaryText: String,
        rooms: List<RoomSpec>,
        usedCloudGemini: Boolean,
    ) {
        db.aiHistoryDao().upsert(
            AiHistoryEntity(
                id = "ai-${UUID.randomUUID()}",
                jobId = jobId,
                sourceLabel = sourceLabel,
                summaryText = summaryText,
                extractedRoomsJson = json.encodeToString(rooms),
                usedCloudGemini = usedCloudGemini,
                createdAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun restoreBackup(payload: JobBackupPayload): String {
        val newJobId = "job-${UUID.randomUUID()}"
        val now = System.currentTimeMillis()
        db.jobDao().upsert(
            JobEntity(
                id = newJobId,
                name = payload.jobName.ifBlank { "Imported Takeoff" },
                clientName = payload.clientName,
                updatedAtEpochMs = now,
            ),
        )
        val roomEntities = payload.rooms.mapIndexed { idx, room ->
            roomToEntity(newJobId, room.copy(id = "room-${UUID.randomUUID()}"), idx, now)
        }
        db.roomDao().upsertAll(roomEntities)
        savePriceBook(payload.priceBook)
        preferences.setActiveJobId(newJobId)
        return newJobId
    }

    suspend fun getAllJobsOnce(): List<JobEntity> = db.jobDao().getAllOnce()

    suspend fun getRoomsForJobOnce(jobId: String): List<RoomSpec> =
        db.roomDao().getForJobOnce(jobId).mapNotNull { entity ->
            runCatching { json.decodeFromString<RoomSpec>(entity.specJson) }.getOrNull()
        }

    private fun roomToEntity(
        jobId: String,
        room: RoomSpec,
        sortOrder: Int,
        timestamp: Long,
    ): RoomEntity =
        RoomEntity(
            id = room.id,
            jobId = jobId,
            name = room.name,
            specJson = json.encodeToString(room),
            sortOrder = sortOrder,
            updatedAtEpochMs = timestamp,
        )
}
