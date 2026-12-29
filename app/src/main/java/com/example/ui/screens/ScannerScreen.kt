package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.IndicatorBias
import com.example.data.Timeframe
import com.example.data.formatPrice
import com.example.ui.TruGoldUiState
import com.example.ui.components.BiasBadge
import com.example.ui.components.MiniGoldSparkline
import com.example.ui.components.MoodProgressBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.SignalStrengthSemicircleGauge
import com.example.ui.components.TerminalCard
import com.example.ui.theme.BarTrack
import com.example.ui.theme.BuyGreen
import com.example.ui.theme.GoldBorderCard
import com.example.ui.theme.GoldBorderGlow
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SellRed
import com.example.ui.theme.SignalBorder
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun ScannerScreen(
    state: TruGoldUiState,
    onSelectTimeframe: (Timeframe) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            TerminalCard(borderColor = GoldBorderGlow.copy(alpha = 0.65f)) {
                SectionHeader(
                    title = "BEZZLEPULSE SCANNER",
                    accentGold = true,
                    trailing = {
                        Text(
                            text = "XAU/USD • ${state.selectedTimeframe.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                    },
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Timeframe.entries.forEach { tf ->
                        val selected = tf == state.selectedTimeframe
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (selected) ObsidianElevated else androidx.compose.ui.graphics.Color.Transparent)
                                .border(
                                    1.dp,
                                    if (selected) GoldBorderGlow else SignalBorder,
                                    RoundedCornerShape(6.dp),
                                )
                                .clickable { onSelectTimeframe(tf) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("scanner_tf_${tf.label}"),
                        ) {
                            Text(
                                text = tf.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) GoldHighlight else TextMuted,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                SignalStrengthSemicircleGauge(
                    score = state.convictionScore,
                    statusLabel = state.verdictTitle,
                    subtitle = state.verdictSubtitle,
                )
            }
        }

        item {
            TerminalCard(borderColor = GoldBorderCard) {
                SectionHeader(title = "MULTI-TIMEFRAME CONFLUENCE")
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.timeframeConfluence.forEach { tf ->
                        val isSelected = tf.timeframe == state.selectedTimeframe
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianElevated)
                                .border(
                                    1.dp,
                                    if (isSelected) GoldBorderGlow else SignalBorder,
                                    RoundedCornerShape(10.dp),
                                )
                                .clickable { onSelectTimeframe(tf.timeframe) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = tf.timeframe.label,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) GoldHighlight else TextPrimary,
                                )
                                BiasBadge(bias = tf.bias, text = tf.trendLabel)
                            }
                            Text(
                                text = "${tf.score}/100",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = when (tf.bias) {
                                    IndicatorBias.BULLISH -> BuyGreen
                                    IndicatorBias.BEARISH -> SellRed
                                    IndicatorBias.NEUTRAL -> GoldHighlight
                                },
                            )
                        }
                    }
                }
            }
        }

        item {
            TerminalCard(borderColor = GoldBorderCard) {
                SectionHeader(title = "TECHNICAL INDICATORS (${state.selectedTimeframe.label})")
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.indicators.forEach { ind ->
                        val barCol = when (ind.bias) {
                            IndicatorBias.BULLISH -> BuyGreen
                            IndicatorBias.BEARISH -> SellRed
                            IndicatorBias.NEUTRAL -> GoldPrimary
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianElevated)
                                .border(1.dp, SignalBorder, RoundedCornerShape(10.dp))
                                .padding(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = ind.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(text = ind.detail, style = MaterialTheme.typography.bodySmall, color = TextDim)
                                }
                                BiasBadge(bias = ind.bias, text = ind.shortValue)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            if (ind.sparkline.isNotEmpty()) {
                                MiniGoldSparkline(
                                    values = ind.sparkline,
                                    lineColor = GoldPrimary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(26.dp),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(BarTrack),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(ind.strength.coerceIn(0.05f, 1f))
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(barCol),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            TerminalCard(borderColor = GoldBorderCard) {
                SectionHeader(title = "KEY PIVOT LEVELS")
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    state.pivotLevels.forEach { level ->
                        val accent = when {
                            level.isPivot -> GoldHighlight
                            level.isResistance -> SellRed
                            else -> BuyGreen
                        }
                        val diff = level.price - state.currentPrice
                        val diffText = "${if (diff >= 0) "+" else ""}${String.format(java.util.Locale.US, "%.2f", diff)}"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(ObsidianElevated)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = level.code,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                )
                                Text(text = level.label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(text = diffText, style = MaterialTheme.typography.labelSmall, color = TextDim)
                                Text(
                                    text = formatPrice(level.price),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            TerminalCard(borderColor = GoldBorderCard) {
                SectionHeader(title = "MARKET MOOD")
                Spacer(modifier = Modifier.height(10.dp))
                MoodProgressBar("Bullish Sentiment", state.bullishMoodPercent, BuyGreen)
                Spacer(modifier = Modifier.height(10.dp))
                MoodProgressBar("Volatility Index", state.volatilityPercent, GoldPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                MoodProgressBar("London / NY Liquidity", 78, GoldHighlight)
            }
        }
    }
}
