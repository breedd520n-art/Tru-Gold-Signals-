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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.formatPrice
import com.example.ui.TruGoldUiState
import com.example.ui.components.BrokerConnectCard
import com.example.ui.components.BusinessRegistrationCard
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import com.example.data.CryptoCoin
import com.example.data.PaymentGateway
import com.example.ui.theme.BuyGreenBg
import com.example.ui.theme.ObsidianBlack
import androidx.compose.foundation.layout.defaultMinSize
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PerformanceScreen(
    state: TruGoldUiState,
    onUpdateCalculator: (balance: String, risk: String, sl: String, rr: String) -> Unit,
    onClearHistory: () -> Unit,
    onSelectGateway: (PaymentGateway) -> Unit = {},
    onSelectCryptoCoin: (CryptoCoin) -> Unit = {},
    onSelectCryptoNetwork: (String) -> Unit = {},
    onOpenCreatorDashboard: () -> Unit = {},
    onSaveBrokerConnect: (broker: String, login: String, password: String, server: String, executeSignal: Boolean) -> Unit = { _, _, _, _, _ -> },
    onDisconnectBroker: () -> Unit = {},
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
            BrokerConnectCard(
                config = state.integrationConfig.brokerConnect,
                mt5BridgeUrl = state.integrationConfig.mt5OptionUrl,
                isPasswordReadyInSession = state.isMt5PasswordReadyInSession,
                onSaveAndConnect = onSaveBrokerConnect,
                onDisconnect = onDisconnectBroker,
            )
        }

        item {
            val activeGateway = state.integrationConfig.activeGateway
            val rules = state.integrationConfig.paymentRules

            TerminalCard(borderColor = GoldBorderGlow.copy(alpha = 0.5f)) {
                SectionHeader(
                    title = "PAYMENT RULES",
                    accentGold = true,
                    trailing = {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BuyGreenBg)
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = rules.payoutMode.uppercase(Locale.US),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = BuyGreen,
                            )
                        }
                    },
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Credit: ${state.creditName}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = GoldHighlight,
                )
                Text(
                    text = "Gateway routing keeps payouts flowing across connected providers. Bank details are never stored in code.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Payment Rules status indicators
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianElevated)
                        .border(1.dp, SignalBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    PaymentRuleRow("Everybody gets paid", rules.everybodyGetPaid)
                    PaymentRuleRow("Never stop people money (failover ready)", rules.neverStopPeopleMoney)
                    PaymentRuleRow("Never disappoint people (automatic payouts)", rules.neverDisappointPeople)
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "PAYOUT GATEWAYS",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    rules.gateways.forEach { gateway ->
                        val selected = gateway == activeGateway
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) GoldPrimary else ObsidianElevated)
                                .border(
                                    1.dp,
                                    if (selected) GoldHighlight else SignalBorder,
                                    RoundedCornerShape(8.dp),
                                )
                                .clickable { onSelectGateway(gateway) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("gateway_${gateway.key}"),
                        ) {
                            Text(
                                text = gateway.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) ObsidianBlack else TextMuted,
                            )
                        }
                    }
                }

                val andreneBank = state.integrationConfig.creatorSettings.andreneBankPayout
                if (activeGateway == PaymentGateway.BANK_TRANSFER) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianElevated)
                            .border(1.dp, if (andreneBank.isConfigured) GoldBorderGlow else SignalBorder, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                            .testTag("bank_transfer_routing_card"),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "DIRECT BANK TRANSFER ROUTING",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                ),
                                color = GoldHighlight,
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (andreneBank.isConfigured) BuyGreenBg else ObsidianBlack)
                                    .border(1.dp, if (andreneBank.isConfigured) BuyGreen else SignalBorder, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = if (andreneBank.isConfigured) "ROUTING READY" else "AWAITING SETUP",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (andreneBank.isConfigured) BuyGreen else TextDim,
                                )
                            }
                        }
                        if (andreneBank.isConfigured) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Bank & Branch", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Text(
                                    text = "${andreneBank.bankName} • ${andreneBank.branch.ifBlank { "Main Branch" }}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimary,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Account Holder", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Text(
                                    text = andreneBank.accountHolder.ifBlank { "Andrene Ms Brouwney Brown" },
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = GoldHighlight,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Type / Account", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Text(
                                    text = "${andreneBank.accountType} (${andreneBank.maskedAccountNumber})",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = BuyGreen,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("SWIFT / BIC", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Text(
                                    text = andreneBank.swiftBic.ifBlank { "FCIBJMKN" },
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = GoldHighlight,
                                )
                            }
                            Text(
                                text = "Bank details stored encrypted on-device. Account numbers are securely masked in public views.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextDim,
                            )
                        } else {
                            Text(
                                text = "Bank routing details (CIBC, King Street) can be configured securely inside the PIN-locked Creator Dashboard.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextDim,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                val activeCoin = state.integrationConfig.activeCryptoCoin
                val activeNetwork = state.integrationConfig.activeCryptoNetwork
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "CRYPTO COINS & NETWORKS",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                    Text(
                        text = if (activeCoin.note.isNotEmpty()) {
                            "${activeCoin.symbol} • $activeNetwork (${activeCoin.note})"
                        } else {
                            "${activeCoin.symbol} • $activeNetwork"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldHighlight,
                        modifier = Modifier.testTag("selected_crypto_summary"),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    rules.coins.forEach { coin ->
                        val selected = coin == activeCoin
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectCryptoCoin(coin) }
                                .testTag("coin_${coin.symbol}"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) GoldPrimary else ObsidianElevated)
                                    .border(
                                        1.dp,
                                        if (selected) GoldHighlight else SignalBorder,
                                        RoundedCornerShape(8.dp),
                                    )
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                            ) {
                                Text(
                                    text = coin.symbol,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) ObsidianBlack else TextMuted,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    activeCoin.networks.forEach { network ->
                        val selected = network.equals(activeNetwork, ignoreCase = true)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectCryptoNetwork(network) }
                                .testTag("network_${activeCoin.symbol}_$network"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) BuyGreenBg else ObsidianElevated)
                                    .border(
                                        1.dp,
                                        if (selected) BuyGreen else SignalBorder,
                                        RoundedCornerShape(8.dp),
                                    )
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    text = if (activeCoin.note.isNotEmpty() && activeCoin.networks.size == 1) {
                                        "$network · ${activeCoin.note}"
                                    } else {
                                        network
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (selected) BuyGreen else TextDim,
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "Wallet addresses are never stored in app code. Live crypto transfers require connecting a provider backend.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )
            }
        }

        item {
            val pricing = state.integrationConfig.pricingPolicy
            TerminalCard(borderColor = GoldBorderGlow.copy(alpha = 0.5f)) {
                SectionHeader(
                    title = "PRICING",
                    accentGold = true,
                    trailing = {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BuyGreenBg)
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = "LOW PRICE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = BuyGreen,
                            )
                        }
                    },
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Simple pay-as-you-go pricing — no expensive plans.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianElevated)
                        .border(1.dp, SignalBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                        .testTag("pricing_policy_card"),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    PaymentRuleRow("Reasonable pricing", pricing.reasonable)
                    PaymentRuleRow("No expensive fees", !pricing.expensive)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Credits", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Text(
                            text = if (pricing.credits == "low_price") "Low price" else pricing.credits,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldHighlight,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Data usage", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Text(
                            text = if (pricing.dataUsage == "small_fee_per_use") {
                                "Small fee per use"
                            } else {
                                pricing.dataUsage
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldHighlight,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Final rates and billing apply once your live payment provider is connected.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )
            }
        }

        item {
            BusinessRegistrationCard()
        }

        item {
            TerminalCard(borderColor = GoldBorderGlow.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenCreatorDashboard)
                        .padding(vertical = 8.dp)
                        .testTag("open_creator_dashboard_button"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Creator Dashboard (Private)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldHighlight,
                        )
                        Text(
                            text = "PIN-locked owner access • Web3 pool • AdSense prep",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextDim,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(GoldPrimary)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = "OPEN",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianBlack,
                        )
                    }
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

@Composable
private fun PaymentRuleRow(label: String, enabled: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
        )
        Text(
            text = if (enabled) "● ON" else "OFF",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (enabled) BuyGreen else TextDim,
        )
    }
}
