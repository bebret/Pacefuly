package com.example.pacefuly.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.min

@Composable
fun EyeIcon(tint: Color, open: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
        val path = Path().apply {
            moveTo(w * 0.08f, h * 0.5f)
            cubicTo(w * 0.28f, h * 0.16f, w * 0.72f, h * 0.16f, w * 0.92f, h * 0.5f)
            cubicTo(w * 0.72f, h * 0.84f, w * 0.28f, h * 0.84f, w * 0.08f, h * 0.5f)
            close()
        }
        drawPath(path, color = tint, style = stroke)
        drawCircle(color = tint, radius = w * 0.13f, center = Offset(w * 0.5f, h * 0.5f))
        if (!open) {
            drawLine(
                color = tint,
                start = Offset(w * 0.14f, h * 0.86f),
                end = Offset(w * 0.86f, h * 0.14f),
                strokeWidth = w * 0.09f,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
fun BackArrowIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(28.dp)) {
        val w = size.width
        val h = size.height
        val strokeWidth = w * 0.14f
        drawLine(
            color = tint,
            start = Offset(w * 0.14f, h * 0.5f),
            end = Offset(w * 0.86f, h * 0.5f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        val head = Path().apply {
            moveTo(w * 0.16f, h * 0.5f)
            lineTo(w * 0.44f, h * 0.22f)
            moveTo(w * 0.16f, h * 0.5f)
            lineTo(w * 0.44f, h * 0.78f)
        }
        drawPath(head, color = tint, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
    }
}

@Composable
fun SendIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val plane = Path().apply {
            moveTo(w * 0.08f, h * 0.46f)
            lineTo(w * 0.92f, h * 0.1f)
            lineTo(w * 0.56f, h * 0.9f)
            lineTo(w * 0.46f, h * 0.56f)
            close()
        }
        drawPath(plane, color = tint)
        drawPath(
            Path().apply {
                moveTo(w * 0.46f, h * 0.56f)
                lineTo(w * 0.92f, h * 0.1f)
            },
            color = tint,
            style = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
fun MicIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        drawLine(
            color = tint,
            start = Offset(w * 0.5f, h * 0.2f),
            end = Offset(w * 0.5f, h * 0.5f),
            strokeWidth = w * 0.26f,
            cap = StrokeCap.Round,
        )
        drawArc(
            color = tint,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.22f, h * 0.28f),
            size = Size(w * 0.56f, h * 0.52f),
            style = Stroke(width = w * 0.09f, cap = StrokeCap.Round),
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.5f, h * 0.8f),
            end = Offset(w * 0.5f, h * 0.92f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.34f, h * 0.92f),
            end = Offset(w * 0.66f, h * 0.92f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun HomeIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.12f, cap = StrokeCap.Round)
        val roof = Path().apply {
            moveTo(w * 0.12f, h * 0.44f)
            lineTo(w * 0.5f, h * 0.12f)
            lineTo(w * 0.88f, h * 0.44f)
        }
        drawPath(roof, color = tint, style = stroke)
        val body = Path().apply {
            moveTo(w * 0.2f, h * 0.4f)
            lineTo(w * 0.2f, h * 0.88f)
            lineTo(w * 0.8f, h * 0.88f)
            lineTo(w * 0.8f, h * 0.4f)
        }
        drawPath(body, color = tint, style = stroke)
    }
}

@Composable
fun PeopleIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        drawCircle(color = tint, radius = w * 0.15f, center = Offset(w * 0.34f, h * 0.3f))
        drawCircle(color = tint, radius = w * 0.15f, center = Offset(w * 0.68f, h * 0.3f))
        val left = Path().apply {
            moveTo(w * 0.1f, h * 0.86f)
            cubicTo(w * 0.1f, h * 0.62f, w * 0.24f, h * 0.5f, w * 0.34f, h * 0.5f)
            cubicTo(w * 0.46f, h * 0.5f, w * 0.56f, h * 0.62f, w * 0.56f, h * 0.86f)
            close()
        }
        drawPath(left, color = tint)
        val right = Path().apply {
            moveTo(w * 0.44f, h * 0.86f)
            cubicTo(w * 0.44f, h * 0.62f, w * 0.56f, h * 0.5f, w * 0.68f, h * 0.5f)
            cubicTo(w * 0.8f, h * 0.5f, w * 0.92f, h * 0.62f, w * 0.92f, h * 0.86f)
            close()
        }
        drawPath(right, color = tint)
    }
}

@Composable
fun HeartIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        val heart = Path().apply {
            moveTo(w * 0.5f, h * 0.88f)
            cubicTo(w * 0.08f, h * 0.58f, w * 0.06f, h * 0.28f, w * 0.28f, h * 0.16f)
            cubicTo(w * 0.42f, h * 0.08f, w * 0.5f, h * 0.2f, w * 0.5f, h * 0.28f)
            cubicTo(w * 0.5f, h * 0.2f, w * 0.58f, h * 0.08f, w * 0.72f, h * 0.16f)
            cubicTo(w * 0.94f, h * 0.28f, w * 0.92f, h * 0.58f, w * 0.5f, h * 0.88f)
            close()
        }
        drawPath(heart, color = tint)
    }
}

@Composable
fun ProfileIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.1f, cap = StrokeCap.Round)
        drawCircle(color = tint, radius = w * 0.46f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
        drawCircle(color = tint, radius = w * 0.15f, center = Offset(w * 0.5f, h * 0.4f))
        val shoulders = Path().apply {
            moveTo(w * 0.28f, h * 0.72f)
            cubicTo(w * 0.3f, h * 0.58f, w * 0.42f, h * 0.56f, w * 0.5f, h * 0.56f)
            cubicTo(w * 0.58f, h * 0.56f, w * 0.7f, h * 0.58f, w * 0.72f, h * 0.72f)
        }
        drawPath(shoulders, color = tint, style = stroke)
    }
}

@Composable
fun CheckIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        val check = Path().apply {
            moveTo(w * 0.16f, h * 0.55f)
            lineTo(w * 0.4f, h * 0.78f)
            lineTo(w * 0.84f, h * 0.24f)
        }
        drawPath(
            check,
            color = tint,
            style = Stroke(width = w * 0.14f, cap = StrokeCap.Round),
        )
    }
}

@Composable
fun StarIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(40.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val outer = min(w, h) * 0.48f
        val inner = outer * 0.45f
        val path = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outer else inner
            val angle = (-90.0 + i * 36.0) * Math.PI / 180.0
            val x = cx + (r * Math.cos(angle)).toFloat()
            val y = cy + (r * Math.sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color = tint)
    }
}

@Composable
fun GoogleGlyph(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.22f)
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(w * 0.1f, h * 0.1f),
            size = androidx.compose.ui.geometry.Size(w * 0.8f, h * 0.8f),
            style = stroke,
        )
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(w * 0.1f, h * 0.1f),
            size = androidx.compose.ui.geometry.Size(w * 0.8f, h * 0.8f),
            style = stroke,
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 135f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(w * 0.1f, h * 0.1f),
            size = androidx.compose.ui.geometry.Size(w * 0.8f, h * 0.8f),
            style = stroke,
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 225f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(w * 0.1f, h * 0.1f),
            size = androidx.compose.ui.geometry.Size(w * 0.8f, h * 0.8f),
            style = stroke,
        )
        drawRect(
            color = Color(0xFF4285F4),
            topLeft = Offset(w * 0.5f, h * 0.44f),
            size = androidx.compose.ui.geometry.Size(w * 0.4f, h * 0.14f),
        )
    }
}

@Composable
fun AppleGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val body = Path().apply {
            moveTo(w * 0.5f, h * 0.34f)
            cubicTo(w * 0.34f, h * 0.2f, w * 0.14f, h * 0.36f, w * 0.18f, h * 0.6f)
            cubicTo(w * 0.21f, h * 0.78f, w * 0.34f, h * 0.94f, w * 0.44f, h * 0.9f)
            cubicTo(w * 0.5f, h * 0.88f, w * 0.54f, h * 0.88f, w * 0.6f, h * 0.9f)
            cubicTo(w * 0.7f, h * 0.94f, w * 0.82f, h * 0.76f, w * 0.85f, h * 0.6f)
            cubicTo(w * 0.89f, h * 0.36f, w * 0.68f, h * 0.2f, w * 0.5f, h * 0.34f)
            close()
        }
        drawPath(body, color = tint)
        val leaf = Path().apply {
            moveTo(w * 0.52f, h * 0.28f)
            cubicTo(w * 0.56f, h * 0.08f, w * 0.74f, h * 0.06f, w * 0.76f, h * 0.08f)
            cubicTo(w * 0.74f, h * 0.24f, w * 0.62f, h * 0.3f, w * 0.52f, h * 0.28f)
            close()
        }
        drawPath(leaf, color = tint)
    }
}

@Composable
fun MoonIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val moon = Path().apply {
            moveTo(w * 0.62f, h * 0.1f)
            cubicTo(w * 0.28f, h * 0.16f, w * 0.16f, h * 0.62f, w * 0.44f, h * 0.86f)
            cubicTo(w * 0.6f, h * 0.98f, w * 0.78f, h * 0.9f, w * 0.86f, h * 0.82f)
            cubicTo(w * 0.5f, h * 0.78f, w * 0.4f, h * 0.32f, w * 0.62f, h * 0.1f)
            close()
        }
        drawPath(moon, color = tint)
    }
}

@Composable
fun SunIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        drawCircle(color = tint, radius = w * 0.21f, center = Offset(cx, cy))
        val inner = w * 0.31f
        val outer = w * 0.45f
        val strokeWidth = w * 0.09f
        for (i in 0 until 8) {
            val angle = i * 45.0 * Math.PI / 180.0
            val cos = kotlin.math.cos(angle).toFloat()
            val sin = kotlin.math.sin(angle).toFloat()
            drawLine(
                color = tint,
                start = Offset(cx + inner * cos, cy + inner * sin),
                end = Offset(cx + outer * cos, cy + outer * sin),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
        }
    }
}
