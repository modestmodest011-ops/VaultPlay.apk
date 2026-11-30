package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AudioLibraryScanner
import com.example.data.NetworkMonitor
import com.example.data.ScannedAudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class VaultPlayUiState(
    val isInitialLoading: Boolean = true,
    val canGoBack: Boolean = false,
    val isOnline: Boolean = true,
    val hasError: Boolean = false,
    val errorDescription: String? = null,
    val hasAudioPermission: Boolean = false,
    val autoScanEnabled: Boolean = true,
    val isScanningAudio: Boolean = false,
    val scannedTracks: List<ScannedAudioTrack> = emptyList(),
    val tracksPayloadJson: String = "{\"hasPermission\":false,\"autoScanEnabled\":true,\"isScanning\":false,\"count\":0,\"tracks\":[]}"
)

sealed interface VaultWebCommand {
    data object GoBack : VaultWebCommand
    data object Reload : VaultWebCommand
}

class VaultPlayViewModel(
    application: Application,
    private val networkMonitor: NetworkMonitor
) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private var scanJob: Job? = null
    @Volatile
    private var tracksById: Map<Long, ScannedAudioTrack> = emptyMap()

    private val initialPermission = AudioLibraryScanner.hasAudioPermission(application)
    private val initialAutoScan = prefs.getBoolean(KEY_AUTO_SCAN, true)

    private val _uiState = MutableStateFlow(
        VaultPlayUiState(
            hasAudioPermission = initialPermission,
            autoScanEnabled = initialAutoScan,
            tracksPayloadJson = AudioLibraryScanner.toJsonPayload(
                tracks = emptyList(),
                hasPermission = initialPermission,
                autoScanEnabled = initialAutoScan,
                isScanning = false
            )
        )
    )
    val uiState: StateFlow<VaultPlayUiState> = _uiState.asStateFlow()

    private val _commands = MutableSharedFlow<VaultWebCommand>(extraBufferCapacity = 16)
    val commands: SharedFlow<VaultWebCommand> = _commands.asSharedFlow()

    var savedWebViewState: Bundle? = null
        private set

    init {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                val wasOfflineWithError = !_uiState.value.isOnline && _uiState.value.hasError
                _uiState.update { it.copy(isOnline = online) }
                if (online && wasOfflineWithError) {
                    reload()
                }
            }
        }
        if (initialPermission && initialAutoScan) {
            scanMusic()
        }
    }

    fun onResumeCheckAutoScan() {
        val hasPerm = AudioLibraryScanner.hasAudioPermission(getApplication())
        val autoScan = _uiState.value.autoScanEnabled
        if (hasPerm != _uiState.value.hasAudioPermission) {
            updateLibraryState(hasPermission = hasPerm)
        }
        if (hasPerm && autoScan) {
            scanMusic()
        }
    }

    fun onAudioPermissionResult(granted: Boolean) {
        updateLibraryState(hasPermission = granted)
        if (granted) {
            scanMusic()
        }
    }

    fun setAutoScanEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_SCAN, enabled).apply()
        updateLibraryState(autoScanEnabled = enabled)
        if (enabled && AudioLibraryScanner.hasAudioPermission(getApplication())) {
            scanMusic()
        }
    }

    fun scanMusic() {
        val context = getApplication<Application>()
        val hasPerm = AudioLibraryScanner.hasAudioPermission(context)
        if (!hasPerm) {
            updateLibraryState(hasPermission = false, isScanning = false)
            return
        }
        if (_uiState.value.isScanningAudio) return

        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            updateLibraryState(hasPermission = true, isScanning = true)
            val discovered = withContext(Dispatchers.IO) {
                AudioLibraryScanner.scanDeviceAudio(context)
            }
            updateLibraryState(
                hasPermission = true,
                isScanning = false,
                tracks = discovered
            )
        }
    }

    fun findScannedTrackById(id: Long): ScannedAudioTrack? {
        return tracksById[id]
    }

    private fun updateLibraryState(
        hasPermission: Boolean = _uiState.value.hasAudioPermission,
        autoScanEnabled: Boolean = _uiState.value.autoScanEnabled,
        isScanning: Boolean = _uiState.value.isScanningAudio,
        tracks: List<ScannedAudioTrack> = _uiState.value.scannedTracks
    ) {
        if (tracks !== _uiState.value.scannedTracks) {
            tracksById = tracks.associateBy { it.id }
        }
        val payload = AudioLibraryScanner.toJsonPayload(
            tracks = tracks,
            hasPermission = hasPermission,
            autoScanEnabled = autoScanEnabled,
            isScanning = isScanning
        )
        _uiState.update {
            it.copy(
                hasAudioPermission = hasPermission,
                autoScanEnabled = autoScanEnabled,
                isScanningAudio = isScanning,
                scannedTracks = tracks,
                tracksPayloadJson = payload
            )
        }
    }

    fun onPageStarted(canGoBack: Boolean) {
        _uiState.update {
            it.copy(
                hasError = false,
                errorDescription = null,
                canGoBack = canGoBack
            )
        }
    }

    fun onPageVisible() {
        _uiState.update { it.copy(isInitialLoading = false) }
    }

    fun onPageFinished(canGoBack: Boolean) {
        _uiState.update {
            it.copy(
                isInitialLoading = false,
                canGoBack = canGoBack
            )
        }
    }

    fun onMainFrameError(description: String?) {
        _uiState.update {
            it.copy(
                isInitialLoading = false,
                hasError = true,
                errorDescription = description?.takeIf { d -> d.isNotBlank() }
            )
        }
    }

    fun goBack() {
        _commands.tryEmit(VaultWebCommand.GoBack)
    }

    fun reload() {
        _uiState.update {
            it.copy(
                hasError = false,
                errorDescription = null,
                isInitialLoading = true
            )
        }
        _commands.tryEmit(VaultWebCommand.Reload)
    }

    fun saveWebViewBundle(bundle: Bundle) {
        savedWebViewState = bundle
    }

    override fun onCleared() {
        super.onCleared()
        scanJob?.cancel()
        networkMonitor.unregister()
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return VaultPlayViewModel(
                application = application,
                networkMonitor = NetworkMonitor(application)
            ) as T
        }
    }

    private companion object {
        const val PREFS_NAME = "vaultplay_prefs"
        const val KEY_AUTO_SCAN = "auto_scan_enabled"
    }
}
