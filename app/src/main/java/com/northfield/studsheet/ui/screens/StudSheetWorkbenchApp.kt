package com.northfield.studsheet.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import com.northfield.studsheet.WorkbenchTab
import com.northfield.studsheet.WorkbenchUiState
import com.northfield.studsheet.data.billing.BillingPlan
import com.northfield.studsheet.domain.MaterialPriceBook
import com.northfield.studsheet.domain.OpeningType
import com.northfield.studsheet.domain.RoomSpec
import com.northfield.studsheet.ui.components.JobSwitcherDialog
import com.northfield.studsheet.ui.components.WorkbenchSummaryHeader

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun StudSheetWorkbenchApp(
    uiState: WorkbenchUiState,
    onSelectTab: (WorkbenchTab) -> Unit,
    onSelectJob: (String) -> Unit,
    onCreateJob: (String, String) -> Unit,
    onDeleteActiveJob: () -> Unit,
    onSelectRoom: (String) -> Unit,
    onAddRoom: () -> Unit,
    onUpdateRoom: ((RoomSpec) -> RoomSpec) -> Unit,
    onDeleteRoom: (String) -> Unit,
    onPlaceOpening: (OpeningType, Double) -> Unit,
    onRemoveOpening: (String) -> Unit,
    onCopyClipboard: () -> Unit,
    onExportCsv: () -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportCsv: (String) -> Unit,
    onRestoreJson: (String) -> Unit,
    onExportPdfBid: () -> Unit,
    onLaunchPhotoPicker: () -> Unit,
    onAnalyzeSampleBlueprint: () -> Unit,
    onApplyExtractedRooms: () -> Unit,
    onLaunchPurchase: (Activity, BillingPlan) -> Unit,
    onRestorePurchases: () -> Unit,
    onSetDebugProPreview: (Boolean) -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onSyncCloud: () -> Unit,
    onUpdatePriceBook: (MaterialPriceBook) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onBannerShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showJobDialog by remember { mutableStateOf(false) }
    val isExpandedWidth = LocalConfiguration.current.screenWidthDp >= 720

    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onBannerShown()
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            WorkbenchSummaryHeader(
                summary = uiState.summary,
                isPro = uiState.entitlement.isPro,
                onOpenJobSwitcher = { showJobDialog = true },
                onQuickAddRoom = onAddRoom,
            )
        },
        bottomBar = {
            if (!isExpandedWidth) {
                WorkbenchBottomBar(activeTab = uiState.activeTab, onSelectTab = onSelectTab)
            }
        },
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (isExpandedWidth) {
                WorkbenchSideRail(activeTab = uiState.activeTab, onSelectTab = onSelectTab)
            }

            Box(modifier = Modifier.weight(1f)) {
                WorkbenchTabContent(
                    uiState = uiState,
                    onSelectTab = onSelectTab,
                    onSelectRoom = onSelectRoom,
                    onAddRoom = onAddRoom,
                    onUpdateRoom = onUpdateRoom,
                    onDeleteRoom = onDeleteRoom,
                    onPlaceOpening = onPlaceOpening,
                    onRemoveOpening = onRemoveOpening,
                    onCopyClipboard = onCopyClipboard,
                    onExportCsv = onExportCsv,
                    onExportJsonBackup = onExportJsonBackup,
                    onImportCsv = onImportCsv,
                    onRestoreJson = onRestoreJson,
                    onExportPdfBid = onExportPdfBid,
                    onLaunchPhotoPicker = onLaunchPhotoPicker,
                    onAnalyzeSampleBlueprint = onAnalyzeSampleBlueprint,
                    onApplyExtractedRooms = onApplyExtractedRooms,
                    onLaunchPurchase = onLaunchPurchase,
                    onRestorePurchases = onRestorePurchases,
                    onSetDebugProPreview = onSetDebugProPreview,
                    onSignInGoogle = onSignInGoogle,
                    onSignOut = onSignOut,
                    onSyncCloud = onSyncCloud,
                    onUpdatePriceBook = onUpdatePriceBook,
                    onSetDynamicColor = onSetDynamicColor,
                )
            }
        }
    }

    if (showJobDialog) {
        JobSwitcherDialog(
            jobs = uiState.jobs,
            activeJobId = uiState.activeJobId,
            onSelectJob = onSelectJob,
            onCreateJob = onCreateJob,
            onDeleteActiveJob = onDeleteActiveJob,
            onDismiss = { showJobDialog = false },
        )
    }
}

@Composable
private fun WorkbenchTabContent(
    uiState: WorkbenchUiState,
    onSelectTab: (WorkbenchTab) -> Unit,
    onSelectRoom: (String) -> Unit,
    onAddRoom: () -> Unit,
    onUpdateRoom: ((RoomSpec) -> RoomSpec) -> Unit,
    onDeleteRoom: (String) -> Unit,
    onPlaceOpening: (OpeningType, Double) -> Unit,
    onRemoveOpening: (String) -> Unit,
    onCopyClipboard: () -> Unit,
    onExportCsv: () -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportCsv: (String) -> Unit,
    onRestoreJson: (String) -> Unit,
    onExportPdfBid: () -> Unit,
    onLaunchPhotoPicker: () -> Unit,
    onAnalyzeSampleBlueprint: () -> Unit,
    onApplyExtractedRooms: () -> Unit,
    onLaunchPurchase: (Activity, BillingPlan) -> Unit,
    onRestorePurchases: () -> Unit,
    onSetDebugProPreview: (Boolean) -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onSyncCloud: () -> Unit,
    onUpdatePriceBook: (MaterialPriceBook) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
) {
    when (uiState.activeTab) {
        WorkbenchTab.TAKEOFF -> TakeoffBoardScreen(
            uiState = uiState,
            onSelectRoom = onSelectRoom,
            onAddRoom = onAddRoom,
            onUpdateRoom = onUpdateRoom,
            onDeleteRoom = onDeleteRoom,
            onPlaceOpening = onPlaceOpening,
            onRemoveOpening = onRemoveOpening,
        )
        WorkbenchTab.FRAMING -> FramingScreen(
            uiState = uiState,
            onUpdateRoom = onUpdateRoom,
        )
        WorkbenchTab.FINISH -> FinishAndExportScreen(
            uiState = uiState,
            onUpdateRoom = onUpdateRoom,
            onCopyClipboard = onCopyClipboard,
            onExportCsv = onExportCsv,
            onExportJsonBackup = onExportJsonBackup,
            onImportCsv = onImportCsv,
            onRestoreJson = onRestoreJson,
            onExportPdfBid = onExportPdfBid,
            onOpenProUpgrade = { onSelectTab(WorkbenchTab.PRO_HUB) },
        )
        WorkbenchTab.PRO_HUB -> ProAndSyncScreen(
            uiState = uiState,
            onLaunchPhotoPicker = onLaunchPhotoPicker,
            onAnalyzeSampleBlueprint = onAnalyzeSampleBlueprint,
            onApplyExtractedRooms = onApplyExtractedRooms,
            onLaunchPurchase = onLaunchPurchase,
            onRestorePurchases = onRestorePurchases,
            onSetDebugProPreview = onSetDebugProPreview,
            onSignInGoogle = onSignInGoogle,
            onSignOut = onSignOut,
            onSyncCloud = onSyncCloud,
            onUpdatePriceBook = onUpdatePriceBook,
            onSetDynamicColor = onSetDynamicColor,
        )
    }
}

@Composable
private fun WorkbenchBottomBar(
    activeTab: WorkbenchTab,
    onSelectTab: (WorkbenchTab) -> Unit,
) {
    NavigationBar {
        WorkbenchTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = activeTab == tab,
                onClick = { onSelectTab(tab) },
                icon = { Icon(iconForTab(tab), contentDescription = tab.label) },
                label = { Text(tab.label, maxLines = 1) },
                modifier = Modifier.testTag("nav_tab_${tab.name}"),
            )
        }
    }
}

@Composable
private fun WorkbenchSideRail(
    activeTab: WorkbenchTab,
    onSelectTab: (WorkbenchTab) -> Unit,
) {
    NavigationRail {
        WorkbenchTab.entries.forEach { tab ->
            NavigationRailItem(
                selected = activeTab == tab,
                onClick = { onSelectTab(tab) },
                icon = { Icon(iconForTab(tab), contentDescription = tab.label) },
                label = { Text(tab.label) },
                modifier = Modifier.testTag("nav_tab_${tab.name}"),
            )
        }
    }
}

private fun iconForTab(tab: WorkbenchTab): ImageVector =
    when (tab) {
        WorkbenchTab.TAKEOFF -> Icons.Outlined.GridView
        WorkbenchTab.FRAMING -> Icons.Outlined.Construction
        WorkbenchTab.FINISH -> Icons.Outlined.Inventory2
        WorkbenchTab.PRO_HUB -> Icons.Outlined.AutoAwesome
    }
