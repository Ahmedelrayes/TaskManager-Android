package com.taskmanager.pro.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskmanager.pro.ui.theme.LocalExtraColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

@Composable
fun MetricCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val extra = LocalExtraColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, extra.cardBorder)
    ) {
        content()
    }
}

@Composable
fun ArcGauge(
    percent: Float,
    color: Color,
    centerLabel: String,
    subtitle: String = "",
    size: Dp = 112.dp,
    strokeWidth: Dp = 10.dp
) {
    val animated by animateFloatAsState(
        targetValue = percent.coerceIn(0f, 100f),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "arcGauge"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(strokeWidth / 2)) {
            val sweepTotal = 250f
            val startAngle = 145f
            val strokePx = strokeWidth.toPx()

            drawArc(
                color = trackColor,
                startAngle = startAngle,
                sweepAngle = sweepTotal,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(color.copy(alpha = 0.65f), color, color)
                ),
                startAngle = startAngle,
                sweepAngle = (animated / 100f) * sweepTotal,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = LocalExtraColors.current.mutedText,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun LiveAreaChart(
    values: List<Float>,
    lineColor: Color,
    maxValue: Float = 100f,
    minValue: Float = 0f,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(120.dp)
) {
    val gridColor = LocalExtraColors.current.chartGrid
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val padTop = 8f
        val padBottom = 8f
        val usableH = (h - padTop - padBottom).coerceAtLeast(1f)

        // Subtle horizontal grid lines
        for (i in 0..3) {
            val y = padTop + (usableH / 3f) * i
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.2f
            )
        }

        if (values.isEmpty()) return@Canvas
        val range = (maxValue - minValue).coerceAtLeast(0.1f)
        val pts = if (values.size == 1) listOf(values[0], values[0]) else values
        val stepX = w / (pts.size - 1).coerceAtLeast(1)

        val coords = pts.mapIndexed { idx, v ->
            val norm = ((v - minValue) / range).coerceIn(0f, 1f)
            Offset(idx * stepX, padTop + usableH * (1f - norm))
        }

        val linePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 0 until coords.size - 1) {
                val p0 = coords[i]
                val p1 = coords[i + 1]
                val midX = (p0.x + p1.x) / 2f
                cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(coords.last().x, h)
            lineTo(coords.first().x, h)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.32f), lineColor.copy(alpha = 0.02f)),
                startY = padTop,
                endY = h
            )
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Glowing live dot at tip
        val last = coords.last()
        drawCircle(
            color = lineColor.copy(alpha = 0.28f),
            radius = 12f,
            center = last
        )
        drawCircle(
            color = lineColor,
            radius = 5.5f,
            center = last
        )
    }
}

@Composable
fun DualNetworkChart(
    downValues: List<Float>,
    upValues: List<Float>,
    downColor: Color,
    upColor: Color,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(126.dp)
) {
    val gridColor = LocalExtraColors.current.chartGrid
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val padTop = 8f
        val padBottom = 8f
        val usableH = (h - padTop - padBottom).coerceAtLeast(1f)

        for (i in 0..3) {
            val y = padTop + (usableH / 3f) * i
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.2f)
        }

        val maxVal = maxOf(
            downValues.maxOrNull() ?: 0f,
            upValues.maxOrNull() ?: 0f,
            10f
        ) * 1.15f

        fun drawSeries(values: List<Float>, color: Color, fillAlpha: Float) {
            if (values.isEmpty()) return
            val pts = if (values.size == 1) listOf(values[0], values[0]) else values
            val stepX = w / (pts.size - 1).coerceAtLeast(1)
            val coords = pts.mapIndexed { idx, v ->
                val norm = (v / maxVal).coerceIn(0f, 1f)
                Offset(idx * stepX, padTop + usableH * (1f - norm))
            }
            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 0 until coords.size - 1) {
                    val p0 = coords[i]
                    val p1 = coords[i + 1]
                    val midX = (p0.x + p1.x) / 2f
                    cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                }
            }
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, h)
                lineTo(coords.first().x, h)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(color.copy(alpha = fillAlpha), color.copy(alpha = 0.01f)),
                    startY = padTop,
                    endY = h
                )
            )
            drawPath(
                path = linePath,
                color = color,
                style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            val last = coords.last()
            drawCircle(color = color.copy(alpha = 0.25f), radius = 9f, center = last)
            drawCircle(color = color, radius = 4.5f, center = last)
        }

        drawSeries(downValues, downColor, 0.28f)
        drawSeries(upValues, upColor, 0.20f)
    }
}

@Composable
fun SpecRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = LocalExtraColors.current.mutedText,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ProgressStatBar(
    label: String,
    valueText: String,
    progress: Float,
    color: Color
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(450),
        label = "statBar"
    )
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = LocalExtraColors.current.mutedText
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
        ) {
            val radius = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(color = track, cornerRadius = radius)
            if (animated > 0.01f) {
                drawRoundRect(
                    color = color,
                    size = Size(size.width * animated, size.height),
                    cornerRadius = radius
                )
            }
        }
    }
}

@Composable
fun PillBadge(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp
            ),
            color = contentColor,
            maxLines = 1
        )
    }
}

private val bitmapCache = ConcurrentHashMap<String, ImageBitmap>()

@Composable
fun AppIconImage(
    packageName: String,
    appName: String,
    iconLoader: (String) -> Drawable?,
    size: Dp = 42.dp
) {
    var bitmap by remember(packageName) { mutableStateOf(bitmapCache[packageName]) }

    LaunchedEffect(packageName) {
        if (bitmap == null) {
            val loaded = withContext(Dispatchers.IO) {
                iconLoader(packageName)?.let { drawable ->
                    drawableToBitmap(drawable, 96).asImageBitmap()
                }
            }
            if (loaded != null) {
                bitmapCache[packageName] = loaded
                bitmap = loaded
            }
        }
    }

    val current = bitmap
    if (current != null) {
        Image(
            bitmap = current,
            contentDescription = appName,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(12.dp))
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = appName.firstOrNull()?.uppercase() ?: "?",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

private fun drawableToBitmap(drawable: Drawable, targetPx: Int): Bitmap {
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
        return drawable.bitmap
    }
    val w = drawable.intrinsicWidth.takeIf { it > 0 } ?: targetPx
    val h = drawable.intrinsicHeight.takeIf { it > 0 } ?: targetPx
    val size = maxOf(w, h).coerceAtMost(targetPx)
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bmp
}

@Composable
fun StatusDot(color: Color, size: Dp = 8.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
    )
}
