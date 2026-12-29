package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Timeframe
import com.example.data.TradingSignal
import com.example.data.formatPrice
import com.example.data.formatSignedPercent
import com.example.ui.TruGoldUiState
import com.example.ui.components.AssetEmblemBadge
import com.example.ui.components.BezzlePulseOrb
import com.example.ui.components.GoldCandlestickChart
import com.example.ui.components.LiveSignalRingRow
import com.example.ui.components.MiniGoldBarChart
import com.example.ui.components.MiniGoldSparkline
import com.example.ui.components.SectionHeader
import com.example.ui.components.SignalStrengthSemicircleGauge
import com.example.ui.components.TerminalCard
import com.example.ui.theme.BarTrack
import com.example.ui.theme.BuyGreen
import com.example.ui.theme.BuyGreenBg
import com.example.ui.theme.GoldBorderCard
import com.example.ui.theme.GoldBorderGlow
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SellRed
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import java.util.Locale

@Composable
fun DashboardScreen(
    state: TruGoldUiState,
    onSelectTimeframe: (Timeframe) -> Unit,
    onRefreshPrice: () -> Unit,
    onSignalClick: (TradingSignal) -> Unit,
    onExecuteSignal: () -> Unit,
    onToggleAutoExec: (Boolean) -> Unit,
    onNavigateToSignals: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToMarkets: () -> Unit,
    onNavigateToPerformance: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 880.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (isWide) {
                // Exact 3-column bento matching the attached reference picture
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        GoldSpotCandlestickCard(
                            state = state,
                            onSelectTimeframe = onSelectTimeframe,
                            modifier = Modifier.weight(1.18f),
                        )
                        BezzlePulseHeroOrbCard(
                            state = state,
                            onExecuteSignal = onExecuteSignal,
                            onToggleAutoExec = onToggleAutoExec,
                            modifier = Modifier.weight(1.08f),
                        )
                        Column(
                            modifier = Modifier.weight(0.95f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            LiveSignalsCard(
                                state = state,
                                onSignalClick = onSignalClick,
                                onViewAll = onNavigateToSignals,
                            )
                            SignalStrengthCard(state = state)
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ScannerPulseCard(
                            state = state,
                            onClick = onNavigateToScanner,
                            modifier = Modifier.weight(1f),
                        )
                        RiskPerformanceCard(
                            state = state,
                            onClick = onNavigateToPerformance,
                            modifier = Modifier.weight(1f),
                        )
                        TopMoversCard(
                            state = state,
                            onClick = onNavigateToMarkets,
                            modifier = Modifier.weight(1f),
                        )
                        InsightCard(
                            state = state,
                            onRefresh = onRefreshPrice,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            } else {
                // Faithful luxury mobile vertical flow showing every hero element from the reference
                item {
                    BezzlePulseHeroOrbCard(
                        state = state,
                        onExecuteSignal = onExecuteSignal,
                        onToggleAutoExec = onToggleAutoExec,
                    )
                }
                item {
                    GoldSpotCandlestickCard(
                        state = state,
                        onSelectTimeframe = onSelectTimeframe,
                    )
                }
                item {
                    LiveSignalsCard(
                        state = state,
                        onSignalClick = onSignalClick,
                        onViewAll = onNavigateToSignals,
                    )
                }
                item {
                    SignalStrengthCard(state = state)
                }
                item {
                    ScannerPulseCard(
                        state = state,
                        onClick = onNavigateToScanner,
                    )
                }
                item {
                    RiskPerformanceCard(
                        state = state,
                        onClick = onNavigateToPerformance,
                    )
                }
                item {
                    TopMoversCard(
                        state = state,
                        onClick = onNavigateToMarkets,
                    )
                }
                item {
                    InsightCard(
                        state = state,
                        onRefresh = onRefreshPrice,
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }
}

@Composable
private fun GoldSpotCandlestickCard(
    state: TruGoldUiState,
    onSelectTimeframe: (Timeframe) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isUp = state.priceDelta >= 0
    val sign = if (isUp) "+" else ""

    TerminalCard(
        modifier = modifier,
        borderColor = GoldBorderCard,
        contentPadding = 14.dp,
    ) {
        Text(
            text = "XAU / USD",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimary,
        )
        Text(
            text = "GOLD SPOT",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp),
            color = TextMuted,
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                Text(
                    text = formatPrice(state.currentPrice),
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 27.sp),
                    color = TextPrimary,
                )
                Text(
                    text = "$sign${String.format(Locale.US, "%.2f", state.priceDelta)} (${formatSignedPercent(state.changePercent)})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isUp) BuyGreen else SellRed,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Timeframe.entries.forEach { tf ->
                val selected = tf == state.selectedTimeframe
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) Color(0xFF282012) else Color.Transparent)
                        .border(
                            1.dp,
                            if (selected) GoldBorderGlow else Color.Transparent,
                            RoundedCornerShape(6.dp),
                        )
                        .clickable { onSelectTimeframe(tf) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("tf_${tf.label}"),
                ) {
                    Text(
                        text = tf.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) GoldHighlight else TextMuted,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        GoldCandlestickChart(
            candles = state.candles,
            entryLabel = "2,381.20",
            confidencePercent = state.convictionScore,
            height = 248.dp,
        )
    }
}

@Composable
private fun BezzlePulseHeroOrbCard(
    state: TruGoldUiState,
    onExecuteSignal: () -> Unit,
    onToggleAutoExec: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    TerminalCard(
        modifier = modifier,
        borderColor = GoldBorderGlow.copy(alpha = 0.65f),
        backgroundColor = Color(0xFF0C0906),
        contentPadding = 14.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column {
                Text(
                    text = "SIGNAL STRENGTH",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
                    color = TextMuted,
                )
                Text(
                    text = "${state.convictionScore} / 100",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "BEZZLEPULSE",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
                    color = TextMuted,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(GoldHighlight),
                    )
                    Text(
                        text = "ACTIVE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldHighlight,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            BezzlePulseOrb(
                verdictTitle = state.verdictTitle,
                changePercent = state.changePercent,
                subtitle = state.verdictSubtitle,
                modifier = Modifier.size(258.dp),
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "ENTRY ZONE",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = TextMuted,
                )
                Text(
                    text = state.entryZoneText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "TARGET",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = TextMuted,
                )
                Text(
                    text = "↑ ${formatPrice(state.targetPrice)} ↑",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = BuyGreen,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MiniIndicatorSparkCard(
                label = "RSI",
                value = state.rsiIndicator?.shortValue ?: "68.4",
                series = state.rsiIndicator?.sparkline.orEmpty(),
                modifier = Modifier.weight(1f),
            )
            MiniIndicatorSparkCard(
                label = "MACD",
                value = state.macdIndicator?.shortValue ?: "+4.21",
                series = state.macdIndicator?.sparkline.orEmpty(),
                modifier = Modifier.weight(1f),
            )
            MiniIndicatorSparkCard(
                label = "VOLUME",
                value = state.volumeIndicator?.shortValue ?: "1.8M",
                series = state.volumeIndicator?.sparkline.orEmpty(),
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        // Exact metallic brushed champagne-gold EXECUTE SIGNAL button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(GoldDeep, GoldHighlight, GoldBright, GoldDeep)
                    )
                )
                .border(1.dp, GoldHighlight.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                .clickable(enabled = !state.isSendingTelegram, onClick = onExecuteSignal)
                .testTag("execute_signal_button"),
            contentAlignment = Alignment.Center,
        ) {
            if (state.isSendingTelegram) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = ObsidianBlack,
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "EXECUTE SIGNAL",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                        ),
                        color = ObsidianBlack,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = ObsidianBlack,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (state.autoExecEnabled) "Auto-exec enabled • Risk 1.0%" else "Auto-exec paused • Risk 1.0%",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
            Switch(
                checked = state.autoExecEnabled,
                onCheckedChange = onToggleAutoExec,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = GoldHighlight,
                    checkedTrackColor = GoldDeep.copy(alpha = 0.65f),
                    uncheckedThumbColor = TextMuted,
                    uncheckedTrackColor = BarTrack,
                ),
                modifier = Modifier.testTag("auto_exec_switch"),
            )
        }
    }
}

@Composable
private fun MiniIndicatorSparkCard(
    label: String,
    value: String,
    series: List<Float>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianElevated)
            .border(1.dp, GoldBorderSubtle, RoundedCornerShape(10.dp))
            .padding(horizontal = 9.dp, vertical = 8.dp),
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp), color = TextDim)
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        MiniGoldSparkline(
            values = series,
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp),
        )
    }
}

@Composable
private fun LiveSignalsCard(
    state: TruGoldUiState,
    onSignalClick: (TradingSignal) -> Unit,
    onViewAll: () -> Unit,
) {
    TerminalCard(borderColor = GoldBorderCard) {
        SectionHeader(
            title = "LIVE SIGNALS",
            trailing = {
                Text(
                    text = "View All",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = GoldPrimary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onViewAll)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("view_all_signals"),
                )
            },
        )
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.signals.take(4).forEachIndexed { idx, signal ->
                LiveSignalRingRow(
                    signal = signal,
                    isFeatured = idx == 0,
                    onClick = { onSignalClick(signal) },
                )
            }
        }
    }
}

@Composable
private fun SignalStrengthCard(state: TruGoldUiState) {
    val label = when {
        state.convictionScore >= 85 -> "STRONG"
        state.convictionScore >= 65 -> "MODERATE"
        else -> "WEAK"
    }
    TerminalCard(borderColor = GoldBorderCard) {
        Text(
            text = "SIGNAL STRENGTH",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 12.sp, letterSpacing = 1.1.sp),
            color = TextPrimary,
        )
        Text(
            text = "BezzlePulse",
            style = MaterialTheme.typography.labelSmall,
            color = TextDim,
        )
        Spacer(modifier = Modifier.height(6.dp))
        SignalStrengthSemicircleGauge(
            score = state.convictionScore,
            statusLabel = label,
            subtitle = "Excellent Setup",
        )
    }
}

@Composable
private fun ScannerPulseCard(
    state: TruGoldUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TerminalCard(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("scanner_summary_card"),
        borderColor = GoldBorderCard,
    ) {
        SectionHeader(
            title = "BEZZLEPULSE SCANNER",
            trailing = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(BuyGreenBg)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "● LIVE",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = BuyGreen,
                    )
                }
            },
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("PULSE INDEX", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = TextDim)
        Text(
            text = String.format(Locale.US, "%.1f", state.pulseIndex),
            style = MaterialTheme.typography.displayMedium.copy(fontSize = 24.sp),
            color = GoldHighlight,
        )
        Text(
            text = "▲ +${String.format(Locale.US, "%.1f", state.pulseIndexDelta)}",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = BuyGreen,
        )
        Spacer(modifier = Modifier.height(6.dp))
        MiniGoldSparkline(
            values = state.pulseIndexSeries,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        )
    }
}

@Composable
private fun RiskPerformanceCard(
    state: TruGoldUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = state.performanceStats
    TerminalCard(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("risk_summary_card"),
        borderColor = GoldBorderCard,
    ) {
        SectionHeader(title = "RISK & PERFORMANCE")
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("WIN RATE", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = TextDim)
                Text(
                    text = "${String.format(Locale.US, "%.1f", s.winRatePercent)}%",
                    style = MaterialTheme.typography.titleLarge,
                    color = GoldHighlight,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(BarTrack),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((s.winRatePercent / 100.0).toFloat())
                            .height(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(GoldBright),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("AVG RETURN", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = TextDim)
                Text(
                    text = "+${String.format(Locale.US, "%.2f", s.avgReturnPercent)}%",
                    style = MaterialTheme.typography.titleLarge,
                    color = BuyGreen,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(BarTrack),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(BuyGreen),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                Text("SIGNALS TODAY", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = TextDim)
                Text(
                    text = "${s.signalsToday}",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
            }
            Column {
                Text("ACTIVE TRADES", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = TextDim)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = String.format(Locale.US, "%02d", s.activeTrades),
                        style = MaterialTheme.typography.titleLarge,
                        color = GoldHighlight,
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(GoldPrimary),
                    )
                }
            }
            MiniGoldBarChart(
                values = state.activeTradesBars,
                modifier = Modifier
                    .width(96.dp)
                    .height(34.dp),
            )
        }
    }
}

@Composable
private fun TopMoversCard(
    state: TruGoldUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TerminalCard(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("top_movers_card"),
        borderColor = GoldBorderCard,
    ) {
        SectionHeader(title = "TOP MOVERS")
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.topMovers.take(4).forEach { mover ->
                val isUp = mover.changePercent >= 0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        AssetEmblemBadge(symbol = mover.symbol, size = 24.dp)
                        Text(
                            text = mover.symbol,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                        )
                    }
                    MiniGoldSparkline(
                        values = mover.sparkline,
                        lineColor = if (isUp) GoldPrimary else SellRed,
                        fillArea = false,
                        modifier = Modifier
                            .width(42.dp)
                            .height(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatSignedPercent(mover.changePercent),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isUp) BuyGreen else SellRed,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TextDim,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun InsightCard(
    state: TruGoldUiState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TerminalCard(
        modifier = modifier,
        borderColor = GoldBorderGlow.copy(alpha = 0.55f),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.ShowChart,
                contentDescription = null,
                tint = GoldHighlight,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "BEZZLEPULSE INSIGHT",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 11.sp, letterSpacing = 1.1.sp),
                color = GoldHighlight,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = state.insightText,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
            color = Color(0xFFE6DEC9),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Updated ${state.insightUpdatedSeconds} sec ago",
                style = MaterialTheme.typography.labelSmall,
                color = TextDim,
            )
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("refresh_insight_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Refresh insight",
                    tint = GoldPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
