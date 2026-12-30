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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CryptoCoin
import com.example.data.Timeframe
import com.example.data.TradingSignal
import com.example.data.formatPrice
import com.example.data.formatSignedPercent
import com.example.ui.TruGoldUiState
import com.example.ui.components.BezzlePulseOrb
import com.example.ui.components.CommunityHubSection
import com.example.ui.components.CryptoWalletCard
import com.example.ui.components.GoldCandlestickChart
import com.example.ui.components.OrovaGoldVaultCard
import com.example.ui.components.QuickSignalToolsSection
import com.example.ui.components.RewardsHubSection
import com.example.ui.theme.BuyGreen
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlayfairDisplayFontFamily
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
    onSelectWalletCoinAndNetwork: (CryptoCoin, String) -> Unit = { _, _ -> },
    onBuyCredits: (amount: Int, priceDollars: Int) -> Unit = { _, _ -> },
    onSubscribePlan: (plan: String, bonusCredits: Int, priceDollars: Int) -> Unit = { _, _, _ -> },
    onEarnTraffic: () -> Unit = {},
    onCopyReferralCode: (String) -> Unit = {},
    onRequestWithdraw: () -> Unit = {},
    onGetQuickSignal: () -> Unit = {},
    onAnalyzeMarket: () -> Unit = {},
    onLoginProfile: (String) -> Unit = {},
    onOpenAdminPanel: () -> Unit = {},
    onSelectQuickPayment: (String) -> Unit = {},
    onJoinLiveRoom: () -> Unit = {},
    onSendChatMessage: (String) -> Unit = {},
    onInstallApp: () -> Unit = {},
    onBuyOrovaGold: (Double) -> Unit = {},
    onSellOrovaGold: (Double) -> Unit = {},
    onGoldToCard: () -> Unit = {},
    onRefreshOrovaPrice: () -> Unit = {},
    onOpenOrovaVault: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Primary Hero Card (exact match to user's HTML snippet)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF1A1405), Color(0xFF050505)),
                            radius = 900f,
                        )
                    )
                    .border(1.dp, Color(0xFF2B2108), RoundedCornerShape(22.dp))
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column {
                        Text(
                            text = "SIGNAL STRENGTH",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 2.0.sp,
                            ),
                            color = TextMuted,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${state.convictionScore} / 100",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = TextPrimary,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "BEZZLEPULSE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 2.0.sp,
                            ),
                            color = TextMuted,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "● ACTIVE",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                            ),
                            color = GoldHighlight,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Glowing centered BezzlePulse Orb
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    BezzlePulseOrb(
                        verdictTitle = state.verdictTitle,
                        changePercent = state.changePercent,
                        subtitle = state.verdictSubtitle,
                        modifier = Modifier.size(264.dp),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Entry Zone & Target row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column {
                        Text(
                            text = "ENTRY ZONE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 2.0.sp,
                            ),
                            color = TextMuted,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = state.entryZoneText,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "TARGET",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 2.0.sp,
                            ),
                            color = TextMuted,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "↑ ${formatPrice(state.targetPrice)} ↑",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = BuyGreen,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3 Stat Tiles: RSI, MACD, VOLUME
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatTile(
                        label = "RSI",
                        value = state.rsiIndicator?.shortValue ?: "68.4",
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        label = "MACD",
                        value = state.macdIndicator?.shortValue ?: "+4.21",
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        label = "VOLUME",
                        value = state.volumeIndicator?.shortValue ?: "1.8M",
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Full-width Metallic Gold EXECUTE SIGNAL button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFB8860B), Color(0xFFF9D976), Color(0xFFB8860B))
                            )
                        )
                        .clickable(enabled = !state.isSendingTelegram, onClick = onExecuteSignal)
                        .testTag("execute_signal_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (state.isSendingTelegram) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = ObsidianBlack,
                        )
                    } else {
                        Text(
                            text = "EXECUTE SIGNAL →",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                letterSpacing = 2.0.sp,
                            ),
                            color = ObsidianBlack,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Public credit line (revenue share split is private in admin only)
                Text(
                    text = "Credit: ${state.creditName}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                    ),
                    color = Color(0xFFC9A94A),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("credit_text"),
                )
            }
        }

        // 2. XAU / USD Gold Spot Card (exact match to bottom card in user's HTML)
        item {
            val isUp = state.priceDelta >= 0
            val sign = if (isUp) "+" else ""
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF080808))
                    .border(1.dp, Color(0xFF2B2108), RoundedCornerShape(22.dp))
                    .padding(18.dp),
            ) {
                Text(
                    text = "XAU / USD",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 16.sp,
                        letterSpacing = 1.0.sp,
                    ),
                    color = TextPrimary,
                )
                Text(
                    text = "GOLD SPOT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        letterSpacing = 2.0.sp,
                    ),
                    color = TextMuted,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatPrice(state.currentPrice),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Normal,
                    ),
                    color = TextPrimary,
                )
                Text(
                    text = "$sign${String.format(Locale.US, "%.2f", state.priceDelta)} (${formatSignedPercent(state.changePercent)})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isUp) BuyGreen else SellRed,
                )

                Spacer(modifier = Modifier.height(14.dp))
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
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) Color(0xFF3A2D08) else Color.Transparent)
                                .clickable { onSelectTimeframe(tf) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("tf_${tf.label}"),
                        ) {
                            Text(
                                text = tf.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                ),
                                color = if (selected) GoldHighlight else TextDim,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                GoldCandlestickChart(
                    candles = state.candles,
                    entryLabel = "2,381.20",
                    confidencePercent = state.convictionScore,
                    height = 220.dp,
                )
            }
        }

        // 3. Crypto Wallet Card (Deposit / Withdraw across supported chains)
        item {
            CryptoWalletCard(
                creditName = state.creditName,
                activeCoin = state.integrationConfig.activeCryptoCoin,
                activeNetwork = state.integrationConfig.activeCryptoNetwork,
                onSelectCoinAndNetwork = onSelectWalletCoinAndNetwork,
            )
        }

        // 3b. Orova Gold Vault Card (Buy / Sell gold & stage for Black Card spend)
        item {
            OrovaGoldVaultCard(
                vault = state.integrationConfig.orovaGoldVault,
                liveGoldOz = state.orovaLiveGoldOz,
                isFetchingPrice = state.isFetchingOrovaPrice,
                priceUnavailable = state.orovaPriceUnavailable,
                lastLog = state.orovaLastLog,
                onRefreshLivePrice = onRefreshOrovaPrice,
                onOpenVault = onOpenOrovaVault,
                onBuyGold = onBuyOrovaGold,
                onSellGold = onSellOrovaGold,
                onGoldToCard = onGoldToCard,
            )
        }

        // 4. Credits, Subscription, Traffic Money, Family Referral & App Earnings Wallet
        item {
            RewardsHubSection(
                rewards = state.integrationConfig.rewardsAccount,
                onBuyCredits = onBuyCredits,
                onSubscribePlan = onSubscribePlan,
                onEarnTraffic = onEarnTraffic,
                onCopyReferralCode = onCopyReferralCode,
                onRequestWithdraw = onRequestWithdraw,
            )
        }

        // 5. Live Signals Generator, Market Analysis, Top Traders & Notifications
        item {
            QuickSignalToolsSection(
                quickSignal = state.quickSignal,
                analysis = state.marketAnalysis,
                alerts = state.quickNotifications,
                creditsBalance = state.integrationConfig.rewardsAccount.credits,
                onGetSignal = onGetQuickSignal,
                onAnalyzeMarket = onAnalyzeMarket,
            )
        }

        // 6. Login, Payment Methods, Live Room, Community Chat & Install Info
        item {
            CommunityHubSection(
                profileName = state.profileName,
                selectedPaymentMethod = state.selectedQuickPayment,
                liveWatchers = state.liveWatchers,
                liveRoomJoined = state.liveRoomJoined,
                chatMessages = state.communityChat,
                onLogin = onLoginProfile,
                onOpenAdminPanel = onOpenAdminPanel,
                onSelectPayment = onSelectQuickPayment,
                onJoinLive = onJoinLiveRoom,
                onSendChat = onSendChatMessage,
                onInstallApp = onInstallApp,
            )
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0D0D0D))
            .border(1.dp, Color(0xFF222222), RoundedCornerShape(14.dp))
            .padding(12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = Color(0xFF888888),
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = PlayfairDisplayFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = TextPrimary,
        )
    }
}
