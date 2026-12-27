package com.northfield.studsheet.data.billing

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow

enum class AppTier {
    FREE,
    PRO,
}

enum class BillingPlan(
    val productId: String,
    val title: String,
    val fallbackPrice: String,
    val isSubscription: Boolean,
    val isBestValue: Boolean = false,
) {
    MONTHLY(
        productId = "studsheet_pro_monthly",
        title = "Monthly Pro",
        fallbackPrice = "$4.99 / mo",
        isSubscription = true,
    ),
    YEARLY(
        productId = "studsheet_pro_yearly",
        title = "Annual Pro",
        fallbackPrice = "$32.99 / yr",
        isSubscription = true,
        isBestValue = true,
    ),
    LIFETIME(
        productId = "studsheet_pro_lifetime",
        title = "Lifetime Unlock",
        fallbackPrice = "$54.99 once",
        isSubscription = false,
    ),
}

data class EntitlementState(
    val tier: AppTier = AppTier.FREE,
    val isBillingLive: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val isDebugPreviewAllowed: Boolean = false,
    val isDebugPreviewEnabled: Boolean = false,
    val activeProductId: String? = null,
    val statusMessage: String = "Free Tier active — 100% offline drywall & stud framing",
    val planPrices: Map<String, String> = BillingPlan.entries.associate { it.productId to it.fallbackPrice },
) {
    val isPro: Boolean
        get() = tier == AppTier.PRO
}

interface EntitlementRepository {
    val state: StateFlow<EntitlementState>

    fun start()

    fun refreshPurchases()

    fun restorePurchases()

    fun launchPurchase(
        activity: Activity,
        plan: BillingPlan,
    )

    suspend fun setDebugProPreview(enabled: Boolean)
}
