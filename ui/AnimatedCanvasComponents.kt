package com.example.pw21.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Базовий компонент: пружинна анімація індикатора нахилу (spring API).
 */
@Composable
fun SpringTiltBar(tiltX: Float, tiltY: Float) {
    val animX by animateFloatAsState(
        targetValue = tiltX.coerceIn(-9.8f, 9.8f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "springTiltX"
    )
    val barColor by animateColorAsState(
        targetValue = if (kotlin.math.abs(tiltX) > 5f) Color(0xFFD84315) else Color(0xFF00897B),
        animationSpec = tween(400),
        label = "tiltColor"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .background(Color(0xFFECEFF1), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            val cy = size.height / 2f
            drawLine(Color.Gray.copy(alpha = 0.4f), Offset(0f, cy), Offset(size.width, cy), 4f)
            val posX = (size.width / 2f) + (animX / 9.8f) * (size.width * 0.42f)
            val posY = cy + (tiltY.coerceIn(-9.8f, 9.8f) / 9.8f) * 14.dp.toPx()
            drawCircle(color = barColor, radius = 16.dp.toPx(), center = Offset(posX, posY))
        }
    }
}

/**
 * Середній компонент: кругова шкала навантаження, що поєднує кілька API анімації:
 * animateFloatAsState, animateColorAsState, animateDpAsState та rememberInfiniteTransition.
 */
@Composable
fun MultiApiPowerGauge(
    powerMw: Float,
    previousMw: Float,
    onTapGauge: () -> Unit,
    showDetails: Boolean
) {
    val isOverload = powerMw > 36f
    val animSweep by animateFloatAsState(
        targetValue = ((powerMw / 50f).coerceIn(0f, 1f)) * 260f,
        animationSpec = tween(durationMillis = 650),
        label = "gaugeSweep"
    )
    val gaugeColor by animateColorAsState(
        targetValue = when {
            powerMw > 36f -> Color(0xFFC62828)
            powerMw > 26f -> Color(0xFFEF6C00)
            else -> Color(0xFF2E7D32)
        },
        animationSpec = tween(durationMillis = 500),
        label = "gaugeColor"
    )
    val strokeDp by animateDpAsState(
        targetValue = if (isOverload) 22.dp else 16.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "strokeDp"
    )
    val infinite = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.15f,
        targetValue = if (isOverload) 0.55f else 0.15f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "pulseAlpha"
    )

    val delta = powerMw - previousMw
    val trendLabel = if (delta >= 0) "▲ +${String.format("%.1f", delta)} МВт" else "▼ ${String.format("%.1f", delta)} МВт"

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(210.dp)
                .clickable { onTapGauge() },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = strokeDp.toPx()
                if (isOverload) {
                    drawCircle(color = gaugeColor.copy(alpha = pulseAlpha), radius = size.minDimension * 0.48f)
                }
                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                val topLeft = Offset(strokePx / 2f, strokePx / 2f)

                drawArc(
                    color = Color(0xFFE0E0E0),
                    startAngle = 140f,
                    sweepAngle = 260f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                drawArc(
                    color = gaugeColor,
                    startAngle = 140f,
                    sweepAngle = animSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${String.format("%.1f", powerMw)} МВт", style = MaterialTheme.typography.titleLarge)
                Text(trendLabel, style = MaterialTheme.typography.labelMedium, color = gaugeColor)
                Text("Натисніть для деталей", style = MaterialTheme.typography.labelSmall)
            }
        }

        AnimatedVisibility(
            visible = showDetails,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Text(
                    text = "Попереднє значення: ${String.format("%.1f", previousMw)} МВт • Зміна: $trendLabel",
                    modifier = Modifier.padding(10.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

/**
 * Просунутий синхронізований компонент: одночасно анімує вектор нахилу (акселерометр),
 * дугу гіроскопа та температурний індикатор із налаштуванням кольору й масштабу.
 */
@Composable
fun SynchronizedSensorVectorPanel(
    tiltX: Float,
    tiltY: Float,
    gyroRate: Float,
    tempC: Float,
    accentColor: Color,
    scale: Float
) {
    val animTx by animateFloatAsState(targetValue = tiltX, animationSpec = tween(300), label = "syncTx")
    val animTy by animateFloatAsState(targetValue = tiltY, animationSpec = tween(300), label = "syncTy")
    val animGyro by animateFloatAsState(targetValue = gyroRate.coerceIn(0f, 5f), animationSpec = tween(350), label = "syncGyro")
    val tempColor by animateColorAsState(
        targetValue = if (tempC > 70f) Color(0xFFD50000) else accentColor,
        animationSpec = tween(500),
        label = "syncTempCol"
    )

    Box(modifier = Modifier.size((200f * scale).dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension * 0.42f

            drawCircle(Color.LightGray.copy(alpha = 0.45f), radius = r, center = c, style = Stroke(3f))
            drawArc(
                color = tempColor,
                startAngle = -90f,
                sweepAngle = (animGyro / 5f) * 360f,
                useCenter = false,
                topLeft = Offset(c.x - r, c.y - r),
                size = Size(r * 2, r * 2),
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            )

            val angle = atan2(animTy.toDouble(), animTx.toDouble())
            val end = Offset(c.x + (cos(angle) * r * 0.78f).toFloat(), c.y + (sin(angle) * r * 0.78f).toFloat())
            drawLine(color = tempColor, start = c, end = end, strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(color = tempColor, radius = 7.dp.toPx(), center = end)
        }
        Text("${tempC.toInt()}°C", style = MaterialTheme.typography.labelLarge, color = tempColor)
    }
}