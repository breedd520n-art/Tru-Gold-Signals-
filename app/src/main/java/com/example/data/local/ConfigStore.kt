package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.AdSensePrepConfig
import com.example.data.BrokerConnectConfig
import com.example.data.CreatorSettings
import com.example.data.CryptoCoin
import com.example.data.IntegrationConfig
import com.example.data.OrovaGoldVaultState
import com.example.data.OwnerBankPayoutDetails
import com.example.data.PaymentGateway
import com.example.data.PaymentRules
import com.example.data.RewardsAccountState
import com.example.data.Web3EngagementConfig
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
        val PAYOUT_PROVIDER = stringPreferencesKey("payout_provider")
        val CRYPTO_COIN = stringPreferencesKey("selected_crypto_coin")
        val CRYPTO_NETWORK = stringPreferencesKey("selected_crypto_network")
        val ANDRENE_PAYOUT_ID = stringPreferencesKey("andrene_payout_account_id")
        val BISHMEEZY_PAYOUT_ID = stringPreferencesKey("bishmeezy_payout_account_id")

        // Private Creator Dashboard keys
        val CREATOR_PIN_SALT = stringPreferencesKey("creator_pin_salt")
        val CREATOR_PIN_HASH = stringPreferencesKey("creator_pin_hash")
        val WEB3_ENABLED = booleanPreferencesKey("web3_engagement_enabled")
        val WEB3_USER_POOL_PCT = intPreferencesKey("web3_user_pool_percent")
        val WEB3_POOL_URL = stringPreferencesKey("web3_pool_endpoint_url")
        val ADSENSE_ENABLED = booleanPreferencesKey("adsense_prep_enabled")
        val ADSENSE_PUB_ID = stringPreferencesKey("adsense_publisher_id")
        val ADMOB_APP_ID = stringPreferencesKey("admob_app_id")
        val ADSENSE_INCLUDE_SPLIT = booleanPreferencesKey("adsense_include_in_split")

        // MT5 Broker Connect metadata (mt5_password is NEVER stored on disk)
        val MT5_BROKER = stringPreferencesKey("mt5_broker")
        val MT5_LOGIN = stringPreferencesKey("mt5_login")
        val MT5_SERVER = stringPreferencesKey("mt5_server")
        val MT5_EXECUTE_SIGNAL = booleanPreferencesKey("mt5_execute_signal")

        // Credits, Subscription, Traffic Earnings & App Wallet
        val REWARDS_CREDITS = intPreferencesKey("rewards_credits")
        val REWARDS_PLAN = stringPreferencesKey("rewards_subscription_plan")
        val REWARDS_VIEWS = intPreferencesKey("rewards_traffic_views")
        val REWARDS_WITHDRAWALS = intPreferencesKey("rewards_pending_withdrawals")

        // Orova Gold Vault demo preview balances
        val OROVA_GRAMS = doublePreferencesKey("orova_gold_grams")
        val OROVA_CASH_USD = doublePreferencesKey("orova_vault_cash_usd")
        val OROVA_CARD_USD = doublePreferencesKey("orova_card_ready_usd")
        val OROVA_DOMAIN_URL = stringPreferencesKey("orova_domain_url")
        val OROVA_API_BASE_URL = stringPreferencesKey("orova_api_base_url")

        // Andrene 40% Bank Transfer payout details (stored privately on-device only)
        val ANDRENE_BANK_NAME = stringPreferencesKey("andrene_bank_name")
        val ANDRENE_BANK_HOLDER = stringPreferencesKey("andrene_bank_holder")
        val ANDRENE_BANK_ACCOUNT = stringPreferencesKey("andrene_bank_account")
        val ANDRENE_BANK_TYPE = stringPreferencesKey("andrene_bank_type")
        val ANDRENE_BANK_BRANCH = stringPreferencesKey("andrene_bank_branch")
        val ANDRENE_BANK_SWIFT = stringPreferencesKey("andrene_bank_swift")
    }

    val configFlow: Flow<IntegrationConfig> = context.integrationDataStore.data.map { prefs ->
        val rawProvider = prefs[Keys.PAYOUT_PROVIDER].orEmpty()
        val normalizedProvider = PaymentGateway.entries
            .firstOrNull { it.key == rawProvider }?.key
            ?: PaymentGateway.STRIPE.key

        val coin = CryptoCoin.fromSymbol(prefs[Keys.CRYPTO_COIN].orEmpty())
        val rawNetwork = prefs[Keys.CRYPTO_NETWORK].orEmpty()
        val normalizedNetwork = coin.networks
            .firstOrNull { it.equals(rawNetwork, ignoreCase = true) }
            ?: coin.networks.first()

        val web3PoolPct = (prefs[Keys.WEB3_USER_POOL_PCT] ?: 20).coerceIn(0, 50)

        IntegrationConfig(
            telegramToken = prefs[Keys.TELEGRAM_TOKEN].orEmpty(),
            telegramChatId = prefs[Keys.TELEGRAM_CHAT_ID].orEmpty(),
            priceApiUrl = prefs[Keys.PRICE_API_URL].orEmpty(),
            websocketUrl = prefs[Keys.WEBSOCKET_URL].orEmpty(),
            bezzleTraderUrl = prefs[Keys.BEZZLE_TRADER_URL].orEmpty(),
            mt5OptionUrl = prefs[Keys.MT5_OPTION_URL].orEmpty(),
            masterSystemUrl = prefs[Keys.MASTER_SYSTEM_URL].orEmpty(),
            orovaDomainUrl = prefs[Keys.OROVA_DOMAIN_URL].orEmpty(),
            orovaApiBaseUrl = prefs[Keys.OROVA_API_BASE_URL].orEmpty(),
            payoutProvider = normalizedProvider,
            selectedCryptoCoin = coin.symbol,
            selectedCryptoNetwork = normalizedNetwork,
            andrenePayoutAccountId = prefs[Keys.ANDRENE_PAYOUT_ID].orEmpty(),
            bishmeezyPayoutAccountId = prefs[Keys.BISHMEEZY_PAYOUT_ID].orEmpty(),
            paymentRules = PaymentRules(),
            creatorSettings = CreatorSettings(
                pinSalt = prefs[Keys.CREATOR_PIN_SALT].orEmpty(),
                pinHash = prefs[Keys.CREATOR_PIN_HASH].orEmpty(),
                web3 = Web3EngagementConfig(
                    enabled = prefs[Keys.WEB3_ENABLED] ?: true,
                    userPoolPercent = web3PoolPct,
                    poolEndpointUrl = prefs[Keys.WEB3_POOL_URL].orEmpty(),
                ),
                adSense = AdSensePrepConfig(
                    enabled = prefs[Keys.ADSENSE_ENABLED] ?: false,
                    adSensePublisherId = prefs[Keys.ADSENSE_PUB_ID].orEmpty(),
                    adMobAppId = prefs[Keys.ADMOB_APP_ID].orEmpty(),
                    includeInRevenueSplit = prefs[Keys.ADSENSE_INCLUDE_SPLIT] ?: true,
                ),
                andreneBankPayout = OwnerBankPayoutDetails(
                    bankName = prefs[Keys.ANDRENE_BANK_NAME].orEmpty().ifBlank { "CIBC FirstCaribbean" },
                    accountHolder = prefs[Keys.ANDRENE_BANK_HOLDER].orEmpty().ifBlank { "Andrene Brown" },
                    accountNumber = prefs[Keys.ANDRENE_BANK_ACCOUNT].orEmpty(),
                    accountType = prefs[Keys.ANDRENE_BANK_TYPE].orEmpty().ifBlank { "Checking" },
                    branch = prefs[Keys.ANDRENE_BANK_BRANCH].orEmpty().ifBlank { "King Street" },
                    swiftBic = prefs[Keys.ANDRENE_BANK_SWIFT].orEmpty().ifBlank { "FCIBJMKN" },
                ),
            ),
            brokerConnect = BrokerConnectConfig(
                broker = prefs[Keys.MT5_BROKER].orEmpty(),
                mt5Login = prefs[Keys.MT5_LOGIN].orEmpty(),
                server = prefs[Keys.MT5_SERVER].orEmpty(),
                executeSignal = prefs[Keys.MT5_EXECUTE_SIGNAL] ?: true,
            ),
            rewardsAccount = RewardsAccountState(
                credits = prefs[Keys.REWARDS_CREDITS] ?: 100,
                subscriptionPlan = prefs[Keys.REWARDS_PLAN].orEmpty().ifBlank { "FREE" },
                trafficViews = prefs[Keys.REWARDS_VIEWS] ?: 0,
                pendingWithdrawals = prefs[Keys.REWARDS_WITHDRAWALS] ?: 0,
            ),
            orovaGoldVault = OrovaGoldVaultState(
                goldGrams = (prefs[Keys.OROVA_GRAMS] ?: 10.0).coerceAtLeast(0.0),
                vaultCashUsd = (prefs[Keys.OROVA_CASH_USD] ?: 1000.0).coerceAtLeast(0.0),
                cardReadyUsd = (prefs[Keys.OROVA_CARD_USD] ?: 0.0).coerceAtLeast(0.0),
            ),
        )
    }

    suspend fun saveConfig(config: IntegrationConfig) {
        val validCoin = CryptoCoin.fromSymbol(config.selectedCryptoCoin)
        val validNetwork = validCoin.networks
            .firstOrNull { it.equals(config.selectedCryptoNetwork, ignoreCase = true) }
            ?: validCoin.networks.first()
        val creator = config.creatorSettings

        context.integrationDataStore.edit { prefs ->
            prefs[Keys.TELEGRAM_TOKEN] = config.telegramToken.trim()
            prefs[Keys.TELEGRAM_CHAT_ID] = config.telegramChatId.trim()
            prefs[Keys.PRICE_API_URL] = config.priceApiUrl.trim()
            prefs[Keys.WEBSOCKET_URL] = config.websocketUrl.trim()
            prefs[Keys.BEZZLE_TRADER_URL] = config.bezzleTraderUrl.trim()
            prefs[Keys.MT5_OPTION_URL] = config.mt5OptionUrl.trim()
            prefs[Keys.MASTER_SYSTEM_URL] = config.masterSystemUrl.trim()
            prefs[Keys.OROVA_DOMAIN_URL] = config.orovaDomainUrl.trim()
            prefs[Keys.OROVA_API_BASE_URL] = config.orovaApiBaseUrl.trim()
            prefs[Keys.PAYOUT_PROVIDER] = config.payoutProvider
            prefs[Keys.CRYPTO_COIN] = validCoin.symbol
            prefs[Keys.CRYPTO_NETWORK] = validNetwork
            prefs[Keys.ANDRENE_PAYOUT_ID] = config.andrenePayoutAccountId.trim()
            prefs[Keys.BISHMEEZY_PAYOUT_ID] = config.bishmeezyPayoutAccountId.trim()
            prefs[Keys.CREATOR_PIN_SALT] = creator.pinSalt
            prefs[Keys.CREATOR_PIN_HASH] = creator.pinHash
            prefs[Keys.WEB3_ENABLED] = creator.web3.enabled
            prefs[Keys.WEB3_USER_POOL_PCT] = creator.web3.userPoolPercent.coerceIn(0, 50)
            prefs[Keys.WEB3_POOL_URL] = creator.web3.poolEndpointUrl.trim()
            prefs[Keys.ADSENSE_ENABLED] = creator.adSense.enabled
            prefs[Keys.ADSENSE_PUB_ID] = creator.adSense.adSensePublisherId.trim()
            prefs[Keys.ADMOB_APP_ID] = creator.adSense.adMobAppId.trim()
            prefs[Keys.ADSENSE_INCLUDE_SPLIT] = creator.adSense.includeInRevenueSplit
            prefs[Keys.ANDRENE_BANK_NAME] = creator.andreneBankPayout.bankName.trim()
            prefs[Keys.ANDRENE_BANK_HOLDER] = creator.andreneBankPayout.accountHolder.trim()
            prefs[Keys.ANDRENE_BANK_ACCOUNT] = creator.andreneBankPayout.accountNumber.trim()
            prefs[Keys.ANDRENE_BANK_TYPE] = creator.andreneBankPayout.accountType.trim()
            prefs[Keys.ANDRENE_BANK_BRANCH] = creator.andreneBankPayout.branch.trim()
            prefs[Keys.ANDRENE_BANK_SWIFT] = creator.andreneBankPayout.swiftBic.trim()
            prefs[Keys.MT5_BROKER] = config.brokerConnect.broker.trim()
            prefs[Keys.MT5_LOGIN] = config.brokerConnect.mt5Login.trim()
            prefs[Keys.MT5_SERVER] = config.brokerConnect.server.trim()
            prefs[Keys.MT5_EXECUTE_SIGNAL] = config.brokerConnect.executeSignal
            prefs[Keys.REWARDS_CREDITS] = config.rewardsAccount.credits.coerceAtLeast(0)
            prefs[Keys.REWARDS_PLAN] = config.rewardsAccount.subscriptionPlan
            prefs[Keys.REWARDS_VIEWS] = config.rewardsAccount.trafficViews.coerceAtLeast(0)
            prefs[Keys.REWARDS_WITHDRAWALS] = config.rewardsAccount.pendingWithdrawals.coerceAtLeast(0)
            prefs[Keys.OROVA_GRAMS] = config.orovaGoldVault.goldGrams.coerceAtLeast(0.0)
            prefs[Keys.OROVA_CASH_USD] = config.orovaGoldVault.vaultCashUsd.coerceAtLeast(0.0)
            prefs[Keys.OROVA_CARD_USD] = config.orovaGoldVault.cardReadyUsd.coerceAtLeast(0.0)
        }
    }
}
