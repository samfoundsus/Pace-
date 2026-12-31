package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.AppContainer
import com.example.data.diagnostics.CrashReportStore
import com.example.data.server.ServerRepository
import com.example.data.settings.ContrastLevel
import com.example.data.settings.SettingsRepository
import com.example.data.settings.SpeedUnit
import com.example.data.settings.ThemeMode
import com.example.data.settings.UserSettings
import com.example.data.update.ReleaseInfo
import com.example.data.update.UpdateCheckResult
import com.example.data.update.UpdateChecker
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data object UpToDate : UpdateUiState
    data class Available(val release: ReleaseInfo) : UpdateUiState
    data object Error : UpdateUiState
}

/**
 * ViewModel for user preferences backed by DataStore Preferences, local crash report diagnostics,
 * and optional GitHub Releases update checks (hidden when BuildConfig.GITHUB_REPO is empty).
 */
class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val serverRepository: ServerRepository,
    private val crashReportStore: CrashReportStore,
) : ViewModel() {

    val settings: StateFlow<UserSettings> = settingsRepository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UserSettings(),
        )

    val hasCrashReport: StateFlow<Boolean> = crashReportStore.hasCrashReport

    private val _updateUiState = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val updateUiState: StateFlow<UpdateUiState> = _updateUiState.asStateFlow()

    private val _autoUpdateAvailable = MutableSharedFlow<ReleaseInfo>(extraBufferCapacity = 1)
    val autoUpdateAvailable: SharedFlow<ReleaseInfo> = _autoUpdateAvailable.asSharedFlow()

    private var hasRunAutoCheckThisSession = false

    fun refreshCrashReportState() {
        crashReportStore.refresh()
    }

    fun readLastCrashReport(): String? = crashReportStore.readReport()

    fun deleteLastCrashReport() {
        crashReportStore.deleteReport()
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDynamicColor(enabled)
        }
    }

    fun setContrastLevel(level: ContrastLevel) {
        viewModelScope.launch {
            settingsRepository.setContrastLevel(level)
        }
    }

    fun setSpeedUnit(unit: SpeedUnit) {
        viewModelScope.launch {
            settingsRepository.setSpeedUnit(unit)
        }
    }

    fun setLiteMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setLiteMode(enabled)
        }
    }

    fun setHapticFeedback(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHapticFeedback(enabled)
        }
    }

    fun setMobileDataWarning(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setMobileDataWarning(enabled)
        }
    }

    fun setIncludeCommunityServers(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setIncludeCommunityServers(enabled)
            serverRepository.onIncludeCommunitySettingChanged(enabled)
        }
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setAutoCheckUpdates(enabled)
        }
    }

    fun checkForUpdatesManually() {
        if (BuildConfig.GITHUB_REPO.isBlank() || _updateUiState.value is UpdateUiState.Checking) return
        viewModelScope.launch {
            _updateUiState.value = UpdateUiState.Checking
            val result = UpdateChecker.checkForUpdate(
                githubRepo = BuildConfig.GITHUB_REPO,
                currentVersionName = BuildConfig.VERSION_NAME,
            )
            settingsRepository.setLastUpdateCheckMs(System.currentTimeMillis())
            _updateUiState.value = when (result) {
                UpdateCheckResult.UpToDate -> UpdateUiState.UpToDate
                is UpdateCheckResult.UpdateAvailable -> UpdateUiState.Available(result.release)
                UpdateCheckResult.Disabled -> UpdateUiState.Idle
                UpdateCheckResult.Error -> UpdateUiState.Error
            }
        }
    }

    fun checkForUpdatesAutomaticallyIfDue() {
        if (BuildConfig.GITHUB_REPO.isBlank() || hasRunAutoCheckThisSession) return
        hasRunAutoCheckThisSession = true
        viewModelScope.launch {
            val current = settingsRepository.settings.first()
            if (!current.autoCheckUpdates) return@launch
            val now = System.currentTimeMillis()
            if (current.lastUpdateCheckMs > 0L && now - current.lastUpdateCheckMs < UpdateChecker.AUTO_CHECK_INTERVAL_MS) {
                return@launch
            }
            val result = UpdateChecker.checkForUpdate(
                githubRepo = BuildConfig.GITHUB_REPO,
                currentVersionName = BuildConfig.VERSION_NAME,
            )
            settingsRepository.setLastUpdateCheckMs(now)
            if (result is UpdateCheckResult.UpdateAvailable) {
                _updateUiState.value = UpdateUiState.Available(result.release)
                _autoUpdateAvailable.tryEmit(result.release)
            }
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val container = AppContainer.getInstance(context.applicationContext)
                return SettingsViewModel(
                    settingsRepository = container.settingsRepository,
                    serverRepository = container.serverRepository,
                    crashReportStore = container.crashReportStore,
                ) as T
            }
        }
    }
}
