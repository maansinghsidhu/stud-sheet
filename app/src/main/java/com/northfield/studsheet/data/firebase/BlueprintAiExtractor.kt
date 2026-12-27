package com.northfield.studsheet.data.firebase

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.studsheet.domain.FramingMaterial
import com.northfield.studsheet.domain.OpeningType
import com.northfield.studsheet.domain.RoomSpec
import com.northfield.studsheet.domain.RoughOpening
import com.northfield.studsheet.domain.SheetSize
import com.northfield.studsheet.domain.StudSpacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.UUID
import kotlin.math.roundToInt

@Serializable
data class AiRoomDraft(
    val name: String,
    val lengthFt: Double,
    val widthFt: Double,
    val ceilingHeightFt: Double = 9.0,
    val doorCount: Int = 1,
    val windowCount: Int = 1,
    val isSteelFraming: Boolean = false,
)

@Serializable
data class AiSchedulePayload(
    val rooms: List<AiRoomDraft> = emptyList(),
    val notes: String = "",
)

data class AiExtractionResult(
    val rooms: List<RoomSpec>,
    val usedCloudGemini: Boolean,
    val summaryNote: String,
)

class BlueprintAiExtractor(
    private val context: Context,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun extractFromBitmap(
        bitmap: Bitmap,
        sourceLabel: String = "Selected Floorplan Photo",
    ): AiExtractionResult =
        withContext(Dispatchers.IO) {
            val firebaseReady = FirebaseApp.getApps(context).isNotEmpty()
            if (!firebaseReady) {
                return@withContext offlineFallbackResult(
                    sourceLabel = sourceLabel,
                    reason = "Offline/CI preview mode (Firebase config absent)",
                )
            }

            val scaled = scaleBitmapForUpload(bitmap)
            runCatching {
                val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel(modelName = "gemini-2.5-flash")
                val promptText = """
                    Extract room dimensions and rough openings from this floorplan or framed wall photo.
                    Return ONLY valid JSON with key "rooms": an array of objects with fields
                    name, lengthFt, widthFt, ceilingHeightFt, doorCount, windowCount, isSteelFraming,
                    and optional "notes" string. Do not wrap in markdown fences. Use decimal feet.
                """.trimIndent()

                val response = model.generateContent(
                    content {
                        image(scaled)
                        text(promptText)
                    },
                )
                val raw = response.text.orEmpty()
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()
                val parsed = json.decodeFromString<AiSchedulePayload>(raw)
                val rooms = mapDraftsToRooms(parsed.rooms)
                if (rooms.isEmpty()) {
                    offlineFallbackResult(sourceLabel, "Gemini returned no rooms; loaded sample schedule.")
                } else {
                    AiExtractionResult(
                        rooms = rooms,
                        usedCloudGemini = true,
                        summaryNote = parsed.notes.ifBlank { "Extracted ${rooms.size} room(s) via gemini-2.5-flash." },
                    )
                }
            }.getOrElse {
                offlineFallbackResult(
                    sourceLabel = sourceLabel,
                    reason = "Offline Preview Extraction (${it.message?.take(60) ?: "network unavailable"})",
                )
            }
        }

    fun extractSampleBlueprint(label: String = "Marked Blueprint Sample"): AiExtractionResult =
        offlineFallbackResult(
            sourceLabel = label,
            reason = "Offline Preview Extraction — parsed marked-up 2-room framing & drywall schedule.",
        )

    private fun offlineFallbackResult(
        sourceLabel: String,
        reason: String,
    ): AiExtractionResult {
        val drafts = listOf(
            AiRoomDraft(
                name = "AI Plan: Primary Suite",
                lengthFt = 18.0,
                widthFt = 14.0,
                ceilingHeightFt = 9.0,
                doorCount = 2,
                windowCount = 2,
                isSteelFraming = false,
            ),
            AiRoomDraft(
                name = "AI Plan: Bath & Mech Chase",
                lengthFt = 10.0,
                widthFt = 8.0,
                ceilingHeightFt = 9.0,
                doorCount = 1,
                windowCount = 0,
                isSteelFraming = true,
            ),
        )
        return AiExtractionResult(
            rooms = mapDraftsToRooms(drafts),
            usedCloudGemini = false,
            summaryNote = "$sourceLabel: $reason",
        )
    }

    private fun mapDraftsToRooms(drafts: List<AiRoomDraft>): List<RoomSpec> =
        drafts.take(25).mapIndexed { index, draft ->
            val len = draft.lengthFt.coerceIn(2.0, 200.0)
            val wid = draft.widthFt.coerceIn(0.0, 200.0)
            val height = draft.ceilingHeightFt.coerceIn(6.0, 30.0)
            val openings = buildList {
                repeat(draft.doorCount.coerceIn(0, 6)) { i ->
                    add(
                        RoughOpening(
                            id = UUID.randomUUID().toString(),
                            label = "Door ${i + 1}",
                            type = OpeningType.DOOR,
                            widthFt = 3.0,
                            heightFt = 6.67,
                            offsetFromLeftFt = 1.5 + (i * 4.5),
                        ),
                    )
                }
                repeat(draft.windowCount.coerceIn(0, 8)) { i ->
                    add(
                        RoughOpening(
                            id = UUID.randomUUID().toString(),
                            label = "Window ${i + 1}",
                            type = OpeningType.WINDOW,
                            widthFt = 4.0,
                            heightFt = 4.0,
                            sillHeightFt = 3.0,
                            offsetFromLeftFt = 2.0 + (i * 5.0),
                        ),
                    )
                }
            }
            RoomSpec(
                id = UUID.randomUUID().toString(),
                name = draft.name.trim().take(60).ifBlank { "AI Room ${index + 1}" },
                lengthFt = len,
                widthFt = wid,
                ceilingHeightFt = height,
                isSingleWallOnly = wid == 0.0,
                sheetSize = if (height > 8.5) SheetSize.SHEET_4X12 else SheetSize.SHEET_4X8,
                framingMaterial = if (draft.isSteelFraming) {
                    FramingMaterial.STEEL_358_20GA
                } else {
                    FramingMaterial.WOOD_2X4
                },
                studSpacing = StudSpacing.OC_16,
                openings = openings,
            )
        }

    private fun scaleBitmapForUpload(bitmap: Bitmap): Bitmap {
        val maxSide = maxOf(bitmap.width, bitmap.height)
        if (maxSide <= 1280) return bitmap
        val ratio = 1280f / maxSide.toFloat()
        val w = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }
}
