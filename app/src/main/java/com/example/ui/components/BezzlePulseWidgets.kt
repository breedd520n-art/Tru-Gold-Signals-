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
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CandlePoint
import com.example.data.formatPrice
import com.example.data.formatSignedPercent
import com.example.ui.theme.BarTrack
import com.example.ui.theme.BuyGreen
import com.example.ui.theme.GoldBorderCard
import com.example.ui.theme.GoldBorderGlow
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldWarmGlow
import com.example.ui.theme.ObsidianChart
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOrbCore
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SellRed
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * The iconic circular golden "B" Bezzle monogram emblem matching the reference top-left mark.
 */
@Composable
fun BezzleMonogram(
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (this.size.minDimension <= 1f) return@Canvas
            val strokeOuter = Stroke(width = 1.6.dp.toPx())
            val strokeInner = Stroke(width = 1.dp.toPx())
            val goldGrad = Brush.linearGradient(listOf(GoldHighlight, GoldPrimary, GoldDeep))
            drawCircle(brush = goldGrad, style = strokeOuter)
            drawCircle(
                brush = Brush.radialGradient(listOf(GoldWarmGlow.copy(alpha = 0.22f), Color.Transparent)),
                radius = this.size.minDimension * 0.48f,
            )
            drawCircle(
                color = GoldPrimary.copy(alpha = 0.55f),
                radius = this.size.minDimension * 0.40f,
                style = strokeInner,
            )
        }
        Text(
            text = "B",
            fontFamily = PlayfairDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.52f).sp,
            color = GoldHighlight,
        )
    }
}

/**
 * Luminous concentric golden BEZZLEPULSE energy orb with rotating orbital arcs,
 * shimmer dust particles, and an animated glowing golden EKG pulse waveform.
 */
@Composable
fun BezzlePulseOrb(
    verdictTitle: String,
    changePercent: Double,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "bezzle_orb")
    val ringRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ring_rot",
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_pulse",
    )
    val waveShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_shift",
    )

    val particles = remember {
        (0 until 34).map { idx ->
            val angle = (idx * 37.5) % 360.0
            val dist = 0.36f + ((idx * 17) % 14) * 0.012f
            val r = 1.1f + (idx % 3) * 0.85f
            Triple(angle, dist, r)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val maxR = size.minDimension / 2f
            if (maxR <= 2f) return@Canvas
            val center = Offset(w / 2f, h / 2f)

            // Ambient warm golden bloom behind the orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldWarmGlow.copy(alpha = 0.42f * glowPulse),
                        GoldPrimary.copy(alpha = 0.22f * glowPulse),
                        GoldDeep.copy(alpha = 0.06f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = maxR * 0.98f,
                ),
                radius = maxR * 0.98f,
                center = center,
            )

            // Outer calibrated faint ring + rotating tick segments
            rotate(degrees = ringRotation * 0.35f, pivot = center) {
                drawCircle(
                    color = GoldPrimary.copy(alpha = 0.28f),
                    radius = maxR * 0.87f,
                    center = center,
                    style = Stroke(width = 1.dp.toPx()),
                )
                for (i in 0 until 60) {
                    val rad = (i * 6.0) * PI / 180.0
                    val innerR = maxR * if (i % 5 == 0) 0.82f else 0.845f
                    val outerR = maxR * 0.87f
                    drawLine(
                        color = GoldHighlight.copy(alpha = if (i % 5 == 0) 0.55f else 0.22f),
                        start = Offset(
                            center.x + (cos(rad) * innerR).toFloat(),
                            center.y + (sin(rad) * innerR).toFloat(),
                        ),
                        end = Offset(
                            center.x + (cos(rad) * outerR).toFloat(),
                            center.y + (sin(rad) * outerR).toFloat(),
                        ),
                        strokeWidth = if (i % 5 == 0) 1.5.dp.toPx() else 0.9.dp.toPx(),
                    )
                }
            }

            // Faceted luminous golden orbital rings
            rotate(degrees = -ringRotation, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            GoldPrimary.copy(alpha = 0.8f),
                            GoldHighlight,
                            GoldWarmGlow,
                            GoldDeep.copy(alpha = 0.3f),
                            Color.Transparent,
                        ),
                        center = center,
                    ),
                    startAngle = -30f,
                    sweepAngle = 210f,
                    useCenter = false,
                    topLeft = Offset(center.x - maxR * 0.78f, center.y - maxR * 0.78f),
                    size = Size(maxR * 1.56f, maxR * 1.56f),
                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // Thick glowing champagne gold ring shell
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        GoldHighlight,
                        GoldWarmGlow,
                        GoldDeep,
                        GoldPrimary,
                        GoldHighlight,
                    ),
                    center = center,
                ),
                radius = maxR * 0.71f,
                center = center,
                style = Stroke(width = 7.dp.toPx()),
            )
            // Crisp inner white-gold rim halo
            drawCircle(
                color = GoldHighlight.copy(alpha = 0.72f * glowPulse),
                radius = maxR * 0.675f,
                center = center,
                style = Stroke(width = 1.6.dp.toPx()),
            )

            // Dark obsidian inner face
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF211809).copy(alpha = 0.95f),
                        ObsidianOrbCore,
                        Color(0xFF060403),
                    ),
                    center = center,
                    radius = maxR * 0.66f,
                ),
                radius = maxR * 0.66f,
                center = center,
            )

            // Floating gold shimmer dust particles around outer perimeter
            rotate(degrees = ringRotation * 0.25f, pivot = center) {
                particles.forEach { (deg, distNorm, radPx) ->
                    val rad = deg * PI / 180.0
                    val px = center.x + (cos(rad) * maxR * distNorm * 2.0f).toFloat()
                    val py = center.y + (sin(rad) * maxR * distNorm * 2.0f).toFloat()
                    drawCircle(
                        color = GoldHighlight.copy(alpha = (0.35f + 0.45f * glowPulse) * ((radPx / 3f).coerceIn(0.4f, 1f))),
                        radius = radPx.dp.toPx() * 0.65f,
                        center = Offset(px, py),
                    )
                }
            }

            // Golden EKG Heartbeat Pulse Waveform across the upper-center of the orb
            val waveY = center.y - maxR * 0.08f
            val waveWidth = maxR * 1.12f
            val startX = center.x - waveWidth / 2f
            val pulseOffset = (waveShift * 0.08f)
            val ekg = listOf(
                0.00f to 0.00f,
                0.16f to 0.00f,
                0.22f to -0.10f,
                0.27f to 0.06f,
                0.33f to -0.04f,
                0.38f to 0.00f,
                0.42f to -0.18f,
                0.46f to 0.14f,
                0.50f to -0.44f,
                0.55f to 0.26f,
                0.59f to -0.22f,
                0.64f to 0.05f,
                0.70f to -0.08f,
                0.76f to 0.00f,
                0.82f to -0.10f,
                0.88f to 0.03f,
                1.00f to 0.00f,
            )
            val wavePath = Path()
            val amp = maxR * 0.42f * (0.9f + 0.1f * sin(pulseOffset * 2f * PI).toFloat())
            ekg.forEachIndexed { idx, (tx, ty) ->
                val x = startX + tx * waveWidth
                val y = waveY + ty * amp
                if (idx == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
            }
            // Soft outer glow
            drawPath(
                path = wavePath,
                color = GoldWarmGlow.copy(alpha = 0.35f * glowPulse),
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            // Mid golden beam
            drawPath(
                path = wavePath,
                color = GoldPrimary,
                style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            // Hot ivory-gold core line
            drawPath(
                path = wavePath,
                color = GoldHighlight,
                style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }

        // Crisp typographic overlays inside the orb
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "BEZZLEPULSE",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 2.2.sp,
                    fontSize = 10.sp,
                ),
                color = TextSecondary.copy(alpha = 0.85f),
            )
            Spacer(modifier = Modifier.height(66.dp))
            Text(
                text = verdictTitle,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    fontSize = 20.sp,
                ),
                color = GoldHighlight,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "▲ ${formatSignedPercent(changePercent)}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = BuyGreen,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = TextMuted,
            )
        }
    }
}

/**
 * Reference-faithful XAU/USD Candlestick chart with glowing golden trendline curve,
 * radial breakout flare, floating BUY SIGNAL callout, and touch-scrub inspection.
 */
@Composable
fun GoldCandlestickChart(
    candles: List<CandlePoint>,
    entryLabel: String = "2,381.20",
    confidencePercent: Int = 94,
    height: Dp = 250.dp,
    modifier: Modifier = Modifier,
) {
    if (candles.size < 4) return

    var scrubIndex by remember { mutableStateOf<Int?>(null) }
    val minPrice = remember(candles) { candles.minOf { it.low } - 2.2 }
    val maxPrice = remember(candles) { candles.maxOf { it.high } + 3.2 }
    val range = (maxPrice - minPrice).coerceAtLeast(1.0)
    val scrubbed = scrubIndex?.let { candles.getOrNull(it.coerceIn(0, candles.lastIndex)) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 4.dp, end = 48.dp, top = 12.dp, bottom = 22.dp)
                .pointerInput(candles.size) {
                    detectTapGestures(
                        onPress = { offset ->
                            val ratio = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                            scrubIndex = (ratio * candles.lastIndex).roundToInt()
                            tryAwaitRelease()
                            scrubIndex = null
                        },
                    )
                }
                .pointerInput(candles.size) {
                    detectHorizontalDragGestures(
                        onDragEnd = { scrubIndex = null },
                        onDragCancel = { scrubIndex = null },
                        onHorizontalDrag = { change, _ ->
                            val ratio = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                            scrubIndex = (ratio * candles.lastIndex).roundToInt()
                        },
                    )
                },
        ) {
            val w = size.width
            val h = size.height
            val slotW = w / candles.size.toFloat()
            val bodyW = (slotW * 0.44f).coerceAtLeast(3.dp.toPx())

            fun yFor(p: Double): Float {
                val n = ((p - minPrice) / range).toFloat().coerceIn(0f, 1f)
                return h - n * h
            }

            // Subtle horizontal gridlines
            val dash = PathEffect.dashPathEffect(floatArrayOf(4f, 6f), 0f)
            for (i in 0..4) {
                val y = (h / 4f) * i
                drawLine(
                    color = Color(0xFF282114),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f,
                    pathEffect = dash,
                )
            }

            // Smooth golden trend support curve under the candles
            val curvePath = Path()
            val fillPath = Path()
            candles.forEachIndexed { idx, c ->
                val x = idx * slotW + slotW / 2f
                val baseVal = (c.low + c.close) * 0.5 - (range * 0.04)
                val y = yFor(baseVal)
                if (idx == 0) {
                    curvePath.moveTo(x, y)
                    fillPath.moveTo(x, h)
                    fillPath.lineTo(x, y)
                } else {
                    val prev = candles[idx - 1]
                    val prevX = (idx - 1) * slotW + slotW / 2f
                    val prevY = yFor((prev.low + prev.close) * 0.5 - (range * 0.04))
                    val cx = (prevX + x) * 0.5f
                    curvePath.cubicTo(cx, prevY, cx, y, x, y)
                    fillPath.cubicTo(cx, prevY, cx, y, x, y)
                }
            }
            fillPath.lineTo(w, h)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        GoldWarmGlow.copy(alpha = 0.24f),
                        GoldPrimary.copy(alpha = 0.06f),
                        Color.Transparent,
                    ),
                ),
            )
            drawPath(
                path = curvePath,
                color = GoldWarmGlow.copy(alpha = 0.25f),
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
            )
            drawPath(
                path = curvePath,
                color = GoldBright,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )

            // Draw glowing breakout candlesticks
            candles.forEachIndexed { idx, c ->
                val cx = idx * slotW + slotW / 2f
                val isBull = c.close >= c.open
                val candleColor = if (isBull) GoldHighlight else Color(0xFF6B5327)
                val wickColor = if (isBull) GoldPrimary.copy(alpha = 0.9f) else Color(0xFF5A4929)
                val yHigh = yFor(c.high)
                val yLow = yFor(c.low)
                val yOpen = yFor(c.open)
                val yClose = yFor(c.close)
                val top = minOf(yOpen, yClose)
                val rectH = maxOf(kotlin.math.abs(yClose - yOpen), 2.5.dp.toPx())

                drawLine(
                    color = wickColor,
                    start = Offset(cx, yHigh),
                    end = Offset(cx, yLow),
                    strokeWidth = 1.2.dp.toPx(),
                )
                drawRoundRect(
                    color = candleColor,
                    topLeft = Offset(cx - bodyW / 2f, top),
                    size = Size(bodyW, rectH),
                    cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
                )

                // Highlight latest/breakout candle with radiant gold halo
                if (idx == candles.lastIndex) {
                    val lastPos = Offset(cx, yClose)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(GoldWarmGlow.copy(alpha = 0.55f), Color.Transparent),
                            center = lastPos,
                            radius = 24.dp.toPx(),
                        ),
                        radius = 24.dp.toPx(),
                        center = lastPos,
                    )
                    drawCircle(color = GoldHighlight, radius = 3.5.dp.toPx(), center = lastPos)
                    drawLine(
                        color = GoldPrimary.copy(alpha = 0.45f),
                        start = Offset(0f, yClose),
                        end = Offset(w, yClose),
                        strokeWidth = 1f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f),
                    )
                }
            }

            // Touch crosshair
            val activeIdx = scrubIndex?.coerceIn(0, candles.lastIndex)
            if (activeIdx != null) {
                val cx = activeIdx * slotW + slotW / 2f
                val cy = yFor(candles[activeIdx].close)
                drawLine(
                    color = GoldHighlight.copy(alpha = 0.6f),
                    start = Offset(cx, 0f),
                    end = Offset(cx, h),
                    strokeWidth = 1.dp.toPx(),
                )
                drawCircle(color = ObsidianChart, radius = 6.dp.toPx(), center = Offset(cx, cy))
                drawCircle(color = GoldHighlight, radius = 4.dp.toPx(), center = Offset(cx, cy))
            }
        }

        // Right price axis
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(top = 8.dp, bottom = 22.dp, end = 4.dp)
                .height(height - 30.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.End,
        ) {
            for (i in 0..4) {
                val p = maxPrice - (range * i / 4.0)
                Text(
                    text = String.format(java.util.Locale.US, "%,.0f", p),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (i == 1) GoldHighlight else TextDim,
                )
            }
        }

        // Bottom time axis
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 6.dp, end = 52.dp, bottom = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            listOf("09:30", "10:30", "11:30", "12:30", "13:00").forEach { lbl ->
                Text(
                    text = lbl,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = TextDim,
                )
            }
        }

        // Floating BezzlePulse Buy Signal Callout (exact visual match!)
        if (scrubbed != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 8.dp, top = 8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianElevated.copy(alpha = 0.94f))
                    .border(1.dp, GoldBorderGlow, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Close ${formatPrice(scrubbed.close)}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = GoldHighlight,
                )
                Text(
                    text = "H ${formatPrice(scrubbed.high)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = BuyGreen,
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 10.dp, top = 16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xE614110B))
                    .border(1.dp, GoldBorderGlow.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
            ) {
                Text(
                    text = "BEZZLEPULSE BUY SIGNAL",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                    ),
                    color = GoldHighlight,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Entry", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = TextMuted)
                    Text(entryLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = TextPrimary)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Confidence", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = TextMuted)
                    Text("$confidencePercent%", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = GoldBright)
                }
            }
        }
    }
}

/**
 * Semicircular calibrated gold gauge matching the right-side "SIGNAL STRENGTH" panel.
 */
@Composable
fun SignalStrengthSemicircleGauge(
    score: Int,
    statusLabel: String = "STRONG",
    subtitle: String = "Excellent Setup",
    modifier: Modifier = Modifier,
) {
    val animScore by animateFloatAsState(
        targetValue = (score.coerceIn(0, 100) / 100f),
        animationSpec = tween(750),
        label = "semi_gauge",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp)) {
                val radius = minOf(size.width / 2f, size.height) * 0.92f
                val center = Offset(size.width / 2f, size.height * 0.94f)
                val arcSize = Size(radius * 2f, radius * 2f)
                val topLeft = Offset(center.x - radius, center.y - radius)

                // Dark recessed track
                drawArc(
                    color = BarTrack,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Butt),
                )

                // Fine golden tick marks around the perimeter
                for (i in 0..36) {
                    val deg = 180.0 + (i * 5.0)
                    val rad = deg * PI / 180.0
                    val isMajor = i % 6 == 0
                    val rIn = radius + 6.dp.toPx()
                    val rOut = radius + if (isMajor) 14.dp.toPx() else 10.dp.toPx()
                    drawLine(
                        color = GoldPrimary.copy(alpha = if (isMajor) 0.72f else 0.30f),
                        start = Offset(center.x + (cos(rad) * rIn).toFloat(), center.y + (sin(rad) * rIn).toFloat()),
                        end = Offset(center.x + (cos(rad) * rOut).toFloat(), center.y + (sin(rad) * rOut).toFloat()),
                        strokeWidth = if (isMajor) 1.6.dp.toPx() else 1.dp.toPx(),
                    )
                }

                // Active champagne-gold sweep
                drawArc(
                    brush = Brush.horizontalGradient(
                        colors = listOf(GoldDeep, GoldPrimary, GoldHighlight, GoldWarmGlow),
                    ),
                    startAngle = 180f,
                    sweepAngle = 180f * animScore,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round),
                )

                // Crisp indicator needle
                val needleDeg = 180.0 + (180.0 * animScore)
                val needleRad = needleDeg * PI / 180.0
                val needleTip = Offset(
                    center.x + (cos(needleRad) * (radius * 0.88f)).toFloat(),
                    center.y + (sin(needleRad) * (radius * 0.88f)).toFloat(),
                )
                val needleBase = Offset(
                    center.x + (cos(needleRad) * (radius * 0.56f)).toFloat(),
                    center.y + (sin(needleRad) * (radius * 0.56f)).toFloat(),
                )
                drawLine(
                    color = GoldHighlight,
                    start = needleBase,
                    end = needleTip,
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 6.dp),
            ) {
                Text(
                    text = "$score",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp, fontWeight = FontWeight.Bold),
                    color = GoldHighlight,
                )
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    ),
                    color = GoldPrimary,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Weak", style = MaterialTheme.typography.labelSmall, color = TextDim)
            Text("Moderate", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text("Strong", style = MaterialTheme.typography.labelSmall, color = GoldPrimary)
        }
    }
}

/**
 * Circular golden confidence ring badge (94%, 81%, 76%, 62%) shown on Live Signal rows.
 */
@Composable
fun ConfidenceRingBadge(
    percent: Int,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val sweep = (percent.coerceIn(0, 100) / 100f) * 360f
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(color = BarTrack, style = stroke)
            drawArc(
                brush = Brush.sweepGradient(listOf(GoldDeep, GoldHighlight, GoldWarmGlow)),
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                style = stroke,
            )
        }
        Text(
            text = "$percent%",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = TextPrimary,
        )
    }
}

/**
 * Mini glowing golden sparkline chart used in RSI / MACD / VOLUME / Pulse Index / Top Movers.
 */
@Composable
fun MiniGoldSparkline(
    values: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = GoldPrimary,
    fillArea: Boolean = true,
) {
    if (values.size < 2) return
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val step = w / (values.size - 1)
        val path = Path()
        val fill = Path()
        values.forEachIndexed { idx, v ->
            val x = idx * step
            val y = h - (v.coerceIn(0.05f, 0.95f) * h)
            if (idx == 0) {
                path.moveTo(x, y)
                fill.moveTo(x, h)
                fill.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fill.lineTo(x, y)
            }
        }
        if (fillArea) {
            fill.lineTo(w, h)
            fill.close()
            drawPath(
                path = fill,
                brush = Brush.verticalGradient(
                    listOf(lineColor.copy(alpha = 0.28f), Color.Transparent)
                ),
            )
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

/**
 * Rising golden mini bar chart shown inside Risk & Performance.
 */
@Composable
fun MiniGoldBarChart(
    values: List<Float>,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        if (values.isEmpty()) return@Canvas
        val gap = 3.dp.toPx()
        val barW = ((size.width - gap * (values.size - 1)) / values.size).coerceAtLeast(2.dp.toPx())
        values.forEachIndexed { idx, v ->
            val barH = (v.coerceIn(0.15f, 1f) * size.height)
            val x = idx * (barW + gap)
            val y = size.height - barH
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(GoldHighlight, GoldDeep)),
                topLeft = Offset(x, y),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            )
        }
    }
}

/**
 * Brushed champagne-gold icon ring for assets (XAU/USD, EUR/USD, BTC/USD, GBP/JPY, etc.).
 */
@Composable
fun AssetEmblemBadge(
    symbol: String,
    size: Dp = 32.dp,
    modifier: Modifier = Modifier,
) {
    val label = when {
        symbol.startsWith("XAU") -> "Au"
        symbol.startsWith("XAG") -> "Ag"
        symbol.startsWith("BTC") -> "₿"
        symbol.startsWith("EUR") -> "€"
        symbol.startsWith("GBP") -> "£"
        symbol.startsWith("USOIL") -> "OIL"
        else -> "US"
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF2B2110), Color(0xFF130F09))
                )
            )
            .border(1.dp, GoldBorderCard, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (label.length >= 3) 8.sp else 11.sp,
            ),
            color = GoldHighlight,
        )
    }
}
