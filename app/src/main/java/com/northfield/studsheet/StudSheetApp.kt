package com.northfield.studsheet

import android.app.Application
import com.northfield.studsheet.data.billing.EntitlementRepository
import com.northfield.studsheet.data.billing.PlayBillingEntitlementRepository
import com.northfield.studsheet.data.firebase.BlueprintAiExtractor
import com.northfield.studsheet.data.firebase.CloudSyncRepository
import com.northfield.studsheet.data.local.StudSheetDatabase
import com.northfield.studsheet.data.local.StudSheetPreferences
import com.northfield.studsheet.data.repository.StudSheetRepository

class StudSheetApp : Application() {
    val database: StudSheetDatabase by lazy { StudSheetDatabase.getInstance(this) }
    val preferences: StudSheetPreferences by lazy { StudSheetPreferences(this) }
    val repository: StudSheetRepository by lazy { StudSheetRepository(database, preferences) }
    val entitlementRepository: EntitlementRepository by lazy {
        PlayBillingEntitlementRepository(this, preferences)
    }
    val aiExtractor: BlueprintAiExtractor by lazy { BlueprintAiExtractor(this) }
    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepository(this, repository, preferences)
    }

    override fun onCreate() {
        super.onCreate()
        entitlementRepository.start()
    }
}
