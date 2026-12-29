package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.TradingSignal
import com.example.ui.components.BezzleMonogram
import com.example.ui.components.BrandTopBar
import com.example.ui.components.CreateSignalSheet
import com.example.ui.components.IntegrationsSheet
import com.example.ui.components.SignalDetailSheet
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MarketsScreen
import com.example.ui.screens.PerformanceScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.SignalsScreen
import com.example.ui.theme.BuyGreen
import com.example.ui.theme.GoldBorderCard
import com.example.ui.theme.GoldBorderGlow
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianHeader
import com.example.ui.theme.ObsidianSidebar
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

private data class NavTab(
    val destination: AppDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val bottomTabs = listOf(
    NavTab(AppDestination.DASHBOARD, "Dashboard", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavTab(AppDestination.SIGNALS, "Signals", Icons.Rounded.ShowChart, Icons.Outlined.ShowChart),
    NavTab(AppDestination.SCANNER, "Pulse", Icons.Rounded.Radar, Icons.Outlined.Radar),
    NavTab(AppDestination.MARKETS, "Markets", Icons.Rounded.BarChart, Icons.Outlined.BarChart),
    NavTab(AppDestination.PERFORMANCE, "Portfolio", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
)

private val sidebarTabs = listOf(
    NavTab(AppDestination.DASHBOARD, "Dashboard", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavTab(AppDestination.SIGNALS, "Signals", Icons.Rounded.ShowChart, Icons.Outlined.ShowChart),
    NavTab(AppDestination.SCANNER, "BezzlePulse", Icons.Rounded.Radar, Icons.Outlined.Radar),
    NavTab(AppDestination.MARKETS, "Markets", Icons.Rounded.BarChart, Icons.Outlined.BarChart),
    NavTab(AppDestination.PERFORMANCE, "Portfolio", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    NavTab(AppDestination.ALERTS, "Alerts", Icons.Rounded.Notifications, Icons.Outlined.Notifications),
)

@Composable
fun TruGoldApp(viewModel: TruGoldViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (state.currentDestination != AppDestination.DASHBOARD) {
        BackHandler {
            viewModel.selectDestination(AppDestination.DASHBOARD)
        }
    }

    val copySignal: (TradingSignal) -> Unit = { signal ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("BezzlePulse Signal", signal.formatTelegramText()))
        viewModel.logSignalAction(signal, channel = "COPY", status = "COPIED")
    }

    val shareSignal: (TradingSignal) -> Unit = { signal ->
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Tru Gold Signal - ${signal.pair}")
            putExtra(Intent.EXTRA_TEXT, signal.formatTelegramText())
        }
        context.startActivity(Intent.createChooser(intent, "Share Signal"))
        viewModel.logSignalAction(signal, channel = "SHARE", status = "SHARED")
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        val useSidebar = maxWidth >= 700.dp

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            if (useSidebar) {
                BezzleSidebar(
                    currentDestination = state.currentDestination,
                    onSelectDestination = viewModel::selectDestination,
                    onOpenSettings = viewModel::openIntegrationsSheet,
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(GoldBorderSubtle),
                )
            }

            Scaffold(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                containerColor = ObsidianBlack,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    BrandTopBar(
                        feedMode = state.feedMode,
                        tickers = state.topTickers,
                        onLiveBadgeClick = viewModel::openIntegrationsSheet,
                        onAlertsClick = { viewModel.selectDestination(AppDestination.ALERTS) },
                        showInlineBrandLogo = !useSidebar,
                    )
                },
                bottomBar = {
                    if (!useSidebar) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(GoldBorderSubtle),
                            )
                            NavigationBar(
                                containerColor = ObsidianHeader,
                                contentColor = TextMuted,
                            ) {
                                bottomTabs.forEach { tab ->
                                    val selected = state.currentDestination == tab.destination
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectDestination(tab.destination) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                maxLines = 1,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = GoldHighlight,
                                            selectedTextColor = GoldHighlight,
                                            indicatorColor = GoldContainer,
                                            unselectedIconColor = TextDim,
                                            unselectedTextColor = TextDim,
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.destination.route}"),
                                    )
                                }
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    when (state.currentDestination) {
                        AppDestination.DASHBOARD -> DashboardScreen(
                            state = state,
                            onSelectTimeframe = viewModel::selectTimeframe,
                            onRefreshPrice = viewModel::refreshPriceNow,
                            onSignalClick = { viewModel.selectSignalDetail(it) },
                            onExecuteSignal = {
                                state.signals.firstOrNull()?.let(viewModel::sendSignalToTelegram)
                            },
                            onToggleAutoExec = viewModel::toggleAutoExec,
                            onNavigateToSignals = { viewModel.selectDestination(AppDestination.SIGNALS) },
                            onNavigateToScanner = { viewModel.selectDestination(AppDestination.SCANNER) },
                            onNavigateToMarkets = { viewModel.selectDestination(AppDestination.MARKETS) },
                            onNavigateToPerformance = { viewModel.selectDestination(AppDestination.PERFORMANCE) },
                        )
                        AppDestination.SIGNALS -> SignalsScreen(
                            state = state,
                            onSearchChange = viewModel::updateSearchQuery,
                            onFilterChange = viewModel::selectSignalFilter,
                            onSignalClick = { viewModel.selectSignalDetail(it) },
                            onSendTelegram = viewModel::sendSignalToTelegram,
                            onCopySignal = copySignal,
                            onShareSignal = shareSignal,
                            onDeleteSignal = viewModel::deleteCustomSignal,
                            onAddSignalClick = viewModel::openCreateSignalSheet,
                        )
                        AppDestination.SCANNER -> ScannerScreen(
                            state = state,
                            onSelectTimeframe = viewModel::selectTimeframe,
                        )
                        AppDestination.MARKETS -> MarketsScreen(state = state)
                        AppDestination.PERFORMANCE -> PerformanceScreen(
                            state = state,
                            onUpdateCalculator = viewModel::updateCalculator,
                            onClearHistory = viewModel::clearDispatchHistory,
                        )
                        AppDestination.ALERTS -> AlertsScreen(state = state)
                    }
                }
            }
        }
    }

    if (state.showIntegrationsSheet) {
        IntegrationsSheet(
            currentConfig = state.integrationConfig,
            feedMode = state.feedMode,
            feedStatusNote = state.feedStatusNote,
            onSave = viewModel::saveIntegrationConfig,
            onDismiss = viewModel::dismissIntegrationsSheet,
        )
    }

    if (state.showCreateSignalSheet) {
        CreateSignalSheet(
            currentPrice = state.currentPrice,
            onCreate = viewModel::addCustomSignal,
            onDismiss = viewModel::dismissCreateSignalSheet,
        )
    }

    state.selectedSignalForDetail?.let { detailSignal ->
        SignalDetailSheet(
            signal = detailSignal,
            onSendTelegram = { viewModel.sendSignalToTelegram(detailSignal) },
            onCopy = { copySignal(detailSignal) },
            onShare = { shareSignal(detailSignal) },
            onDelete = if (detailSignal.isCustom) ({ viewModel.deleteCustomSignal(detailSignal) }) else null,
            onDismiss = { viewModel.selectSignalDetail(null) },
        )
    }
}

/**
 * Exact left navigation sidebar matching the attached Bezzle / BezzlePulse reference screenshot.
 */
@Composable
private fun BezzleSidebar(
    currentDestination: AppDestination,
    onSelectDestination: (AppDestination) -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(178.dp)
            .fillMaxHeight()
            .background(ObsidianSidebar)
            .padding(horizontal = 10.dp, vertical = 14.dp),
    ) {
        // Brand Lockup: Bezzle / BEZZLE ENT
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            modifier = Modifier.padding(horizontal = 4.dp),
        ) {
            BezzleMonogram(size = 38.dp)
            Column {
                Text(
                    text = "Bezzle",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = GoldHighlight,
                )
                Text(
                    text = "BEZZLE ENT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        letterSpacing = 1.6.sp,
                    ),
                    color = TextMuted,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "BEZZLEPULSE",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp,
                letterSpacing = 2.0.sp,
            ),
            color = TextMuted,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            sidebarTabs.forEach { tab ->
                val selected = currentDestination == tab.destination
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (selected) {
                                Brush.horizontalGradient(listOf(GoldBright, GoldPrimary, GoldDeep))
                            } else {
                                Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            }
                        )
                        .clickable { onSelectDestination(tab.destination) }
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .testTag("sidebar_${tab.destination.route}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                        tint = if (selected) ObsidianBlack else TextMuted,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) ObsidianBlack else TextPrimary.copy(alpha = 0.85f),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenSettings)
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .testTag("sidebar_settings"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary.copy(alpha = 0.85f),
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Bottom MARKET STATUS panel from the reference
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF100E0A))
                .border(1.dp, GoldBorderCard, RoundedCornerShape(10.dp))
                .padding(10.dp),
        ) {
            Text(
                text = "MARKET STATUS",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, letterSpacing = 0.8.sp),
                color = TextDim,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(BuyGreen),
                )
                Text(
                    text = "All Markets Open",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "London • New York • Tokyo",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                color = TextDim,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        // Bottom trader profile lockup matching "Bezzle Trader / PRO ACCOUNT"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenSettings)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BezzleMonogram(size = 28.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Bezzle Trader",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    maxLines = 1,
                )
                Text(
                    text = "PRO ACCOUNT",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, letterSpacing = 0.7.sp),
                    color = GoldPrimary,
                    maxLines = 1,
                )
            }
        }
    }
}
