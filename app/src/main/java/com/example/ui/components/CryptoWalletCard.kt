package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CryptoCoin
import com.example.ui.theme.BuyGreen
import com.example.ui.theme.BuyGreenBg
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SignalBorder
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

private enum class WalletMode(val actionLabel: String) {
    DEPOSIT("DEPOSIT"),
    WITHDRAW("WITHDRAW"),
}

@Composable
fun CryptoWalletCard(
    creditName: String,
    activeCoin: CryptoCoin,
    activeNetwork: String,
    onSelectCoinAndNetwork: (coin: CryptoCoin, network: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var mode by remember { mutableStateOf(WalletMode.DEPOSIT) }
    var pickedCoin by remember { mutableStateOf<CryptoCoin?>(null) }

    val goldBrush = Brush.horizontalGradient(
        listOf(Color(0xFFB8860B), Color(0xFFF9D976), Color(0xFFB8860B))
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF080808))
            .border(1.dp, Color(0xFF2B2108), RoundedCornerShape(22.dp))
            .padding(18.dp)
            .testTag("crypto_wallet_card"),
    ) {
        // Header row: WALLET  •  ● CRYPTO
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "WALLET",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                ),
                color = Color(0xFFAAAAAA),
            )
            Text(
                text = "● CRYPTO",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = Color(0xFFF9D976),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "$0.00",
            style = MaterialTheme.typography.displayMedium.copy(
                fontFamily = PlayfairDisplayFontFamily,
                fontSize = 36.sp,
                fontWeight = FontWeight.Normal,
            ),
            color = TextPrimary,
            modifier = Modifier.testTag("wallet_balance_text"),
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "AVAILABLE BALANCE • EVERYBODY GET PAID",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                letterSpacing = 1.8.sp,
            ),
            color = Color(0xFF999999),
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Deposit / Withdraw mode toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val depositActive = mode == WalletMode.DEPOSIT
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .then(
                        if (depositActive) {
                            Modifier.background(goldBrush)
                        } else {
                            Modifier
                                .background(Color(0xFF1A1A1A))
                                .border(1.dp, Color(0xFF8A6D1F), RoundedCornerShape(14.dp))
                        }
                    )
                    .clickable { mode = WalletMode.DEPOSIT }
                    .testTag("wallet_mode_deposit"),
            ) {
                Text(
                    text = "↓ DEPOSIT",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp,
                    ),
                    color = if (depositActive) ObsidianBlack else Color(0xFFF9D976),
                )
            }

            val withdrawActive = mode == WalletMode.WITHDRAW
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .then(
                        if (withdrawActive) {
                            Modifier.background(goldBrush)
                        } else {
                            Modifier
                                .background(Color(0xFF1A1A1A))
                                .border(1.dp, Color(0xFF8A6D1F), RoundedCornerShape(14.dp))
                        }
                    )
                    .clickable { mode = WalletMode.WITHDRAW }
                    .testTag("wallet_mode_withdraw"),
            ) {
                Text(
                    text = "↑ WITHDRAW",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp,
                    ),
                    color = if (withdrawActive) ObsidianBlack else Color(0xFFF9D976),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Coin rows
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CryptoCoin.entries.forEach { coin ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0D0D0D))
                        .border(
                            1.dp,
                            if (coin == activeCoin) Color(0xFF8A6D1F) else Color(0xFF222222),
                            RoundedCornerShape(14.dp),
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = coin.symbol,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = TextPrimary,
                        )
                        Text(
                            text = "${coin.displayName} • ${coin.networks.joinToString(" / ")}",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = Color(0xFF888888),
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { pickedCoin = coin }
                            .testTag("wallet_action_${coin.symbol}"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFF9D976))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = mode.actionLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                ),
                                color = ObsidianBlack,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Public credit line (revenue split is private in admin only)
        Text(
            text = "Credit: $creditName",
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = PlayfairDisplayFontFamily,
                fontSize = 12.sp,
            ),
            color = Color(0xFFC9A94A),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("wallet_credit_text"),
        )
    }

    pickedCoin?.let { coin ->
        WalletActionSheet(
            coin = coin,
            mode = mode,
            initialNetwork = if (coin == activeCoin) activeNetwork else coin.networks.first(),
            onSaveSelection = { network ->
                onSelectCoinAndNetwork(coin, network)
                pickedCoin = null
            },
            onDismiss = { pickedCoin = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WalletActionSheet(
    coin: CryptoCoin,
    mode: WalletMode,
    initialNetwork: String,
    onSaveSelection: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedChain by remember(coin, initialNetwork) { mutableStateOf(initialNetwork) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianCard,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${mode.actionLabel} ${coin.symbol}",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                        ),
                        color = GoldPrimary,
                    )
                    Text(
                        text = "${coin.displayName} • Choose network chain",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = TextMuted,
                    )
                }
            }

            Text(
                text = "SELECT NETWORK CHAIN",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                color = TextMuted,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                coin.networks.forEach { chain ->
                    val selected = selectedChain.equals(chain, ignoreCase = true)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedChain = chain }
                            .testTag("wallet_sheet_chain_$chain"),
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) BuyGreenBg else ObsidianElevated)
                                .border(
                                    1.dp,
                                    if (selected) BuyGreen else SignalBorder,
                                    RoundedCornerShape(10.dp),
                                )
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                        ) {
                            Text(
                                text = if (coin.note.isNotEmpty() && coin.networks.size == 1) {
                                    "$chain · ${coin.note}"
                                } else {
                                    chain
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) BuyGreen else TextPrimary,
                            )
                        }
                    }
                }
            }

            // Honest provider slot notice (no fake wallet address or QR code)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianElevated)
                    .border(1.dp, GoldBorderSubtle, RoundedCornerShape(14.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.QrCode2,
                    contentDescription = "Provider QR slot",
                    tint = GoldHighlight,
                )
                Text(
                    text = "${mode.actionLabel} ${coin.symbol} ($selectedChain)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
                Text(
                    text = "Provider integration slot: connect NOWPayments or CoinPayments on your backend to generate live ${mode.actionLabel.lowercase()} addresses, QR codes, and process transfers. No wallet addresses or private keys are stored in this app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextDim,
                    textAlign = TextAlign.Center,
                )
            }

            Button(
                onClick = { onSaveSelection(selectedChain) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = ObsidianBlack,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("wallet_save_chain_button"),
            ) {
                Text(
                    text = "SAVE ${coin.symbol} ($selectedChain)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}
