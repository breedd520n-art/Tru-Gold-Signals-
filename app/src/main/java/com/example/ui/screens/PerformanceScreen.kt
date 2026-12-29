package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.formatPrice
import com.example.ui.TruGoldUiState
import com.example.ui.components.EquityCurveChart
import com.example.ui.components.MiniGoldBarChart
import com.example.ui.components.MonthlyReturnsChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.TerminalCard
import com.example.ui.theme.BuyGreen
import com.example.ui.theme.GoldBorderCard
import com.example.ui.theme.GoldBorderGlow
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SellRed
import com.example.ui.theme.SignalBorder
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PerformanceScreen(
    state: TruGoldUiState,
    onUpdateCalculator: (balance: String, risk: String, sl: String, rr: String) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stats = state.performanceStats
    val calc = state.calculator

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            TerminalCard(borderColor = GoldBorderGlow.copy(alpha = 0.6f)) {
                SectionHeader(title = "RISK & PERFORMANCE", accentGold = true)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KpiBox(
                        label = "WIN RATE",
                        value = "${String.format(Locale.US, "%.1f", stats.winRatePercent)}%",
                        sub = "${stats.winningTrades}/${stats.totalTrades} wins",
                        valueColor = GoldHighlight,
                        modifier = Modifier.weight(1f),
                    )
                    KpiBox(
                        label = "AVG RETURN",
                        value = "+${String.format(Locale.US, "%.2f", stats.avgReturnPercent)}%",
                        sub = "Profit factor ${String.format(Locale.US, "%.2f", stats.profitFactor)}",
                        valueColor = BuyGreen,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KpiBox(
                        label = "SIGNALS TODAY",
                        value = "${stats.signalsToday}",
                        sub = "Active trades: ${String.format(Locale.US, "%02d", stats.activeTrades)}",
                        valueColor = TextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    KpiBox(
                        label = "MAX DRAWDOWN",
                        value = "${stats.maxDrawdownPercent}%",
                        sub = "Risk ${stats.riskPerTradePercent.toInt()}% • ${stats.rewardRatioText}",
                        valueColor = GoldPrimary,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                MiniGoldBarChart(
                    values = state.activeTradesBars,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                )
            }
        }

        item {
            TerminalCard(borderColor = GoldBorderCard) {
                SectionHeader(
                    title = "EQUITY CURVE",
                    trailing = {
                        Text(
                            text = "+49.2% TOTAL",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = BuyGreen,
                        )
                    },
                )
                Spacer(modifier = Modifier.height(10.dp))
                EquityCurveChart(values = state.equityCurve)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Illustrative backtested XAU/USD strategy curve ($10,000 base)",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )
            }
        }

        item {
            TerminalCard(borderColor = GoldBorderCard) {
                SectionHeader(title = "MONTHLY RETURNS")
                Spacer(modifier = Modifier.height(12.dp))
                MonthlyReturnsChart(items = state.monthlyReturns)
            }
        }

        item {
            TerminalCard(borderColor = GoldBorderGlow.copy(alpha = 0.55f)) {
                SectionHeader(
                    title = stringResource(R.string.calculator_title).uppercase(Locale.US),
                    accentGold = true,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CalcField(
                        label = "Balance ($)",
                        value = calc.balanceInput,
                        onValueChange = { onUpdateCalculator(it, calc.riskPercentInput, calc.stopLossPointsInput, calc.rewardRatioInput) },
                        modifier = Modifier.weight(1f).testTag("calc_balance"),
                    )
                    CalcField(
                        label = "Risk (%)",
                        value = calc.riskPercentInput,
                        onValueChange = { onUpdateCalculator(calc.balanceInput, it, calc.stopLossPointsInput, calc.rewardRatioInput) },
                        modifier = Modifier.weight(1f).testTag("calc_risk"),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CalcField(
                        label = "SL Distance ($)",
                        value = calc.stopLossPointsInput,
                        onValueChange = { onUpdateCalculator(calc.balanceInput, calc.riskPercentInput, it, calc.rewardRatioInput) },
                        modifier = Modifier.weight(1f).testTag("calc_sl"),
                    )
                    CalcField(
                        label = "Target R:R",
                        value = calc.rewardRatioInput,
                        onValueChange = { onUpdateCalculator(calc.balanceInput, calc.riskPercentInput, calc.stopLossPointsInput, it) },
                        modifier = Modifier.weight(1f).testTag("calc_rr"),
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianElevated)
                        .border(1.dp, GoldBorderSubtle, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    CalcResult("LOT SIZE", String.format(Locale.US, "%.2f", calc.recommendedLots), GoldHighlight)
                    CalcResult("RISK $", "$${formatPrice(calc.riskDollars)}", SellRed)
                    CalcResult("TP PROFIT", "+$${formatPrice(calc.potentialProfit)}", BuyGreen)
                }
            }
        }

        item {
            TerminalCard(borderColor = GoldBorderCard) {
                SectionHeader(
                    title = stringResource(R.string.dispatch_history_title).uppercase(Locale.US),
                    trailing = {
                        if (state.dispatchLogs.isNotEmpty()) {
                            Text(
                                text = "CLEAR",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SellRed,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(onClick = onClearHistory)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .testTag("clear_dispatch_history"),
                            )
                        }
                    },
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (state.dispatchLogs.isEmpty()) {
                    Text(
                        text = stringResource(R.string.empty_dispatches),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextDim,
                    )
                } else {
                    val fmt = SimpleDateFormat("MMM d, HH:mm", Locale.US)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.dispatchLogs.forEach { log ->
                            val statusColor = when (log.status) {
                                "SENT" -> BuyGreen
                                "FAILED" -> SellRed
                                else -> GoldHighlight
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ObsidianElevated)
                                    .border(1.dp, SignalBorder, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${log.direction} ${log.signalPair} @ ${formatPrice(log.entryPrice)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                    )
                                    Text(
                                        text = "${log.channel} • ${fmt.format(Date(log.timestampMillis))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextDim,
                                    )
                                }
                                Text(
                                    text = log.status,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = statusColor,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiBox(
    label: String,
    value: String,
    sub: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianElevated)
            .border(1.dp, SignalBorder, RoundedCornerShape(10.dp))
            .padding(12.dp),
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextDim)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, style = MaterialTheme.typography.titleLarge, color = valueColor)
        Text(text = sub, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
private fun CalcField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { next ->
            if (next.isEmpty() || next.matches(Regex("^\\d*\\.?\\d*$"))) onValueChange(next)
        },
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = MaterialTheme.typography.labelMedium.copy(color = TextPrimary),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GoldBorderGlow,
            unfocusedBorderColor = SignalBorder,
            focusedLabelColor = GoldHighlight,
            unfocusedLabelColor = TextMuted,
            cursorColor = GoldHighlight,
        ),
        modifier = modifier,
    )
}

@Composable
private fun CalcResult(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextDim)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
    }
}
