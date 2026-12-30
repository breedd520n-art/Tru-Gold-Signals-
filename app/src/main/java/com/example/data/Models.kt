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

data class IntegrationConfig(
    val telegramToken: String = "",
    val telegramChatId: String = "",
    val priceApiUrl: String = "",
    val websocketUrl: String = "",
    val bezzleTraderUrl: String = "",
    val mt5OptionUrl: String = "",
    val masterSystemUrl: String = "",
    val payoutProvider: String = "stripe_connect",
    val andrenePayoutAccountId: String = "",
    val bishmeezyPayoutAccountId: String = "",
) {
    val isTelegramConfigured: Boolean
        get() = telegramToken.isNotBlank() && telegramChatId.isNotBlank()
}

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
