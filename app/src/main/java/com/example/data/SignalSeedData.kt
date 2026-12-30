package com.example.data

object SignalSeedData {
    const val BASE_PRICE = 2385.47
    const val BASE_DELTA = 30.36
    const val BASE_CHANGE_PERCENT = 1.29
    const val BASE_SCORE = 93
    const val CREDIT_NAME = "Andrene Ms Brouwney Brown"

    val topTickers: List<TickerQuote> = listOf(
        TickerQuote("XAU/USD", "Gold Spot", "2,385.47", 1.29, listOf(0.2f, 0.35f, 0.3f, 0.55f, 0.5f, 0.72f, 0.85f, 0.94f), "METALS"),
        TickerQuote("EUR/USD", "Euro / Dollar", "1.0842", 0.32, listOf(0.3f, 0.4f, 0.38f, 0.48f, 0.52f, 0.56f, 0.62f, 0.66f), "FOREX"),
        TickerQuote("BTC/USD", "Bitcoin", "67,842", 2.18, listOf(0.18f, 0.32f, 0.42f, 0.38f, 0.61f, 0.74f, 0.82f, 0.95f), "CRYPTO"),
        TickerQuote("US30", "Dow Jones", "39,412", -0.14, listOf(0.75f, 0.68f, 0.72f, 0.62f, 0.58f, 0.61f, 0.54f, 0.48f), "INDICES"),
    )

    val topMovers: List<TickerQuote> = listOf(
        TickerQuote("XAU/USD", "Gold Spot", "2,385.47", 1.29, listOf(0.25f, 0.32f, 0.28f, 0.5f, 0.62f, 0.78f, 0.92f), "METALS"),
        TickerQuote("XAG/USD", "Silver Spot", "29.84", 0.97, listOf(0.28f, 0.35f, 0.44f, 0.4f, 0.58f, 0.7f, 0.76f), "METALS"),
        TickerQuote("BTC/USD", "Bitcoin", "67,842", 2.18, listOf(0.2f, 0.4f, 0.35f, 0.62f, 0.7f, 0.85f, 0.96f), "CRYPTO"),
        TickerQuote("USOIL", "WTI Crude", "78.14", -0.62, listOf(0.78f, 0.65f, 0.72f, 0.55f, 0.48f, 0.42f, 0.34f), "ENERGY"),
        TickerQuote("GBP/JPY", "Pound / Yen", "189.42", 0.08, listOf(0.45f, 0.5f, 0.46f, 0.52f, 0.49f, 0.55f, 0.58f), "FOREX"),
        TickerQuote("EUR/USD", "Euro / Dollar", "1.0842", 0.32, listOf(0.32f, 0.38f, 0.42f, 0.48f, 0.55f, 0.6f, 0.68f), "FOREX"),
    )

    val defaultSignals: List<TradingSignal> = listOf(
        TradingSignal(
            id = "sig_xau",
            pair = "XAU/USD",
            direction = SignalDirection.BUY,
            entryPrice = 2385.47,
            takeProfit = 2412.00,
            stopLoss = 2376.00,
            changePercent = 1.29,
            confidence = 93,
            timeframe = Timeframe.M15,
            session = "London Breakout",
            title = "BezzlePulse Buy Signal",
            notes = "Gold consolidation breakout above 2,380. Momentum and volume confirming bullish continuation.",
            status = SignalStatus.ACTIVE,
            timestampLabel = "2m ago",
            createdAtMillis = 1798566700000L,
        ),
        TradingSignal(
            id = "sig_eur",
            pair = "EUR/USD",
            direction = SignalDirection.BUY,
            entryPrice = 1.0842,
            takeProfit = 1.0910,
            stopLoss = 1.0808,
            changePercent = 0.32,
            confidence = 81,
            timeframe = Timeframe.H1,
            session = "London Session",
            title = "Demand Zone Bounce",
            notes = "Dollar softness lifting EUR/USD cleanly above intraday EMA20.",
            status = SignalStatus.ACTIVE,
            timestampLabel = "12m ago",
            createdAtMillis = 1798566100000L,
        ),
        TradingSignal(
            id = "sig_btc",
            pair = "BTC/USD",
            direction = SignalDirection.SELL,
            entryPrice = 67842.0,
            takeProfit = 66400.0,
            stopLoss = 68480.0,
            changePercent = -0.87,
            confidence = 76,
            timeframe = Timeframe.M15,
            session = "NY Resistance",
            title = "Supply Rejection",
            notes = "Short-term mean reversion watch near 68k overhead liquidity cluster.",
            status = SignalStatus.PENDING,
            timestampLabel = "28m ago",
            createdAtMillis = 1798565200000L,
        ),
        TradingSignal(
            id = "sig_gbpjpy",
            pair = "GBP/JPY",
            direction = SignalDirection.HOLD,
            entryPrice = 189.42,
            takeProfit = 190.20,
            stopLoss = 188.90,
            changePercent = 0.08,
            confidence = 62,
            timeframe = Timeframe.H4,
            session = "Range Equilibrium",
            title = "Consolidation Range",
            notes = "Awaiting decisive candle close outside 189.20–189.80 band.",
            status = SignalStatus.PENDING,
            timestampLabel = "41m ago",
            createdAtMillis = 1798564300000L,
        ),
    )

    val liveAlerts: List<LiveAlert> = listOf(
        LiveAlert("al_1", SignalDirection.BUY, "BezzlePulse Buy Breakout", "XAU/USD", "2m ago", 94, "Entry 2,381.20 • Target 2,412.00 • Momentum bullish"),
        LiveAlert("al_2", SignalDirection.BUY, "London Session Continuation", "EUR/USD", "12m ago", 81, "Higher lows holding above 1.0830 support"),
        LiveAlert("al_3", SignalDirection.SELL, "Upper Liquidity Test", "BTC/USD", "28m ago", 76, "Divergence spotted on 15m RSI near 68,000"),
        LiveAlert("al_4", SignalDirection.HOLD, "Tight Range Alert", "GBP/JPY", "41m ago", 62, "Volatility compression ahead of NY open"),
    )

    val performanceStats = PerformanceStats(
        winRatePercent = 78.6,
        avgReturnPercent = 2.34,
        signalsToday = 12,
        activeTrades = 3,
        riskPerTradePercent = 1.0,
        rewardRatioText = "1:2.5",
        maxDrawdownPercent = 4.2,
        profitFactor = 2.84,
        totalTrades = 146,
        winningTrades = 115,
        avgPips = 112,
    )

    val pulseIndexSeries: List<Float> = listOf(
        0.18f, 0.24f, 0.22f, 0.34f, 0.30f, 0.45f, 0.39f, 0.56f, 0.49f, 0.62f,
        0.58f, 0.68f, 0.75f, 0.66f, 0.79f, 0.88f, 0.84f, 0.93f,
    )

    val activeTradesBars: List<Float> = listOf(
        0.22f, 0.35f, 0.28f, 0.42f, 0.36f, 0.52f, 0.48f, 0.66f, 0.58f, 0.76f, 0.84f, 0.96f,
    )

    val rsiSparkline: List<Float> = listOf(0.32f, 0.45f, 0.4f, 0.58f, 0.5f, 0.72f, 0.64f, 0.8f, 0.76f, 0.68f)
    val macdSparkline: List<Float> = listOf(0.25f, 0.38f, 0.48f, 0.42f, 0.55f, 0.74f, 0.66f, 0.85f, 0.78f, 0.88f)
    val volumeSparkline: List<Float> = listOf(0.45f, 0.3f, 0.62f, 0.4f, 0.55f, 0.35f, 0.82f, 0.52f, 0.7f, 0.62f)

    val equityCurve: List<Double> = listOf(
        10000.0, 10240.0, 10180.0, 10520.0, 10790.0,
        10690.0, 11110.0, 11480.0, 11390.0, 11840.0,
        12120.0, 12050.0, 12580.0, 12910.0, 13260.0,
        13140.0, 13690.0, 14120.0, 14480.0, 14920.0,
    )

    val monthlyReturns: List<MonthlyReturn> = listOf(
        MonthlyReturn("JUL", 6.4),
        MonthlyReturn("AUG", 4.8),
        MonthlyReturn("SEP", -1.9),
        MonthlyReturn("OCT", 9.2),
        MonthlyReturn("NOV", 7.6),
        MonthlyReturn("DEC", 11.4),
    )

    val pivotLevels: List<PivotLevel> = listOf(
        PivotLevel("R2", "Major Target", 2412.00, isResistance = true),
        PivotLevel("R1", "Intraday Resistance", 2396.50, isResistance = true),
        PivotLevel("PP", "Entry Zone Pivot", 2381.20, isResistance = false, isPivot = true),
        PivotLevel("S1", "Intraday Support", 2372.40, isResistance = false),
        PivotLevel("S2", "Major Demand", 2358.80, isResistance = false),
    )

    val timeframeConfluence: List<TimeframeConfluence> = listOf(
        TimeframeConfluence(Timeframe.M1, IndicatorBias.BULLISH, 81, "MOMENTUM"),
        TimeframeConfluence(Timeframe.M5, IndicatorBias.BULLISH, 87, "UPTREND"),
        TimeframeConfluence(Timeframe.M15, IndicatorBias.BULLISH, 94, "STRONG BUY"),
        TimeframeConfluence(Timeframe.H1, IndicatorBias.BULLISH, 89, "BULLISH"),
        TimeframeConfluence(Timeframe.H4, IndicatorBias.BULLISH, 84, "ABOVE EMA"),
        TimeframeConfluence(Timeframe.D1, IndicatorBias.NEUTRAL, 68, "CONSOL."),
    )

    fun candlesForTimeframe(tf: Timeframe): List<CandlePoint> {
        val base = when (tf) {
            Timeframe.M1 -> 2380.2
            Timeframe.M5 -> 2374.0
            Timeframe.M15 -> 2356.0
            Timeframe.H1 -> 2348.0
            Timeframe.H4 -> 2335.0
            Timeframe.D1 -> 2310.0
        }
        val scale = when (tf) {
            Timeframe.M1 -> 0.18
            Timeframe.M5 -> 0.42
            Timeframe.M15 -> 1.0
            Timeframe.H1 -> 1.35
            Timeframe.H4 -> 1.85
            Timeframe.D1 -> 2.65
        }
        val pattern = listOf(
            Triple(0.0, 2.1, -1.8), Triple(1.8, 0.4, 2.5), Triple(0.5, 4.2, -1.0),
            Triple(4.0, 1.8, 3.2), Triple(2.0, 6.2, -1.2), Triple(5.8, 3.5, 2.8),
            Triple(3.8, 7.6, -1.5), Triple(7.2, 5.4, 3.0), Triple(5.5, 9.8, -1.6),
            Triple(9.4, 12.2, -1.1), Triple(11.8, 10.4, 2.6), Triple(10.6, 13.8, -1.4),
            Triple(13.4, 16.0, -1.2), Triple(15.6, 14.2, 2.4), Triple(14.6, 17.9, -1.0),
            Triple(17.5, 19.6, -1.5), Triple(19.2, 18.0, 2.1), Triple(18.2, 22.8, -1.2),
            Triple(22.4, 25.6, -1.0), Triple(25.1, 24.0, 2.2), Triple(24.3, 27.6, -1.1),
            Triple(27.2, 29.5, -1.4), Triple(29.0, 26.8, 2.6), Triple(27.2, 28.72, -1.3),
        )
        val times = listOf(
            "09:30", "", "", "10:00", "", "", "10:30", "", "", "11:00", "", "",
            "11:30", "", "", "12:00", "", "", "12:30", "", "", "", "", "13:00",
        )
        return pattern.mapIndexed { idx, (o, c, wickBias) ->
            val open = base + o * scale
            val close = base + c * scale
            val hi = maxOf(open, close) + (2.6 + (idx % 3) * 0.9) * scale
            val lo = minOf(open, close) - (2.1 + (if (wickBias < 0) 0.9 else 0.4)) * scale
            CandlePoint(
                open = open,
                high = hi,
                low = lo,
                close = close,
                label = times.getOrElse(idx) { "" },
                isBreakout = idx == 20,
            )
        }
    }

    fun indicatorsForTimeframe(tf: Timeframe): List<IndicatorReading> = when (tf) {
        Timeframe.M1, Timeframe.M5 -> listOf(
            IndicatorReading("RSI", "64.2", "Momentum climbing", IndicatorBias.BULLISH, 0.64f, rsiSparkline),
            IndicatorReading("MACD", "+3.18", "Bullish cross active", IndicatorBias.BULLISH, 0.78f, macdSparkline),
            IndicatorReading("VOLUME", "1.4M", "Above avg tick flow", IndicatorBias.BULLISH, 0.68f, volumeSparkline),
            IndicatorReading("Trend", "BULLISH", "Higher highs intact", IndicatorBias.BULLISH, 0.85f),
            IndicatorReading("EMA 20/50", "ABOVE", "Price over dynamic floor", IndicatorBias.BULLISH, 0.86f),
            IndicatorReading("ATR (14)", "3.1", "Clean scalp range", IndicatorBias.NEUTRAL, 0.58f),
        )
        Timeframe.M15 -> listOf(
            IndicatorReading("RSI", "68.4", "Strong buyer control", IndicatorBias.BULLISH, 0.68f, rsiSparkline),
            IndicatorReading("MACD", "+4.21", "Positive expansion", IndicatorBias.BULLISH, 0.88f, macdSparkline),
            IndicatorReading("VOLUME", "1.8M", "Breakout participation", IndicatorBias.BULLISH, 0.79f, volumeSparkline),
            IndicatorReading("Trend", "BULLISH", "Breakout above 2,380", IndicatorBias.BULLISH, 0.94f),
            IndicatorReading("EMA 20/50", "ABOVE", "Golden stack aligned", IndicatorBias.BULLISH, 0.92f),
            IndicatorReading("ATR (14)", "4.2", "Healthy session range", IndicatorBias.NEUTRAL, 0.62f),
        )
        Timeframe.H1, Timeframe.H4 -> listOf(
            IndicatorReading("RSI", "62.1", "Room to 2,412 target", IndicatorBias.BULLISH, 0.62f, rsiSparkline),
            IndicatorReading("MACD", "+5.04", "Histogram expanding", IndicatorBias.BULLISH, 0.82f, macdSparkline),
            IndicatorReading("VOLUME", "2.1M", "Institutional flow", IndicatorBias.BULLISH, 0.84f, volumeSparkline),
            IndicatorReading("Trend", "BULLISH", "Macro structure intact", IndicatorBias.BULLISH, 0.88f),
            IndicatorReading("EMA 20/50", "ABOVE", "Holding above 2,370", IndicatorBias.BULLISH, 0.86f),
            IndicatorReading("ATR (14)", "8.4", "Standard swing range", IndicatorBias.NEUTRAL, 0.60f),
        )
        Timeframe.D1 -> listOf(
            IndicatorReading("RSI", "57.8", "Neutral-bullish drift", IndicatorBias.NEUTRAL, 0.58f, rsiSparkline),
            IndicatorReading("MACD", "+1.42", "Positive consolidation", IndicatorBias.NEUTRAL, 0.54f, macdSparkline),
            IndicatorReading("VOLUME", "4.6M", "Steady accumulation", IndicatorBias.BULLISH, 0.72f, volumeSparkline),
            IndicatorReading("Trend", "BULLISH", "Primary trend upward", IndicatorBias.BULLISH, 0.79f),
            IndicatorReading("EMA 20/50", "ABOVE", "Institutional bid zone", IndicatorBias.BULLISH, 0.76f),
            IndicatorReading("ATR (14)", "24.8", "Elevated daily ATR", IndicatorBias.NEUTRAL, 0.71f),
        )
    }

    fun initialSeriesFor(tf: Timeframe): List<PricePoint> =
        candlesForTimeframe(tf).map { PricePoint(it.close, it.label.ifEmpty { "•" }) }
}
