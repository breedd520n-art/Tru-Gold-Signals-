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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.formatSignedPercent
import com.example.ui.TruGoldUiState
import com.example.ui.components.AssetEmblemBadge
import com.example.ui.components.MiniGoldSparkline
import com.example.ui.components.SectionHeader
import com.example.ui.components.TerminalCard
import com.example.ui.theme.BuyGreen
import com.example.ui.theme.GoldBorderCard
import com.example.ui.theme.GoldBorderGlow
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SellRed
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun MarketsScreen(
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
                SectionHeader(title = "GLOBAL MARKET STATUS", accentGold = true)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(BuyGreen),
                    )
                    Text(
                        text = "All Markets Open",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = BuyGreen,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "London • New York • Tokyo Liquidity Active",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
            }
        }

        items(state.topMovers, key = { it.symbol }) { asset ->
            val isUp = asset.changePercent >= 0
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianElevated)
                    .border(
                        1.dp,
                        if (asset.symbol == "XAU/USD") GoldBorderGlow else GoldBorderCard,
                        RoundedCornerShape(14.dp),
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    AssetEmblemBadge(symbol = asset.symbol, size = 38.dp)
                    Column {
                        Text(
                            text = asset.symbol,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                        )
                        Text(
                            text = "${asset.name} • ${asset.category}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextDim,
                        )
                    }
                }
                MiniGoldSparkline(
                    values = asset.sparkline,
                    lineColor = if (isUp) GoldPrimary else SellRed,
                    fillArea = true,
                    modifier = Modifier
                        .width(64.dp)
                        .height(26.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .border(0.5.dp, GoldBorderSubtle, RoundedCornerShape(4.dp)),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = asset.priceDisplay,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (asset.symbol == "XAU/USD") GoldHighlight else TextPrimary,
                    )
                    Text(
                        text = "${if (isUp) "▲" else "▼"} ${formatSignedPercent(asset.changePercent)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isUp) BuyGreen else SellRed,
                    )
                }
            }
        }
    }
}
