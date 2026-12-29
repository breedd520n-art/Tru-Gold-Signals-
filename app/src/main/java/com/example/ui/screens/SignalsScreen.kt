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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SignalDirection
import com.example.data.SignalFilter
import com.example.data.TradingSignal
import com.example.data.formatPrice
import com.example.ui.TruGoldUiState
import com.example.ui.components.FullSignalCard
import com.example.ui.components.TerminalCard
import com.example.ui.theme.BuyGreen
import com.example.ui.theme.GoldBorderCard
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
fun SignalsScreen(
    state: TruGoldUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (SignalFilter) -> Unit,
    onSignalClick: (TradingSignal) -> Unit,
    onSendTelegram: (TradingSignal) -> Unit,
    onCopySignal: (TradingSignal) -> Unit,
    onShareSignal: (TradingSignal) -> Unit,
    onDeleteSignal: (TradingSignal) -> Unit,
    onAddSignalClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val displayed = state.filteredSignals
    val buyCount = state.signals.count { it.direction == SignalDirection.BUY }
    val sellCount = state.signals.count { it.direction == SignalDirection.SELL }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                TerminalCard(borderColor = GoldBorderGlow.copy(alpha = 0.6f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "BEZZLEPULSE SIGNAL DESK",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldHighlight,
                            )
                            Text(
                                text = "Spot ${formatPrice(state.currentPrice)} • ${displayed.size} showing",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            SignalCountBadge("BUY", buyCount, BuyGreen)
                            SignalCountBadge("SELL", sellCount, SellRed)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text("Search signals...", style = MaterialTheme.typography.bodySmall, color = TextDim)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search signals",
                                tint = GoldPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldBorderGlow,
                            unfocusedBorderColor = SignalBorder,
                            cursorColor = GoldHighlight,
                            focusedContainerColor = ObsidianElevated,
                            unfocusedContainerColor = ObsidianElevated,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_signals_input"),
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SignalFilter.entries.forEach { filter ->
                            val selected = state.signalFilter == filter
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) GoldPrimary else ObsidianElevated)
                                    .border(
                                        1.dp,
                                        if (selected) GoldHighlight else SignalBorder,
                                        RoundedCornerShape(8.dp),
                                    )
                                    .clickable { onFilterChange(filter) }
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                                    .testTag("filter_${filter.label}"),
                            ) {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) ObsidianBlack else TextMuted,
                                )
                            }
                        }
                    }
                }
            }

            if (displayed.isEmpty()) {
                item {
                    TerminalCard(borderColor = GoldBorderCard) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = GoldPrimary.copy(alpha = 0.7f),
                                modifier = Modifier.size(36.dp),
                            )
                            Text("No signals match your search.", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("Try clearing the search or tap + to add a custom setup.", style = MaterialTheme.typography.bodySmall, color = TextDim)
                        }
                    }
                }
            } else {
                items(displayed, key = { it.id }) { signal ->
                    FullSignalCard(
                        signal = signal,
                        onClick = { onSignalClick(signal) },
                        onSendTelegram = { onSendTelegram(signal) },
                        onCopy = { onCopySignal(signal) },
                        onShare = { onShareSignal(signal) },
                        onDelete = if (signal.isCustom) ({ onDeleteSignal(signal) }) else null,
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = onAddSignalClick,
            containerColor = GoldPrimary,
            contentColor = ObsidianBlack,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_signal_fab"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.btn_add_signal),
            )
        }
    }
}

@Composable
private fun SignalCountBadge(
    label: String,
    count: Int,
    color: androidx.compose.ui.graphics.Color,
) {
    Column(horizontalAlignment = Alignment.End) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextDim)
        Text(text = "$count", style = MaterialTheme.typography.titleLarge, color = color)
    }
}
