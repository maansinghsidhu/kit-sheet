package com.northfield.kitsheet.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.kitsheet.BuildConfig
import com.northfield.kitsheet.domain.CsvAndJsonExportEngine
import com.northfield.kitsheet.domain.DayRateInput
import com.northfield.kitsheet.domain.GearItem
import com.northfield.kitsheet.domain.KitSheetBackupPayload
import com.northfield.kitsheet.domain.PelicanCase
import com.northfield.kitsheet.domain.ShootCallSheet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface CloudSyncStatus {
    data object LocalOnly : CloudSyncStatus
    data object UnconfiguredInBuild : CloudSyncStatus
    data class SignedIn(val emailOrUid: String, val lastSyncedLabel: String? = null) : CloudSyncStatus
    data class Syncing(val message: String) : CloudSyncStatus
    data class Error(val message: String) : CloudSyncStatus
}

class CloudSyncRepository(context: Context) {

    private val appContext = context.applicationContext

    private val _status = MutableStateFlow(initialStatus())
    val status: StateFlow<CloudSyncStatus> = _status.asStateFlow()

    private fun isFirebaseAvailable(): Boolean = FirebaseApp.getApps(appContext).isNotEmpty()

    private fun tenantAuth(): FirebaseAuth? {
        if (!isFirebaseAvailable()) return null
        return FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }

    private fun namedFirestore(): FirebaseFirestore? {
        if (!isFirebaseAvailable()) return null
        return FirebaseFirestore.getInstance(
            FirebaseApp.getInstance(),
            BuildConfig.FIRESTORE_DATABASE_ID,
        )
    }

    private fun initialStatus(): CloudSyncStatus {
        if (!isFirebaseAvailable()) return CloudSyncStatus.UnconfiguredInBuild
        val user = tenantAuth()?.currentUser
        return if (user != null) {
            CloudSyncStatus.SignedIn(user.email ?: user.uid)
        } else {
            CloudSyncStatus.LocalOnly
        }
    }

    suspend fun signInWithGoogle(activity: Activity) {
        val auth = tenantAuth()
        if (auth == null) {
            _status.value = CloudSyncStatus.UnconfiguredInBuild
            return
        }
        val webClientIdRes = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        val serverClientId = if (webClientIdRes != 0) appContext.getString(webClientIdRes) else ""
        if (serverClientId.isBlank()) {
            _status.value = CloudSyncStatus.Error("Google OAuth client ID is not configured in this build.")
            return
        }

        _status.value = CloudSyncStatus.Syncing("Signing in with Google...")
        runCatching {
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val tokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(tokenCredential.idToken, null)
            auth.signInWithCredential(firebaseCredential).await()
        }.onSuccess { authResult ->
            val user = authResult.user
            _status.value = if (user != null) {
                CloudSyncStatus.SignedIn(user.email ?: user.uid)
            } else {
                CloudSyncStatus.LocalOnly
            }
        }.onFailure { err ->
            _status.value = CloudSyncStatus.Error(
                err.localizedMessage ?: "Google sign-in cancelled or unavailable.",
            )
        }
    }

    fun signOut() {
        tenantAuth()?.signOut()
        _status.value = if (isFirebaseAvailable()) {
            CloudSyncStatus.LocalOnly
        } else {
            CloudSyncStatus.UnconfiguredInBuild
        }
    }

    suspend fun pushBackupToCloud(
        cases: List<PelicanCase>,
        items: List<GearItem>,
        callSheets: List<ShootCallSheet>,
        dayRateInput: DayRateInput,
    ) = withContext(Dispatchers.IO) {
        val auth = tenantAuth()
        val db = namedFirestore()
        val user = auth?.currentUser
        if (auth == null || db == null) {
            _status.value = CloudSyncStatus.UnconfiguredInBuild
            return@withContext
        }
        if (user == null) {
            _status.value = CloudSyncStatus.Error("Sign in with Google first to sync your KitSheet cloud carnet.")
            return@withContext
        }

        _status.value = CloudSyncStatus.Syncing("Syncing cases & call sheets...")
        runCatching {
            val uid = user.uid
            val userRoot = db.collection("users").document(uid)

            cases.forEach { c ->
                userRoot.collection("records").document("pelican_cases")
                    .collection("items").document(c.id)
                    .set(
                        mapOf(
                            "id" to c.id,
                            "name" to c.name,
                            "caseModel" to c.caseModel,
                            "parentCaseId" to c.parentCaseId,
                            "emptyCaseWeightLbs" to c.emptyCaseWeightLbs,
                            "sortOrder" to c.sortOrder,
                            "updatedAtEpochMs" to c.updatedAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            items.forEach { item ->
                userRoot.collection("records").document("gear_items")
                    .collection("items").document(item.id)
                    .set(
                        mapOf(
                            "id" to item.id,
                            "caseId" to item.caseId,
                            "name" to item.name,
                            "serialNumber" to item.serialNumber,
                            "category" to item.category,
                            "weightLbs" to item.weightLbs,
                            "replacementValueUsd" to item.replacementValueUsd,
                            "isOwned" to item.isOwned,
                            "loadInVerified" to item.loadInVerified,
                            "wrapOutVerified" to item.wrapOutVerified,
                            "updatedAtEpochMs" to item.updatedAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            callSheets.forEach { sheet ->
                userRoot.collection("records").document("shoot_call_sheets")
                    .collection("items").document(sheet.id)
                    .set(
                        mapOf(
                            "id" to sheet.id,
                            "productionTitle" to sheet.productionTitle,
                            "shootDate" to sheet.shootDate,
                            "locationName" to sheet.locationName,
                            "generalCrewCall" to sheet.generalCrewCall,
                            "estimatedWrap" to sheet.estimatedWrap,
                            "lockedDayRateTotalUsd" to sheet.lockedDayRateTotalUsd,
                            "updatedAtEpochMs" to sheet.updatedAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            val payloadJson = CsvAndJsonExportEngine.encodeBackupJson(
                KitSheetBackupPayload(
                    exportedAtEpochMs = System.currentTimeMillis(),
                    cases = cases,
                    items = items,
                    callSheets = callSheets,
                    dayRateInput = dayRateInput,
                ),
            )
            userRoot.collection("backups").document("latest")
                .set(
                    mapOf(
                        "schemaVersion" to 1,
                        "updatedAtEpochMs" to System.currentTimeMillis(),
                        "payloadJson" to payloadJson,
                    ),
                ).await()

            userRoot.collection("preferences").document("day_rate")
                .set(
                    mapOf(
                        "tier" to dayRateInput.tier.name,
                        "baseDayRateUsd" to dayRateInput.baseDayRateUsd,
                        "hoursWorked" to dayRateInput.hoursWorked,
                    ),
                ).await()
        }.onSuccess {
            _status.value = CloudSyncStatus.SignedIn(
                emailOrUid = user.email ?: user.uid,
                lastSyncedLabel = "${cases.size} cases · ${items.size} items synced",
            )
        }.onFailure { err ->
            _status.value = CloudSyncStatus.Error(
                err.localizedMessage ?: "Cloud sync failed.",
            )
        }
    }
}
