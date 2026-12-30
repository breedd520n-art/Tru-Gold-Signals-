package com.example.data

import java.util.Locale
import kotlin.math.abs

enum class SignalDirection(val label: String, val symbol: String) {
    BUY("BUY", "▲"),
    SELL("SELL", "▼"),
    HOLD("HOLD", "•"),
}

enum class SignalStatus(val label: String) {
    ACTIVE("ACTIVE"),
    TP_HIT("TP HIT"),
    SL_HIT("SL HIT"),
    PENDING("PENDING"),
}

enum class Timeframe(val label: String) {
    M1("1m"),
    M5("5m"),
    M15("15m"),
    H1("1H"),
    H4("4H"),
    D1("1D"),
}

enum class FeedMode(val label: String) {
    SIMULATED("GO LIVE"),
    REST_API("LIVE API"),
    WEBSOCKET("LIVE WS"),
}

enum class SignalFilter(val label: String) {
    ALL("ALL"),
    BUY("BUY"),
    SELL("SELL"),
    ACTIVE("ACTIVE"),
}

enum class IndicatorBias {
    BULLISH,
    BEARISH,
    NEUTRAL,
}

data class CandlePoint(
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val label: String,
    val isBreakout: Boolean = false,
)

data class TickerQuote(
    val symbol: String,
    val name: String,
    val priceDisplay: String,
    val changePercent: Double,
    val sparkline: List<Float>,
    val category: String = "FX / METALS",
)

data class TradingSignal(
    val id: String,
    val pair: String = "XAU/USD",
    val direction: SignalDirection,
    val entryPrice: Double,
    val takeProfit: Double,
    val stopLoss: Double,
    val changePercent: Double = 0.0,
    val confidence: Int,
    val timeframe: Timeframe = Timeframe.M15,
    val session: String = "London / NY",
    val title: String = "BezzlePulse Setup",
    val notes: String = "Momentum and volume confirming structure.",
    val status: SignalStatus = SignalStatus.ACTIVE,
    val timestampLabel: String = "Just now",
    val isCustom: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    val rewardPoints: Double get() = abs(takeProfit - entryPrice)
    val riskPoints: Double get() = abs(entryPrice - stopLoss).coerceAtLeast(0.0001)
    val riskRewardRatio: Double get() = rewardPoints / riskPoints

    val formattedEntry: String
        get() = when {
            pair.contains("EUR") || pair.contains("GBP") -> String.format(Locale.US, "%.4f", entryPrice)
            pair.contains("BTC") -> String.format(Locale.US, "%,.0f", entryPrice)
            else -> formatPrice(entryPrice)
        }

    fun formatTelegramText(): String {
        val arrow = when (direction) {
            SignalDirection.BUY -> "▲"
            SignalDirection.SELL -> "▼"
            SignalDirection.HOLD -> "•"
        }
        return buildString {
            appendLine("$arrow ${direction.label} $pair (${timeframe.label})")
            appendLine("BezzlePulse • $title")
            appendLine("Entry: ${formatPrice(entryPrice)}")
            appendLine("Target (TP): ${formatPrice(takeProfit)}")
            appendLine("Stop Loss (SL): ${formatPrice(stopLoss)}")
            appendLine("R:R: 1:${String.format(Locale.US, "%.1f", riskRewardRatio)}")
            appendLine("Confidence: $confidence%")
            if (notes.isNotBlank()) appendLine("Note: $notes")
        }.trim()
    }
}

data class LiveAlert(
    val id: String,
    val direction: SignalDirection,
    val title: String,
    val pair: String,
    val ageLabel: String,
    val confidence: Int,
    val detail: String,
)

data class IndicatorReading(
    val name: String,
    val shortValue: String,
    val detail: String,
    val bias: IndicatorBias,
    val strength: Float,
    val sparkline: List<Float> = emptyList(),
)

data class TimeframeConfluence(
    val timeframe: Timeframe,
    val bias: IndicatorBias,
    val score: Int,
    val trendLabel: String,
)

data class PivotLevel(
    val code: String,
    val label: String,
    val price: Double,
    val isResistance: Boolean,
    val isPivot: Boolean = false,
)

data class PricePoint(
    val price: Double,
    val label: String,
)

data class MonthlyReturn(
    val month: String,
    val percent: Double,
)

data class PerformanceStats(
    val winRatePercent: Double,
    val avgReturnPercent: Double,
    val signalsToday: Int,
    val activeTrades: Int,
    val riskPerTradePercent: Double,
    val rewardRatioText: String,
    val maxDrawdownPercent: Double,
    val profitFactor: Double,
    val totalTrades: Int,
    val winningTrades: Int,
    val avgPips: Int,
)

enum class PaymentGateway(val key: String, val label: String) {
    STRIPE("stripe", "Stripe"),
    PAYPAL("paypal", "PayPal"),
    WIPAY("wipay", "WiPay"),
    LYNK("lynk", "Lynk"),
    BANK_TRANSFER("bank_transfer", "Bank Transfer"),
}

enum class CryptoCoin(
    val symbol: String,
    val displayName: String,
    val networks: List<String>,
    val note: String = "",
) {
    BTC("BTC", "Bitcoin", listOf("bitcoin")),
    USDT("USDT", "Tether", listOf("TRC20", "ERC20", "BEP20", "SOL")),
    TRX("TRX", "Tron", listOf("TRON"), note = "TRC20 network"),
    ETH("ETH", "Ethereum", listOf("ERC20")),
    SOL("SOL", "Solana", listOf("solana")),
    BNB("BNB", "BNB", listOf("BEP20"));

    companion object {
        fun fromSymbol(raw: String): CryptoCoin =
            entries.firstOrNull { it.symbol.equals(raw, ignoreCase = true) } ?: USDT
    }
}

data class PricingPolicy(
    val reasonable: Boolean = true,
    val expensive: Boolean = false,
    val credits: String = "low_price",
    val dataUsage: String = "small_fee_per_use",
)

// Public business registration details only; sensitive IDs (TRN, NIS#) are intentionally excluded.
data class BusinessRegistration(
    val businessName: String = "BEZZLE BEZZLE ENT.",
    val registrationNumber: String = "15945/2026",
    val proprietor: String = "Joel Samuel Oakley",
    val businessActivity: String = "Production, Endorsement, Entertainment & Online Sale of General Merchandise",
    val natureCodes: String = "52512 (Retail Sale via Internet) • 92499 (Other Recreational Activities)",
    val principalAddress: String = "Spring Pass, Spring Pass District, Yallahs P.O., Saint Thomas",
    val registeredDate: String = "October 23, 2026",
    val datedDate: String = "October 27, 2026",
    val expiresDate: String = "October 24, 2029",
    val authority: String = "Companies Office of Jamaica",
    val actName: String = "Registration of Business Names Act",
    val complianceStatus: String = "NHT Applied • HEART Applied",
    val verifyUrl: String = "https://www.orcjamaica.com",
)

data class PaymentRules(
    val everybodyGetPaid: Boolean = true,
    val neverStopPeopleMoney: Boolean = true,
    val neverDisappointPeople: Boolean = true,
    val gateways: List<PaymentGateway> = PaymentGateway.entries,
    val coins: List<CryptoCoin> = CryptoCoin.entries,
    val payoutMode: String = "automatic",
)

// Private creator/admin settings — only displayed inside the PIN-locked Creator Dashboard.
data class Web3EngagementConfig(
    val enabled: Boolean = true,
    val userPoolPercent: Int = 20,
    val poolEndpointUrl: String = "",
    val rewardWeightsNote: String = "Signals read • Session time • Referrals",
)

data class AdSensePrepConfig(
    val enabled: Boolean = false,
    val adSensePublisherId: String = "",
    val adMobAppId: String = "",
    val includeInRevenueSplit: Boolean = true,
)

data class OwnerBankPayoutDetails(
    val bankName: String = "CIBC FirstCaribbean",
    val accountHolder: String = "Andrene Brown",
    val accountNumber: String = "",
    val accountType: String = "Checking",
    val branch: String = "King Street",
    val swiftBic: String = "FCIBJMKN",
) {
    val isConfigured: Boolean
        get() = bankName.isNotBlank() && accountNumber.isNotBlank()

    val maskedAccountNumber: String
        get() {
            val num = accountNumber.trim()
            return if (num.length > 4) {
                "•".repeat(num.length - 4) + num.takeLast(4)
            } else {
                num
            }
        }
}

data class CreatorSettings(
    val pinSalt: String = "",
    val pinHash: String = "",
    val web3: Web3EngagementConfig = Web3EngagementConfig(),
    val adSense: AdSensePrepConfig = AdSensePrepConfig(),
    val andreneBankPayout: OwnerBankPayoutDetails = OwnerBankPayoutDetails(),
) {
    val isPinConfigured: Boolean get() = pinSalt.isNotBlank() && pinHash.isNotBlank()
}

data class RevenueSplitBreakdown(
    val grossRevenue: Double,
    val userPoolPercent: Int = 20,
    val andreneOwnerPercent: Int = 40,
    val bishmeezyOwnerPercent: Int = 60,
) {
    val safeGross: Double get() = grossRevenue.coerceAtLeast(0.0)
    val safeUserPoolPct: Int get() = userPoolPercent.coerceIn(0, 50)
    val ownersPoolPercent: Int get() = 100 - safeUserPoolPct
    val userPoolAmount: Double get() = safeGross * (safeUserPoolPct / 100.0)
    val ownersPoolAmount: Double get() = safeGross * (ownersPoolPercent / 100.0)
    val andreneAmount: Double get() = ownersPoolAmount * (andreneOwnerPercent / 100.0)
    val bishmeezyAmount: Double get() = ownersPoolAmount * (bishmeezyOwnerPercent / 100.0)
}

// Non-sensitive MT5 broker metadata only; mt5_password is kept strictly in memory for the session.
data class BrokerConnectConfig(
    val type: String = "MT5",
    val userOwnAccount: Boolean = true,
    val broker: String = "",
    val mt5Login: String = "",
    val server: String = "",
    val executeSignal: Boolean = true,
    val moneyStaysWithTrader: Boolean = true,
) {
    val isMetadataComplete: Boolean
        get() = broker.isNotBlank() && mt5Login.isNotBlank() && server.isNotBlank()
}

data class RewardsAccountState(
    val credits: Int = 100,
    val subscriptionPlan: String = "FREE",
    val trafficViews: Int = 0,
    val referralCode: String = "BISHMEEZY",
    val pendingWithdrawals: Int = 0,
) {
    val trafficEarned: Double get() = trafficViews * 0.001
    val appEarningsWallet: Double get() = trafficEarned
}

data class QuickSignalSnapshot(
    val pair: String,
    val direction: SignalDirection,
    val entryPrice: Double,
    val takeProfit: Double,
    val stopLoss: Double,
    val createdLabel: String,
)

data class MarketAnalysisReadout(
    val trendLabel: String,
    val isBullish: Boolean,
    val confidencePercent: Int,
    val summary: String,
)

data class TopTraderEntry(
    val rank: Int,
    val name: String,
    val profitDisplay: String,
    val badge: String,
)

val sampleTopTraders = listOf(
    TopTraderEntry(1, "Bishmeezy", "+$12,450", "TOP"),
    TopTraderEntry(2, "Andrene", "+$8,920", "PRO"),
    TopTraderEntry(3, "TraderKing", "+$5,310", "VIP"),
)

data class OrovaGoldVaultState(
    val goldGrams: Double = 10.0,
    val goldPricePerOz: Double = 2650.0,
    val vaultCashUsd: Double = 1000.0,
    val cardReadyUsd: Double = 0.0,
) {
    val pricePerGramUsd: Double get() = goldPricePerOz / TROY_OZ_GRAMS
    val goldValueUsd: Double get() = goldGrams * pricePerGramUsd

    companion object {
        const val TROY_OZ_GRAMS = 31.1035
        const val GOLD_API_XAU_URL = "https://api.gold-api.com/price/XAU"
    }
}

data class IntegrationConfig(
    val telegramToken: String = "",
    val telegramChatId: String = "",
    val priceApiUrl: String = "",
    val websocketUrl: String = "",
    val bezzleTraderUrl: String = "",
    val mt5OptionUrl: String = "",
    val masterSystemUrl: String = "",
    val orovaDomainUrl: String = "",
    val orovaApiBaseUrl: String = "",
    val payoutProvider: String = PaymentGateway.STRIPE.key,
    val selectedCryptoCoin: String = CryptoCoin.USDT.symbol,
    val selectedCryptoNetwork: String = "TRC20",
    val andrenePayoutAccountId: String = "",
    val bishmeezyPayoutAccountId: String = "",
    val paymentRules: PaymentRules = PaymentRules(),
    val pricingPolicy: PricingPolicy = PricingPolicy(),
    val creatorSettings: CreatorSettings = CreatorSettings(),
    val brokerConnect: BrokerConnectConfig = BrokerConnectConfig(),
    val rewardsAccount: RewardsAccountState = RewardsAccountState(),
    val orovaGoldVault: OrovaGoldVaultState = OrovaGoldVaultState(),
) {
    val activeGateway: PaymentGateway
        get() = PaymentGateway.entries.firstOrNull { it.key == payoutProvider } ?: PaymentGateway.STRIPE

    val activeCryptoCoin: CryptoCoin
        get() = CryptoCoin.fromSymbol(selectedCryptoCoin)

    val activeCryptoNetwork: String
        get() = activeCryptoCoin.networks.firstOrNull { it.equals(selectedCryptoNetwork, ignoreCase = true) }
            ?: activeCryptoCoin.networks.first()

    val isTelegramConfigured: Boolean
        get() = telegramToken.isNotBlank() && telegramChatId.isNotBlank()
}

// Private admin/backend split configuration — not displayed in user-facing screens.
data class PayoutSplit(
    val totalAmount: Double,
    val andrenePercent: Int = 40,
    val bishmeezyPercent: Int = 60,
) {
    val andreneAmount: Double get() = totalAmount * (andrenePercent / 100.0)
    val bishmeezyAmount: Double get() = totalAmount * (bishmeezyPercent / 100.0)
}

data class DispatchLog(
    val id: Long = 0,
    val signalPair: String,
    val direction: String,
    val entryPrice: Double,
    val channel: String,
    val status: String,
    val detail: String,
    val timestampMillis: Long,
)

fun formatPrice(value: Double): String =
    String.format(Locale.US, "%,.2f", value)

fun formatSignedPercent(value: Double): String {
    val sign = if (value >= 0) "+" else ""
    return "$sign${String.format(Locale.US, "%.2f", value)}%"
}
