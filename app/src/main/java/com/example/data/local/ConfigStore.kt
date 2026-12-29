package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.IntegrationConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.integrationDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tru_gold_integrations"
)

class ConfigStore(private val context: Context) {
    private object Keys {
        val TELEGRAM_TOKEN = stringPreferencesKey("telegram_token")
        val TELEGRAM_CHAT_ID = stringPreferencesKey("telegram_chat_id")
        val PRICE_API_URL = stringPreferencesKey("price_api_url")
        val WEBSOCKET_URL = stringPreferencesKey("websocket_url")
    }

    val configFlow: Flow<IntegrationConfig> = context.integrationDataStore.data.map { prefs ->
        IntegrationConfig(
            telegramToken = prefs[Keys.TELEGRAM_TOKEN].orEmpty(),
            telegramChatId = prefs[Keys.TELEGRAM_CHAT_ID].orEmpty(),
            priceApiUrl = prefs[Keys.PRICE_API_URL].orEmpty(),
            websocketUrl = prefs[Keys.WEBSOCKET_URL].orEmpty(),
        )
    }

    suspend fun saveConfig(config: IntegrationConfig) {
        context.integrationDataStore.edit { prefs ->
            prefs[Keys.TELEGRAM_TOKEN] = config.telegramToken.trim()
            prefs[Keys.TELEGRAM_CHAT_ID] = config.telegramChatId.trim()
            prefs[Keys.PRICE_API_URL] = config.priceApiUrl.trim()
            prefs[Keys.WEBSOCKET_URL] = config.websocketUrl.trim()
        }
    }
}
