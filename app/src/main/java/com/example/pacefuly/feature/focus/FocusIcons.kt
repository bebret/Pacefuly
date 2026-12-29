package com.example.pacefuly.feature.focus

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
internal fun PlayGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        val triangle = Path().apply {
            moveTo(w * 0.32f, h * 0.2f)
            lineTo(w * 0.82f, h * 0.5f)
            lineTo(w * 0.32f, h * 0.8f)
            close()
        }
        drawPath(triangle, color = tint)
    }
}

@Composable
internal fun PauseGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        val barWidth = w * 0.16f
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.28f, h * 0.22f),
            size = Size(barWidth, h * 0.56f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2),
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.56f, h * 0.22f),
            size = Size(barWidth, h * 0.56f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2),
        )
    }
}

@Composable
internal fun LeafGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val leaf = Path().apply {
            moveTo(w * 0.2f, h * 0.8f)
            cubicTo(w * 0.2f, h * 0.34f, w * 0.46f, h * 0.16f, w * 0.82f, h * 0.18f)
            cubicTo(w * 0.8f, h * 0.56f, w * 0.62f, h * 0.8f, w * 0.2f, h * 0.8f)
            close()
        }
        drawPath(leaf, color = tint)
        drawLine(
            color = Color.White.copy(alpha = 0.75f),
            start = Offset(w * 0.28f, h * 0.74f),
            end = Offset(w * 0.72f, h * 0.3f),
            strokeWidth = w * 0.06f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
internal fun SpeakerGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
        val body = Path().apply {
            moveTo(w * 0.18f, h * 0.4f)
            lineTo(w * 0.34f, h * 0.4f)
            lineTo(w * 0.54f, h * 0.22f)
            lineTo(w * 0.54f, h * 0.78f)
            lineTo(w * 0.34f, h * 0.6f)
            lineTo(w * 0.18f, h * 0.6f)
            close()
        }
        drawPath(body, color = tint)
        drawArc(
            color = tint,
            startAngle = -55f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(w * 0.5f, h * 0.28f),
            size = Size(w * 0.3f, h * 0.44f),
            style = stroke,
        )
    }
}

@Composable
internal fun MoonGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val outer = Path().apply {
            moveTo(w * 0.62f, h * 0.1f)
            cubicTo(w * 0.28f, h * 0.16f, w * 0.16f, h * 0.62f, w * 0.44f, h * 0.86f)
            cubicTo(w * 0.6f, h * 0.98f, w * 0.78f, h * 0.9f, w * 0.86f, h * 0.82f)
            cubicTo(w * 0.5f, h * 0.78f, w * 0.4f, h * 0.32f, w * 0.62f, h * 0.1f)
            close()
        }
        drawPath(outer, color = tint)
    }
}
