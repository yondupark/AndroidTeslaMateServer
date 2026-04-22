package com.easymate.data.remote.streaming

import android.util.Log
import com.easymate.data.local.TokenManager
import okhttp3.*
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Tesla Streaming API client using OkHttp WebSocket.
 * Direct port of TeslaMate's TeslaApi.Stream module.
 *
 * The streaming API provides real-time vehicle data updates via WebSocket,
 * sending data every ~250ms when the vehicle is driving.
 *
 * Columns received: speed, odometer, soc, elevation, est_heading,
 *                   est_lat, est_lng, power, shift_state, range, est_range, heading
 */
class TeslaStreamingClient(
    private val tokenManager: TokenManager,
    private val listener: StreamListener
) {
    companion object {
        private const val TAG = "TeslaStreaming"
        private const val WSS_URL = "wss://streaming.vn.teslamotors.com/streaming/"

        // Columns matching TeslaMate's @columns
        private val COLUMNS = listOf(
            "speed", "odometer", "soc", "elevation", "est_heading",
            "est_lat", "est_lng", "power", "shift_state", "range",
            "est_range", "heading"
        )
    }

    /**
     * Data class for parsed streaming data.
     * Mirrors TeslaMate's TeslaApi.Stream.Data struct.
     */
    data class StreamData(
        val time: Long?,
        val speed: Int?,
        val odometer: Double?,
        val soc: Int?,
        val elevation: Int?,
        val estHeading: Int?,
        val estLat: Double?,
        val estLng: Double?,
        val power: Int?,
        val shiftState: String?,
        val range: Int?,
        val estRange: Int?,
        val heading: Int?
    )

    /**
     * Listener interface for streaming events.
     */
    interface StreamListener {
        fun onStreamData(data: StreamData)
        fun onStreamError(error: String)
        fun onStreamDisconnected(reason: String)
        fun onStreamConnected()
    }

    private var webSocket: WebSocket? = null
    private var vehicleId: String? = null
    private var disconnects = 0
    private var timeouts = 0

    private val client = OkHttpClient.Builder()
        .readTimeout(30, TimeUnit.SECONDS)
        .connectTimeout(15, TimeUnit.SECONDS)
        .pingInterval(10, TimeUnit.SECONDS)
        .build()

    /**
     * Connect to the streaming API for a specific vehicle.
     * Mirrors TeslaMate's Stream.start_link/1
     */
    fun connect(vehicleIdOrVin: String) {
        this.vehicleId = vehicleIdOrVin
        disconnects = 0
        timeouts = 0

        val request = Request.Builder()
            .url(WSS_URL)
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.i(TAG, "WebSocket connection established")
                listener.onStreamConnected()
                subscribe(webSocket)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleMessage(text)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closing: $code / $reason")
                webSocket.close(1000, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.i(TAG, "WebSocket closed: $code / $reason")
                listener.onStreamDisconnected("Closed: $reason")
                handleReconnect()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "WebSocket failure: ${t.message}")
                listener.onStreamError(t.message ?: "Unknown WebSocket error")
                handleReconnect()
            }
        })
    }

    /**
     * Send subscribe message to the streaming API.
     * Mirrors TeslaMate's handle_info(:subscribe, ...) function.
     */
    private fun subscribe(ws: WebSocket) {
        val token = tokenManager.getAccessToken() ?: run {
            Log.e(TAG, "No access token available for streaming")
            return
        }

        val vid = vehicleId ?: return

        val subscribeMsg = JSONObject().apply {
            put("msg_type", "data:subscribe_oauth")
            put("token", token)
            put("value", COLUMNS.joinToString(","))
            put("tag", vid)
        }

        ws.send(subscribeMsg.toString())
        Log.d(TAG, "Subscribed to vehicle $vid")
    }

    /**
     * Parse incoming WebSocket messages.
     * Mirrors TeslaMate's handle_frame/2 function.
     */
    private fun handleMessage(text: String) {
        try {
            val json = JSONObject(text)
            val msgType = json.optString("msg_type")
            val tag = json.optString("tag")

            when (msgType) {
                "control:hello" -> {
                    val timeout = json.optInt("connection_timeout")
                    Log.d(TAG, "control:hello – timeout: $timeout")
                }

                "data:update" -> {
                    val value = json.optString("value")
                    if (value.isNotEmpty()) {
                        val data = parseStreamData(value)
                        if (data != null) {
                            listener.onStreamData(data)
                            timeouts = 0
                            disconnects = 0
                        }
                    }
                }

                "data:error" -> {
                    val errorType = json.optString("error_type")
                    val errorValue = json.optString("value")

                    when (errorType) {
                        "vehicle_disconnected" -> {
                            disconnects++
                            Log.d(TAG, "Vehicle disconnected (count: $disconnects)")

                            if (disconnects % 10 == 0 && disconnects > 0) {
                                Log.w(TAG, "Too many disconnects from streaming API")
                                listener.onStreamError("Too many disconnects")
                            } else {
                                // Reconnect with exponential backoff
                                val delayMs = expBackoffMs(disconnects, maxSeconds = 30)
                                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                    webSocket?.let { subscribe(it) }
                                }, delayMs)
                            }
                        }

                        "vehicle_error" -> {
                            Log.w(TAG, "Vehicle error: $errorValue")
                            if (errorValue == "Vehicle is offline") {
                                listener.onStreamDisconnected("Vehicle offline")
                            }
                        }

                        "client_error" -> {
                            Log.w(TAG, "Client error: $errorValue")
                            if (errorValue.contains("Can't validate token")) {
                                listener.onStreamError("Tokens expired")
                            }
                        }

                        else -> {
                            Log.e(TAG, "Stream error [$errorType]: $errorValue")
                        }
                    }
                }

                else -> {
                    Log.d(TAG, "Unknown message type: $msgType")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse stream message: ${e.message}")
        }
    }

    /**
     * Parse CSV data from the streaming API into a StreamData object.
     * Format: time,speed,odometer,soc,elevation,est_heading,est_lat,est_lng,power,shift_state,range,est_range,heading
     */
    private fun parseStreamData(csv: String): StreamData? {
        val parts = csv.split(",")
        if (parts.size < 13) {
            Log.w(TAG, "Incomplete stream data: ${parts.size} fields")
            return null
        }

        return try {
            StreamData(
                time = parts[0].toLongOrNull(),
                speed = parts[1].toIntOrNull(),
                odometer = parts[2].toDoubleOrNull(),
                soc = parts[3].toIntOrNull(),
                elevation = parts[4].toIntOrNull(),
                estHeading = parts[5].toIntOrNull(),
                estLat = parts[6].toDoubleOrNull(),
                estLng = parts[7].toDoubleOrNull(),
                power = parts[8].toIntOrNull(),
                shiftState = parts[9].ifEmpty { null },
                range = parts[10].toIntOrNull(),
                estRange = parts[11].toIntOrNull(),
                heading = parts[12].toIntOrNull()
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse stream data: ${e.message}")
            null
        }
    }

    /**
     * Handle reconnection with exponential backoff.
     * Mirrors TeslaMate's handle_disconnect logic.
     */
    private fun handleReconnect() {
        val vid = vehicleId ?: return
        val delayMs = expBackoffMs(disconnects, maxSeconds = 30)
        disconnects++

        Log.i(TAG, "Reconnecting in ${delayMs}ms (attempt: $disconnects)...")
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            connect(vid)
        }, delayMs)
    }

    /**
     * Exponential backoff calculation.
     * Mirrors TeslaMate's exp_backoff_ms/2
     */
    private fun expBackoffMs(
        n: Int,
        base: Double = 2.0,
        minSeconds: Int = 0,
        maxSeconds: Int = 30
    ): Long {
        val seconds = Math.pow(base, n.toDouble())
            .coerceIn(minSeconds.toDouble(), maxSeconds.toDouble())
        return (seconds * 1000).toLong()
    }

    /**
     * Disconnect from the streaming API.
     * Mirrors TeslaMate's Stream.disconnect/1
     */
    fun disconnect() {
        val vid = vehicleId
        if (vid != null) {
            val unsubMsg = JSONObject().apply {
                put("msg_type", "data:unsubscribe")
                put("tag", vid)
            }
            webSocket?.send(unsubMsg.toString())
        }
        webSocket?.close(1000, "Client disconnect")
        webSocket = null
        vehicleId = null
        Log.i(TAG, "Disconnected from streaming API")
    }

    /**
     * Check if currently connected.
     */
    fun isConnected(): Boolean = webSocket != null
}
