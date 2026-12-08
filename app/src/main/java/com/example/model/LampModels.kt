package com.example.model

enum class ConnectionStatus {
    CONNECTED,
    CONNECTING,
    DISCONNECTED,
}

enum class AppLanguage {
    PERSIAN,
    ENGLISH,
}

data class ServerSettings(
    val host: String = DEFAULT_HOST,
    val port: Int = DEFAULT_PORT,
    val language: AppLanguage = AppLanguage.PERSIAN,
) {
    val webSocketUrl: String
        get() = "ws://${host.trim()}:$port"

    companion object {
        const val DEFAULT_HOST = "192.168.1.100"
        const val DEFAULT_PORT = 8765
    }
}

data class LampUiState(
    val connectionStatus: ConnectionStatus = ConnectionStatus.CONNECTING,
    /**
     * Authoritative lamp state strictly reported by the Raspberry Pi server.
     * null means no state message has been received yet.
     */
    val lamps: Map<Int, Boolean?> = INITIAL_LAMPS,
    val settings: ServerSettings = ServerSettings(),
    val isSettingsOpen: Boolean = false,
    val isGuideOpen: Boolean = false,
) {
    val isConnected: Boolean
        get() = connectionStatus == ConnectionStatus.CONNECTED

    val activeLampCount: Int
        get() = lamps.values.count { it == true }

    companion object {
        val LAMP_IDS = listOf(1, 2, 3, 4)
        val INITIAL_LAMPS: Map<Int, Boolean?> = mapOf(
            1 to null,
            2 to null,
            3 to null,
            4 to null,
        )
    }
}
