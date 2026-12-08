package com.example.data

import com.example.model.ConnectionStatus
import com.example.model.LampUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

/**
 * WebSocket-only client for the Raspberry Pi 3 4-lamp relay server.
 *
 * Protocol:
 * - Server -> Client: {"type":"state","lamps":{"1":true,"2":false,"3":false,"4":false}}
 * - Client -> Server:
 *     {"type":"toggle","id":1}
 *     {"type":"set","id":1,"on":true}
 *     {"type":"all","on":false}
 *
 * Lamp state is updated exclusively from incoming server messages (no optimistic updates).
 */
class LampWebSocketClient(
    private val scope: CoroutineScope,
) {
    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(false)
        .build()

    private val _connectionStatus = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _lampsState = MutableStateFlow(LampUiState.INITIAL_LAMPS)
    val lampsState: StateFlow<Map<Int, Boolean?>> = _lampsState.asStateFlow()

    private val generationCounter = AtomicLong(0L)

    @Volatile
    private var activeSocket: WebSocket? = null

    @Volatile
    private var targetHost: String? = null

    @Volatile
    private var targetPort: Int = 8765

    @Volatile
    private var isStopped: Boolean = false

    private var reconnectJob: Job? = null

    fun connect(host: String, port: Int) {
        val cleanedHost = SettingsRepository.sanitizeHost(host)
        targetHost = cleanedHost
        targetPort = port.coerceIn(1, 65535)
        isStopped = false
        reconnectJob?.cancel()
        openSocket(cleanedHost, targetPort)
    }

    fun sendToggle(lampId: Int): Boolean {
        if (lampId !in LampUiState.LAMP_IDS) return false
        val payload = JSONObject()
            .put("type", "toggle")
            .put("id", lampId)
            .toString()
        return sendRaw(payload)
    }

    fun sendSet(lampId: Int, on: Boolean): Boolean {
        if (lampId !in LampUiState.LAMP_IDS) return false
        val payload = JSONObject()
            .put("type", "set")
            .put("id", lampId)
            .put("on", on)
            .toString()
        return sendRaw(payload)
    }

    fun sendAll(on: Boolean): Boolean {
        val payload = JSONObject()
            .put("type", "all")
            .put("on", on)
            .toString()
        return sendRaw(payload)
    }

    fun close() {
        isStopped = true
        generationCounter.incrementAndGet()
        reconnectJob?.cancel()
        reconnectJob = null
        activeSocket?.close(NORMAL_CLOSURE_CODE, "Client closed")
        activeSocket = null
        _connectionStatus.value = ConnectionStatus.DISCONNECTED
    }

    private fun sendRaw(json: String): Boolean {
        if (_connectionStatus.value != ConnectionStatus.CONNECTED) return false
        return activeSocket?.send(json) == true
    }

    private fun openSocket(host: String, port: Int) {
        val generation = generationCounter.incrementAndGet()
        activeSocket?.cancel()
        activeSocket = null

        _connectionStatus.value = ConnectionStatus.CONNECTING

        val request = try {
            Request.Builder()
                .url("ws://$host:$port")
                .build()
        } catch (_: IllegalArgumentException) {
            _connectionStatus.value = ConnectionStatus.DISCONNECTED
            scheduleReconnect(generation)
            return
        }

        activeSocket = okHttpClient.newWebSocket(
            request,
            object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    if (generation != generationCounter.get()) {
                        webSocket.cancel()
                        return
                    }
                    reconnectJob?.cancel()
                    _connectionStatus.value = ConnectionStatus.CONNECTED
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    if (generation != generationCounter.get()) return
                    parseStateMessage(text)?.let { parsed ->
                        _lampsState.value = parsed
                    }
                }

                override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                    webSocket.close(NORMAL_CLOSURE_CODE, null)
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    handleDisconnect(generation)
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    handleDisconnect(generation)
                }
            },
        )
    }

    private fun handleDisconnect(generation: Long) {
        if (generation != generationCounter.get() || isStopped) return
        activeSocket = null
        _connectionStatus.value = ConnectionStatus.DISCONNECTED
        scheduleReconnect(generation)
    }

    private fun scheduleReconnect(generation: Long) {
        if (isStopped) return
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            delay(RECONNECT_DELAY_MS)
            if (isStopped || generation != generationCounter.get()) return@launch
            val host = targetHost ?: return@launch
            openSocket(host, targetPort)
        }
    }

    companion object {
        const val RECONNECT_DELAY_MS = 2_000L
        private const val NORMAL_CLOSURE_CODE = 1000

        internal fun parseStateMessage(raw: String): Map<Int, Boolean?>? {
            val root = runCatching { JSONObject(raw) }.getOrNull() ?: return null
            if (root.optString("type") != "state") return null
            val lampsObj = root.optJSONObject("lamps") ?: return null

            val result = mutableMapOf<Int, Boolean?>()
            for (id in LampUiState.LAMP_IDS) {
                val value = lampsObj.opt(id.toString())
                result[id] = value as? Boolean
            }
            return if (result.values.any { it != null }) result else null
        }
    }
}
