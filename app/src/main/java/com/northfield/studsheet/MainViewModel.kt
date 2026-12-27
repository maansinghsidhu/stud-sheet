package com.northfield.studsheet

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.northfield.studsheet.data.billing.BillingPlan
import com.northfield.studsheet.data.billing.EntitlementRepository
import com.northfield.studsheet.data.billing.EntitlementState
import com.northfield.studsheet.data.export.PdfBidExporter
import com.northfield.studsheet.data.firebase.AiExtractionResult
import com.northfield.studsheet.data.firebase.BlueprintAiExtractor
import com.northfield.studsheet.data.firebase.CloudSyncRepository
import com.northfield.studsheet.data.firebase.CloudSyncState
import com.northfield.studsheet.data.local.AiHistoryEntity
import com.northfield.studsheet.data.local.JobEntity
import com.northfield.studsheet.data.local.StudSheetPreferences
import com.northfield.studsheet.data.repository.StudSheetRepository
import com.northfield.studsheet.domain.CsvImportResult
import com.northfield.studsheet.domain.FramingMaterial
import com.northfield.studsheet.domain.JobBackupPayload
import com.northfield.studsheet.domain.JobTakeoffEngine
import com.northfield.studsheet.domain.JobTakeoffSummary
import com.northfield.studsheet.domain.MaterialPriceBook
import com.northfield.studsheet.domain.OpeningType
import com.northfield.studsheet.domain.RoomSpec
import com.northfield.studsheet.domain.RoomTakeoffResult
import com.northfield.studsheet.domain.RoughOpening
import com.northfield.studsheet.domain.StudSpacing
import com.northfield.studsheet.domain.TakeoffSanitizerAndExport
import com.northfield.studsheet.domain.TopPlateMode
import com.northfield.studsheet.widget.StudSheetGlanceWidget
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

enum class WorkbenchTab(val label: String) {
    TAKEOFF("Board & Grid"),
    FRAMING("Framing"),
    FINISH("Mud & Export"),
    PRO_HUB("AI & Pro"),
}

data class WorkbenchUiState(
    val isLoading: Boolean = true,
    val activeTab: WorkbenchTab = WorkbenchTab.TAKEOFF,
    val jobs: List<JobEntity> = emptyList(),
    val activeJobId: String = "",
    val selectedRoomId: String = "",
    val summary: JobTakeoffSummary? = null,
    val priceBook: MaterialPriceBook = MaterialPriceBook(),
    val entitlement: EntitlementState = EntitlementState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val aiHistory: List<AiHistoryEntity> = emptyList(),
    val latestAiResult: AiExtractionResult? = null,
    val isAnalyzingAi: Boolean = false,
    val useDynamicColor: Boolean = false,
    val statusBanner: String? = null,
) {
    val selectedRoomResult: RoomTakeoffResult?
        get() = summary?.roomResults?.firstOrNull { it.room.id == selectedRoomId }
            ?: summary?.roomResults?.firstOrNull()
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val appContext: Context,
    private val savedStateHandle: SavedStateHandle,
    private val repository: StudSheetRepository,
    private val preferences: StudSheetPreferences,
    private val entitlementRepository: EntitlementRepository,
    private val aiExtractor: BlueprintAiExtractor,
    private val cloudSyncRepository: CloudSyncRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        WorkbenchUiState(
            activeTab = runCatching {
                WorkbenchTab.valueOf(savedStateHandle.get<String>(KEY_ACTIVE_TAB).orEmpty())
            }.getOrDefault(WorkbenchTab.TAKEOFF),
            selectedRoomId = savedStateHandle.get<String>(KEY_SELECTED_ROOM_ID).orEmpty(),
        ),
    )
    val uiState: StateFlow<WorkbenchUiState> = _uiState.asStateFlow()

    private val activeJobIdFlow = MutableStateFlow("")

    init {
        viewModelScope.launch {
            val initialJobId = repository.ensureSeededAndGetActiveJobId()
            activeJobIdFlow.value = initialJobId
            cloudSyncRepository.refreshStatus()
        }

        viewModelScope.launch {
            val roomsFlow = activeJobIdFlow.flatMapLatest { jobId ->
                if (jobId.isBlank()) flowOf(emptyList()) else repository.observeRoomsForJob(jobId)
            }
            combine(
                repository.jobsFlow,
                roomsFlow,
                repository.priceBookFlow,
                preferences.preferencesFlow,
            ) { jobs, rooms, priceBook, prefs ->
                QuadState(jobs, rooms, priceBook, prefs)
            }.collect { quad ->
                val jobs = quad.jobs
                val rooms = quad.rooms
                val priceBook = quad.priceBook
                val prefs = quad.prefs
                val currentJobId = activeJobIdFlow.value.ifBlank { prefs.activeJobId }
                val job = jobs.firstOrNull { it.id == currentJobId } ?: jobs.firstOrNull()
                if (job != null && job.id != activeJobIdFlow.value) {
                    activeJobIdFlow.value = job.id
                }
                val summary = job?.let {
                    JobTakeoffEngine.calculateJob(
                        jobId = it.id,
                        jobName = it.name,
                        clientName = it.clientName,
                        rooms = rooms,
                        priceBook = priceBook,
                    )
                }
                _uiState.update { state ->
                    val validSelected = rooms.firstOrNull { it.id == state.selectedRoomId }?.id
                        ?: rooms.firstOrNull()?.id.orEmpty()
                    savedStateHandle[KEY_SELECTED_ROOM_ID] = validSelected
                    state.copy(
                        isLoading = false,
                        jobs = jobs,
                        activeJobId = job?.id.orEmpty(),
                        selectedRoomId = validSelected,
                        summary = summary,
                        priceBook = priceBook,
                        useDynamicColor = prefs.useDynamicColor,
                    )
                }
                StudSheetGlanceWidget.refreshAll(appContext)
            }
        }

        viewModelScope.launch {
            entitlementRepository.state.collect { ent ->
                _uiState.update { it.copy(entitlement = ent) }
            }
        }
        viewModelScope.launch {
            cloudSyncRepository.state.collect { sync ->
                _uiState.update { it.copy(cloudSync = sync) }
            }
        }
        viewModelScope.launch {
            repository.aiHistoryFlow.collect { hist ->
                _uiState.update { it.copy(aiHistory = hist) }
            }
        }
    }

    fun selectTab(tab: WorkbenchTab) {
        savedStateHandle[KEY_ACTIVE_TAB] = tab.name
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun selectJob(jobId: String) {
        viewModelScope.launch {
            repository.selectJob(jobId)
            activeJobIdFlow.value = jobId
        }
    }

    fun createJob(
        name: String,
        clientName: String,
    ) {
        viewModelScope.launch {
            val id = repository.createJob(name, clientName)
            activeJobIdFlow.value = id
            setBanner("Created job \"$name\".")
        }
    }

    fun deleteActiveJob() {
        val currentId = _uiState.value.activeJobId
        if (currentId.isBlank()) return
        viewModelScope.launch {
            repository.deleteJob(currentId)
            val fallbackId = repository.ensureSeededAndGetActiveJobId()
            activeJobIdFlow.value = fallbackId
            setBanner("Deleted job and switched to active takeoff.")
        }
    }

    fun selectRoom(roomId: String) {
        savedStateHandle[KEY_SELECTED_ROOM_ID] = roomId
        _uiState.update { it.copy(selectedRoomId = roomId) }
    }

    fun addQuickRoom(
        name: String = "Room ${(_uiState.value.summary?.roomResults?.size ?: 0) + 1}",
        steelPartition: Boolean = false,
    ) {
        val jobId = _uiState.value.activeJobId
        if (jobId.isBlank()) return
        viewModelScope.launch {
            val roomId = "room-${UUID.randomUUID()}"
            val spec = RoomSpec(
                id = roomId,
                name = name.trim().ifBlank { "New Room" },
                lengthFt = if (steelPartition) 14.0 else 12.0,
                widthFt = if (steelPartition) 0.0 else 10.0,
                ceilingHeightFt = 9.0,
                includeCeiling = !steelPartition,
                isSingleWallOnly = steelPartition,
                framingMaterial = if (steelPartition) {
                    FramingMaterial.STEEL_358_25GA
                } else {
                    FramingMaterial.WOOD_2X4
                },
                studSpacing = StudSpacing.OC_16,
                topPlateMode = if (steelPartition) {
                    TopPlateMode.STEEL_TOP_TRACK
                } else {
                    TopPlateMode.DOUBLE_TOP_PLATE
                },
            )
            repository.upsertRoom(jobId, spec)
            _uiState.update { it.copy(selectedRoomId = roomId) }
            setBanner("Added ${spec.name}.")
        }
    }

    fun updateSelectedRoom(transform: (RoomSpec) -> RoomSpec) {
        val jobId = _uiState.value.activeJobId
        val room = _uiState.value.selectedRoomResult?.room ?: return
        if (jobId.isBlank()) return
        viewModelScope.launch {
            repository.upsertRoom(jobId, transform(room))
        }
    }

    fun deleteRoom(roomId: String) {
        viewModelScope.launch {
            repository.deleteRoom(roomId)
            setBanner("Removed room from job.")
        }
    }

    fun addOpeningToSelectedRoom(
        type: OpeningType,
        offsetFromLeftFt: Double,
    ) {
        val width = when (type) {
            OpeningType.DOOR -> 3.0
            OpeningType.WINDOW -> 4.0
            OpeningType.ARCHWAY -> 5.0
        }
        val height = when (type) {
            OpeningType.DOOR -> 6.67
            OpeningType.WINDOW -> 4.0
            OpeningType.ARCHWAY -> 7.0
        }
        val sill = if (type == OpeningType.WINDOW) 3.0 else 0.0
        updateSelectedRoom { room ->
            val maxOffset = (room.lengthFt - width).coerceAtLeast(0.5)
            val clampedOffset = offsetFromLeftFt.coerceIn(0.5, maxOffset)
            val nextIdx = room.openings.size + 1
            val opening = RoughOpening(
                id = "op-${UUID.randomUUID()}",
                label = "${type.label} $nextIdx",
                type = type,
                widthFt = width,
                heightFt = height,
                sillHeightFt = sill,
                offsetFromLeftFt = clampedOffset,
            )
            room.copy(openings = room.openings + opening)
        }
        setBanner("Placed ${type.label} opening on wall grid.")
    }

    fun removeOpeningFromSelectedRoom(openingId: String) {
        updateSelectedRoom { room ->
            room.copy(openings = room.openings.filterNot { it.id == openingId })
        }
    }

    fun importCsvText(csvText: String) {
        val jobId = _uiState.value.activeJobId
        if (jobId.isBlank()) return
        when (val result = TakeoffSanitizerAndExport.importRoomsFromCsv(csvText)) {
            is CsvImportResult.Error -> setBanner(result.message)
            is CsvImportResult.Success -> {
                viewModelScope.launch {
                    repository.appendRooms(jobId, result.rooms)
                    result.rooms.firstOrNull()?.let { first ->
                        _uiState.update { it.copy(selectedRoomId = first.id) }
                    }
                    setBanner("Imported ${result.rooms.size} room(s) from CSV.")
                }
            }
        }
    }

    fun buildCsvExport(): String? = _uiState.value.summary?.let { TakeoffSanitizerAndExport.formatPickListCsv(it) }

    fun buildClipboardExport(): String? =
        _uiState.value.summary?.let { TakeoffSanitizerAndExport.formatClipboardSummary(it) }

    fun buildJsonBackup(): String? {
        val summary = _uiState.value.summary ?: return null
        val payload = JobBackupPayload(
            jobName = summary.jobName,
            clientName = summary.clientName,
            rooms = summary.roomResults.map { it.room },
            priceBook = _uiState.value.priceBook,
        )
        return TakeoffSanitizerAndExport.encodeBackup(payload)
    }

    fun restoreJsonBackup(rawJson: String) {
        val payload = TakeoffSanitizerAndExport.decodeBackup(rawJson)
        if (payload == null) {
            setBanner("Invalid or oversized StudSheet JSON backup.")
            return
        }
        viewModelScope.launch {
            val newId = repository.restoreBackup(payload)
            activeJobIdFlow.value = newId
            setBanner("Restored \"${payload.jobName}\" (${payload.rooms.size} rooms).")
        }
    }

    suspend fun exportBidPdf(): File? {
        val summary = _uiState.value.summary ?: return null
        return PdfBidExporter.exportBidPdf(appContext, summary)
    }

    fun updatePriceBook(book: MaterialPriceBook) {
        viewModelScope.launch {
            repository.savePriceBook(book)
            setBanner("Saved material price book.")
        }
    }

    fun analyzeBlueprintBitmap(
        bitmap: Bitmap,
        label: String,
    ) {
        val jobId = _uiState.value.activeJobId
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingAi = true) }
            val result = aiExtractor.extractFromBitmap(bitmap, label)
            if (jobId.isNotBlank()) {
                repository.logAiExtraction(
                    jobId = jobId,
                    sourceLabel = label,
                    summaryText = result.summaryNote,
                    rooms = result.rooms,
                    usedCloudGemini = result.usedCloudGemini,
                )
            }
            _uiState.update {
                it.copy(
                    isAnalyzingAi = false,
                    latestAiResult = result,
                    statusBanner = result.summaryNote,
                )
            }
        }
    }

    fun analyzeSampleBlueprint() {
        val jobId = _uiState.value.activeJobId
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingAi = true) }
            val result = aiExtractor.extractSampleBlueprint()
            if (jobId.isNotBlank()) {
                repository.logAiExtraction(
                    jobId = jobId,
                    sourceLabel = "Marked Blueprint Sample",
                    summaryText = result.summaryNote,
                    rooms = result.rooms,
                    usedCloudGemini = result.usedCloudGemini,
                )
            }
            _uiState.update {
                it.copy(
                    isAnalyzingAi = false,
                    latestAiResult = result,
                    statusBanner = result.summaryNote,
                )
            }
        }
    }

    fun applyExtractedAiRooms() {
        val extracted = _uiState.value.latestAiResult?.rooms.orEmpty()
        val jobId = _uiState.value.activeJobId
        if (extracted.isEmpty() || jobId.isBlank()) return
        viewModelScope.launch {
            repository.appendRooms(jobId, extracted)
            _uiState.update {
                it.copy(
                    selectedRoomId = extracted.first().id,
                    activeTab = WorkbenchTab.TAKEOFF,
                    statusBanner = "Added ${extracted.size} AI-extracted room(s) to job.",
                )
            }
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setUseDynamicColor(enabled)
        }
    }

    fun setDebugProPreview(enabled: Boolean) {
        viewModelScope.launch {
            entitlementRepository.setDebugProPreview(enabled)
        }
    }

    fun launchPurchase(
        activity: Activity,
        plan: BillingPlan,
    ) {
        entitlementRepository.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        entitlementRepository.restorePurchases()
    }

    fun onHostResume() {
        entitlementRepository.refreshPurchases()
        viewModelScope.launch {
            cloudSyncRepository.refreshStatus()
        }
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            cloudSyncRepository.signInWithGoogle(activityContext)
        }
    }

    fun signOut() {
        cloudSyncRepository.signOut()
    }

    fun syncCloud() {
        viewModelScope.launch {
            cloudSyncRepository.syncActiveWorkspaceToCloud(_uiState.value.priceBook)
        }
    }

    fun applyShortcutAction(action: String?) {
        when (action) {
            ACTION_NEW_ROOM -> {
                selectTab(WorkbenchTab.TAKEOFF)
                addQuickRoom(name = "Quick Drywall Room", steelPartition = false)
            }
            ACTION_METAL_STUD -> {
                selectTab(WorkbenchTab.FRAMING)
                addQuickRoom(name = "Metal Stud Wall", steelPartition = true)
            }
            ACTION_MUD_CHECK -> {
                selectTab(WorkbenchTab.FINISH)
            }
        }
    }

    private fun setBanner(msg: String) {
        _uiState.update { it.copy(statusBanner = msg) }
    }

    private data class QuadState(
        val jobs: List<JobEntity>,
        val rooms: List<RoomSpec>,
        val priceBook: MaterialPriceBook,
        val prefs: com.northfield.studsheet.data.local.UserPreferencesSnapshot,
    )

    companion object {
        const val ACTION_NEW_ROOM = "com.northfield.studsheet.ACTION_NEW_ROOM"
        const val ACTION_METAL_STUD = "com.northfield.studsheet.ACTION_METAL_STUD"
        const val ACTION_MUD_CHECK = "com.northfield.studsheet.ACTION_MUD_CHECK"
        private const val KEY_ACTIVE_TAB = "active_tab"
        private const val KEY_SELECTED_ROOM_ID = "selected_room_id"

        fun factory(app: StudSheetApp): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>,
                    extras: CreationExtras,
                ): T =
                    MainViewModel(
                        appContext = app.applicationContext,
                        savedStateHandle = extras.createSavedStateHandle(),
                        repository = app.repository,
                        preferences = app.preferences,
                        entitlementRepository = app.entitlementRepository,
                        aiExtractor = app.aiExtractor,
                        cloudSyncRepository = app.cloudSyncRepository,
                    ) as T
            }
    }
}
