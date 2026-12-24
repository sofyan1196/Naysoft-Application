package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.license.LicenseGateState
import com.example.data.license.LicenseRecord
import com.example.data.license.LicenseRepository
import com.example.data.license.LicenseStatus
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LicenseViewModel(
    private val uid: String,
    private val repository: LicenseRepository
) : ViewModel() {

    private val _gateState = MutableStateFlow<LicenseGateState>(LicenseGateState.Checking)
    val gateState: StateFlow<LicenseGateState> = _gateState.asStateFlow()

    private val _isAdmin = MutableStateFlow(repository.isCurrentUserAdmin())
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    val currentDeviceId: String = repository.currentDeviceId
    val currentDeviceName: String = repository.currentDeviceName

    val adminLicenses: StateFlow<List<LicenseRecord>> =
        if (repository.isCurrentUserAdmin()) {
            repository.observeAllLicensesForAdmin()
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            MutableStateFlow(emptyList())
        }

    init {
        bootstrapAndObserve()
    }

    private fun evaluateRecord(record: LicenseRecord, offlineMode: Boolean): LicenseGateState {
        return when {
            record.parsedStatus() == LicenseStatus.REVOKED ->
                LicenseGateState.Revoked(record)
            record.boundDeviceId.isNotBlank() &&
                record.boundDeviceId != currentDeviceId &&
                !_isAdmin.value ->
                LicenseGateState.DeviceMismatch(record, currentDeviceId)
            else ->
                LicenseGateState.Allowed(record, offlineMode = offlineMode)
        }
    }

    private fun bootstrapAndObserve() {
        viewModelScope.launch {
            _isAdmin.value = repository.checkAdminMarker(uid)

            // Instant offline grace cache while cloud verifies
            val cached = repository.getCachedLicense(uid)
            if (cached != null) {
                _gateState.value = evaluateRecord(cached, offlineMode = true)
            }

            // Ensure license doc exists & verify device binding online
            val initResult = repository.ensureOwnLicenseExists()
            initResult.onSuccess { rec ->
                _gateState.value = evaluateRecord(rec, offlineMode = false)
            }.onFailure { err ->
                if (cached == null) {
                    _gateState.value = LicenseGateState.Error(
                        err.localizedMessage ?: "Tidak dapat memverifikasi lisensi online."
                    )
                }
            }

            // Real-time revocation listener
            repository.observeOwnLicense()
                .map { record ->
                    if (record != null) evaluateRecord(record, offlineMode = false)
                    else _gateState.value
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val fallback = repository.getCachedLicense(uid)
                    if (fallback != null) {
                        emit(evaluateRecord(fallback, offlineMode = true))
                    } else {
                        emit(
                            LicenseGateState.Error(
                                (fsErr ?: error).message ?: "Gagal memantau status lisensi."
                            )
                        )
                    }
                }
                .collect { state ->
                    _gateState.value = state
                }
        }
    }

    fun refreshLicense() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val result = repository.ensureOwnLicenseExists()
            _isRefreshing.value = false
            result.onSuccess { rec ->
                _gateState.value = evaluateRecord(rec, offlineMode = false)
                _actionMessage.value = "Status lisensi diperbarui: ${rec.parsedStatus().label}"
            }.onFailure { err ->
                _actionMessage.value = "Mode offline aktif: ${err.localizedMessage ?: "Gagal terhubung"}"
            }
        }
    }

    fun submitActivationRequest(storeName: String, licenseKey: String) {
        viewModelScope.launch {
            _isRefreshing.value = true
            val res = repository.submitActivationRequest(storeName, licenseKey)
            _isRefreshing.value = false
            res.onSuccess {
                _actionMessage.value = "Permintaan aktivasi lisensi berhasil dikirim ke Naysoft!"
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal mengirim permintaan aktivasi."
            }
        }
    }

    fun adminUpdateStatus(targetUid: String, status: LicenseStatus, note: String) {
        viewModelScope.launch {
            val res = repository.adminUpdateLicenseStatus(targetUid, status, note)
            res.onSuccess {
                _actionMessage.value = "Lisensi diperbarui ke ${status.label}."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal mengubah status lisensi."
            }
        }
    }

    fun adminResetDeviceToCurrent(targetUid: String) {
        viewModelScope.launch {
            val res = repository.adminBindNewDevice(targetUid, currentDeviceId)
            res.onSuccess {
                _actionMessage.value = "ID perangkat lisensi berhasil di-reset."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal mereset perangkat."
            }
        }
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun getLastVerifiedMillis(): Long = repository.getLastCacheTimestamp(uid)

    fun clearLocalCacheOnSignOut() = repository.clearCache()
}
