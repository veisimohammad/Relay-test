package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.LampWebSocketClient
import com.example.data.SettingsRepository
import com.example.model.AppLanguage
import com.example.model.LampUiState
import com.example.model.ServerSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LampViewModel(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val webSocketClient = LampWebSocketClient(viewModelScope)
    private val isSettingsOpen = MutableStateFlow(false)
    private val isGuideOpen = MutableStateFlow(false)

    val uiState: StateFlow<LampUiState> = combine(
        webSocketClient.connectionStatus,
        webSocketClient.lampsState,
        settingsRepository.settingsFlow,
        isSettingsOpen,
        isGuideOpen,
    ) { status, lamps, settings, settingsOpen, guideOpen ->
        LampUiState(
            connectionStatus = status,
            lamps = lamps,
            settings = settings,
            isSettingsOpen = settingsOpen,
            isGuideOpen = guideOpen,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = LampUiState(),
    )

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow
                .map { it.host to it.port }
                .distinctUntilChanged()
                .collect { (host, port) ->
                    webSocketClient.connect(host, port)
                }
        }
    }

    fun toggleLamp(lampId: Int) {
        webSocketClient.sendToggle(lampId)
    }

    fun setLamp(lampId: Int, on: Boolean) {
        webSocketClient.sendSet(lampId, on)
    }

    fun turnOffAll() {
        webSocketClient.sendAll(on = false)
    }

    fun openSettings() {
        isSettingsOpen.value = true
    }

    fun closeSettings() {
        isSettingsOpen.value = false
    }

    fun openGuide() {
        isGuideOpen.value = true
    }

    fun closeGuide() {
        isGuideOpen.value = false
    }

    fun saveServerSettings(host: String, portText: String) {
        val sanitizedHost = SettingsRepository.sanitizeHost(host)
        val parsedPort = portText.trim().toIntOrNull()?.takeIf { it in 1..65535 }
            ?: ServerSettings.DEFAULT_PORT

        viewModelScope.launch {
            val current = uiState.value.settings
            settingsRepository.saveServerEndpoint(sanitizedHost, parsedPort)
            // If user tapped save with the same endpoint while disconnected, retry immediately
            if (current.host == sanitizedHost && current.port == parsedPort) {
                webSocketClient.connect(sanitizedHost, parsedPort)
            }
            isSettingsOpen.value = false
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsRepository.saveLanguage(language)
        }
    }

    override fun onCleared() {
        super.onCleared()
        webSocketClient.close()
    }

    class Factory(
        private val settingsRepository: SettingsRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(LampViewModel::class.java)) {
                "Unknown ViewModel class: ${modelClass.name}"
            }
            return LampViewModel(settingsRepository) as T
        }
    }
}
