package com.northfield.studsheet.ui.screens

import android.app.Activity
import com.northfield.studsheet.WorkbenchTab
import com.northfield.studsheet.data.billing.BillingPlan
import com.northfield.studsheet.domain.MaterialPriceBook
import com.northfield.studsheet.domain.OpeningType
import com.northfield.studsheet.domain.RoomSpec

data class WorkbenchActions(
    val onSelectTab: (WorkbenchTab) -> Unit,
    val onSelectJob: (String) -> Unit,
    val onCreateJob: (String, String) -> Unit,
    val onDeleteActiveJob: () -> Unit,
    val onSelectRoom: (String) -> Unit,
    val onAddRoom: () -> Unit,
    val onUpdateRoom: ((RoomSpec) -> RoomSpec) -> Unit,
    val onDeleteRoom: (String) -> Unit,
    val onPlaceOpening: (OpeningType, Double) -> Unit,
    val onRemoveOpening: (String) -> Unit,
    val onCopyClipboard: () -> Unit,
    val onExportCsv: () -> Unit,
    val onExportJsonBackup: () -> Unit,
    val onImportCsv: (String) -> Unit,
    val onRestoreJson: (String) -> Unit,
    val onExportPdfBid: () -> Unit,
    val onLaunchPhotoPicker: () -> Unit,
    val onAnalyzeSampleBlueprint: () -> Unit,
    val onApplyExtractedRooms: () -> Unit,
    val onLaunchPurchase: (Activity, BillingPlan) -> Unit,
    val onRestorePurchases: () -> Unit,
    val onSetDebugProPreview: (Boolean) -> Unit,
    val onSignInGoogle: () -> Unit,
    val onSignOut: () -> Unit,
    val onSyncCloud: () -> Unit,
    val onUpdatePriceBook: (MaterialPriceBook) -> Unit,
    val onSetDynamicColor: (Boolean) -> Unit,
    val onBannerShown: () -> Unit,
)
