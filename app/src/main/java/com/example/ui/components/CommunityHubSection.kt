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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BuyGreen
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
fun CommunityHubSection(
    profileName: String,
    selectedPaymentMethod: String?,
    liveWatchers: Int,
    liveRoomJoined: Boolean,
    chatMessages: List<Pair<String, String>>,
    onLogin: (username: String) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSelectPayment: (method: String) -> Unit,
    onJoinLive: () -> Unit,
    onSendChat: (message: String) -> Unit,
    onInstallApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var chatInput by remember { mutableStateOf("") }

    val isOwnerAlias = profileName.equals("bishmeezy", ignoreCase = true) ||
        profileName.equals("andrene", ignoreCase = true)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Login / Signup Card (display profile only; admin panel ALWAYS requires PIN)
        TerminalCard(borderColor = GoldBorderGlow.copy(alpha = 0.55f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.PersonOutline,
                    contentDescription = "Login",
                    tint = GoldHighlight,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "LOGIN / SIGNUP",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    ),
                    color = GoldHighlight,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = usernameInput,
                onValueChange = { usernameInput = it },
                label = { Text("Username", style = MaterialTheme.typography.labelSmall) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldBorderGlow,
                    unfocusedBorderColor = SignalBorder,
                    focusedLabelColor = GoldHighlight,
                    unfocusedLabelColor = TextMuted,
                    cursorColor = GoldHighlight,
                ),
                modifier = Modifier.fillMaxWidth().testTag("login_username_input"),
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = passwordInput,
                onValueChange = { passwordInput = it },
                label = { Text("Password (not saved locally)", style = MaterialTheme.typography.labelSmall) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                textStyle = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldBorderGlow,
                    unfocusedBorderColor = SignalBorder,
                    focusedLabelColor = GoldHighlight,
                    unfocusedLabelColor = TextMuted,
                    cursorColor = GoldHighlight,
                ),
                modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    val cleaned = usernameInput.trim()
                    if (cleaned.isNotEmpty()) {
                        onLogin(cleaned)
                        passwordInput = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BuyGreen, contentColor = ObsidianBlack),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("login_submit_button"),
            ) {
                Text(
                    text = "LOGIN",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (profileName == "Guest") "Guest" else "Welcome $profileName",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (profileName == "Guest") TextMuted else GoldHighlight,
                modifier = Modifier.testTag("login_profile_text"),
            )
            if (isOwnerAlias) {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onOpenAdminPanel,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_admin_from_login_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = "PIN required",
                        tint = GoldHighlight,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ADMIN PANEL (PIN REQUIRED)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldHighlight,
                    )
                }
            }
        }

        // 2. Payment Methods Card (2x2 grid)
        TerminalCard(borderColor = GoldBorderCard) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CreditCard,
                    contentDescription = "Payment",
                    tint = GoldHighlight,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "PAYMENT",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    ),
                    color = GoldHighlight,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PayMethodButton("Card", selectedPaymentMethod == "Card", Modifier.weight(1f)) { onSelectPayment("Card") }
                PayMethodButton("PayPal", selectedPaymentMethod == "PayPal", Modifier.weight(1f)) { onSelectPayment("PayPal") }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PayMethodButton("Crypto", selectedPaymentMethod == "Crypto", Modifier.weight(1f)) { onSelectPayment("Crypto") }
                PayMethodButton("CashApp", selectedPaymentMethod == "CashApp", Modifier.weight(1f)) { onSelectPayment("CashApp") }
            }
            if (!selectedPaymentMethod.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Selected $selectedPaymentMethod — connect your live provider backend to process real payments.",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldHighlight,
                    modifier = Modifier.testTag("quick_payment_status_text"),
                )
            }
        }

        // 3. Live Room Card
        TerminalCard(borderColor = GoldBorderCard) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.LiveTv,
                    contentDescription = "Live Room",
                    tint = SellRed,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "LIVE ROOM",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    ),
                    color = GoldHighlight,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "● Bishmeezy LIVE • ${"%,d".format(liveWatchers)} watching",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                modifier = Modifier.testTag("live_room_watchers_text"),
            )
            Text(
                text = "Joining adds +100 traffic views to your demo rewards preview.",
                style = MaterialTheme.typography.labelSmall,
                color = TextDim,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onJoinLive,
                colors = ButtonDefaults.buttonColors(containerColor = SellRed, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("join_live_room_button"),
            ) {
                Text(
                    text = if (liveRoomJoined) "LIVE JOINED (+100 VIEWS)" else "JOIN LIVE",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                )
            }
        }

        // 4. Community Chat Card (local preview)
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
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Community Chat",
                        tint = GoldHighlight,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "COMMUNITY CHAT",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                        ),
                        color = GoldHighlight,
                    )
                }
                Text("LOCAL PREVIEW", style = MaterialTheme.typography.labelSmall, color = TextDim)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianElevated)
                    .border(1.dp, SignalBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp)
                    .testTag("community_chat_list"),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                chatMessages.takeLast(6).forEach { (sender, body) ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "$sender:",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = GoldHighlight,
                        )
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = chatInput,
                onValueChange = { chatInput = it },
                label = { Text("Type message...", style = MaterialTheme.typography.labelSmall) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldBorderGlow,
                    unfocusedBorderColor = SignalBorder,
                    focusedLabelColor = GoldHighlight,
                    unfocusedLabelColor = TextMuted,
                    cursorColor = GoldHighlight,
                ),
                modifier = Modifier.fillMaxWidth().testTag("community_chat_input"),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    val trimmed = chatInput.trim()
                    if (trimmed.isNotEmpty()) {
                        onSendChat(trimmed)
                        chatInput = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BuyGreen, contentColor = ObsidianBlack),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("community_chat_send_button"),
            ) {
                Text(
                    text = "SEND",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                )
            }
        }

        // 5. Install App Card
        TerminalCard(borderColor = GoldBorderCard) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Download,
                    contentDescription = "Install App",
                    tint = GoldHighlight,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "INSTALL APP",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    ),
                    color = GoldHighlight,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Already running as a native Android app. Export APK/AAB from the settings menu to install on any phone.",
                style = MaterialTheme.typography.labelSmall,
                color = TextDim,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onInstallApp,
                colors = ButtonDefaults.buttonColors(containerColor = BuyGreen, contentColor = ObsidianBlack),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("install_app_button"),
            ) {
                Text(
                    text = "INSTALL APP INFO",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                )
            }
        }
    }
}

@Composable
private fun PayMethodButton(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) GoldPrimary else BuyGreen,
            contentColor = ObsidianBlack,
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .height(48.dp)
            .testTag("quick_pay_${label.lowercase()}"),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        )
    }
}
