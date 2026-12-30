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
        val BEZZLE_TRADER_URL = stringPreferencesKey("bezzle_trader_url")
        val MT5_OPTION_URL = stringPreferencesKey("mt5_option_url")
        val MASTER_SYSTEM_URL = stringPreferencesKey("master_system_url")
        val ANDRENE_PAYOUT_ID = stringPreferencesKey("andrene_payout_account_id")
        val BISHMEEZY_PAYOUT_ID = stringPreferencesKey("bishmeezy_payout_account_id")
    }

    val configFlow: Flow<IntegrationConfig> = context.integrationDataStore.data.map { prefs ->
        IntegrationConfig(
            telegramToken = prefs[Keys.TELEGRAM_TOKEN].orEmpty(),
            telegramChatId = prefs[Keys.TELEGRAM_CHAT_ID].orEmpty(),
            priceApiUrl = prefs[Keys.PRICE_API_URL].orEmpty(),
            websocketUrl = prefs[Keys.WEBSOCKET_URL].orEmpty(),
            bezzleTraderUrl = prefs[Keys.BEZZLE_TRADER_URL].orEmpty(),
            mt5OptionUrl = prefs[Keys.MT5_OPTION_URL].orEmpty(),
            masterSystemUrl = prefs[Keys.MASTER_SYSTEM_URL].orEmpty(),
            payoutProvider = "stripe_connect",
            andrenePayoutAccountId = prefs[Keys.ANDRENE_PAYOUT_ID].orEmpty(),
            bishmeezyPayoutAccountId = prefs[Keys.BISHMEEZY_PAYOUT_ID].orEmpty(),
        )
    }

    suspend fun saveConfig(config: IntegrationConfig) {
        context.integrationDataStore.edit { prefs ->
            prefs[Keys.TELEGRAM_TOKEN] = config.telegramToken.trim()
            prefs[Keys.TELEGRAM_CHAT_ID] = config.telegramChatId.trim()
            prefs[Keys.PRICE_API_URL] = config.priceApiUrl.trim()
            prefs[Keys.WEBSOCKET_URL] = config.websocketUrl.trim()
            prefs[Keys.BEZZLE_TRADER_URL] = config.bezzleTraderUrl.trim()
            prefs[Keys.MT5_OPTION_URL] = config.mt5OptionUrl.trim()
            prefs[Keys.MASTER_SYSTEM_URL] = config.masterSystemUrl.trim()
            prefs[Keys.ANDRENE_PAYOUT_ID] = config.andrenePayoutAccountId.trim()
            prefs[Keys.BISHMEEZY_PAYOUT_ID] = config.bishmeezyPayoutAccountId.trim()
        }
    }
}
