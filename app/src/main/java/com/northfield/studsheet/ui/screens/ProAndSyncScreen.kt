package com.northfield.studsheet.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.studsheet.BuildConfig
import com.northfield.studsheet.WorkbenchUiState
import com.northfield.studsheet.data.billing.BillingPlan
import com.northfield.studsheet.domain.MaterialPriceBook
import com.northfield.studsheet.ui.theme.TabularMetricMedium
import java.util.Locale

@Composable
fun ProAndSyncScreen(
    uiState: WorkbenchUiState,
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
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showPriceBookDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AiBlueprintSection(
            uiState = uiState,
            onLaunchPhotoPicker = onLaunchPhotoPicker,
            onAnalyzeSampleBlueprint = onAnalyzeSampleBlueprint,
            onApplyExtractedRooms = onApplyExtractedRooms,
        )

        ProBillingSection(
            uiState = uiState,
            onLaunchPurchase = onLaunchPurchase,
            onRestorePurchases = onRestorePurchases,
            onSetDebugProPreview = onSetDebugProPreview,
        )

        CloudSyncAndSettingsSection(
            uiState = uiState,
            onSignInGoogle = onSignInGoogle,
            onSignOut = onSignOut,
            onSyncCloud = onSyncCloud,
            onOpenPriceBook = { showPriceBookDialog = true },
            onSetDynamicColor = onSetDynamicColor,
            onOpenPrivacyPolicy = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL))
                context.startActivity(intent)
            },
        )

        Spacer(Modifier.height(16.dp))
    }

    if (showPriceBookDialog) {
        PriceBookEditorDialog(
            initial = uiState.priceBook,
            onSave = {
                onUpdatePriceBook(it)
                showPriceBookDialog = false
            },
            onDismiss = { showPriceBookDialog = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiBlueprintSection(
    uiState: WorkbenchUiState,
    onLaunchPhotoPicker: () -> Unit,
    onAnalyzeSampleBlueprint: () -> Unit,
    onApplyExtractedRooms: () -> Unit,
) {
    val isPro = uiState.entitlement.isPro
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("AI Floorplan & Wall Photo Extractor", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Powered by Firebase AI Logic (gemini-2.5-flash). Pick a floorplan or framed wall " +
                    "photo via zero-permission Photo Picker to extract room lengths, heights, and openings.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onLaunchPhotoPicker,
                    enabled = isPro && !uiState.isAnalyzingAi,
                    modifier = Modifier.testTag("ai_photo_picker_btn"),
                ) {
                    Text(if (isPro) "Pick Blueprint Photo" else "Pro Required for AI")
                }
                OutlinedButton(
                    onClick = onAnalyzeSampleBlueprint,
                    enabled = isPro && !uiState.isAnalyzingAi,
                    modifier = Modifier.testTag("ai_sample_blueprint_btn"),
                ) {
                    Text("Run Sample Blueprint")
                }
            }

            if (uiState.isAnalyzingAi) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator()
                    Text("Extracting room schedule...", style = MaterialTheme.typography.bodyMedium)
                }
            }

            uiState.latestAiResult?.let { ai ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = ai.summaryNote,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        ai.rooms.forEach { r ->
                            Text(
                                text = "• ${r.name}: ${r.lengthFt.toInt()}' x ${r.widthFt.toInt()}' " +
                                    "(${r.openings.size} openings)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Button(
                            onClick = onApplyExtractedRooms,
                            modifier = Modifier.testTag("ai_apply_rooms_btn"),
                        ) {
                            Text("Add ${ai.rooms.size} Room(s) to Job")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProBillingSection(
    uiState: WorkbenchUiState,
    onLaunchPurchase: (Activity, BillingPlan) -> Unit,
    onRestorePurchases: () -> Unit,
    onSetDebugProPreview: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val ent = uiState.entitlement

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("StudSheet Pro — Google Play Billing", style = MaterialTheme.typography.titleMedium)
            Text(
                text = ent.statusMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            BillingPlan.entries.forEach { plan ->
                val price = ent.planPrices[plan.productId] ?: plan.fallbackPrice
                BillingPlanRowCard(
                    plan = plan,
                    price = price,
                    isPro = ent.isPro,
                    onSelect = { activity?.let { onLaunchPurchase(it, plan) } },
                    enabled = activity != null && !ent.isPro,
                )
            }

            OutlinedButton(
                onClick = onRestorePurchases,
                modifier = Modifier.testTag("restore_purchases_btn"),
            ) {
                Text("Restore Purchases")
            }

            if (ent.isDebugPreviewAllowed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Debug/QA Pro Preview Switch", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Offline verification toggle (debug builds only)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = ent.isDebugPreviewEnabled,
                        onCheckedChange = onSetDebugProPreview,
                        modifier = Modifier.testTag("debug_pro_preview_switch"),
                    )
                }
            }
        }
    }
}

@Composable
private fun BillingPlanRowCard(
    plan: BillingPlan,
    price: String,
    isPro: Boolean,
    enabled: Boolean,
    onSelect: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (plan.isBestValue) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (plan.isBestValue) "${plan.title} • BEST VALUE" else plan.title,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(text = price, style = TabularMetricMedium)
            }
            Button(
                onClick = onSelect,
                enabled = enabled,
                modifier = Modifier.testTag("buy_${plan.productId}"),
            ) {
                Text(if (isPro) "Active" else "Select")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CloudSyncAndSettingsSection(
    uiState: WorkbenchUiState,
    onSignInGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onSyncCloud: () -> Unit,
    onOpenPriceBook: () -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
) {
    val sync = uiState.cloudSync
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Cloud Crew Sync & Preferences", style = MaterialTheme.typography.titleMedium)
            Text(
                text = sync.statusMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (sync.signedInUid == null) {
                    OutlinedButton(onClick = onSignInGoogle) {
                        Text("Optional Google Sign-In")
                    }
                } else {
                    Button(
                        onClick = onSyncCloud,
                        enabled = uiState.entitlement.isPro && !sync.isSyncing,
                    ) {
                        Text("Sync Jobs Now")
                    }
                    OutlinedButton(onClick = onSignOut) {
                        Text("Sign Out")
                    }
                }

                OutlinedButton(
                    onClick = onOpenPriceBook,
                    enabled = uiState.entitlement.isPro,
                    modifier = Modifier.testTag("edit_price_book_btn"),
                ) {
                    Text("Custom Price Book")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Material You Dynamic Color", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = uiState.useDynamicColor,
                    onCheckedChange = onSetDynamicColor,
                    modifier = Modifier.testTag("dynamic_color_switch"),
                )
            }

            TextButton(onClick = onOpenPrivacyPolicy) {
                Text("Privacy Policy (${BuildConfig.FIREBASE_PROJECT_ID})")
            }
        }
    }
}

@Composable
private fun PriceBookEditorDialog(
    initial: MaterialPriceBook,
    onSave: (MaterialPriceBook) -> Unit,
    onDismiss: () -> Unit,
) {
    var sheetPrice by rememberSaveable { mutableStateOf(String.format(Locale.US, "%.2f", initial.pricePerSheet)) }
    var mudPrice by rememberSaveable {
        mutableStateOf(String.format(Locale.US, "%.2f", initial.pricePerMudBucket45Gal))
    }
    var woodStudPrice by rememberSaveable { mutableStateOf(String.format(Locale.US, "%.2f", initial.pricePerWoodStud)) }
    var steelStudPrice by rememberSaveable {
        mutableStateOf(String.format(Locale.US, "%.2f", initial.pricePerSteelStud))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom Supply House Prices") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PriceField("Drywall Sheet ($)", sheetPrice) { sheetPrice = it }
                PriceField("4.5 Gal Mud Bucket ($)", mudPrice) { mudPrice = it }
                PriceField("Wood Stud ($)", woodStudPrice) { woodStudPrice = it }
                PriceField("Steel Stud ($)", steelStudPrice) { steelStudPrice = it }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        initial.copy(
                            pricePerSheet = sheetPrice.toDoubleOrNull() ?: initial.pricePerSheet,
                            pricePerMudBucket45Gal = mudPrice.toDoubleOrNull() ?: initial.pricePerMudBucket45Gal,
                            pricePerWoodStud = woodStudPrice.toDoubleOrNull() ?: initial.pricePerWoodStud,
                            pricePerSteelStud = steelStudPrice.toDoubleOrNull() ?: initial.pricePerSteelStud,
                        ),
                    )
                },
            ) {
                Text("Save Prices")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun PriceField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth(),
    )
}
