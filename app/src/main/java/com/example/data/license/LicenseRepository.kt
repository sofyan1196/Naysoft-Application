package com.example.data.license

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

const val ADMIN_EMAIL_OWNER = "juwitadinohand@gmail.com"
private const val PREFS_LICENSE_CACHE = "naysoft_license_cache"

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else onUnauthenticated()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Tidak dapat membuka Google Sign-In tanpa konteks Activity.")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Konfigurasi Google Sign-In belum lengkap (default_web_client_id).")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Tipe kredensial Google tidak valid.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Gagal masuk dengan Google.")
        }
    }
}

fun signOutGoogle(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

class LicenseRepository(
    private val context: Context,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    )
) {
    private val auth = Firebase.auth
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_LICENSE_CACHE,
        Context.MODE_PRIVATE
    )

    val currentDeviceId: String = DeviceIdProvider.getDeviceIdHash(context.applicationContext)
    val currentDeviceName: String = DeviceIdProvider.getDeviceName()

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")

    fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals(ADMIN_EMAIL_OWNER, ignoreCase = true) && user.isEmailVerified
    }

    suspend fun checkAdminMarker(uid: String): Boolean {
        if (isCurrentUserAdmin()) return true
        val path = "admins/$uid"
        return try {
            db.collection("admins").document(uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Normal non-admin users simply return false if marker absent or denied
            false
        }
    }

    fun getCachedLicense(uid: String): LicenseRecord? {
        val cachedUid = prefs.getString("uid", null) ?: return null
        if (cachedUid != uid) return null
        val status = prefs.getString("status", null) ?: return null
        val boundDeviceId = prefs.getString("deviceId", null) ?: return null
        return LicenseRecord(
            id = uid,
            userId = uid,
            email = prefs.getString("email", "").orEmpty(),
            displayName = prefs.getString("displayName", null),
            storeName = prefs.getString("storeName", "Toko UMKM").orEmpty(),
            boundDeviceId = boundDeviceId,
            deviceName = prefs.getString("deviceName", null),
            licenseKey = prefs.getString("licenseKey", null),
            status = status,
            plan = prefs.getString("plan", "UMKM_500K_BUNDLE").orEmpty(),
            adminNote = prefs.getString("adminNote", null)
        )
    }

    private fun cacheLicense(record: LicenseRecord) {
        prefs.edit()
            .putString("uid", record.userId)
            .putString("email", record.email)
            .putString("displayName", record.displayName)
            .putString("storeName", record.storeName)
            .putString("deviceId", record.boundDeviceId)
            .putString("deviceName", record.deviceName)
            .putString("licenseKey", record.licenseKey)
            .putString("status", record.status)
            .putString("plan", record.plan)
            .putString("adminNote", record.adminNote)
            .putLong("cachedAt", System.currentTimeMillis())
            .apply()
    }

    fun getLastCacheTimestamp(uid: String): Long {
        if (prefs.getString("uid", null) != uid) return 0L
        return prefs.getLong("cachedAt", 0L)
    }

    fun clearCache() {
        prefs.edit().clear().apply()
    }

    fun observeOwnLicense(): Flow<LicenseRecord?> = flow {
        val uid = requireUserId()
        val path = "licenses/$uid"
        emitAll(
            db.collection("licenses").document(uid)
                .snapshots()
                .map { snapshot ->
                    val record = if (snapshot.exists()) {
                        snapshot.toObject(
                            LicenseRecord::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )?.copy(id = snapshot.id)
                    } else null
                    if (record != null) cacheLicense(record)
                    record
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureOwnLicenseExists(storeNameDefault: String = "Warung Naysoft Demo"): Result<LicenseRecord> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Belum login Google."))
        val uid = user.uid
        val path = "licenses/$uid"
        return try {
            val docRef = db.collection("licenses").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(
                    LicenseRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )?.copy(id = snap.id)
                if (existing != null) {
                    cacheLicense(existing)
                    // Update heartbeat timestamp only if not revoked and device matches
                    if (existing.parsedStatus() != LicenseStatus.REVOKED &&
                        existing.boundDeviceId == currentDeviceId
                    ) {
                        docRef.update(
                            mapOf(
                                "lastVerifiedAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                                "deviceName" to currentDeviceName
                            )
                        ).await()
                    }
                    return Result.success(existing)
                }
            }

            val email = user.email.orEmpty().ifBlank { "${uid.take(8)}@naysoft.local" }
            val safeStore = storeNameDefault.trim().take(100).ifBlank { "Toko UMKM" }
            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "email" to email.take(200),
                "displayName" to user.displayName?.trim()?.take(120),
                "storeName" to safeStore,
                "boundDeviceId" to currentDeviceId,
                "deviceName" to currentDeviceName,
                "status" to LicenseStatus.TRIAL.value,
                "plan" to "UMKM_500K_BUNDLE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
                "lastVerifiedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            val created = LicenseRecord(
                id = uid,
                userId = uid,
                email = email,
                displayName = user.displayName?.trim()?.take(120),
                storeName = safeStore,
                boundDeviceId = currentDeviceId,
                deviceName = currentDeviceName,
                status = LicenseStatus.TRIAL.value,
                plan = "UMKM_500K_BUNDLE"
            )
            cacheLicense(created)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun submitActivationRequest(
        storeName: String,
        licenseKey: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login Google."))
        val path = "licenses/$uid"
        return try {
            val cleanStore = storeName.trim().take(100)
            val cleanKey = licenseKey.trim().uppercase().take(64)
            require(cleanStore.isNotEmpty()) { "Nama toko wajib diisi." }
            val docRef = db.collection("licenses").document(uid)
            val snap = docRef.get().await()
            val currentStatus = LicenseStatus.safeFrom(snap.getString("status").orEmpty())
            val updateMap = mutableMapOf<String, Any>(
                "storeName" to cleanStore,
                "licenseKey" to cleanKey,
                "lastVerifiedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (currentStatus == LicenseStatus.TRIAL) {
                updateMap["status"] = LicenseStatus.PENDING.value
            }
            docRef.update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Admin Lisensi Naysoft (guarded by isAdmin() in firestore.rules) ---

    fun observeAllLicensesForAdmin(): Flow<List<LicenseRecord>> = flow {
        val uid = requireUserId()
        val path = "licenses"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        doc.toObject(
                            LicenseRecord::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )?.copy(id = doc.id)
                    }.sortedBy { it.storeName.lowercase() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun adminUpdateLicenseStatus(
        targetUid: String,
        newStatus: LicenseStatus,
        adminNote: String = ""
    ): Result<Unit> {
        val path = "licenses/$targetUid"
        return try {
            requireUserId()
            require(targetUid.isNotBlank()) { "Target UID kosong." }
            val update = mapOf<String, Any>(
                "status" to newStatus.value,
                "adminNote" to adminNote.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp(),
                "lastVerifiedAt" to FieldValue.serverTimestamp()
            )
            db.collection("licenses").document(targetUid).update(update).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminBindNewDevice(
        targetUid: String,
        newDeviceId: String,
        note: String = "Reset perangkat oleh admin"
    ): Result<Unit> {
        val path = "licenses/$targetUid"
        return try {
            requireUserId()
            require(newDeviceId.length >= 8) { "ID perangkat tidak valid." }
            val update = mapOf<String, Any>(
                "boundDeviceId" to newDeviceId.trim().take(128),
                "adminNote" to note.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("licenses").document(targetUid).update(update).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
