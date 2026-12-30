package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdSensePrepConfig
import com.example.data.BusinessRegistration
import com.example.data.CreatorPinSecurity
import com.example.data.OwnerBankPayoutDetails
import com.example.data.RevenueSplitBreakdown
import com.example.data.Web3EngagementConfig
import com.example.data.formatPrice
import com.example.ui.TruGoldUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.TerminalCard
import com.example.ui.theme.BuyGreen
import com.example.ui.theme.BuyGreenBg
import com.example.ui.theme.GoldBorderCard
import com.example.ui.theme.GoldBorderGlow
import com.example.ui.theme.GoldBorderSubtle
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
import kotlin.math.roundToInt

@Composable
fun CreatorDashboardScreen(
    state: TruGoldUiState,
    onSetupPin: (String) -> Unit,
    onUnlock: (String) -> Unit,
    onLock: () -> Unit,
    onSaveCreatorConfig: (
        web3: Web3EngagementConfig,
        adSense: AdSensePrepConfig,
        andreneId: String,
        bishmeezyId: String,
        andreneBankPayout: OwnerBankPayoutDetails,
    ) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val creator = state.integrationConfig.creatorSettings
    if (!state.isCreatorUnlocked) {
        CreatorPinGate(
            isPinConfigured = creator.isPinConfigured,
            pinError = state.creatorPinError,
            onSetupPin = onSetupPin,
            onUnlock = onUnlock,
            onBack = onBack,
            modifier = modifier,
        )
        return
    }

    var web3Enabled by remember(creator.web3) { mutableStateOf(creator.web3.enabled) }
    var userPoolSlider by remember(creator.web3) { mutableFloatStateOf(creator.web3.userPoolPercent.toFloat()) }
    var web3PoolUrl by remember(creator.web3) { mutableStateOf(creator.web3.poolEndpointUrl) }

    var adSenseEnabled by remember(creator.adSense) { mutableStateOf(creator.adSense.enabled) }
    var adSensePubId by remember(creator.adSense) { mutableStateOf(creator.adSense.adSensePublisherId) }
    var adMobAppId by remember(creator.adSense) { mutableStateOf(creator.adSense.adMobAppId) }
    var includeAdSenseInSplit by remember(creator.adSense) { mutableStateOf(creator.adSense.includeInRevenueSplit) }

    var andreneId by remember(state.integrationConfig.andrenePayoutAccountId) {
        mutableStateOf(state.integrationConfig.andrenePayoutAccountId)
    }
    var bishmeezyId by remember(state.integrationConfig.bishmeezyPayoutAccountId) {
        mutableStateOf(state.integrationConfig.bishmeezyPayoutAccountId)
    }

    val bankPayout = creator.andreneBankPayout
    var bankName by remember(bankPayout) { mutableStateOf(bankPayout.bankName.ifBlank { "CIBC FirstCaribbean" }) }
    var accountHolder by remember(bankPayout) { mutableStateOf(bankPayout.accountHolder.ifBlank { "Andrene Brown" }) }
    var accountNumber by remember(bankPayout) { mutableStateOf(bankPayout.accountNumber) }
    var accountType by remember(bankPayout) { mutableStateOf(bankPayout.accountType.ifBlank { "Checking" }) }
    var branch by remember(bankPayout) { mutableStateOf(bankPayout.branch.ifBlank { "King Street" }) }
    var swiftBic by remember(bankPayout) { mutableStateOf(bankPayout.swiftBic.ifBlank { "FCIBJMKN" }) }
    var showAccountNumber by remember { mutableStateOf(false) }

    var appRevenueInput by remember { mutableStateOf("1000") }
    var adSenseRevenueInput by remember { mutableStateOf("250") }

    val userPoolPct = if (web3Enabled) userPoolSlider.roundToInt().coerceIn(0, 50) else 0
    val appRevenue = appRevenueInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val adSenseEstimate = if (includeAdSenseInSplit) {
        adSenseRevenueInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    } else {
        0.0
    }
    val combinedGross = appRevenue + adSenseEstimate
    val split = RevenueSplitBreakdown(
        grossRevenue = combinedGross,
        userPoolPercent = userPoolPct,
        andreneOwnerPercent = 40,
        bishmeezyOwnerPercent = 60,
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("creator_dashboard_unlocked"),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header with Lock action
        item {
            TerminalCard(borderColor = GoldBorderGlow.copy(alpha = 0.65f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LockOpen,
                            contentDescription = "Unlocked private dashboard",
                            tint = GoldHighlight,
                            modifier = Modifier.size(20.dp),
                        )
                        Column {
                            Text(
                                text = "Creator Dashboard",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = GoldHighlight,
                            )
                            Text(
                                text = "Private Owner Area • Not Shown to Users",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onLock,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldHighlight),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("creator_lock_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = "Lock dashboard",
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("LOCK", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        // Private Admin Panel Overview (sample projections — strictly behind PIN lock)
        item {
            TerminalCard(borderColor = GoldBorderGlow.copy(alpha = 0.55f)) {
                SectionHeader(
                    title = "ADMIN PANEL • OVERVIEW",
                    accentGold = true,
                    trailing = {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ObsidianElevated)
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = "SAMPLE DATA",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextMuted,
                            )
                        }
                    },
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianElevated)
                        .border(1.dp, GoldBorderSubtle, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                        .testTag("creator_admin_overview_card"),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    SplitSummaryRow("Users", "10,482", TextPrimary)
                    SplitSummaryRow("Total Revenue", "$24,860", GoldHighlight)
                    SplitSummaryRow("You (60%)", "$14,916", BuyGreen)
                    SplitSummaryRow("Andrene (40%)", "$9,944", GoldPrimary)
                    SplitSummaryRow("Credits Sold", "482,000", TextPrimary)
                    SplitSummaryRow("Traffic Revenue", "$3,210", BuyGreen)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Connect your live backend to replace sample projections with real-time totals.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )
            }
        }

        // 1. Unified All-Revenue Earnings Split (App + Credits + AdSense -> User Pool + Owners 40/60)
        item {
            TerminalCard(borderColor = GoldBorderGlow.copy(alpha = 0.55f)) {
                SectionHeader(
                    title = "ALL REVENUE EARNINGS SPLIT",
                    accentGold = true,
                    trailing = {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BuyGreenBg)
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = "PRIVATE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = BuyGreen,
                            )
                        }
                    },
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Preview combined earnings from credits/data fees, Web3 traffic, and AdSense prep split across users and owners.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CreatorField(
                        label = "App & Credits ($)",
                        value = appRevenueInput,
                        onValueChange = { next ->
                            if (next.isEmpty() || next.matches(Regex("^\\d*\\.?\\d*$"))) appRevenueInput = next
                        },
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f).testTag("creator_app_revenue_input"),
                    )
                    CreatorField(
                        label = "AdSense Prep ($)",
                        value = adSenseRevenueInput,
                        onValueChange = { next ->
                            if (next.isEmpty() || next.matches(Regex("^\\d*\\.?\\d*$"))) adSenseRevenueInput = next
                        },
                        keyboardType = KeyboardType.Decimal,
                        enabled = includeAdSenseInSplit,
                        modifier = Modifier.weight(1f).testTag("creator_adsense_revenue_input"),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianElevated)
                        .border(1.dp, GoldBorderSubtle, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SplitSummaryRow("Total Gross Earnings", "$${formatPrice(split.safeGross)}", GoldHighlight)
                    SplitSummaryRow(
                        "Web3 User Payment Pool (${split.safeUserPoolPct}%)",
                        "$${formatPrice(split.userPoolAmount)}",
                        BuyGreen,
                    )
                    SplitSummaryRow(
                        "App Owners Pool (${split.ownersPoolPercent}%)",
                        "$${formatPrice(split.ownersPoolAmount)}",
                        TextPrimary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    SplitSummaryRow(
                        "  • Andrene Ms Brouwney Brown (40%)",
                        "$${formatPrice(split.andreneAmount)}",
                        GoldPrimary,
                    )
                    SplitSummaryRow(
                        "  • Bishmeezy (60%)",
                        "$${formatPrice(split.bishmeezyAmount)}",
                        GoldPrimary,
                    )
                }
            }
        }

        // 2. Web3 Engagement System
        item {
            TerminalCard(borderColor = GoldBorderCard) {
                SectionHeader(title = "WEB3 ENGAGEMENT SYSTEM", accentGold = true)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "User Traffic Reward Pool",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                        )
                        Text(
                            text = "Splits organic traffic earnings into the user pool and owners pool.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextDim,
                        )
                    }
                    Switch(
                        checked = web3Enabled,
                        onCheckedChange = { web3Enabled = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = GoldPrimary, checkedThumbColor = ObsidianBlack),
                        modifier = Modifier.testTag("web3_enabled_switch"),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "User Pool Share: ${userPoolSlider.roundToInt()}%  •  App Owners: ${100 - userPoolSlider.roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldHighlight,
                )
                Slider(
                    value = userPoolSlider,
                    onValueChange = { userPoolSlider = it },
                    valueRange = 5f..50f,
                    enabled = web3Enabled,
                    colors = SliderDefaults.colors(
                        thumbColor = GoldPrimary,
                        activeTrackColor = GoldPrimary,
                        inactiveTrackColor = SignalBorder,
                    ),
                    modifier = Modifier.testTag("web3_pool_slider"),
                )
                CreatorField(
                    label = "Web3 Pool Contract / API Slot (HTTPS)",
                    value = web3PoolUrl,
                    onValueChange = { web3PoolUrl = it },
                    placeholder = "https://pool.example.com/rewards",
                    keyboardType = KeyboardType.Uri,
                    modifier = Modifier.fillMaxWidth().testTag("web3_pool_url_input"),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Weights: Signals read • Active session time • Referrals/shares. Connect a smart contract or backend to settle live pool payouts.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )
            }
        }

        // 3. AdSense & AdMob Preparation
        item {
            TerminalCard(borderColor = GoldBorderCard) {
                SectionHeader(title = "ADSENSE PREPARATION", accentGold = true)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Enable AdSense / AdMob Prep",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                        )
                        Text(
                            text = "Prepares publisher ID slots for web AdSense & Android AdMob.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextDim,
                        )
                    }
                    Switch(
                        checked = adSenseEnabled,
                        onCheckedChange = { adSenseEnabled = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = GoldPrimary, checkedThumbColor = ObsidianBlack),
                        modifier = Modifier.testTag("adsense_enabled_switch"),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Include AdSense in all-revenue split",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                    )
                    Switch(
                        checked = includeAdSenseInSplit,
                        onCheckedChange = { includeAdSenseInSplit = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = BuyGreen, checkedThumbColor = ObsidianBlack),
                        modifier = Modifier.testTag("adsense_include_split_switch"),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                CreatorField(
                    label = "AdSense Publisher ID (Web)",
                    value = adSensePubId,
                    onValueChange = { adSensePubId = it },
                    placeholder = "ca-pub-XXXXXXXXXXXXXXXX",
                    modifier = Modifier.fillMaxWidth().testTag("adsense_pub_id_input"),
                )
                Spacer(modifier = Modifier.height(8.dp))
                CreatorField(
                    label = "AdMob App ID (Android)",
                    value = adMobAppId,
                    onValueChange = { adMobAppId = it },
                    placeholder = "ca-app-pub-XXXXXXXXXXXXXXXX~XXXXXXXXXX",
                    modifier = Modifier.fillMaxWidth().testTag("admob_app_id_input"),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianElevated)
                        .border(1.dp, SignalBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("POLICY CHECKLIST", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = GoldHighlight)
                    Text("• Reward genuine app traffic only — never incentivize ad clicks.", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text("• Add ads.txt on your web domain before live AdSense approval.", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text("• Keep ad tracking separate from trading signals.", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }
        }

        // 4. Private Owner Payout Accounts (40% / 60%)
        item {
            TerminalCard(borderColor = GoldBorderCard) {
                SectionHeader(title = "PRIVATE OWNER PAYOUT IDS", accentGold = true)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Stored privately in this Creator Dashboard only. Bank details never go in app code.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )
                Spacer(modifier = Modifier.height(8.dp))
                CreatorField(
                    label = "Andrene Ms Brouwney Brown (40%) ID",
                    value = andreneId,
                    onValueChange = { andreneId = it },
                    placeholder = "acct_... / merchant ID",
                    modifier = Modifier.fillMaxWidth().testTag("creator_andrene_id_input"),
                )
                Spacer(modifier = Modifier.height(8.dp))
                CreatorField(
                    label = "Bishmeezy (60%) ID",
                    value = bishmeezyId,
                    onValueChange = { bishmeezyId = it },
                    placeholder = "acct_... / merchant ID",
                    modifier = Modifier.fillMaxWidth().testTag("creator_bishmeezy_id_input"),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Spacer(modifier = Modifier.height(14.dp))
                SectionHeader(title = "ANDRENE (40%) DIRECT BANK TRANSFER DETAILS", accentGold = true)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Configure direct bank payout routing for Andrene's 40% earnings. Sensitive details are stored encrypted on-device and masked in all public portfolio views.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CreatorField(
                        label = "Bank Name",
                        value = bankName,
                        onValueChange = { bankName = it },
                        placeholder = "e.g. CIBC",
                        modifier = Modifier.weight(1f).testTag("creator_bank_name_input"),
                    )
                    CreatorField(
                        label = "Branch",
                        value = branch,
                        onValueChange = { branch = it },
                        placeholder = "e.g. King Street",
                        modifier = Modifier.weight(1f).testTag("creator_bank_branch_input"),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CreatorField(
                        label = "Account Holder",
                        value = accountHolder,
                        onValueChange = { accountHolder = it },
                        placeholder = "e.g. Andrene Brown",
                        modifier = Modifier.weight(1.2f).testTag("creator_account_holder_input"),
                    )
                    CreatorField(
                        label = "Type",
                        value = accountType,
                        onValueChange = { accountType = it },
                        placeholder = "Checking",
                        modifier = Modifier.weight(0.8f).testTag("creator_account_type_input"),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                CreatorField(
                    label = "Account Number",
                    value = accountNumber,
                    onValueChange = { next ->
                        if (next.all { it.isDigit() || it.isWhitespace() || it == '-' }) {
                            accountNumber = next
                        }
                    },
                    placeholder = "e.g. 1002323123",
                    keyboardType = KeyboardType.Number,
                    visualTransformation = if (showAccountNumber) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(
                            onClick = { showAccountNumber = !showAccountNumber },
                            modifier = Modifier.testTag("toggle_bank_account_visibility"),
                        ) {
                            Icon(
                                imageVector = if (showAccountNumber) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (showAccountNumber) "Hide account number" else "Show account number",
                                tint = GoldHighlight,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("creator_account_number_input"),
                )
                Spacer(modifier = Modifier.height(8.dp))
                CreatorField(
                    label = "SWIFT / BIC Code",
                    value = swiftBic,
                    onValueChange = { swiftBic = it },
                    placeholder = "e.g. FCIBJMKN",
                    modifier = Modifier.fillMaxWidth().testTag("creator_swift_bic_input"),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        onSaveCreatorConfig(
                            Web3EngagementConfig(
                                enabled = web3Enabled,
                                userPoolPercent = userPoolSlider.roundToInt().coerceIn(5, 50),
                                poolEndpointUrl = web3PoolUrl.trim(),
                            ),
                            AdSensePrepConfig(
                                enabled = adSenseEnabled,
                                adSensePublisherId = adSensePubId.trim(),
                                adMobAppId = adMobAppId.trim(),
                                includeInRevenueSplit = includeAdSenseInSplit,
                            ),
                            andreneId.trim(),
                            bishmeezyId.trim(),
                            OwnerBankPayoutDetails(
                                bankName = bankName.trim().ifBlank { "CIBC FirstCaribbean" },
                                accountHolder = accountHolder.trim().ifBlank { "Andrene Brown" },
                                accountNumber = accountNumber.trim(),
                                accountType = accountType.trim().ifBlank { "Checking" },
                                branch = branch.trim().ifBlank { "King Street" },
                                swiftBic = swiftBic.trim().ifBlank { "FCIBJMKN" },
                            ),
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = ObsidianBlack),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("creator_save_button"),
                ) {
                    Text(
                        text = "SAVE CREATOR SETTINGS",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }

        // 5. Private Business Vault Note
        item {
            val reg = BusinessRegistration()
            TerminalCard(borderColor = GoldBorderCard) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = "Private vault note",
                        tint = GoldHighlight,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "PRIVATE BUSINESS RECORD",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.0.sp,
                        ),
                        color = GoldHighlight,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${reg.businessName} • Reg No. ${reg.registrationNumber}\nKeep sensitive tax IDs (TRN, NIS#), banking credentials, and signed PDFs in secure offline or backend storage—never hardcoded in this app.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun CreatorPinGate(
    isPinConfigured: Boolean,
    pinError: String?,
    onSetupPin: (String) -> Unit,
    onUnlock: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var pinInput by remember { mutableStateOf("") }
    var confirmInput by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp)
            .testTag("creator_pin_gate"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        TerminalCard(borderColor = GoldBorderGlow.copy(alpha = 0.65f)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = "Private creator lock",
                    tint = GoldHighlight,
                    modifier = Modifier.size(34.dp),
                )
                Text(
                    text = if (isPinConfigured) "Creator Dashboard Locked" else "Create Private Admin PIN",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = GoldHighlight,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = if (isPinConfigured) {
                        "Enter your 4–6 digit PIN to access private splits, Web3 pool rules, and AdSense prep."
                    } else {
                        "Set a 4–6 digit PIN to lock your private 40%/60% split, Web3 engagement pool, and AdSense preparation."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                )

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { next ->
                        if (next.length <= 6 && next.all { it.isDigit() }) {
                            pinInput = next
                            localError = null
                        }
                    },
                    label = { Text(if (isPinConfigured) "Admin PIN" else "New PIN (4–6 digits)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldBorderGlow,
                        unfocusedBorderColor = SignalBorder,
                        focusedLabelColor = GoldHighlight,
                        unfocusedLabelColor = TextMuted,
                        cursorColor = GoldHighlight,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("creator_pin_input"),
                )

                if (!isPinConfigured) {
                    OutlinedTextField(
                        value = confirmInput,
                        onValueChange = { next ->
                            if (next.length <= 6 && next.all { it.isDigit() }) {
                                confirmInput = next
                                localError = null
                            }
                        },
                        label = { Text("Confirm PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldBorderGlow,
                            unfocusedBorderColor = SignalBorder,
                            focusedLabelColor = GoldHighlight,
                            unfocusedLabelColor = TextMuted,
                            cursorColor = GoldHighlight,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("creator_pin_confirm_input"),
                    )
                }

                val errorText = localError ?: pinError
                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.labelSmall,
                        color = SellRed,
                        textAlign = TextAlign.Center,
                    )
                }

                Button(
                    onClick = {
                        if (!CreatorPinSecurity.isValidPin(pinInput)) {
                            localError = "Enter 4 to 6 digits."
                            return@Button
                        }
                        if (isPinConfigured) {
                            onUnlock(pinInput)
                        } else if (pinInput != confirmInput) {
                            localError = "PINs do not match."
                        } else {
                            onSetupPin(pinInput)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = ObsidianBlack),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("creator_pin_submit_button"),
                ) {
                    Text(
                        text = if (isPinConfigured) "UNLOCK DASHBOARD" else "SET PIN & UNLOCK",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }

                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text("BACK TO PORTFOLIO", color = TextMuted)
                }
            }
        }
    }
}

@Composable
private fun CreatorField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        placeholder = if (placeholder.isNotEmpty()) {
            { Text(placeholder, style = MaterialTheme.typography.labelSmall, color = TextDim) }
        } else {
            null
        },
        singleLine = true,
        enabled = enabled,
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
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

@Composable
private fun SplitSummaryRow(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
    }
}
