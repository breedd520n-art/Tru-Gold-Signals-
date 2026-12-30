package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CandlePoint
import com.example.data.DispatchLog
import com.example.data.FeedMode
import com.example.data.IndicatorBias
import com.example.data.IndicatorReading
import com.example.data.IntegrationConfig
import com.example.data.LiveAlert
import com.example.data.MarketAnalysisReadout
import com.example.data.MonthlyReturn
import com.example.data.PerformanceStats
import com.example.data.PivotLevel
import com.example.data.PricePoint
import com.example.data.QuickSignalSnapshot
import com.example.data.SignalDirection
import com.example.data.SignalFilter
import com.example.data.SignalSeedData
import com.example.data.SignalStatus
import com.example.data.TickerQuote
import com.example.data.Timeframe
import com.example.data.TimeframeConfluence
import com.example.data.TradingSignal
import com.example.data.local.AppDatabase
import com.example.data.local.ConfigStore
import com.example.data.local.DispatchLogEntity
import com.example.data.local.toEntity
import com.example.data.remote.IntegrationClient
import com.example.data.remote.PriceFetchResult
import com.example.data.remote.TelegramDispatchResult
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.WebSocket

enum class AppDestination(val route: String) {
    DASHBOARD("dashboard"),
    SIGNALS("signals"),
    SCANNER("scanner"),
    MARKETS("markets"),
    PERFORMANCE("performance"),
    ALERTS("alerts"),
    CREATOR("creator"),
}

data class CalculatorState(
    val balanceInput: String = "10000",
    val riskPercentInput: String = "1.0",
    val stopLossPointsInput: String = "8.5",
    val rewardRatioInput: String = "2.5",
) {
    val balance: Double get() = balanceInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val riskPercent: Double get() = riskPercentInput.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
    val stopLossPoints: Double get() = stopLossPointsInput.toDoubleOrNull()?.coerceAtLeast(0.1) ?: 0.1
    val rewardRatio: Double get() = rewardRatioInput.toDoubleOrNull()?.coerceAtLeast(0.1) ?: 0.1

    val riskDollars: Double get() = balance * (riskPercent / 100.0)
    val recommendedLots: Double get() = (riskDollars / (stopLossPoints * 100.0)).coerceAtLeast(0.0)
    val potentialProfit: Double get() = riskDollars * rewardRatio
}

data class TruGoldUiState(
    val currentDestination: AppDestination = AppDestination.DASHBOARD,
    val currentPrice: Double = SignalSeedData.BASE_PRICE,
    val dayOpenPrice: Double = SignalSeedData.BASE_PRICE - SignalSeedData.BASE_DELTA,
    val priceDelta: Double = SignalSeedData.BASE_DELTA,
    val changePercent: Double = SignalSeedData.BASE_CHANGE_PERCENT,
    val sessionHigh: Double = 2401.20,
    val sessionLow: Double = 2354.60,
    val spread: Double = 0.24,
    val selectedTimeframe: Timeframe = Timeframe.M15,
    val candles: List<CandlePoint> = SignalSeedData.candlesForTimeframe(Timeframe.M15),
    val chartPoints: List<PricePoint> = SignalSeedData.initialSeriesFor(Timeframe.M15),
    val topTickers: List<TickerQuote> = SignalSeedData.topTickers,
    val topMovers: List<TickerQuote> = SignalSeedData.topMovers,
    val feedMode: FeedMode = FeedMode.SIMULATED,
    val feedStatusNote: String = "Demo tick feed active",
    val lastPriceUp: Boolean = true,
    val verdictTitle: String = "STRONG BUY",
    val verdictSubtitle: String = "Momentum Bullish",
    val convictionScore: Int = SignalSeedData.BASE_SCORE,
    val pulseIndex: Double = 87.6,
    val pulseIndexDelta: Double = 12.4,
    val pulseIndexSeries: List<Float> = SignalSeedData.pulseIndexSeries,
    val entryZoneText: String = "2,381.20 - 2,384.50",
    val targetPrice: Double = 2412.00,
    val autoExecEnabled: Boolean = true,
    val creditName: String = SignalSeedData.CREDIT_NAME,
    val bullishMoodPercent: Int = 84,
    val volatilityPercent: Int = 62,
    val insightText: String = "Gold consolidation breakout above 2,380. Momentum and volume confirming bullish continuation.",
    val insightUpdatedSeconds: Int = 12,
    val searchQuery: String = "",
    val signals: List<TradingSignal> = SignalSeedData.defaultSignals,
    val signalFilter: SignalFilter = SignalFilter.ALL,
    val liveAlerts: List<LiveAlert> = SignalSeedData.liveAlerts,
    val indicators: List<IndicatorReading> = SignalSeedData.indicatorsForTimeframe(Timeframe.M15),
    val timeframeConfluence: List<TimeframeConfluence> = SignalSeedData.timeframeConfluence,
    val pivotLevels: List<PivotLevel> = SignalSeedData.pivotLevels,
    val performanceStats: PerformanceStats = SignalSeedData.performanceStats,
    val activeTradesBars: List<Float> = SignalSeedData.activeTradesBars,
    val equityCurve: List<Double> = SignalSeedData.equityCurve,
    val monthlyReturns: List<MonthlyReturn> = SignalSeedData.monthlyReturns,
    val integrationConfig: IntegrationConfig = IntegrationConfig(),
    val dispatchLogs: List<DispatchLog> = emptyList(),
    val calculator: CalculatorState = CalculatorState(),
    val isSendingTelegram: Boolean = false,
    val showIntegrationsSheet: Boolean = false,
    val showCreateSignalSheet: Boolean = false,
    val selectedSignalForDetail: TradingSignal? = null,
    val isCreatorUnlocked: Boolean = false,
    val creatorPinError: String? = null,
    val isMt5PasswordReadyInSession: Boolean = false,
    val quickSignal: QuickSignalSnapshot? = null,
    val marketAnalysis: MarketAnalysisReadout? = null,
    val quickNotifications: List<String> = emptyList(),
    val profileName: String = "Guest",
    val selectedQuickPayment: String? = null,
    val liveWatchers: Int = 1248,
    val liveRoomJoined: Boolean = false,
    val communityChat: List<Pair<String, String>> = listOf(
        "Bishmeezy" to "Welcome family!",
        "Andrene" to "Let's win today!",
    ),
    val orovaLastLog: String? = null,
    val orovaLiveGoldOz: Double? = null,
    val isFetchingOrovaPrice: Boolean = false,
    val orovaPriceUnavailable: Boolean = false,
) {
    val filteredSignals: List<TradingSignal>
        get() {
            val byFilter = when (signalFilter) {
                SignalFilter.ALL -> signals
                SignalFilter.BUY -> signals.filter { it.direction == SignalDirection.BUY }
                SignalFilter.SELL -> signals.filter { it.direction == SignalDirection.SELL }
                SignalFilter.ACTIVE -> signals.filter { it.status == SignalStatus.ACTIVE }
            }
            val q = searchQuery.trim()
            return if (q.isEmpty()) byFilter else byFilter.filter {
                it.pair.contains(q, ignoreCase = true) ||
                    it.title.contains(q, ignoreCase = true) ||
                    it.direction.label.contains(q, ignoreCase = true)
            }
        }

    val rsiIndicator: IndicatorReading? get() = indicators.firstOrNull { it.name.startsWith("RSI") }
    val macdIndicator: IndicatorReading? get() = indicators.firstOrNull { it.name.startsWith("MACD") }
    val volumeIndicator: IndicatorReading? get() = indicators.firstOrNull { it.name.startsWith("VOLUME") }
}

class TruGoldViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val signalDao = database.signalDao()
    private val configStore = ConfigStore(application)
    private val integrationClient = IntegrationClient()

    private val _uiState = MutableStateFlow(TruGoldUiState())
    val uiState: StateFlow<TruGoldUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var customSignalsCache: List<TradingSignal> = emptyList()
    private var feedJob: Job? = null
    private var activeWebSocket: WebSocket? = null
    private var tickStep = 0

    init {
        observePersistence()
        startDemoFeed()
        refreshOrovaGoldPrice()
    }

    private fun observePersistence() {
        viewModelScope.launch {
            signalDao.observeCustomSignals().collect { entities ->
                customSignalsCache = entities.map { it.toDomain() }
                _uiState.update { state ->
                    state.copy(signals = customSignalsCache + SignalSeedData.defaultSignals)
                }
            }
        }
        viewModelScope.launch {
            signalDao.observeDispatchLogs().collect { logs ->
                _uiState.update { state ->
                    state.copy(dispatchLogs = logs.map { it.toDomain() })
                }
            }
        }
        viewModelScope.launch {
            configStore.configFlow.collect { config ->
                val previous = _uiState.value.integrationConfig
                _uiState.update { it.copy(integrationConfig = config) }
                if (config.websocketUrl != previous.websocketUrl ||
                    config.priceApiUrl != previous.priceApiUrl
                ) {
                    configureMarketFeed(config)
                }
            }
        }
    }

    private fun configureMarketFeed(config: IntegrationConfig) {
        activeWebSocket?.close(1000, "Reconfiguring")
        activeWebSocket = null
        feedJob?.cancel()

        when {
            config.websocketUrl.isNotBlank() -> {
                _uiState.update {
                    it.copy(feedMode = FeedMode.WEBSOCKET, feedStatusNote = "Connecting WSS...")
                }
                activeWebSocket = integrationClient.openPriceWebSocket(
                    url = config.websocketUrl,
                    onPriceTick = { price -> applyPriceUpdate(price) },
                    onConnectionChanged = { connected, note ->
                        _uiState.update {
                            it.copy(
                                feedMode = if (connected) FeedMode.WEBSOCKET else FeedMode.SIMULATED,
                                feedStatusNote = note,
                            )
                        }
                        if (!connected) startDemoFeed()
                    },
                )
            }
            config.priceApiUrl.isNotBlank() -> {
                _uiState.update {
                    it.copy(feedMode = FeedMode.REST_API, feedStatusNote = "Polling HTTPS API")
                }
                feedJob = viewModelScope.launch {
                    while (true) {
                        when (val result = integrationClient.fetchPriceFromApi(config.priceApiUrl)) {
                            is PriceFetchResult.Success -> applyPriceUpdate(result.price)
                            is PriceFetchResult.Error -> {
                                _uiState.update { it.copy(feedStatusNote = result.message) }
                            }
                        }
                        delay(8_000L)
                    }
                }
            }
            else -> startDemoFeed()
        }
    }

    private fun startDemoFeed() {
        feedJob?.cancel()
        _uiState.update {
            it.copy(feedMode = FeedMode.SIMULATED, feedStatusNote = "Simulated XAU/USD demo feed")
        }
        feedJob = viewModelScope.launch {
            while (true) {
                delay(2_400L)
                tickStep++
                val wave = sin(tickStep * 0.48) * 0.34
                val jitter = (Random.nextDouble() - 0.49) * 0.48
                val nextPrice = (_uiState.value.currentPrice + wave + jitter)
                    .coerceIn(2376.0, 2394.5)
                applyPriceUpdate(nextPrice)
            }
        }
    }

    private fun applyPriceUpdate(newPrice: Double) {
        _uiState.update { state ->
            val rounded = round(newPrice * 100.0) / 100.0
            val isUp = rounded >= state.currentPrice
            val delta = rounded - state.dayOpenPrice
            val changePct = (delta / state.dayOpenPrice) * 100.0
            val updatedLastCandle = state.candles.lastOrNull()?.let { last ->
                last.copy(
                    close = rounded,
                    high = max(last.high, rounded),
                    low = min(last.low, rounded),
                )
            }
            val updatedCandles = if (updatedLastCandle != null) {
                state.candles.dropLast(1) + updatedLastCandle
            } else state.candles

            val dynamicScore = (88 + (changePct * 4.5).toInt()).coerceIn(72, 98)
            val dynamicPulse = round((82.5 + changePct * 4.1) * 10.0) / 10.0
            val nextPulseSeries = state.pulseIndexSeries.drop(1) + ((dynamicPulse - 75.0) / 22.0).toFloat().coerceIn(0.25f, 0.96f)
            val updatedTickers = state.topTickers.map { t ->
                if (t.symbol == "XAU/USD") {
                    t.copy(
                        priceDisplay = String.format(java.util.Locale.US, "%,.2f", rounded),
                        changePercent = round(changePct * 100.0) / 100.0,
                    )
                } else t
            }
            state.copy(
                currentPrice = rounded,
                priceDelta = delta,
                changePercent = changePct,
                sessionHigh = max(state.sessionHigh, rounded),
                sessionLow = min(state.sessionLow, rounded),
                lastPriceUp = isUp,
                candles = updatedCandles,
                chartPoints = state.chartPoints.drop(1) + PricePoint(rounded, "Now"),
                topTickers = updatedTickers,
                convictionScore = dynamicScore,
                pulseIndex = dynamicPulse.coerceIn(70.0, 96.0),
                pulseIndexSeries = nextPulseSeries,
                insightUpdatedSeconds = (state.insightUpdatedSeconds + 2) % 60,
                verdictTitle = if (dynamicScore >= 85) "STRONG BUY" else "BUY BIAS",
            )
        }
    }

    fun selectDestination(destination: AppDestination) {
        _uiState.update { state ->
            val leavingCreator = state.currentDestination == AppDestination.CREATOR && destination != AppDestination.CREATOR
            state.copy(
                currentDestination = destination,
                isCreatorUnlocked = if (leavingCreator) false else state.isCreatorUnlocked,
                creatorPinError = if (leavingCreator) null else state.creatorPinError,
            )
        }
    }

    fun selectTimeframe(timeframe: Timeframe) {
        _uiState.update { state ->
            val newCandles = SignalSeedData.candlesForTimeframe(timeframe)
            val indicators = SignalSeedData.indicatorsForTimeframe(timeframe)
            val tfScore = SignalSeedData.timeframeConfluence.firstOrNull { it.timeframe == timeframe }?.score ?: 94
            state.copy(
                selectedTimeframe = timeframe,
                candles = newCandles,
                chartPoints = newCandles.map { PricePoint(it.close, it.label.ifEmpty { "•" }) },
                indicators = indicators,
                convictionScore = tfScore,
                verdictTitle = when {
                    tfScore >= 88 -> "STRONG BUY"
                    tfScore >= 75 -> "BUY BIAS"
                    else -> "NEUTRAL"
                },
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleAutoExec(enabled: Boolean) {
        _uiState.update { it.copy(autoExecEnabled = enabled) }
        _messages.tryEmit(
            if (enabled) "Auto-dispatch alert rule enabled (1.0% risk)."
            else "Auto-dispatch alert rule paused."
        )
    }

    fun selectSignalFilter(filter: SignalFilter) {
        _uiState.update { it.copy(signalFilter = filter) }
    }

    fun refreshPriceNow() {
        val apiUrl = _uiState.value.integrationConfig.priceApiUrl
        if (apiUrl.isNotBlank()) {
            viewModelScope.launch {
                when (val result = integrationClient.fetchPriceFromApi(apiUrl)) {
                    is PriceFetchResult.Success -> {
                        applyPriceUpdate(result.price)
                        _uiState.update { it.copy(insightUpdatedSeconds = 0) }
                        _messages.tryEmit("XAU/USD updated from Live API.")
                    }
                    is PriceFetchResult.Error -> _messages.tryEmit(result.message)
                }
            }
        } else {
            val bump = _uiState.value.currentPrice + (Random.nextDouble() - 0.44) * 1.15
            applyPriceUpdate(bump.coerceIn(2376.0, 2395.0))
            _uiState.update { it.copy(insightUpdatedSeconds = 0) }
            _messages.tryEmit("BezzlePulse snapshot refreshed.")
        }
    }

    fun openIntegrationsSheet() {
        _uiState.update { it.copy(showIntegrationsSheet = true) }
    }

    fun dismissIntegrationsSheet() {
        _uiState.update { it.copy(showIntegrationsSheet = false) }
    }

    fun openCreateSignalSheet() {
        _uiState.update { it.copy(showCreateSignalSheet = true) }
    }

    fun dismissCreateSignalSheet() {
        _uiState.update { it.copy(showCreateSignalSheet = false) }
    }

    fun selectSignalDetail(signal: TradingSignal?) {
        _uiState.update { it.copy(selectedSignalForDetail = signal) }
    }

    fun saveIntegrationConfig(config: IntegrationConfig) {
        viewModelScope.launch {
            configStore.saveConfig(config)
            _uiState.update { it.copy(showIntegrationsSheet = false) }
            _messages.tryEmit("Integrations saved.")
        }
    }

    fun addCustomSignal(
        direction: SignalDirection,
        entryPrice: Double,
        takeProfit: Double,
        stopLoss: Double,
        timeframe: Timeframe,
        title: String,
        notes: String,
        confidence: Int,
    ) {
        val newSignal = TradingSignal(
            id = "custom_${UUID.randomUUID()}",
            pair = "XAU/USD",
            direction = direction,
            entryPrice = entryPrice,
            takeProfit = takeProfit,
            stopLoss = stopLoss,
            changePercent = if (direction == SignalDirection.BUY) 0.65 else -0.45,
            confidence = confidence.coerceIn(50, 99),
            timeframe = timeframe,
            session = "Manual Alert",
            title = title.ifBlank { "Custom ${direction.label} Setup" },
            notes = notes.ifBlank { "Logged inside BezzlePulse." },
            status = SignalStatus.ACTIVE,
            timestampLabel = "Now",
            isCustom = true,
            createdAtMillis = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            signalDao.insertCustomSignal(newSignal.toEntity())
            _uiState.update { it.copy(showCreateSignalSheet = false) }
            _messages.tryEmit("Custom ${direction.label} signal saved.")
        }
    }

    fun deleteCustomSignal(signal: TradingSignal) {
        if (!signal.isCustom) return
        viewModelScope.launch {
            signalDao.deleteCustomSignal(signal.id)
            if (_uiState.value.selectedSignalForDetail?.id == signal.id) {
                _uiState.update { it.copy(selectedSignalForDetail = null) }
            }
            _messages.tryEmit("Signal removed.")
        }
    }

    fun sendSignalToTelegram(signal: TradingSignal) {
        val config = _uiState.value.integrationConfig
        if (!config.isTelegramConfigured) {
            _uiState.update { it.copy(showIntegrationsSheet = true) }
            _messages.tryEmit("Connect Telegram Bot Token & Chat ID to execute signal alerts.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingTelegram = true) }
            when (val result = integrationClient.sendTelegramSignal(config, signal)) {
                is TelegramDispatchResult.Success -> {
                    signalDao.insertDispatchLog(
                        DispatchLogEntity(
                            signalPair = signal.pair,
                            direction = signal.direction.label,
                            entryPrice = signal.entryPrice,
                            channel = "TELEGRAM",
                            status = "SENT",
                            detail = "${signal.title} (${signal.timeframe.label})",
                            timestampMillis = System.currentTimeMillis(),
                        )
                    )
                    _messages.tryEmit("Signal executed to Telegram!")
                }
                is TelegramDispatchResult.Error -> {
                    signalDao.insertDispatchLog(
                        DispatchLogEntity(
                            signalPair = signal.pair,
                            direction = signal.direction.label,
                            entryPrice = signal.entryPrice,
                            channel = "TELEGRAM",
                            status = "FAILED",
                            detail = result.message,
                            timestampMillis = System.currentTimeMillis(),
                        )
                    )
                    _messages.tryEmit(result.message)
                }
            }
            _uiState.update { it.copy(isSendingTelegram = false) }
        }
    }

    fun logSignalAction(signal: TradingSignal, channel: String, status: String) {
        viewModelScope.launch {
            signalDao.insertDispatchLog(
                DispatchLogEntity(
                    signalPair = signal.pair,
                    direction = signal.direction.label,
                    entryPrice = signal.entryPrice,
                    channel = channel,
                    status = status,
                    detail = "${signal.title} (${signal.timeframe.label})",
                    timestampMillis = System.currentTimeMillis(),
                )
            )
            _messages.tryEmit(
                if (channel == "COPY") "Signal copied to clipboard." else "Signal shared."
            )
        }
    }

    fun clearDispatchHistory() {
        viewModelScope.launch {
            signalDao.clearDispatchLogs()
            _messages.tryEmit("Dispatch history cleared.")
        }
    }

    fun updateCalculator(
        balance: String = _uiState.value.calculator.balanceInput,
        riskPercent: String = _uiState.value.calculator.riskPercentInput,
        stopLossPoints: String = _uiState.value.calculator.stopLossPointsInput,
        rewardRatio: String = _uiState.value.calculator.rewardRatioInput,
    ) {
        _uiState.update {
            it.copy(
                calculator = CalculatorState(
                    balanceInput = balance,
                    riskPercentInput = riskPercent,
                    stopLossPointsInput = stopLossPoints,
                    rewardRatioInput = rewardRatio,
                )
            )
        }
    }

    fun selectPaymentGateway(gateway: com.example.data.PaymentGateway) {
        val updated = _uiState.value.integrationConfig.copy(payoutProvider = gateway.key)
        viewModelScope.launch {
            configStore.saveConfig(updated)
            _messages.tryEmit("Primary payout gateway set to ${gateway.label}.")
        }
    }

    fun selectCryptoCoin(coin: com.example.data.CryptoCoin) {
        val current = _uiState.value.integrationConfig
        val nextNetwork = coin.networks
            .firstOrNull { it.equals(current.selectedCryptoNetwork, ignoreCase = true) }
            ?: coin.networks.first()
        val updated = current.copy(
            selectedCryptoCoin = coin.symbol,
            selectedCryptoNetwork = nextNetwork,
        )
        viewModelScope.launch {
            configStore.saveConfig(updated)
            _messages.tryEmit("Selected ${coin.symbol} ($nextNetwork).")
        }
    }

    fun selectCryptoNetwork(network: String) {
        val current = _uiState.value.integrationConfig
        val coin = current.activeCryptoCoin
        val validNetwork = coin.networks.firstOrNull { it.equals(network, ignoreCase = true) }
            ?: return
        val updated = current.copy(selectedCryptoNetwork = validNetwork)
        viewModelScope.launch {
            configStore.saveConfig(updated)
            _messages.tryEmit("Network set to ${coin.symbol} • $validNetwork.")
        }
    }

    fun selectCryptoCoinAndNetwork(coin: com.example.data.CryptoCoin, network: String) {
        val validNetwork = coin.networks.firstOrNull { it.equals(network, ignoreCase = true) }
            ?: coin.networks.first()
        val updated = _uiState.value.integrationConfig.copy(
            selectedCryptoCoin = coin.symbol,
            selectedCryptoNetwork = validNetwork,
        )
        viewModelScope.launch {
            configStore.saveConfig(updated)
            _messages.tryEmit("Wallet set to ${coin.symbol} • $validNetwork.")
        }
    }

    fun setupCreatorPin(pin: String) {
        if (!com.example.data.CreatorPinSecurity.isValidPin(pin)) {
            _uiState.update { it.copy(creatorPinError = "Enter 4 to 6 digits.") }
            return
        }
        val salt = com.example.data.CreatorPinSecurity.generateSaltHex()
        val hash = com.example.data.CreatorPinSecurity.hashPin(pin, salt)
        val current = _uiState.value.integrationConfig
        val updated = current.copy(
            creatorSettings = current.creatorSettings.copy(pinSalt = salt, pinHash = hash)
        )
        viewModelScope.launch {
            configStore.saveConfig(updated)
            _uiState.update { it.copy(isCreatorUnlocked = true, creatorPinError = null) }
            _messages.tryEmit("Creator PIN saved and dashboard unlocked.")
        }
    }

    fun unlockCreatorDashboard(pin: String) {
        val creator = _uiState.value.integrationConfig.creatorSettings
        if (com.example.data.CreatorPinSecurity.verifyPin(pin, creator.pinSalt, creator.pinHash)) {
            _uiState.update { it.copy(isCreatorUnlocked = true, creatorPinError = null) }
        } else {
            _uiState.update { it.copy(creatorPinError = "Incorrect PIN. Try again.") }
        }
    }

    fun lockCreatorDashboard() {
        _uiState.update { it.copy(isCreatorUnlocked = false, creatorPinError = null) }
        _messages.tryEmit("Creator Dashboard locked.")
    }

    fun saveCreatorSettings(
        web3: com.example.data.Web3EngagementConfig,
        adSense: com.example.data.AdSensePrepConfig,
        andreneId: String,
        bishmeezyId: String,
        andreneBankPayout: com.example.data.OwnerBankPayoutDetails = com.example.data.OwnerBankPayoutDetails(),
    ) {
        val current = _uiState.value.integrationConfig
        val updated = current.copy(
            andrenePayoutAccountId = andreneId.trim(),
            bishmeezyPayoutAccountId = bishmeezyId.trim(),
            creatorSettings = current.creatorSettings.copy(
                web3 = web3,
                adSense = adSense,
                andreneBankPayout = andreneBankPayout,
            ),
        )
        viewModelScope.launch {
            configStore.saveConfig(updated)
            _messages.tryEmit("Creator Dashboard settings saved privately.")
        }
    }

    // Kept strictly in memory for the active session — NEVER persisted to disk or logged.
    private var sessionMt5Password: String = ""

    fun saveBrokerConnect(
        broker: String,
        login: String,
        password: String,
        server: String,
        executeSignal: Boolean,
    ) {
        if (broker.isBlank() || login.isBlank() || server.isBlank()) {
            _messages.tryEmit("Enter Broker, MT5 Login, and Server.")
            return
        }
        if (password.isNotBlank()) {
            sessionMt5Password = password
        }
        val current = _uiState.value.integrationConfig
        val updated = current.copy(
            brokerConnect = com.example.data.BrokerConnectConfig(
                broker = broker.trim(),
                mt5Login = login.trim(),
                server = server.trim(),
                executeSignal = executeSignal,
            )
        )
        val hasPassword = sessionMt5Password.isNotBlank()
        val hasBridge = updated.mt5OptionUrl.startsWith("https://", ignoreCase = true)
        viewModelScope.launch {
            configStore.saveConfig(updated)
            _uiState.update { it.copy(isMt5PasswordReadyInSession = hasPassword) }
            val status = when {
                hasPassword && hasBridge -> "MT5 profile saved & ready for your HTTPS bridge."
                hasPassword -> "MT5 profile saved (session password active). Add HTTPS bridge URL in GO LIVE for live routing."
                else -> "MT5 profile saved. Enter password for session execution."
            }
            _messages.tryEmit(status)
        }
    }

    fun disconnectBroker() {
        sessionMt5Password = ""
        val current = _uiState.value.integrationConfig
        val updated = current.copy(brokerConnect = com.example.data.BrokerConnectConfig())
        viewModelScope.launch {
            configStore.saveConfig(updated)
            _uiState.update { it.copy(isMt5PasswordReadyInSession = false) }
            _messages.tryEmit("MT5 broker details cleared from this device.")
        }
    }

    fun buyCredits(amount: Int, priceDollars: Int) {
        val current = _uiState.value.integrationConfig
        val next = current.rewardsAccount.copy(credits = current.rewardsAccount.credits + amount)
        val updated = current.copy(rewardsAccount = next)
        viewModelScope.launch {
            configStore.saveConfig(updated)
            _messages.tryEmit("+$amount Credits added ($$priceDollars demo preview).")
        }
    }

    fun subscribePlan(plan: String, bonusCredits: Int, priceDollars: Int) {
        val current = _uiState.value.integrationConfig
        val next = current.rewardsAccount.copy(
            subscriptionPlan = plan,
            credits = current.rewardsAccount.credits + bonusCredits,
        )
        val updated = current.copy(rewardsAccount = next)
        viewModelScope.launch {
            configStore.saveConfig(updated)
            _messages.tryEmit("Plan set to $plan ($$priceDollars/mo preview) • +$bonusCredits Credits.")
        }
    }

    fun earnTrafficView() {
        val current = _uiState.value.integrationConfig
        val next = current.rewardsAccount.copy(trafficViews = current.rewardsAccount.trafficViews + 100)
        val updated = current.copy(rewardsAccount = next)
        viewModelScope.launch {
            configStore.saveConfig(updated)
            _messages.tryEmit("+100 views • Earned $${com.example.data.formatPrice(next.trafficEarned)}.")
        }
    }

    fun requestAppEarningsWithdraw() {
        val current = _uiState.value.integrationConfig
        val earned = current.rewardsAccount.appEarningsWallet
        if (earned <= 0.0) {
            _messages.tryEmit("Watch & earn traffic views first before requesting a withdrawal.")
            return
        }
        val next = current.rewardsAccount.copy(
            pendingWithdrawals = current.rewardsAccount.pendingWithdrawals + 1
        )
        val updated = current.copy(rewardsAccount = next)
        viewModelScope.launch {
            configStore.saveConfig(updated)
            _messages.tryEmit("Withdraw request queued ($${com.example.data.formatPrice(earned)}). Connect a live provider to settle payouts.")
        }
    }

    fun notifyReferralCopied(code: String) {
        _messages.tryEmit("Referral code $code copied.")
    }

    fun generateQuickSignal() {
        val state = _uiState.value
        val credits = state.integrationConfig.rewardsAccount.credits
        if (credits < 10) {
            _messages.tryEmit("Need credits — top up at least 10 Credits first.")
            return
        }
        val price = state.currentPrice
        val bullish = state.priceDelta >= 0 && state.convictionScore >= 50
        val direction = if (bullish) SignalDirection.BUY else SignalDirection.SELL
        val tp = if (bullish) price + 15.0 else (price - 15.0).coerceAtLeast(0.01)
        val sl = if (bullish) (price - 8.0).coerceAtLeast(0.01) else price + 8.0
        val snapshot = QuickSignalSnapshot(
            pair = "XAU/USD",
            direction = direction,
            entryPrice = price,
            takeProfit = tp,
            stopLoss = sl,
            createdLabel = "Just now",
        )
        val alertText = "New ${direction.name} signal pon XAU/USD • Entry ${com.example.data.formatPrice(price)}"
        val updatedConfig = state.integrationConfig.copy(
            rewardsAccount = state.integrationConfig.rewardsAccount.copy(credits = credits - 10)
        )
        viewModelScope.launch {
            configStore.saveConfig(updatedConfig)
            _uiState.update { current ->
                current.copy(
                    quickSignal = snapshot,
                    quickNotifications = listOf(alertText) + current.quickNotifications.take(9),
                )
            }
            _messages.tryEmit("${direction.name} XAU/USD signal ready (-10 Credits).")
        }
    }

    fun analyzeCurrentMarket() {
        val state = _uiState.value
        val lastCandle = state.candles.lastOrNull()
        val candleBullish = if (lastCandle != null) lastCandle.close >= lastCandle.open else state.priceDelta >= 0
        val isBullish = state.priceDelta >= 0 || (candleBullish && state.bullishMoodPercent >= 50)
        val confidence = state.convictionScore.coerceIn(75, 95)
        val trend = if (isBullish) {
            "Bullish — Market a go UP"
        } else {
            "Bearish — Market a go DOWN"
        }
        val summary = "XAU/USD ${if (state.priceDelta >= 0) "+" else ""}${com.example.data.formatPrice(state.priceDelta)} • Mood ${state.bullishMoodPercent}%"
        _uiState.update {
            it.copy(
                marketAnalysis = MarketAnalysisReadout(
                    trendLabel = trend,
                    isBullish = isBullish,
                    confidencePercent = confidence,
                    summary = summary,
                )
            )
        }
    }

    fun loginProfile(username: String) {
        val cleaned = username.trim()
        if (cleaned.isEmpty()) return
        _uiState.update { it.copy(profileName = cleaned) }
        if (cleaned.equals("bishmeezy", ignoreCase = true) || cleaned.equals("andrene", ignoreCase = true)) {
            _messages.tryEmit("Welcome $cleaned. Admin Panel remains PIN-protected.")
        } else {
            _messages.tryEmit("Welcome $cleaned.")
        }
    }

    fun selectQuickPayment(method: String) {
        _uiState.update { it.copy(selectedQuickPayment = method) }
        _messages.tryEmit("Selected $method (connect a live payment provider to process real payments).")
    }

    fun joinLiveRoom() {
        val alreadyJoined = _uiState.value.liveRoomJoined
        if (!alreadyJoined) {
            _uiState.update { it.copy(liveWatchers = it.liveWatchers + 1, liveRoomJoined = true) }
        }
        earnTrafficView()
    }

    fun sendCommunityMessage(message: String) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return
        val sender = _uiState.value.profileName.ifBlank { "Guest" }
        _uiState.update { state ->
            state.copy(communityChat = (state.communityChat + (sender to trimmed)).takeLast(30))
        }
    }

    fun notifyInstallInfo() {
        _messages.tryEmit("Export APK/AAB from the settings menu to install Tru Gold Signals on your phone.")
    }

    fun refreshOrovaGoldPrice() {
        if (_uiState.value.isFetchingOrovaPrice) return
        _uiState.update { it.copy(isFetchingOrovaPrice = true) }
        viewModelScope.launch {
            when (val result = integrationClient.fetchPriceFromApi(com.example.data.OrovaGoldVaultState.GOLD_API_XAU_URL)) {
                is PriceFetchResult.Success -> {
                    _uiState.update {
                        it.copy(
                            orovaLiveGoldOz = result.price,
                            isFetchingOrovaPrice = false,
                            orovaPriceUnavailable = false,
                        )
                    }
                }
                is PriceFetchResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isFetchingOrovaPrice = false,
                            orovaPriceUnavailable = true,
                        )
                    }
                }
            }
        }
    }

    fun notifyOrovaDomainMissing() {
        _messages.tryEmit("Add your Orova Vault Domain URL (https://...) in GO LIVE integrations first.")
    }

    fun tradeOrovaGold(usdAmount: Double, isBuy: Boolean) {
        if (usdAmount <= 0.0) {
            _messages.tryEmit("Enter a valid USD amount.")
            return
        }
        val state = _uiState.value
        val current = state.integrationConfig
        val vault = current.orovaGoldVault
        val effectiveOzPrice = state.orovaLiveGoldOz ?: vault.goldPricePerOz
        val pricePerGram = effectiveOzPrice / com.example.data.OrovaGoldVaultState.TROY_OZ_GRAMS
        val grams = usdAmount / pricePerGram

        val updatedVault: com.example.data.OrovaGoldVaultState
        val logText: String
        if (isBuy) {
            if (vault.vaultCashUsd < usdAmount) {
                val msg = "Not enough Vault USD ($${com.example.data.formatPrice(vault.vaultCashUsd)} available)."
                _uiState.update { it.copy(orovaLastLog = msg) }
                _messages.tryEmit(msg)
                return
            }
            updatedVault = vault.copy(
                vaultCashUsd = (vault.vaultCashUsd - usdAmount).coerceAtLeast(0.0),
                goldGrams = vault.goldGrams + grams,
            )
            logText = "Bought ${"%.2f".format(grams)}g gold (demo preview)."
        } else {
            if (vault.goldGrams + 1e-9 < grams) {
                val msg = "Not enough gold (${"%.2f".format(vault.goldGrams)}g available)."
                _uiState.update { it.copy(orovaLastLog = msg) }
                _messages.tryEmit(msg)
                return
            }
            updatedVault = vault.copy(
                goldGrams = (vault.goldGrams - grams).coerceAtLeast(0.0),
                vaultCashUsd = vault.vaultCashUsd + usdAmount,
            )
            logText = "Sold gold, $${com.example.data.formatPrice(usdAmount)} back in vault, nuh stuck."
        }

        val updatedConfig = current.copy(orovaGoldVault = updatedVault)
        viewModelScope.launch {
            configStore.saveConfig(updatedConfig)
            _uiState.update { it.copy(orovaLastLog = logText) }
            _messages.tryEmit(logText)
        }
    }

    fun transferGoldToCard() {
        val state = _uiState.value
        val current = state.integrationConfig
        val vault = current.orovaGoldVault
        val effectiveOzPrice = state.orovaLiveGoldOz ?: vault.goldPricePerOz
        val readyAmount = (vault.goldGrams / com.example.data.OrovaGoldVaultState.TROY_OZ_GRAMS) * effectiveOzPrice
        val updatedConfig = current.copy(
            orovaGoldVault = vault.copy(cardReadyUsd = readyAmount)
        )
        val logText = "Gold value ($${com.example.data.formatPrice(readyAmount)}) ready fi Black Card spend (preview)."
        viewModelScope.launch {
            configStore.saveConfig(updatedConfig)
            _uiState.update { it.copy(orovaLastLog = logText) }
            _messages.tryEmit(logText)
        }
    }

    override fun onCleared() {
        super.onCleared()
        sessionMt5Password = ""
        activeWebSocket?.close(1000, "ViewModel cleared")
        feedJob?.cancel()
    }
}
