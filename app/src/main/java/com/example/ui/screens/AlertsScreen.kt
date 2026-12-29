package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.TruGoldUiState
import com.example.ui.components.AssetEmblemBadge
import com.example.ui.components.ConfidenceRingBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SignalDirectionChip
import com.example.ui.components.TerminalCard
import com.example.ui.theme.GoldBorderCard
import com.example.ui.theme.GoldBorderGlow
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun AlertsScreen(
    state: TruGoldUiState,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            TerminalCard(borderColor = GoldBorderGlow.copy(alpha = 0.6f)) {
                SectionHeader(title = "LIVE ALERTS FEED", accentGold = true)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Real-time BezzlePulse breakout & structure notifications.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
            }
        }
        items(state.liveAlerts, key = { it.id }) { alert ->
            TerminalCard(borderColor = GoldBorderCard) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AssetEmblemBadge(symbol = alert.pair, size = 38.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = alert.pair,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = GoldHighlight,
                            )
                            SignalDirectionChip(alert.direction)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = alert.title,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                        )
                        Text(
                            text = alert.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                        )
                        Text(
                            text = alert.ageLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextDim,
                        )
                    }
                    ConfidenceRingBadge(percent = alert.confidence, size = 42.dp)
                }
            }
        }
    }
}
