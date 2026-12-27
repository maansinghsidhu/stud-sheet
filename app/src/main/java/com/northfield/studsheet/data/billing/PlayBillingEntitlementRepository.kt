package com.northfield.studsheet.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.studsheet.BuildConfig
import com.northfield.studsheet.data.local.StudSheetPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PlayBillingEntitlementRepository(
    context: Context,
    private val preferences: StudSheetPreferences,
) : EntitlementRepository, PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val canUseDebugPreview = BuildConfig.DEBUG

    private val _state = MutableStateFlow(
        EntitlementState(
            isDebugPreviewAllowed = canUseDebugPreview,
        ),
    )
    override val state: StateFlow<EntitlementState> = _state.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()
    private var hasPlayPurchase = false
    private var activePlayProductId: String? = null
    private var hasPendingPlayPurchase = false

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enableAutoServiceReconnection()
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    override fun start() {
        scope.launch {
            val snapshot = preferences.getSnapshot()
            _state.update {
                it.copy(
                    isDebugPreviewEnabled = canUseDebugPreview && snapshot.debugProPreviewEnabled,
                )
            }
            recomputeEffectiveTier()
        }
        connectBillingClient()
    }

    override fun refreshPurchases() {
        if (!billingClient.isReady) {
            connectBillingClient()
            return
        }
        queryActivePurchases()
    }

    override fun restorePurchases() {
        if (!billingClient.isReady) {
            _state.update { it.copy(statusMessage = "Connecting to Google Play to restore purchases...") }
            connectBillingClient()
            return
        }
        queryActivePurchases()
    }

    override fun launchPurchase(
        activity: Activity,
        plan: BillingPlan,
    ) {
        val details = productDetailsMap[plan.productId]
        if (!billingClient.isReady || details == null) {
            _state.update {
                it.copy(
                    statusMessage = "Google Play Billing unavailable offline. Try again when connected.",
                )
            }
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (plan.isSubscription) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    override suspend fun setDebugProPreview(enabled: Boolean) {
        if (!canUseDebugPreview) return
        _state.update { it.copy(isDebugPreviewEnabled = enabled) }
        recomputeEffectiveTier()
        preferences.setDebugProPreview(enabled)
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchaseList(purchases.orEmpty())
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase canceled.") }
            }
            else -> {
                _state.update {
                    it.copy(statusMessage = "Play Billing status: ${billingResult.debugMessage.ifBlank { "Error" }}")
                }
            }
        }
    }

    private fun connectBillingClient() {
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            _state.update { it.copy(isBillingLive = true) }
                            queryCatalog()
                            queryActivePurchases()
                        } else {
                            _state.update {
                                it.copy(
                                    isBillingLive = false,
                                    statusMessage = "Offline mode — Play Billing inactive",
                                )
                            }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(isBillingLive = false) }
                    }
                },
            )
        }.onFailure {
            _state.update { it.copy(isBillingLive = false) }
        }
    }

    private fun queryCatalog() {
        queryCatalogByType(
            BillingClient.ProductType.SUBS,
            BillingPlan.entries.filter { it.isSubscription }.map { it.productId },
        )
        queryCatalogByType(
            BillingClient.ProductType.INAPP,
            BillingPlan.entries.filter { !it.isSubscription }.map { it.productId },
        )
    }

    private fun queryCatalogByType(
        productType: String,
        productIds: List<String>,
    ) {
        if (productIds.isEmpty()) return
        val products = productIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, queryResult ->
            if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) return@queryProductDetailsAsync
            val updatedPrices = _state.value.planPrices.toMutableMap()
            queryResult.productDetailsList.forEach { details ->
                productDetailsMap[details.productId] = details
                val price = if (productType == BillingClient.ProductType.SUBS) {
                    details.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                } else {
                    details.oneTimePurchaseOfferDetails?.formattedPrice
                }
                if (!price.isNullOrBlank()) {
                    updatedPrices[details.productId] = price
                }
            }
            _state.update { it.copy(planPrices = updatedPrices) }
        }
    }

    private fun queryActivePurchases() {
        val collected = mutableListOf<Purchase>()
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
        ) { subsResult, subsPurchases ->
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                collected.addAll(subsPurchases)
            }
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build(),
            ) { inAppResult, inAppPurchases ->
                if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    collected.addAll(inAppPurchases)
                }
                handlePurchaseList(collected)
            }
        }
    }

    private fun handlePurchaseList(purchases: List<Purchase>) {
        var unlocked = false
        var pending = false
        var foundProduct: String? = null
        val validIds = BillingPlan.entries.map { it.productId }.toSet()

        purchases.forEach { purchase ->
            val matchingProduct = purchase.products.firstOrNull { it in validIds } ?: return@forEach
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    unlocked = true
                    foundProduct = matchingProduct
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ackParams) { }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pending = true
                }
            }
        }

        hasPlayPurchase = unlocked
        activePlayProductId = foundProduct
        hasPendingPlayPurchase = pending
        recomputeEffectiveTier()
    }

    private fun recomputeEffectiveTier() {
        val previewOn = canUseDebugPreview && _state.value.isDebugPreviewEnabled
        val tier = if (hasPlayPurchase || previewOn) AppTier.PRO else AppTier.FREE
        val msg = when {
            hasPlayPurchase -> "StudSheet Pro active (${activePlayProductId ?: "Google Play"})"
            previewOn -> "Debug/QA Pro Preview active (offline test mode)"
            hasPendingPlayPurchase -> "Purchase pending confirmation from Google Play"
            else -> "Free Tier active — 100% offline drywall & stud framing"
        }
        _state.update {
            it.copy(
                tier = tier,
                isPendingPurchase = hasPendingPlayPurchase,
                activeProductId = activePlayProductId,
                statusMessage = msg,
            )
        }
    }
}
