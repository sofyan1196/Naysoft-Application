package com.example.data.license

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.security.MessageDigest

enum class LicenseStatus(val value: String, val label: String) {
    TRIAL("trial", "Uji Coba"),
    PENDING("pending", "Menunggu Aktivasi"),
    ACTIVE("active", "Lisensi Aktif"),
    REVOKED("revoked", "Dicabut");

    companion object {
        fun safeFrom(raw: String): LicenseStatus =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: TRIAL
    }
}

@Keep
@IgnoreExtraProperties
data class LicenseRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String? = null,
    val storeName: String = "Toko UMKM",
    val boundDeviceId: String = "",
    val deviceName: String? = null,
    val licenseKey: String? = null,
    val status: String = LicenseStatus.TRIAL.value,
    val plan: String = "UMKM_500K_BUNDLE",
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    @ServerTimestamp val lastVerifiedAt: Timestamp? = null
) {
    fun parsedStatus(): LicenseStatus = LicenseStatus.safeFrom(status)
}

sealed interface LicenseGateState {
    data object Checking : LicenseGateState
    data class Allowed(
        val record: LicenseRecord,
        val offlineMode: Boolean = false
    ) : LicenseGateState
    data class Revoked(val record: LicenseRecord) : LicenseGateState
    data class DeviceMismatch(
        val record: LicenseRecord,
        val currentDeviceId: String
    ) : LicenseGateState
    data class Error(val message: String) : LicenseGateState
}

object DeviceIdProvider {
    @SuppressLint("HardwareIds")
    fun getDeviceIdHash(context: Context): String {
        val raw = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ).orEmpty().ifBlank { "fallback-${Build.BOARD}-${Build.MODEL}" }

        val digest = MessageDigest.getInstance("SHA-256")
            .digest("naysoft-kasir:$raw".toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }.take(20)
        return "dev_$hex"
    }

    fun getDeviceName(): String {
        val manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }
        val model = Build.MODEL.orEmpty()
        return "$manufacturer $model".trim().take(100).ifBlank { "Android Device" }
    }
}
