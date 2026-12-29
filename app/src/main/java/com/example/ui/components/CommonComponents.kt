package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FeedMode
import com.example.data.IndicatorBias
import com.example.data.MonthlyReturn
import com.example.data.SignalDirection
import com.example.data.SignalStatus
import com.example.data.TickerQuote
import com.example.data.TradingSignal
import com.example.data.formatPrice
import com.example.data.formatSignedPercent
import com.example.ui.theme.BarTrack
import com.example.ui.theme.BuyGreen
import com.example.ui.theme.BuyGreenBg
import com.example.ui.theme.BuyGreenBorder
import com.example.ui.theme.CardBorder
import com.example.ui.theme.GoldBorderCard
import com.example.ui.theme.GoldBorderGlow
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MonoPriceStyle
import com.example.ui.theme.NeutralAmber
import com.example.ui.theme.NeutralAmberBg
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianHeader
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SellRed
import com.example.ui.theme.SellRedBg
import com.example.ui.theme.SellRedBorder
import com.example.ui.theme.SignalBorder
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import java.util.Locale

@Composable
fun TerminalCard(
    modifier: Modifier = Modifier,
    borderColor: Color = GoldBorderCard,
    backgroundColor: Color = ObsidianCard,
    contentPadding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    listOf(backgroundColor, Color(0xFF0A0806))
                )
            )
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    accentGold: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 12.sp,
                letterSpacing = 1.2.sp,
            ),
            color = if (accentGold) GoldHighlight else TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        trailing?.invoke()
    }
}

@Composable
fun BrandTopBar(
    feedMode: FeedMode,
    tickers: List<TickerQuote>,
    onLiveBadgeClick: () -> Unit,
    onAlertsClick: () -> Unit,
    showInlineBrandLogo: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "live_pill")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dot_alpha",
    )

    val liveText = when (feedMode) {
        FeedMode.WEBSOCKET -> "LIVE WS"
        FeedMode.REST_API -> "LIVE API"
        FeedMode.SIMULATED -> "GO LIVE"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianHeader),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                if (showInlineBrandLogo) {
                    BezzleMonogram(size = 34.dp)
                    Spacer(modifier = Modifier.width(9.dp))
                }
                Column {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 20.sp,
                                    color = GoldHighlight,
                                )
                            ) {
                                append("Tru Gold Signals ")
                            }
                            withStyle(
                                SpanStyle(
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 13.sp,
                                    color = GoldPrimary.copy(alpha = 0.85f),
                                )
                            ) {
                                append("BezzlePulse")
                            }
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = "GOLD SIGNAL INTERFACE •",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.5.sp,
                                letterSpacing = 0.9.sp,
                            ),
                            color = TextDim,
                            maxLines = 1,
                        )
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .alpha(dotAlpha)
                                .clip(CircleShape)
                                .background(BuyGreen),
                        )
                        Text(
                            text = "Live • XAU/USD",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = BuyGreen,
                            maxLines = 1,
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onAlertsClick,
                    modifier = Modifier.testTag("top_alerts_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Alerts",
                        tint = GoldPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Surface(
                    onClick = onLiveBadgeClick,
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF17130D),
                    modifier = Modifier.testTag("live_market_pill"),
                ) {
                    Row(
                        modifier = Modifier
                            .border(1.dp, GoldBorderGlow.copy(alpha = 0.75f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = GoldHighlight,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = liveText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.6.sp,
                            ),
                            color = GoldHighlight,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Reference top ticker tape strip (XAU/USD, EUR/USD, BTC/USD, US30)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF070604))
                .border(0.5.dp, GoldBorderSubtle)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tickers.forEach { q ->
                val isUp = q.changePercent >= 0
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = q.symbol,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        ),
                        color = TextPrimary,
                    )
                    Text(
                        text = q.priceDisplay,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = TextSecondaryOrMuted,
                    )
                    Text(
                        text = "${if (isUp) "▲" else "▼"} ${formatSignedPercent(q.changePercent)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = if (isUp) BuyGreen else SellRed,
                    )
                }
            }
        }
    }
}

private val TextSecondaryOrMuted = Color(0xFFCBBFA5)

@Composable
fun MoodProgressBar(
    label: String,
    percent: Int,
    barColor: Color = GoldPrimary,
    modifier: Modifier = Modifier,
) {
    val animatedFraction by animateFloatAsState(
        targetValue = (percent.coerceIn(0, 100) / 100f),
        animationSpec = tween(600),
        label = "mood_progress",
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Text(text = "$percent%", style = MaterialTheme.typography.labelMedium, color = GoldHighlight)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(BarTrack),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .height(6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(barColor),
            )
        }
    }
}

@Composable
fun SignalDirectionChip(
    direction: SignalDirection,
    modifier: Modifier = Modifier,
) {
    val (fg, bg, border) = when (direction) {
        SignalDirection.BUY -> Triple(BuyGreen, BuyGreenBg, BuyGreenBorder.copy(alpha = 0.7f))
        SignalDirection.SELL -> Triple(SellRed, SellRedBg, SellRedBorder.copy(alpha = 0.7f))
        SignalDirection.HOLD -> Triple(GoldHighlight, NeutralAmberBg, GoldBorderGlow.copy(alpha = 0.5f))
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(5.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(5.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        Text(
            text = direction.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                letterSpacing = 0.6.sp,
            ),
            color = fg,
        )
    }
}

@Composable
fun StatusPill(status: SignalStatus, modifier: Modifier = Modifier) {
    val (fg, bg) = when (status) {
        SignalStatus.ACTIVE -> GoldHighlight to GoldPrimary.copy(alpha = 0.16f)
        SignalStatus.TP_HIT -> BuyGreen to BuyGreenBg
        SignalStatus.SL_HIT -> SellRed to SellRedBg
        SignalStatus.PENDING -> TextMuted to ObsidianElevated
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(5.dp))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = fg,
        )
    }
}

/**
 * Exact Live Signal card from the reference right-hand panel:
 * Asset emblem + Pair & Price + BUY/SELL/HOLD badge + % delta + golden circular Confidence Ring + age.
 */
@Composable
fun LiveSignalRingRow(
    signal: TradingSignal,
    isFeatured: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPositive = signal.changePercent >= 0
    val deltaColor = when (signal.direction) {
        SignalDirection.BUY -> BuyGreen
        SignalDirection.SELL -> SellRed
        SignalDirection.HOLD -> BuyGreen.copy(alpha = 0.8f)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isFeatured) {
                    Brush.horizontalGradient(listOf(Color(0xFF261E11), Color(0xFF14110B)))
                } else {
                    Brush.horizontalGradient(listOf(Color(0xFF13100B), Color(0xFF0E0C08)))
                }
            )
            .border(
                1.dp,
                if (isFeatured) GoldBorderGlow else GoldBorderSubtle,
                RoundedCornerShape(12.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        AssetEmblemBadge(symbol = signal.pair, size = 32.dp)
        Column(modifier = Modifier.weight(1f)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = signal.pair,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                )
                Text(
                    text = signal.formattedEntry,
                    style = MonoPriceStyle.copy(fontSize = 11.sp),
                    color = if (isFeatured) GoldHighlight else TextMuted,
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SignalDirectionChip(signal.direction)
                Text(
                    text = "${if (isPositive) "+" else ""}${String.format(Locale.US, "%.2f", signal.changePercent)}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = deltaColor,
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ConfidenceRingBadge(percent = signal.confidence, size = 38.dp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = signal.timestampLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                color = TextDim,
            )
        }
    }
}

@Composable
fun FullSignalCard(
    signal: TradingSignal,
    onClick: () -> Unit,
    onSendTelegram: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(listOf(ObsidianCard, Color(0xFF0A0806)))
            )
            .border(
                1.dp,
                if (signal.status == SignalStatus.ACTIVE) GoldBorderGlow.copy(alpha = 0.7f) else CardBorder,
                RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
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
                AssetEmblemBadge(symbol = signal.pair, size = 30.dp)
                Column {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = signal.pair,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                        )
                        SignalDirectionChip(signal.direction)
                        StatusPill(signal.status)
                    }
                    Text(
                        text = "${signal.timeframe.label} • ${signal.timestampLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextDim,
                    )
                }
            }
            ConfidenceRingBadge(percent = signal.confidence, size = 40.dp)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = signal.title,
            style = MaterialTheme.typography.titleSmall,
            color = GoldHighlight,
        )
        Text(
            text = signal.notes,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ObsidianElevated)
                .border(1.dp, SignalBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PriceLevelColumn("ENTRY", formatPrice(signal.entryPrice), TextPrimary)
            PriceLevelColumn("TARGET", formatPrice(signal.takeProfit), BuyGreen)
            PriceLevelColumn("STOP", formatPrice(signal.stopLoss), SellRed)
            PriceLevelColumn(
                "R:R",
                "1:${String.format(Locale.US, "%.1f", signal.riskRewardRatio)}",
                GoldHighlight,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_signal),
                        tint = SellRed.copy(alpha = 0.85f),
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = stringResource(R.string.cd_copy_signal),
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
            IconButton(onClick = onShare) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = stringResource(R.string.cd_share_signal),
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Surface(
                onClick = onSendTelegram,
                shape = RoundedCornerShape(8.dp),
                color = GoldPrimary,
                modifier = Modifier.testTag("send_telegram_${signal.id}"),
            ) {
                Row(
                    modifier = Modifier
                        .background(Brush.horizontalGradient(listOf(GoldBright, GoldPrimary, GoldDeep)))
                        .padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Send,
                        contentDescription = stringResource(R.string.cd_send_telegram),
                        tint = ObsidianBlack,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "EXECUTE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = ObsidianBlack,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun PriceLevelColumn(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp), color = TextDim)
        Text(text = value, style = MonoPriceStyle, color = valueColor)
    }
}

@Composable
fun BiasBadge(bias: IndicatorBias, text: String, modifier: Modifier = Modifier) {
    val (fg, bg) = when (bias) {
        IndicatorBias.BULLISH -> BuyGreen to BuyGreenBg
        IndicatorBias.BEARISH -> SellRed to SellRedBg
        IndicatorBias.NEUTRAL -> GoldHighlight to NeutralAmberBg
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
        )
    }
}

@Composable
fun EquityCurveChart(
    values: List<Double>,
    modifier: Modifier = Modifier,
    height: Dp = 180.dp,
) {
    if (values.size < 2) return
    val minVal = values.minOrNull() ?: 0.0
    val maxVal = values.maxOrNull() ?: 1.0
    val span = (maxVal - minVal).coerceAtLeast(1.0)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF090705))
            .border(1.dp, GoldBorderSubtle, RoundedCornerShape(10.dp))
            .padding(14.dp),
    ) {
        val w = size.width
        val h = size.height
        val step = w / (values.size - 1)

        val line = Path()
        val fill = Path()
        values.forEachIndexed { idx, v ->
            val x = idx * step
            val norm = ((v - minVal) / span).toFloat()
            val y = h - (norm * h * 0.88f) - (h * 0.06f)
            if (idx == 0) {
                line.moveTo(x, y)
                fill.moveTo(x, h)
                fill.lineTo(x, y)
            } else {
                line.lineTo(x, y)
                fill.lineTo(x, y)
            }
            if (idx == values.lastIndex) {
                fill.lineTo(x, h)
                fill.close()
                drawCircle(color = GoldHighlight, radius = 5.dp.toPx(), center = Offset(x, y))
            }
        }
        drawPath(
            path = fill,
            brush = Brush.verticalGradient(listOf(GoldPrimary.copy(alpha = 0.28f), Color.Transparent)),
        )
        drawPath(
            path = line,
            color = GoldHighlight,
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
fun MonthlyReturnsChart(
    items: List<MonthlyReturn>,
    modifier: Modifier = Modifier,
) {
    val maxAbs = (items.maxOfOrNull { kotlin.math.abs(it.percent) } ?: 10.0).coerceAtLeast(1.0)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(130.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        items.forEach { item ->
            val isPositive = item.percent >= 0
            val barColor = if (isPositive) GoldBright else SellRed
            val heightRatio = (kotlin.math.abs(item.percent) / maxAbs).toFloat().coerceIn(0.12f, 1f)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                Text(
                    text = "${if (isPositive) "+" else ""}${String.format(Locale.US, "%.1f", item.percent)}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (isPositive) BuyGreen else SellRed,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height((88 * heightRatio).dp),
                ) {
                    drawRoundRect(
                        brush = if (isPositive) {
                            Brush.verticalGradient(listOf(GoldHighlight, GoldDeep))
                        } else {
                            Brush.verticalGradient(listOf(SellRed, SellRedBg))
                        },
                        topLeft = Offset.Zero,
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.month,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = TextMuted,
                )
            }
        }
    }
}
