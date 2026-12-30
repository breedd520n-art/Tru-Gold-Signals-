package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.BrokerConnectConfig
import com.example.ui.theme.BuyGreen
import com.example.ui.theme.BuyGreenBg
import com.example.ui.theme.GoldBorderGlow
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SellRed
import com.example.ui.theme.SignalBorder
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun BrokerConnectCard(
    config: BrokerConnectConfig,
    mt5BridgeUrl: String,
    isPasswordReadyInSession: Boolean,
    onSaveAndConnect: (broker: String, login: String, password: String, server: String, executeSignal: Boolean) -> Unit,
    onDisconnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var broker by remember(config.broker) { mutableStateOf(config.broker) }
    var mt5Login by remember(config.mt5Login) { mutableStateOf(config.mt5Login) }
    var mt5Password by remember { mutableStateOf("") }
    var server by remember(config.server) { mutableStateOf(config.server) }
    var executeSignal by remember(config.executeSignal) { mutableStateOf(config.executeSignal) }
    var showPassword by remember { mutableStateOf(false) }

    val hasBridge = mt5BridgeUrl.startsWith("https://", ignoreCase = true)
    val badgeText = when {
        config.isMetadataComplete && isPasswordReadyInSession && hasBridge -> "BRIDGE READY"
        config.isMetadataComplete && isPasswordReadyInSession -> "SAVED (SESSION)"
        else -> "OWN ACCOUNT"
    }

    TerminalCard(
        borderColor = GoldBorderGlow.copy(alpha = 0.55f),
        modifier = modifier.testTag("broker_connect_card"),
    ) {
        SectionHeader(
            title = "BROKER CONNECT • ${config.type}",
            accentGold = true,
            trailing = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isPasswordReadyInSession && config.isMetadataComplete) BuyGreenBg else ObsidianElevated)
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isPasswordReadyInSession && config.isMetadataComplete) BuyGreen else GoldHighlight,
                    )
                }
            },
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ObsidianElevated)
                .border(1.dp, SignalBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = "Funds stay with trader",
                tint = BuyGreen,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = "Your own MT5 account • Money stays with the trader",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = BuyGreen,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        BrokerField(
            label = "Broker",
            value = broker,
            onValueChange = { broker = it },
            placeholder = "e.g. Exness, XM, IC Markets",
            modifier = Modifier.fillMaxWidth().testTag("mt5_broker_input"),
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BrokerField(
                label = "MT5 Login",
                value = mt5Login,
                onValueChange = { next ->
                    if (next.all { it.isDigit() }) mt5Login = next
                },
                placeholder = "12345678",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f).testTag("mt5_login_input"),
            )
            BrokerField(
                label = "Server",
                value = server,
                onValueChange = { server = it },
                placeholder = "Broker-MT5Real",
                modifier = Modifier.weight(1f).testTag("mt5_server_input"),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = mt5Password,
            onValueChange = { mt5Password = it },
            label = { Text("MT5 Password (session only)", style = MaterialTheme.typography.labelSmall) },
            placeholder = {
                Text(
                    text = if (isPasswordReadyInSession) "Entered for this session" else "Never saved to disk",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )
            },
            singleLine = true,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = "Toggle MT5 password visibility",
                        tint = TextMuted,
                    )
                }
            },
            textStyle = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldBorderGlow,
                unfocusedBorderColor = SignalBorder,
                focusedLabelColor = GoldHighlight,
                unfocusedLabelColor = TextMuted,
                cursorColor = GoldHighlight,
            ),
            modifier = Modifier.fillMaxWidth().testTag("mt5_password_input"),
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Execute signals to my MT5",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                )
                Text(
                    text = if (hasBridge) {
                        "MT5 bridge URL configured in GO LIVE."
                    } else {
                        "Add your HTTPS MT5 bridge URL in GO LIVE for live order routing."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )
            }
            Switch(
                checked = executeSignal,
                onCheckedChange = { executeSignal = it },
                colors = SwitchDefaults.colors(checkedTrackColor = GoldPrimary, checkedThumbColor = ObsidianBlack),
                modifier = Modifier.testTag("mt5_execute_signal_switch"),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    onSaveAndConnect(
                        broker.trim(),
                        mt5Login.trim(),
                        mt5Password,
                        server.trim(),
                        executeSignal,
                    )
                    mt5Password = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = ObsidianBlack),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("mt5_connect_button"),
            ) {
                Text(
                    text = "CONNECT MT5",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }

            if (config.isMetadataComplete || isPasswordReadyInSession) {
                OutlinedButton(
                    onClick = {
                        mt5Password = ""
                        onDisconnect()
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SellRed.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SellRed),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("mt5_disconnect_button"),
                ) {
                    Text(
                        text = "CLEAR",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Passwords are held in memory only and cleared when you leave or close the app. Tru Gold Signals never holds trader funds.",
            style = MaterialTheme.typography.labelSmall,
            color = TextDim,
        )
    }
}

@Composable
private fun BrokerField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        placeholder = { Text(placeholder, style = MaterialTheme.typography.labelSmall, color = TextDim) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        textStyle = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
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
