package com.example.data.remote

import com.example.data.IntegrationConfig
import com.example.data.TradingSignal
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject

sealed class TelegramDispatchResult {
    data object Success : TelegramDispatchResult()
    data class Error(val message: String) : TelegramDispatchResult()
}

sealed class PriceFetchResult {
    data class Success(val price: Double) : PriceFetchResult()
    data class Error(val message: String) : PriceFetchResult()
}

class IntegrationClient {
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun sendTelegramSignal(
        config: IntegrationConfig,
        signal: TradingSignal,
    ): TelegramDispatchResult = withContext(Dispatchers.IO) {
        val token = config.telegramToken.trim()
        val chatId = config.telegramChatId.trim()
        if (token.isEmpty() || chatId.isEmpty()) {
            return@withContext TelegramDispatchResult.Error(
                "Add your Telegram Bot Token and Chat ID in Integrations first."
            )
        }
        val endpoint = "https://api.telegram.org/bot$token/sendMessage"
        val payload = JSONObject()
            .put("chat_id", chatId)
            .put("text", signal.formatTelegramText())
            .toString()

        val request = Request.Builder()
            .url(endpoint)
            .post(payload.toRequestBody(jsonMediaType))
            .build()

        try {
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    TelegramDispatchResult.Success
                } else {
                    TelegramDispatchResult.Error(
                        "Telegram returned HTTP ${response.code}. Verify token and chat ID."
                    )
                }
            }
        } catch (_: IOException) {
            TelegramDispatchResult.Error("Network error while reaching Telegram API.")
        } catch (_: IllegalArgumentException) {
            TelegramDispatchResult.Error("Invalid Telegram Bot Token format.")
        }
    }

    suspend fun fetchPriceFromApi(url: String): PriceFetchResult = withContext(Dispatchers.IO) {
        val trimmed = url.trim()
        if (!trimmed.startsWith("https://", ignoreCase = true)) {
            return@withContext PriceFetchResult.Error("Price API URL must use https://")
        }
        val request = try {
            Request.Builder().url(trimmed).get().build()
        } catch (_: IllegalArgumentException) {
            return@withContext PriceFetchResult.Error("Malformed Price API URL.")
        }

        try {
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext PriceFetchResult.Error("API responded HTTP ${response.code}")
                }
                val body = response.body?.string().orEmpty()
                val parsed = extractPriceFromPayload(body)
                if (parsed != null && parsed > 0.0) {
                    PriceFetchResult.Success(parsed)
                } else {
                    PriceFetchResult.Error("Could not find a numeric price field in JSON response.")
                }
            }
        } catch (_: IOException) {
            PriceFetchResult.Error("Unable to reach Price API endpoint.")
        }
    }

    fun openPriceWebSocket(
        url: String,
        onPriceTick: (Double) -> Unit,
        onConnectionChanged: (connected: Boolean, message: String) -> Unit,
    ): WebSocket? {
        val trimmed = url.trim()
        if (!trimmed.startsWith("wss://", ignoreCase = true)) {
            onConnectionChanged(false, "WebSocket URL must use wss://")
            return null
        }
        val request = try {
            Request.Builder().url(trimmed).build()
        } catch (_: IllegalArgumentException) {
            onConnectionChanged(false, "Malformed WebSocket URL.")
            return null
        }

        return httpClient.newWebSocket(
            request,
            object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    onConnectionChanged(true, "WebSocket connected")
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    extractPriceFromPayload(text)?.let { price ->
                        if (price > 0.0) onPriceTick(price)
                    }
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    onConnectionChanged(false, "WebSocket disconnected — using demo feed.")
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    onConnectionChanged(false, "WebSocket closed.")
                }
            },
        )
    }

    private fun extractPriceFromPayload(raw: String): Double? {
        val cleaned = raw.trim()
        cleaned.toDoubleOrNull()?.let { return it }
        return try {
            val json = JSONObject(cleaned)
            val candidateKeys = listOf("price", "last", "bid", "ask", "close", "xauusd", "rate", "p")
            for (key in candidateKeys) {
                if (json.has(key)) {
                    val value = json.optDouble(key, Double.NaN)
                    if (!value.isNaN()) return value
                    val strVal = json.optString(key).toDoubleOrNull()
                    if (strVal != null) return strVal
                }
            }
            json.optJSONObject("data")?.let { nested ->
                for (key in candidateKeys) {
                    if (nested.has(key)) {
                        val value = nested.optDouble(key, Double.NaN)
                        if (!value.isNaN()) return value
                    }
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }
}
