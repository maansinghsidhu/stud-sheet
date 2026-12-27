package com.northfield.studsheet

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.northfield.studsheet.ui.screens.StudSheetWorkbenchApp
import com.northfield.studsheet.ui.screens.WorkbenchActions
import com.northfield.studsheet.ui.theme.StudSheetTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        MainViewModel.factory(application as StudSheetApp)
    }

    private val photoPickerLauncher =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                decodeAndAnalyzeUri(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            StudSheetTheme(dynamicColor = uiState.useDynamicColor) {
                val actions = WorkbenchActions(
                    onSelectTab = viewModel::selectTab,
                    onSelectJob = viewModel::selectJob,
                    onCreateJob = viewModel::createJob,
                    onDeleteActiveJob = viewModel::deleteActiveJob,
                    onSelectRoom = viewModel::selectRoom,
                    onAddRoom = { viewModel.addQuickRoom() },
                    onUpdateRoom = viewModel::updateSelectedRoom,
                    onDeleteRoom = viewModel::deleteRoom,
                    onPlaceOpening = viewModel::addOpeningToSelectedRoom,
                    onRemoveOpening = viewModel::removeOpeningFromSelectedRoom,
                    onCopyClipboard = ::copyPickListToClipboard,
                    onExportCsv = ::shareCsvPickList,
                    onExportJsonBackup = ::shareJsonBackup,
                    onImportCsv = viewModel::importCsvText,
                    onRestoreJson = viewModel::restoreJsonBackup,
                    onExportPdfBid = ::shareBidPdf,
                    onLaunchPhotoPicker = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    onAnalyzeSampleBlueprint = viewModel::analyzeSampleBlueprint,
                    onApplyExtractedRooms = viewModel::applyExtractedAiRooms,
                    onLaunchPurchase = viewModel::launchPurchase,
                    onRestorePurchases = viewModel::restorePurchases,
                    onSetDebugProPreview = viewModel::setDebugProPreview,
                    onSignInGoogle = { viewModel.signInWithGoogle(this@MainActivity) },
                    onSignOut = viewModel::signOut,
                    onSyncCloud = viewModel::syncCloud,
                    onUpdatePriceBook = viewModel::updatePriceBook,
                    onSetDynamicColor = viewModel::setDynamicColor,
                    onBannerShown = viewModel::clearBanner,
                )
                StudSheetWorkbenchApp(
                    uiState = uiState,
                    actions = actions,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onHostResume()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            MainViewModel.ACTION_NEW_ROOM,
            MainViewModel.ACTION_METAL_STUD,
            MainViewModel.ACTION_MUD_CHECK,
            -> viewModel.applyShortcutAction(intent.action)
            Intent.ACTION_SEND -> {
                val extraText = intent.getStringExtra(Intent.EXTRA_TEXT)
                if (!extraText.isNullOrBlank()) {
                    viewModel.importCsvText(extraText)
                    return
                }
                val streamUri = readParcelableUri(intent, Intent.EXTRA_STREAM)
                if (streamUri != null) {
                    readCsvUri(streamUri)
                }
            }
            Intent.ACTION_VIEW -> {
                intent.data?.let(::readCsvUri)
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun readParcelableUri(
        intent: Intent,
        key: String,
    ): Uri? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(key, Uri::class.java)
        } else {
            intent.getParcelableExtra(key)
        }

    private fun readCsvUri(uri: Uri) {
        lifecycleScope.launch {
            val content = withContext(Dispatchers.IO) {
                runCatching {
                    contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                        val maxChars = 513 * 1024
                        val buf = CharArray(maxChars)
                        val count = reader.read(buf, 0, maxChars)
                        if (count > 0) String(buf, 0, count) else ""
                    }
                }.getOrNull()
            }
            if (!content.isNullOrBlank()) {
                viewModel.importCsvText(content)
            }
        }
    }

    private fun decodeAndAnalyzeUri(uri: Uri) {
        lifecycleScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val source = ImageDecoder.createSource(contentResolver, uri)
                        ImageDecoder.decodeBitmap(source)
                    } else {
                        @Suppress("DEPRECATION")
                        MediaStore.Images.Media.getBitmap(contentResolver, uri)
                    }
                }.getOrNull()
            }
            if (bitmap != null) {
                viewModel.analyzeBlueprintBitmap(bitmap, "Photo Picker Blueprint")
            }
        }
    }

    private fun copyPickListToClipboard() {
        val text = viewModel.buildClipboardExport() ?: return
        val cm = getSystemService(CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText("StudSheet Pick-List", text))
    }

    private fun shareCsvPickList() {
        val csv = viewModel.buildCsvExport() ?: return
        sharePlainText("StudSheet_PickList.csv", csv)
    }

    private fun shareJsonBackup() {
        val json = viewModel.buildJsonBackup() ?: return
        sharePlainText("StudSheet_Backup.json", json)
    }

    private fun sharePlainText(
        subject: String,
        body: String,
    ) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        startActivity(Intent.createChooser(shareIntent, subject))
    }

    private fun shareBidPdf() {
        lifecycleScope.launch {
            val pdfFile = viewModel.exportBidPdf() ?: return@launch
            val uri = FileProvider.getUriForFile(
                this@MainActivity,
                "$packageName.fileprovider",
                pdfFile,
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(shareIntent, "Share StudSheet Bid Proposal"))
        }
    }
}
