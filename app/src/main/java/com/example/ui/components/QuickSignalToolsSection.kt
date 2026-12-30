package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MarketAnalysisReadout
import com.example.data.QuickSignalSnapshot
import com.example.data.SignalDirection
import com.example.data.formatPrice
import com.example.data.sampleTopTraders
import com.example.ui.theme.BuyGreen
import com.example.ui.theme.BuyGreenBg
import com.example.ui.theme.GoldBorderCard
import com.example.ui.theme.GoldBorderGlow
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SellRed
import com.example.ui.theme.SellRedBg
import com.example.ui.theme.SignalBorder
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun QuickSignalToolsSection(
    quickSignal: QuickSignalSnapshot?,
    analysis: MarketAnalysisReadout?,
    alerts: List<String>,
    creditsBalance: Int,
    onGetSignal: () -> Unit,
    onAnalyzeMarket: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Live Signals Generator Card
        TerminalCard(borderColor = GoldBorderGlow.copy(alpha = 0.55f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Bolt,
                        contentDescription = "Live Signals",
                        tint = GoldHighlight,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "LIVE SIGNALS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                        ),
                        color = GoldHighlight,
                    )
                }
                Text(
                    text = "10 Credits / signal",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (quickSignal == null) {
                Text(
                    text = "Waiting for signal...",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.testTag("quick_signal_waiting_text"),
                )
            } else {
                val isBuy = quickSignal.direction == SignalDirection.BUY
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianElevated)
                        .border(1.dp, if (isBuy) BuyGreen.copy(alpha = 0.5f) else SellRed.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                        .testTag("quick_signal_result"),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "${if (isBuy) "BUY" else "SELL"} ${quickSignal.pair}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isBuy) BuyGreen else SellRed,
                    )
                    Text(
                        text = "Entry: ${formatPrice(quickSignal.entryPrice)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = "TP: ${formatPrice(quickSignal.takeProfit)} • SL: ${formatPrice(quickSignal.stopLoss)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldHighlight,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onGetSignal,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BuyGreen,
                    contentColor = ObsidianBlack,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("get_quick_signal_button"),
            ) {
                Text(
                    text = if (creditsBalance >= 10) "GET SIGNAL (10 CREDITS)" else "GET SIGNAL • NEED CREDITS",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    ),
                )
            }
        }

        // 2. Indicator-Based Market Analysis Card
        TerminalCard(borderColor = GoldBorderCard) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Analytics,
                        contentDescription = "Market Analysis",
                        tint = GoldHighlight,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "MARKET ANALYSIS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                        ),
                        color = GoldHighlight,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(ObsidianElevated)
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "INDICATORS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (analysis == null) {
                Text(
                    text = "Tap analyze — read di market fi yuh",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.testTag("market_analysis_prompt"),
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (analysis.isBullish) BuyGreenBg else SellRedBg)
                        .padding(10.dp)
                        .testTag("market_analysis_result"),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = analysis.trendLabel,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (analysis.isBullish) BuyGreen else SellRed,
                    )
                    Text(
                        text = "Confidence: ${analysis.confidencePercent}% • ${analysis.summary}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onAnalyzeMarket,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BuyGreen,
                    contentColor = ObsidianBlack,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("analyze_market_button"),
            ) {
                Text(
                    text = "ANALYZE MARKET",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    ),
                )
            }
        }

        // 3. Top Traders Leaderboard Card (labeled sample figures)
        TerminalCard(borderColor = GoldBorderCard) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EmojiEvents,
                        contentDescription = "Top Traders",
                        tint = GoldHighlight,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "TOP TRADERS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                        ),
                        color = GoldHighlight,
                    )
                }
                Text(
                    text = "SAMPLE BOARD",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                sampleTopTraders.forEach { trader ->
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
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "#${trader.rank}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (trader.rank == 1) GoldPrimary else TextMuted,
                            )
                            Text(
                                text = trader.name,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = TextPrimary,
                            )
                        }
                        Text(
                            text = trader.profitDisplay,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = BuyGreen,
                        )
                    }
                }
            }
        }

        // 4. Notifications Card
        TerminalCard(borderColor = GoldBorderCard) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = "Notifications",
                    tint = GoldHighlight,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "NOTIFICATIONS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    ),
                    color = GoldHighlight,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (alerts.isEmpty()) {
                Text(
                    text = "No new alerts",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.testTag("notifications_empty_text"),
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.testTag("notifications_list"),
                ) {
                    alerts.take(4).forEach { note ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(ObsidianElevated)
                                .border(1.dp, SignalBorder, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}
