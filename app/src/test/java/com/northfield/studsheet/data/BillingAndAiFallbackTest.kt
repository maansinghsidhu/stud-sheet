package com.northfield.studsheet.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.northfield.studsheet.data.billing.AppTier
import com.northfield.studsheet.data.billing.BillingPlan
import com.northfield.studsheet.data.billing.PlayBillingEntitlementRepository
import com.northfield.studsheet.data.firebase.BlueprintAiExtractor
import com.northfield.studsheet.data.firebase.CloudSyncRepository
import com.northfield.studsheet.data.local.StudSheetDatabase
import com.northfield.studsheet.data.local.StudSheetPreferences
import com.northfield.studsheet.data.repository.StudSheetRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class BillingAndAiFallbackTest {

    @Test
    fun billingPlans_matchExpectedProductIds() {
        val ids = BillingPlan.entries.map { it.productId }.toSet()
        assertTrue("studsheet_pro_monthly" in ids)
        assertTrue("studsheet_pro_yearly" in ids)
        assertTrue("studsheet_pro_lifetime" in ids)
    }

    @Test
    fun entitlementRepository_handlesOfflineStartAndDebugPreviewToggle() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = StudSheetPreferences(context)
        val repo = PlayBillingEntitlementRepository(context, prefs)
        repo.start()

        assertFalse(repo.state.value.isBillingLive)
        assertEquals(AppTier.FREE, repo.state.value.tier)

        repo.setDebugProPreview(true)
        assertEquals(AppTier.PRO, repo.state.value.tier)

        repo.setDebugProPreview(false)
        assertEquals(AppTier.FREE, repo.state.value.tier)
    }

    @Test
    fun aiExtractorAndCloudSync_degradeGracefullyWhenUnprovisioned() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val extractor = BlueprintAiExtractor(context)
        val sample = extractor.extractSampleBlueprint()

        assertFalse(sample.usedCloudGemini)
        assertTrue(sample.rooms.size >= 2)

        val db = StudSheetDatabase.getInstance(context)
        val prefs = StudSheetPreferences(context)
        val repo = StudSheetRepository(db, prefs)
        val sync = CloudSyncRepository(context, repo, prefs)
        sync.refreshStatus()
        assertFalse(sync.state.value.isFirebaseConfigured)
    }
}
