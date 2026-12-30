package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrovaGoldVaultState
import com.example.data.formatPrice
import com.example.ui.theme.BuyGreen
import com.example.ui.theme.BuyGreenBg
import com.example.ui.theme.GoldBorderGlow
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SignalBorder
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlin.math.roundToInt

@Composable
fun OrovaGoldVaultCard(
    vault: OrovaGoldVaultState,
    liveGoldOz: Double?,
    isFetchingPrice: Boolean,
    priceUnavailable: Boolean,
    lastLog: String?,
    onRefreshLivePrice: () -> Unit,
    onOpenVault: () -> Unit,
    onBuyGold: (Double) -> Unit,
    onSellGold: (Double) -> Unit,
    onGoldToCard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var amountInput by remember { mutableStateOf("100") }
    val amountUsd = amountInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    val effectiveOzPrice = liveGoldOz ?: vault.goldPricePerOz
    val pricePerGram = effectiveOzPrice / OrovaGoldVaultState.TROY_OZ_GRAMS
    val roundedValue = (vault.goldGrams * pricePerGram).roundToInt()

    val goldBrush = Brush.horizontalGradient(
        listOf(Color(0xFFB8860B), Color(0xFFF9D976), Color(0xFFB8860B))
    )

    TerminalCard(
        borderColor = Color(0xFFD4AF37).copy(alpha = 0.85f),
        modifier = modifier.testTag("orova_gold_vault_card"),
    ) {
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
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = "Orova Vault",
                    tint = Color(0xFFD4AF37),
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "OROVA VAULT",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    ),
                    color = GoldHighlight,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (liveGoldOz != null) BuyGreenBg else ObsidianElevated)
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = if (liveGoldOz != null) "LIVE XAU" else "PREVIEW",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (liveGoldOz != null) BuyGreen else GoldHighlight,
                    )
                }
                IconButton(
                    onClick = onRefreshLivePrice,
                    modifier = Modifier.testTag("orova_refresh_price_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh live gold price",
                        tint = if (isFetchingPrice) GoldPrimary else TextMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Live gold per-gram readout + Black Card summary line
        Text(
            text = when {
                liveGoldOz != null -> "Gold: $${"%.2f".format(pricePerGram)}/g live"
                priceUnavailable -> "Gold: price unavailable (ref $${"%,d".format(effectiveOzPrice.roundToInt())}/oz)"
                isFetchingPrice -> "Gold: loading live price..."
                else -> "Gold: $${"%.2f".format(pricePerGram)}/g ref"
            },
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (liveGoldOz != null) BuyGreen else TextMuted,
            modifier = Modifier.testTag("orova_gold_price_text"),
        )
        Text(
            text = "Black Card • USDT/USDC • High Limit",
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Spot: $${"%,d".format(effectiveOzPrice.roundToInt())} / oz",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
            Text(
                text = "Vault USD: $${formatPrice(vault.vaultCashUsd)}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = BuyGreen,
                modifier = Modifier.testTag("orova_vault_cash_text"),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianElevated)
                .border(1.dp, GoldBorderSubtle, RoundedCornerShape(12.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("YOUR GOLD", style = MaterialTheme.typography.labelSmall, color = TextDim)
                Text(
                    text = "${"%.2f".format(vault.goldGrams)}g",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = GoldHighlight,
                    modifier = Modifier.testTag("orova_gold_grams_text"),
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("EST. VALUE", style = MaterialTheme.typography.labelSmall, color = TextDim)
                Text(
                    text = "$${"%,d".format(roundedValue)}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = TextPrimary,
                    modifier = Modifier.testTag("orova_gold_value_text"),
                )
            }
        }

        if (vault.cardReadyUsd > 0.0) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Black Card Ready: $${formatPrice(vault.cardReadyUsd)}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = GoldHighlight,
                modifier = Modifier.testTag("orova_card_ready_text"),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = amountInput,
            onValueChange = { next ->
                if (next.isEmpty() || next.matches(Regex("^\\d*\\.?\\d*$"))) amountInput = next
            },
            label = { Text("Amount USD", style = MaterialTheme.typography.labelSmall) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldBorderGlow,
                unfocusedBorderColor = SignalBorder,
                focusedLabelColor = GoldHighlight,
                unfocusedLabelColor = TextMuted,
                cursorColor = GoldHighlight,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("orova_amount_input"),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = { if (amountUsd > 0.0) onBuyGold(amountUsd) },
                colors = ButtonDefaults.buttonColors(containerColor = BuyGreen, contentColor = ObsidianBlack),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("orova_buy_gold_button"),
            ) {
                Text(
                    text = "BUY GOLD",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
            Button(
                onClick = { if (amountUsd > 0.0) onSellGold(amountUsd) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = ObsidianBlack),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("orova_sell_gold_button"),
            ) {
                Text(
                    text = "SELL GOLD",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onGoldToCard,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = ObsidianBlack),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(goldBrush)
                .testTag("orova_gold_to_card_button"),
        ) {
            Icon(
                imageVector = Icons.Outlined.CreditCard,
                contentDescription = "Transfer to Black Card",
                tint = ObsidianBlack,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "GOLD → CARD BALANCE",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                ),
                color = ObsidianBlack,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onOpenVault,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.75f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("orova_open_vault_button"),
        ) {
            Text(
                text = "OPEN VAULT",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                ),
                color = GoldHighlight,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = "Open Orova Vault domain",
                tint = GoldHighlight,
                modifier = Modifier.size(16.dp),
            )
        }

        if (!lastLog.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = lastLog,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = GoldHighlight,
                modifier = Modifier.testTag("orova_last_log_text"),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Live spot feed via api.gold-api.com/price/XAU. Set your Orova Vault domain & backend API in GO LIVE.",
            style = MaterialTheme.typography.labelSmall,
            color = TextDim,
        )
    }
}
