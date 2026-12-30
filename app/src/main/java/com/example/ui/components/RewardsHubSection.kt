package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RewardsAccountState
import com.example.data.formatPrice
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
import com.example.ui.theme.SignalBorder
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun RewardsHubSection(
    rewards: RewardsAccountState,
    onBuyCredits: (amount: Int, priceDollars: Int) -> Unit,
    onSubscribePlan: (plan: String, bonusCredits: Int, priceDollars: Int) -> Unit,
    onEarnTraffic: () -> Unit,
    onCopyReferralCode: (String) -> Unit,
    onRequestWithdraw: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Credits Card
        TerminalCard(borderColor = GoldBorderGlow.copy(alpha = 0.55f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Diamond,
                    contentDescription = "Credits",
                    tint = GoldHighlight,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "CREDITS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    ),
                    color = GoldHighlight,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Balance:", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                Text(
                    text = "${rewards.credits}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = GoldHighlight,
                    modifier = Modifier.testTag("credits_balance_text"),
                )
                Text("Credits", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GreenActionButton(
                    text = "500 Credits · $5",
                    onClick = { onBuyCredits(500, 5) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("buy_credits_500_button"),
                )
                GreenActionButton(
                    text = "1200 Credits · $10",
                    onClick = { onBuyCredits(1200, 10) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("buy_credits_1200_button"),
                )
            }
        }

        // 2. Subscription Card
        TerminalCard(borderColor = GoldBorderCard) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WorkspacePremium,
                        contentDescription = "Subscription",
                        tint = GoldHighlight,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "SUBSCRIPTION",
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
                        .background(if (rewards.subscriptionPlan == "FREE") ObsidianElevated else BuyGreenBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "Plan: ${rewards.subscriptionPlan}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (rewards.subscriptionPlan == "FREE") TextMuted else BuyGreen,
                        modifier = Modifier.testTag("subscription_status_text"),
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Basic $5/mo • Pro $10/mo • VIP $20/mo",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PlanChip("Basic $5", rewards.subscriptionPlan == "BASIC") {
                    onSubscribePlan("BASIC", 400, 5)
                }
                PlanChip("Pro $10", rewards.subscriptionPlan == "PRO") {
                    onSubscribePlan("PRO", 1000, 10)
                }
                PlanChip("VIP $20", rewards.subscriptionPlan == "VIP") {
                    onSubscribePlan("VIP", 2500, 20)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            GreenActionButton(
                text = "SUBSCRIBE PRO $10",
                onClick = { onSubscribePlan("PRO", 1000, 10) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("subscribe_pro_button"),
            )
        }

        // 3. Traffic Money Card
        TerminalCard(borderColor = GoldBorderCard) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.PlayArrow,
                    contentDescription = "Traffic Money",
                    tint = BuyGreen,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "TRAFFIC MONEY",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    ),
                    color = GoldHighlight,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Views: ${rewards.trafficViews} • Earned: $${formatPrice(rewards.trafficEarned)}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                modifier = Modifier.testTag("traffic_money_text"),
            )
            Text(
                text = "Rewards organic app views (never incentivized ad clicks).",
                style = MaterialTheme.typography.labelSmall,
                color = TextDim,
            )
            Spacer(modifier = Modifier.height(10.dp))
            GreenActionButton(
                text = "WATCH / EARN (+100 VIEWS)",
                onClick = onEarnTraffic,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("watch_earn_button"),
            )
        }

        // 4. Family / Referral Card
        TerminalCard(borderColor = GoldBorderGlow.copy(alpha = 0.55f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.GroupAdd,
                            contentDescription = "Family referral",
                            tint = GoldHighlight,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "FAMILY / REFERRAL",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp,
                            ),
                            color = GoldHighlight,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Your Code:", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        Text(
                            text = rewards.referralCode,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = GoldPrimary,
                            modifier = Modifier.testTag("referral_code_text"),
                        )
                    }
                    Text(
                        text = "Bring people, earn 20% automatic",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextDim,
                    )
                }

                OutlinedButton(
                    onClick = { onCopyReferralCode(rewards.referralCode) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("copy_referral_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Copy referral code",
                        tint = GoldHighlight,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("COPY", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = GoldHighlight)
                }
            }
        }

        // 5. App Earnings Wallet Card
        TerminalCard(borderColor = GoldBorderCard) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.AccountBalanceWallet,
                    contentDescription = "App Earnings Wallet",
                    tint = GoldHighlight,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "WALLET • APP EARNINGS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    ),
                    color = GoldHighlight,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$${formatPrice(rewards.appEarningsWallet)}",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = TextPrimary,
                modifier = Modifier.testTag("app_earnings_wallet_text"),
            )
            if (rewards.pendingWithdrawals > 0) {
                Text(
                    text = "${rewards.pendingWithdrawals} pending withdrawal request(s)",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldHighlight,
                )
            }
            Text(
                text = "Demo preview balances saved locally. Connect your live payment provider to bill or settle real payouts.",
                style = MaterialTheme.typography.labelSmall,
                color = TextDim,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onRequestWithdraw,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SellRed,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("app_earnings_withdraw_button"),
            ) {
                Text(
                    text = "WITHDRAW",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                    ),
                )
            }
        }
    }
}

@Composable
private fun GreenActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = BuyGreen,
            contentColor = ObsidianBlack,
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.height(48.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
            ),
        )
    }
}

@Composable
private fun PlanChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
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
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (selected) ObsidianBlack else TextMuted,
            )
        }
    }
}
