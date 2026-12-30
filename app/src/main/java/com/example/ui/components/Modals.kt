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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FeedMode
import com.example.data.IntegrationConfig
import com.example.data.SignalDirection
import com.example.data.Timeframe
import com.example.data.TradingSignal
import com.example.data.formatPrice
import com.example.ui.theme.BuyGreen
import com.example.ui.theme.BuyGreenBg
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SellRed
import com.example.ui.theme.SellRedBg
import com.example.ui.theme.SignalBorder
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntegrationsSheet(
    currentConfig: IntegrationConfig,
    feedMode: FeedMode,
    feedStatusNote: String,
    onSave: (IntegrationConfig) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var token by remember(currentConfig) { mutableStateOf(currentConfig.telegramToken) }
    var chatId by remember(currentConfig) { mutableStateOf(currentConfig.telegramChatId) }
    var priceApi by remember(currentConfig) { mutableStateOf(currentConfig.priceApiUrl) }
    var wsUrl by remember(currentConfig) { mutableStateOf(currentConfig.websocketUrl) }
    var bezzleTraderUrl by remember(currentConfig) { mutableStateOf(currentConfig.bezzleTraderUrl) }
    var mt5Url by remember(currentConfig) { mutableStateOf(currentConfig.mt5OptionUrl) }
    var masterUrl by remember(currentConfig) { mutableStateOf(currentConfig.masterSystemUrl) }
    var orovaDomainUrl by remember(currentConfig) { mutableStateOf(currentConfig.orovaDomainUrl) }
    var orovaApiBaseUrl by remember(currentConfig) { mutableStateOf(currentConfig.orovaApiBaseUrl) }
    var selectedCoin by remember(currentConfig) { mutableStateOf(currentConfig.activeCryptoCoin) }
    var selectedNetwork by remember(currentConfig) { mutableStateOf(currentConfig.activeCryptoNetwork) }
    var showToken by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianCard,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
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
                        text = stringResource(R.string.integrations_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = GoldPrimary,
                    )
                    Text(
                        text = "Credit: Andrene Ms Brouwney Brown • Plug in external systems below.",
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianElevated)
                    .border(1.dp, GoldBorderSubtle, RoundedCornerShape(10.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ACTIVE FEED", style = MaterialTheme.typography.labelSmall, color = TextDim)
                    Text(feedStatusNote, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }
                Text(
                    text = feedMode.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (feedMode == FeedMode.SIMULATED) GoldPrimary else BuyGreen,
                )
            }

            ConfigTextField(
                label = stringResource(R.string.label_telegram_token),
                value = token,
                onValueChange = { token = it },
                placeholder = "123456:ABC-DEF...",
                visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showToken = !showToken }) {
                        Icon(
                            imageVector = if (showToken) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = "Toggle token visibility",
                            tint = TextMuted,
                        )
                    }
                },
                modifier = Modifier.testTag("input_telegram_token"),
            )

            ConfigTextField(
                label = stringResource(R.string.label_telegram_chat_id),
                value = chatId,
                onValueChange = { chatId = it },
                placeholder = "-1001234567890",
                modifier = Modifier.testTag("input_telegram_chat_id"),
            )

            ConfigTextField(
                label = stringResource(R.string.label_price_api_url),
                value = priceApi,
                onValueChange = { priceApi = it },
                placeholder = "https://api.example.com/xauusd",
                keyboardType = KeyboardType.Uri,
                modifier = Modifier.testTag("input_price_api"),
            )

            ConfigTextField(
                label = stringResource(R.string.label_websocket_url),
                value = wsUrl,
                onValueChange = { wsUrl = it },
                placeholder = "wss://stream.example.com/xauusd",
                keyboardType = KeyboardType.Uri,
                modifier = Modifier.testTag("input_ws_url"),
            )

            ConfigTextField(
                label = "Bezzle Trader URL",
                value = bezzleTraderUrl,
                onValueChange = { bezzleTraderUrl = it },
                placeholder = "https://trader.example.com",
                keyboardType = KeyboardType.Uri,
                modifier = Modifier.testTag("input_bezzle_trader_url"),
            )

            ConfigTextField(
                label = "MT5 Option URL",
                value = mt5Url,
                onValueChange = { mt5Url = it },
                placeholder = "https://mt5.example.com",
                keyboardType = KeyboardType.Uri,
                modifier = Modifier.testTag("input_mt5_url"),
            )

            ConfigTextField(
                label = "Master System URL",
                value = masterUrl,
                onValueChange = { masterUrl = it },
                placeholder = "https://master.example.com",
                keyboardType = KeyboardType.Uri,
                modifier = Modifier.testTag("input_master_url"),
            )

            ConfigTextField(
                label = "Orova Vault Domain URL",
                value = orovaDomainUrl,
                onValueChange = { orovaDomainUrl = it },
                placeholder = "https://your-orova-domain.com",
                keyboardType = KeyboardType.Uri,
                modifier = Modifier.testTag("input_orova_domain_url"),
            )

            ConfigTextField(
                label = "Orova Backend API URL",
                value = orovaApiBaseUrl,
                onValueChange = { orovaApiBaseUrl = it },
                placeholder = "https://your-backend.com",
                keyboardType = KeyboardType.Uri,
                modifier = Modifier.testTag("input_orova_api_url"),
            )

            // Payment Rules & Gateways (revenue split is private in admin only; no bank details in code)
            var selectedGateway by remember(currentConfig) { mutableStateOf(currentConfig.activeGateway) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianElevated)
                    .border(1.dp, GoldBorderSubtle, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "PAYMENT RULES & GATEWAYS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    ),
                    color = GoldPrimary,
                )
                Text(
                    text = "Automatic payouts across Stripe, PayPal, WiPay, Lynk & Bank Transfer. Bank details stay securely in each provider—never inside app code.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    com.example.data.PaymentGateway.entries.forEach { gateway ->
                        val active = selectedGateway == gateway
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) GoldPrimary else ObsidianCard)
                                .border(
                                    1.dp,
                                    if (active) GoldPrimary else SignalBorder,
                                    RoundedCornerShape(8.dp),
                                )
                                .clickable { selectedGateway = gateway }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                .testTag("sheet_gateway_${gateway.key}"),
                        ) {
                            Text(
                                text = gateway.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) ObsidianBlack else TextMuted,
                            )
                        }
                    }
                }
                Text(
                    text = "CRYPTO COINS & NETWORKS",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    com.example.data.CryptoCoin.entries.forEach { coin ->
                        val active = selectedCoin == coin
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) GoldPrimary else ObsidianCard)
                                .border(
                                    1.dp,
                                    if (active) GoldPrimary else SignalBorder,
                                    RoundedCornerShape(8.dp),
                                )
                                .clickable {
                                    selectedCoin = coin
                                    if (coin.networks.none { it.equals(selectedNetwork, ignoreCase = true) }) {
                                        selectedNetwork = coin.networks.first()
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                .testTag("sheet_coin_${coin.symbol}"),
                        ) {
                            Text(
                                text = coin.symbol,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) ObsidianBlack else TextMuted,
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    selectedCoin.networks.forEach { network ->
                        val active = selectedNetwork.equals(network, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) BuyGreen.copy(alpha = 0.14f) else ObsidianCard)
                                .border(
                                    1.dp,
                                    if (active) BuyGreen else SignalBorder,
                                    RoundedCornerShape(8.dp),
                                )
                                .clickable { selectedNetwork = network }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("sheet_network_${selectedCoin.symbol}_$network"),
                        ) {
                            Text(
                                text = if (selectedCoin.note.isNotEmpty() && selectedCoin.networks.size == 1) {
                                    "$network (${selectedCoin.note})"
                                } else {
                                    network
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (active) BuyGreen else TextDim,
                            )
                        }
                    }
                }
            }

            Text(
                text = "Leave Price API and WebSocket blank to use the built-in demo XAU/USD feed. Only HTTPS / WSS endpoints are accepted.",
                style = MaterialTheme.typography.labelSmall,
                color = TextDim,
            )

            Button(
                onClick = {
                    onSave(
                        IntegrationConfig(
                            telegramToken = token.trim(),
                            telegramChatId = chatId.trim(),
                            priceApiUrl = priceApi.trim(),
                            websocketUrl = wsUrl.trim(),
                            bezzleTraderUrl = bezzleTraderUrl.trim(),
                            mt5OptionUrl = mt5Url.trim(),
                            masterSystemUrl = masterUrl.trim(),
                            orovaDomainUrl = orovaDomainUrl.trim(),
                            orovaApiBaseUrl = orovaApiBaseUrl.trim(),
                            payoutProvider = selectedGateway.key,
                            selectedCryptoCoin = selectedCoin.symbol,
                            selectedCryptoNetwork = selectedNetwork,
                            andrenePayoutAccountId = currentConfig.andrenePayoutAccountId,
                            bishmeezyPayoutAccountId = currentConfig.bishmeezyPayoutAccountId,
                            creatorSettings = currentConfig.creatorSettings,
                            brokerConnect = currentConfig.brokerConnect,
                            rewardsAccount = currentConfig.rewardsAccount,
                            orovaGoldVault = currentConfig.orovaGoldVault,
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = ObsidianBlack,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_integrations_button"),
            ) {
                Text(
                    text = stringResource(R.string.btn_save),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSignalSheet(
    currentPrice: Double,
    onCreate: (
        direction: SignalDirection,
        entry: Double,
        tp: Double,
        sl: Double,
        timeframe: Timeframe,
        title: String,
        notes: String,
        confidence: Int,
    ) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var direction by remember { mutableStateOf(SignalDirection.BUY) }
    var timeframe by remember { mutableStateOf(Timeframe.M15) }
    var title by remember { mutableStateOf("") }
    var entryText by remember { mutableStateOf(String.format(Locale.US, "%.2f", currentPrice)) }
    var tpText by remember { mutableStateOf(String.format(Locale.US, "%.2f", currentPrice + 13.5)) }
    var slText by remember { mutableStateOf(String.format(Locale.US, "%.2f", currentPrice - 8.5)) }
    var notes by remember { mutableStateOf("") }
    var confidence by remember { mutableFloatStateOf(88f) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianCard,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "New XAU/USD Signal",
                    style = MaterialTheme.typography.headlineSmall,
                    color = GoldPrimary,
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = TextMuted,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(SignalDirection.BUY, SignalDirection.SELL).forEach { dir ->
                    val selected = direction == dir
                    val bg = if (selected) (if (dir == SignalDirection.BUY) BuyGreenBg else SellRedBg) else ObsidianElevated
                    val fg = if (selected) (if (dir == SignalDirection.BUY) BuyGreen else SellRed) else TextMuted
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bg)
                            .border(1.dp, if (selected) fg else SignalBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                direction = dir
                                val e = entryText.toDoubleOrNull() ?: currentPrice
                                if (dir == SignalDirection.BUY) {
                                    tpText = String.format(Locale.US, "%.2f", e + 13.5)
                                    slText = String.format(Locale.US, "%.2f", e - 8.5)
                                } else {
                                    tpText = String.format(Locale.US, "%.2f", e - 13.5)
                                    slText = String.format(Locale.US, "%.2f", e + 8.5)
                                }
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${dir.symbol} ${dir.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = fg,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Timeframe.entries.forEach { tf ->
                    val selected = tf == timeframe
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) GoldPrimary else ObsidianElevated)
                            .clickable { timeframe = tf }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = tf.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) ObsidianBlack else TextMuted,
                        )
                    }
                }
            }

            ConfigTextField(
                label = "Setup Name",
                value = title,
                onValueChange = { title = it },
                placeholder = "e.g. London Breakout",
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ConfigTextField(
                    label = "Entry",
                    value = entryText,
                    onValueChange = { entryText = it },
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f),
                )
                ConfigTextField(
                    label = "TP",
                    value = tpText,
                    onValueChange = { tpText = it },
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f),
                )
                ConfigTextField(
                    label = "SL",
                    value = slText,
                    onValueChange = { slText = it },
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f),
                )
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Confidence", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text("${confidence.toInt()}%", style = MaterialTheme.typography.labelMedium, color = GoldPrimary)
                }
                Slider(
                    value = confidence,
                    onValueChange = { confidence = it },
                    valueRange = 50f..99f,
                    colors = SliderDefaults.colors(
                        thumbColor = GoldPrimary,
                        activeTrackColor = GoldPrimary,
                    ),
                )
            }

            ConfigTextField(
                label = "Notes",
                value = notes,
                onValueChange = { notes = it },
                placeholder = "Trend, liquidity sweep, EMA alignment...",
            )

            val entry = entryText.toDoubleOrNull()
            val tp = tpText.toDoubleOrNull()
            val sl = slText.toDoubleOrNull()
            val canSave = entry != null && tp != null && sl != null && entry > 0

            Button(
                onClick = {
                    if (entry != null && tp != null && sl != null) {
                        onCreate(direction, entry, tp, sl, timeframe, title.trim(), notes.trim(), confidence.toInt())
                    }
                },
                enabled = canSave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = ObsidianBlack,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("create_signal_submit"),
            ) {
                Text("SAVE SIGNAL", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignalDetailSheet(
    signal: TradingSignal,
    onSendTelegram: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SignalDirectionChip(signal.direction)
                    Text(
                        text = "${signal.pair} • ${signal.timeframe.label}",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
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

            Text(text = signal.title, style = MaterialTheme.typography.headlineSmall, color = GoldPrimary)
            Text(text = signal.notes, style = MaterialTheme.typography.bodyMedium, color = TextMuted)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianElevated)
                    .border(1.dp, GoldBorderSubtle, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                DetailLevel("ENTRY", formatPrice(signal.entryPrice), TextPrimary)
                DetailLevel("TAKE PROFIT", formatPrice(signal.takeProfit), BuyGreen)
                DetailLevel("STOP LOSS", formatPrice(signal.stopLoss), SellRed)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                DetailLevel("RISK : REWARD", "1:${String.format(Locale.US, "%.1f", signal.riskRewardRatio)}", GoldPrimary)
                DetailLevel("CONFIDENCE", "${signal.confidence}%", BuyGreen)
                DetailLevel("SESSION", signal.session, TextMuted)
            }

            Button(
                onClick = onSendTelegram,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = ObsidianBlack,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.btn_send_telegram), style = MaterialTheme.typography.labelLarge)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onCopy,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_copy), color = TextPrimary)
                }
                OutlinedButton(
                    onClick = onShare,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_share), color = TextPrimary)
                }
            }

            if (onDelete != null) {
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = SellRed, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Delete Custom Signal", color = SellRed)
                }
            }
        }
    }
}

@Composable
private fun DetailLevel(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextDim)
        Text(text = value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = color)
    }
}

@Composable
private fun ConfigTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        placeholder = {
            if (placeholder.isNotEmpty()) {
                Text(placeholder, style = MaterialTheme.typography.bodySmall, color = TextDim)
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GoldPrimary,
            unfocusedBorderColor = SignalBorder,
            focusedLabelColor = GoldPrimary,
            unfocusedLabelColor = TextMuted,
            cursorColor = GoldPrimary,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}
