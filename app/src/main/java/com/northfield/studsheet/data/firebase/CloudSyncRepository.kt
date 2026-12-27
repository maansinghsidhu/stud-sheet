package com.northfield.studsheet.data.firebase

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.studsheet.BuildConfig
import com.northfield.studsheet.data.local.StudSheetPreferences
import com.northfield.studsheet.data.repository.StudSheetRepository
import com.northfield.studsheet.domain.MaterialPriceBook
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val signedInEmail: String? = null,
    val signedInUid: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncEpochMs: Long = 0L,
    val statusMessage: String = "Local-first mode — cloud sync optional",
)

class CloudSyncRepository(
    private val context: Context,
    private val repository: StudSheetRepository,
    private val preferences: StudSheetPreferences,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _state = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    suspend fun refreshStatus() {
        val isConfigured = FirebaseApp.getApps(context).isNotEmpty()
        val prefs = preferences.getSnapshot()
        if (!isConfigured) {
            _state.update {
                it.copy(
                    isFirebaseConfigured = false,
                    lastSyncEpochMs = prefs.lastCloudSyncEpochMs,
                    statusMessage = "Cloud sync unconfigured in offline build",
                )
            }
            return
        }
        val auth = tenantAuth()
        val user = auth.currentUser
        _state.update {
            it.copy(
                isFirebaseConfigured = true,
                signedInEmail = user?.email,
                signedInUid = user?.uid,
                lastSyncEpochMs = prefs.lastCloudSyncEpochMs,
                statusMessage = if (user != null) {
                    "Signed in as ${user.email ?: user.uid}"
                } else {
                    "Ready for optional Google sign-in (${BuildConfig.FIREBASE_TENANT_ID})"
                },
            )
        }
    }

    suspend fun signInWithGoogle(activityContext: Context) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            _state.update { it.copy(statusMessage = "Firebase config missing in this build.") }
            return
        }
        val webClientResId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (webClientResId == 0) {
            _state.update { it.copy(statusMessage = "Google OAuth client ID not provisioned yet.") }
            return
        }
        val webClientId = context.getString(webClientResId)
        _state.update { it.copy(isSyncing = true, statusMessage = "Requesting Google sign-in...") }

        runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activityContext)
            val result = credentialManager.getCredential(activityContext, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                tenantAuth().signInWithCredential(firebaseCred).await()
            } else {
                error("Unsupported credential type")
            }
        }.onSuccess {
            refreshStatus()
            _state.update { it.copy(isSyncing = false) }
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = "Sign-in paused: ${err.message?.take(80) ?: "canceled"}",
                )
            }
        }
    }

    fun signOut() {
        if (FirebaseApp.getApps(context).isNotEmpty()) {
            tenantAuth().signOut()
        }
        _state.update {
            it.copy(
                signedInEmail = null,
                signedInUid = null,
                statusMessage = "Signed out — local jobs remain safe on device",
            )
        }
    }

    suspend fun syncActiveWorkspaceToCloud(priceBook: MaterialPriceBook) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            _state.update { it.copy(statusMessage = "Offline/CI build — local Room DB is active.") }
            return
        }
        val uid = tenantAuth().currentUser?.uid
        if (uid.isNullOrBlank()) {
            _state.update { it.copy(statusMessage = "Sign in with Google first to sync jobs.") }
            return
        }

        _state.update {
            it.copy(
                isSyncing = true,
                statusMessage = "Syncing to Firestore (${BuildConfig.FIRESTORE_DATABASE_ID})...",
            )
        }
        runCatching {
            val firestore = namedFirestore()
            val jobs = repository.getAllJobsOnce()
            val now = System.currentTimeMillis()
            for (job in jobs) {
                val jobDoc = mapOf(
                    "id" to job.id,
                    "name" to job.name,
                    "clientName" to job.clientName,
                    "updatedAtEpochMs" to job.updatedAtEpochMs,
                )
                firestore.collection("users").document(uid)
                    .collection("records").document("drywall_jobs")
                    .collection("items").document(job.id)
                    .set(jobDoc)
                    .await()

                val rooms = repository.getRoomsForJobOnce(job.id)
                for (room in rooms) {
                    val roomDoc = mapOf(
                        "id" to room.id,
                        "jobId" to job.id,
                        "name" to room.name,
                        "specJson" to json.encodeToString(room),
                        "updatedAtEpochMs" to now,
                    )
                    firestore.collection("users").document(uid)
                        .collection("records").document("drywall_rooms")
                        .collection("items").document(room.id)
                        .set(roomDoc)
                        .await()
                }
            }
            val bookDoc = mapOf(
                "id" to priceBook.id,
                "name" to priceBook.name,
                "json" to json.encodeToString(priceBook),
                "updatedAtEpochMs" to now,
            )
            firestore.collection("users").document(uid)
                .collection("records").document("material_price_books")
                .collection("items").document(priceBook.id)
                .set(bookDoc)
                .await()

            preferences.setLastCloudSync(now)
            now
        }.onSuccess { syncMs ->
            _state.update {
                it.copy(
                    isSyncing = false,
                    lastSyncEpochMs = syncMs,
                    statusMessage = "Synced all jobs & rooms to cloud.",
                )
            }
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = "Sync failed: ${err.message?.take(80) ?: "network error"}",
                )
            }
        }
    }

    private fun tenantAuth(): FirebaseAuth =
        FirebaseAuth.getInstance().also { auth ->
            auth.setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }

    private fun namedFirestore(): FirebaseFirestore =
        FirebaseFirestore.getInstance(
            FirebaseApp.getInstance(),
            BuildConfig.FIRESTORE_DATABASE_ID,
        )
}
