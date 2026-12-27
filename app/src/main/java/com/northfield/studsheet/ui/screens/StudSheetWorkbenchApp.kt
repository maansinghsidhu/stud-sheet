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

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun StudSheetWorkbenchApp(
    uiState: WorkbenchUiState,
    actions: WorkbenchActions,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showJobDialog by remember { mutableStateOf(false) }
    val isExpandedWidth = LocalConfiguration.current.screenWidthDp >= 720

    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            actions.onBannerShown()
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
                onQuickAddRoom = actions.onAddRoom,
            )
        },
        bottomBar = {
            if (!isExpandedWidth) {
                WorkbenchBottomBar(activeTab = uiState.activeTab, onSelectTab = actions.onSelectTab)
            }
        },
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (isExpandedWidth) {
                WorkbenchSideRail(activeTab = uiState.activeTab, onSelectTab = actions.onSelectTab)
            }
            Box(modifier = Modifier.weight(1f)) {
                WorkbenchTabContent(uiState = uiState, actions = actions)
            }
        }
    }

    if (showJobDialog) {
        JobSwitcherDialog(
            jobs = uiState.jobs,
            activeJobId = uiState.activeJobId,
            onSelectJob = actions.onSelectJob,
            onCreateJob = actions.onCreateJob,
            onDeleteActiveJob = actions.onDeleteActiveJob,
            onDismiss = { showJobDialog = false },
        )
    }
}

@Composable
private fun WorkbenchTabContent(
    uiState: WorkbenchUiState,
    actions: WorkbenchActions,
) {
    when (uiState.activeTab) {
        WorkbenchTab.TAKEOFF -> TakeoffBoardScreen(
            uiState = uiState,
            onSelectRoom = actions.onSelectRoom,
            onAddRoom = actions.onAddRoom,
            onUpdateRoom = actions.onUpdateRoom,
            onDeleteRoom = actions.onDeleteRoom,
            onPlaceOpening = actions.onPlaceOpening,
            onRemoveOpening = actions.onRemoveOpening,
        )
        WorkbenchTab.FRAMING -> FramingScreen(
            uiState = uiState,
            onUpdateRoom = actions.onUpdateRoom,
        )
        WorkbenchTab.FINISH -> FinishAndExportScreen(
            uiState = uiState,
            onUpdateRoom = actions.onUpdateRoom,
            onCopyClipboard = actions.onCopyClipboard,
            onExportCsv = actions.onExportCsv,
            onExportJsonBackup = actions.onExportJsonBackup,
            onImportCsv = actions.onImportCsv,
            onRestoreJson = actions.onRestoreJson,
            onExportPdfBid = actions.onExportPdfBid,
            onOpenProUpgrade = { actions.onSelectTab(WorkbenchTab.PRO_HUB) },
        )
        WorkbenchTab.PRO_HUB -> ProAndSyncScreen(
            uiState = uiState,
            onLaunchPhotoPicker = actions.onLaunchPhotoPicker,
            onAnalyzeSampleBlueprint = actions.onAnalyzeSampleBlueprint,
            onApplyExtractedRooms = actions.onApplyExtractedRooms,
            onLaunchPurchase = actions.onLaunchPurchase,
            onRestorePurchases = actions.onRestorePurchases,
            onSetDebugProPreview = actions.onSetDebugProPreview,
            onSignInGoogle = actions.onSignInGoogle,
            onSignOut = actions.onSignOut,
            onSyncCloud = actions.onSyncCloud,
            onUpdatePriceBook = actions.onUpdatePriceBook,
            onSetDynamicColor = actions.onSetDynamicColor,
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
