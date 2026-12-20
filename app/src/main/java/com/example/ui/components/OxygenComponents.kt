package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalOxygenStyle
import com.example.ui.theme.OxygenAmber
import com.example.ui.theme.OxygenOk
import com.example.ui.theme.OxygenOrange
import com.example.ui.theme.OxygenRoseChart
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun OxygenAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val style = LocalOxygenStyle.current
    val baseBg = MaterialTheme.colorScheme.background
    val topGlow = style.accent.copy(alpha = if (style.isDark) 0.28f else 0.14f)
    val bottomGlow = style.accentDeep.copy(alpha = if (style.isDark) 0.36f else 0.10f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(topGlow, Color.Transparent),
                        center = Offset(0f, 0f),
                        radius = size.maxDimension * 0.65f,
                    ),
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(bottomGlow, Color.Transparent),
                        center = Offset(size.width, size.height),
                        radius = size.maxDimension * 0.7f,
                    ),
                )
            },
    ) {
        content()
    }
}

@Composable
fun OxygenCard(
    modifier: Modifier = Modifier,
    highlightBorder: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val style = LocalOxygenStyle.current
    val shape = RoundedCornerShape(18.dp)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val borderColor = if (highlightBorder) style.accent else style.glassRim

    val bgModifier = when (style.cardStyle) {
        "glass" -> Modifier
            .clip(shape)
            .background(
                if (style.isDark) {
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF601A30).copy(alpha = 0.56f),
                            Color(0xFF280C16).copy(alpha = 0.76f),
                        ),
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            surfaceColor.copy(alpha = 0.90f),
                            surfaceColor.copy(alpha = 0.70f),
                        ),
                    )
                },
            )
            .border(1.dp, borderColor, shape)

        "flat" -> Modifier
            .clip(shape)
            .background(
                if (highlightBorder) style.accent.copy(alpha = 0.16f)
                else style.accent.copy(alpha = 0.08f).let { tint ->
                    if (style.isDark) Color(0xFF260D16) else Color(0xFFEBEFF7)
                },
            )

        "outline" -> Modifier
            .clip(shape)
            .background(Color.Transparent)
            .border(1.5.dp, if (highlightBorder) style.accent else style.border, shape)

        else -> Modifier // soft
            .clip(shape)
            .background(surfaceColor)
            .border(1.dp, if (highlightBorder) style.accent else style.border.copy(alpha = 0.75f), shape)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(bgModifier)
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun OxygenProgressBar(
    percent: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    color: Color = LocalOxygenStyle.current.accent,
) {
    val style = LocalOxygenStyle.current
    val target = percent.coerceIn(0f, 100f) / 100f
    val animDuration = if (style.animStyle == "off") 0 else 650
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = animDuration, easing = FastOutSlowInEasing),
        label = "progress_bar",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(99.dp))
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated)
                .clip(RoundedCornerShape(99.dp))
                .background(color),
        )
    }
}

@Composable
fun OxygenProgressRing(
    percent: Int,
    modifier: Modifier = Modifier,
    size: Dp = 88.dp,
) {
    val style = LocalOxygenStyle.current
    val target = percent.coerceIn(0, 100) / 100f
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = if (style.animStyle == "off") tween(0) else tween(900, easing = FastOutSlowInEasing),
        label = "hero_ring",
    )
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            val inset = stroke / 2f
            drawCircle(
                color = Color.Black.copy(alpha = 0.30f),
                radius = (this.size.minDimension - stroke * 1.4f) / 2f,
            )
            drawArc(
                color = Color.White.copy(alpha = 0.25f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(this.size.width - stroke, this.size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = Color.White,
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(this.size.width - stroke, this.size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Text(
            text = "${(animated * 100).toInt()}%",
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
            color = Color.White,
        )
    }
}

@Composable
fun OxygenPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
) {
    val style = LocalOxygenStyle.current
    val shape = RoundedCornerShape(10.dp)
    val bgBrush = if (containerColor != null) {
        Brush.linearGradient(listOf(containerColor, containerColor))
    } else {
        Brush.linearGradient(listOf(style.accent, style.accentDeep))
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .alpha(if (enabled) 1f else 0.45f)
            .background(bgBrush)
            .border(1.dp, Color.White.copy(alpha = 0.25f), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun OxygenSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    accentOverride: Color? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
) {
    val style = LocalOxygenStyle.current
    val activeColor = accentOverride ?: style.accent
    val shape = RoundedCornerShape(10.dp)
    val bg = if (selected) activeColor.copy(alpha = 0.24f) else activeColor.copy(alpha = 0.12f)
    val border = if (selected) activeColor else activeColor.copy(alpha = 0.28f)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(bg)
            .border(if (selected) 1.5.dp else 1.dp, border, shape)
            .clickable(onClick = onClick)
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun OxygenCheckbox(
    checked: Boolean,
    onToggle: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val style = LocalOxygenStyle.current
    val scale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.96f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "checkbox",
    )
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size((24 * scale).dp)
                .clip(RoundedCornerShape(7.dp))
                .background(if (checked) style.accent else Color.Transparent)
                .border(
                    width = 2.dp,
                    color = if (checked) style.accent else MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(7.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = contentDescription,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun OxygenStatCard(
    title: String,
    value: String,
    subtitle: String? = null,
    progressPercent: Float? = null,
    modifier: Modifier = Modifier,
) {
    OxygenCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
        if (progressPercent != null) {
            Spacer(modifier = Modifier.height(8.dp))
            OxygenProgressBar(percent = progressPercent)
        }
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun OxygenBarChart(
    values: List<Int>,
    labels: List<String>,
    barColor: Color = LocalOxygenStyle.current.accent,
    modifier: Modifier = Modifier,
    height: Dp = 148.dp,
) {
    val style = LocalOxygenStyle.current
    val maxVal = (values.maxOrNull() ?: 0).coerceAtLeast(1)
    val shouldScroll = values.size > 14
    val rowModifier = if (shouldScroll) {
        modifier.fillMaxWidth().height(height).horizontalScroll(rememberScrollState())
    } else {
        modifier.fillMaxWidth().height(height)
    }

    val progress = remember(values) { Animatable(if (style.animStyle == "off") 1f else 0f) }
    LaunchedEffect(values) {
        if (style.animStyle != "off") {
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(650, easing = FastOutSlowInEasing))
        } else {
            progress.snapTo(1f)
        }
    }

    Row(
        modifier = rowModifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        values.forEachIndexed { idx, value ->
            val ratio = (value.toFloat() / maxVal.toFloat()) * progress.value
            Column(
                modifier = if (shouldScroll) Modifier.width(28.dp).fillMaxHeight() else Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                Text(
                    text = if (value > 0) value.toString() else "",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(0.72f),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    val barHeightFraction = ratio.coerceIn(0.03f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(barHeightFraction)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(barColor),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = labels.getOrElse(idx) { "" },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

data class HorizontalBarItem(
    val label: String,
    val value: Float,
    val valueLabel: String,
)

@Composable
fun OxygenHorizontalBars(
    items: List<HorizontalBarItem>,
    barColor: Color = LocalOxygenStyle.current.accent,
    emptyText: String = "No data yet.",
) {
    if (items.isEmpty()) {
        Text(
            text = emptyText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    val maxVal = items.maxOfOrNull { it.value }?.coerceAtLeast(1f) ?: 1f
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEach { item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1.2f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                OxygenProgressBar(
                    percent = (item.value / maxVal) * 100f,
                    color = barColor,
                    modifier = Modifier.weight(1.6f),
                )
                Text(
                    text = item.valueLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(54.dp),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun OxygenActivityHeatmap(
    scores: List<Int>,
    modifier: Modifier = Modifier,
) {
    val accent = LocalOxygenStyle.current.accent
    val columns = 12
    val rows = 7
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(118.dp),
    ) {
        val gap = 4.dp.toPx()
        val cellW = (size.width - gap * (columns - 1)) / columns
        val cellH = (size.height - gap * (rows - 1)) / rows
        val radius = 3.dp.toPx()
        scores.take(columns * rows).forEachIndexed { index, sc ->
            val col = index / rows
            val row = index % rows
            val alpha = if (sc <= 0) 0.10f else (0.25f + (sc * 0.2f).coerceAtMost(0.75f))
            drawRoundRect(
                color = accent.copy(alpha = alpha),
                topLeft = Offset(col * (cellW + gap), row * (cellH + gap)),
                size = Size(cellW, cellH),
                cornerRadius = CornerRadius(radius, radius),
            )
        }
    }
}

@Composable
fun OxygenDropdownField(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(shape)
                .clickable { expanded = true },
            shape = shape,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    if (label.isNotBlank()) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = selected,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = "Select $label",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt, style = MaterialTheme.typography.bodyMedium) },
                    onClick = {
                        onSelect(opt)
                        expanded = false
                    },
                )
            }
        }
    }
}

private data class ConfettiParticle(
    val xFraction: Float,
    val driftX: Float,
    val rotationDeg: Float,
    val delayFraction: Float,
    val colorIndex: Int,
    val isCircle: Boolean,
)

@Composable
fun OxygenConfettiOverlay(
    trigger: Int,
    modifier: Modifier = Modifier,
) {
    val style = LocalOxygenStyle.current
    val palette = remember(style.accent, style.accentDeep) {
        listOf(style.accent, style.accentDeep, OxygenOrange, OxygenOk, OxygenAmber, OxygenRoseChart)
    }
    val progress = remember { Animatable(1f) }
    val particles = remember(trigger) {
        val rng = Random(trigger * 31 + 7)
        List(42) { i ->
            ConfettiParticle(
                xFraction = rng.nextFloat(),
                driftX = (rng.nextFloat() - 0.5f) * 180f,
                rotationDeg = rng.nextFloat() * 720f,
                delayFraction = rng.nextFloat() * 0.22f,
                colorIndex = i % 6,
                isCircle = i % 3 == 0,
            )
        }
    }

    LaunchedEffect(trigger) {
        if (trigger > 0) {
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(1600, easing = FastOutSlowInEasing))
        }
    }

    if (progress.value < 1f && trigger > 0) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val t = progress.value
            particles.forEach { p ->
                val local = ((t - p.delayFraction) / (1f - p.delayFraction)).coerceIn(0f, 1f)
                if (local > 0f && local < 1f) {
                    val x = p.xFraction * size.width + p.driftX * local
                    val y = -24f + local * (size.height + 60f)
                    val color = palette[p.colorIndex].copy(alpha = 1f - (local * 0.6f))
                    rotate(degrees = p.rotationDeg * local, pivot = Offset(x, y)) {
                        if (p.isCircle) {
                            drawCircle(color = color, radius = 9f, center = Offset(x, y))
                        } else {
                            drawRect(color = color, topLeft = Offset(x - 6f, y - 9f), size = Size(12f, 18f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OxygenSplashOverlay(visible: Boolean) {
    val style = LocalOxygenStyle.current
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(350),
        label = "splash_alpha",
    )
    if (alpha > 0.01f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(alpha)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) { append("OXYGEN ") }
                    withStyle(SpanStyle(color = style.accent)) { append("OS") }
                },
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = OutfitFontFamily,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                ),
            )
        }
    }
}
