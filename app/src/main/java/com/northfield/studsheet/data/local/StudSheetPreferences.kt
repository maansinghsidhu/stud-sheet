package com.northfield.studsheet.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.studSheetDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "studsheet_prefs",
)

data class UserPreferencesSnapshot(
    val activeJobId: String = "",
    val useDynamicColor: Boolean = false,
    val debugProPreviewEnabled: Boolean = false,
    val lastCloudSyncEpochMs: Long = 0L,
)

class StudSheetPreferences(
    private val context: Context,
) {
    private object Keys {
        val ACTIVE_JOB_ID = stringPreferencesKey("active_job_id")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val LAST_CLOUD_SYNC_MS = longPreferencesKey("last_cloud_sync_ms")
    }

    val preferencesFlow: Flow<UserPreferencesSnapshot> =
        context.studSheetDataStore.data.map { prefs ->
            UserPreferencesSnapshot(
                activeJobId = prefs[Keys.ACTIVE_JOB_ID].orEmpty(),
                useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
                debugProPreviewEnabled = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
                lastCloudSyncEpochMs = prefs[Keys.LAST_CLOUD_SYNC_MS] ?: 0L,
            )
        }

    suspend fun getSnapshot(): UserPreferencesSnapshot =
        withContext(Dispatchers.IO) {
            preferencesFlow.first()
        }

    suspend fun setActiveJobId(jobId: String) {
        withContext(Dispatchers.IO) {
            context.studSheetDataStore.edit { prefs ->
                prefs[Keys.ACTIVE_JOB_ID] = jobId
            }
        }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.studSheetDataStore.edit { prefs ->
                prefs[Keys.USE_DYNAMIC_COLOR] = enabled
            }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.studSheetDataStore.edit { prefs ->
                prefs[Keys.DEBUG_PRO_PREVIEW] = enabled
            }
        }
    }

    suspend fun setLastCloudSync(epochMs: Long) {
        withContext(Dispatchers.IO) {
            context.studSheetDataStore.edit { prefs ->
                prefs[Keys.LAST_CLOUD_SYNC_MS] = epochMs
            }
        }
    }
}
