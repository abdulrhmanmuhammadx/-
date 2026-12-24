package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraCyanLight
import com.example.ui.theme.AuroraViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Magnetic dipole field lines watermark inside the Exam Countdown card. */
@Composable
fun MagneticDipoleWatermark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = minOf(size.width, size.height) * 0.08f
        val stroke = Stroke(width = 1.6f)
        val color = AuroraCyan.copy(alpha = 0.16f)

        drawCircle(color = color.copy(alpha = 0.25f), radius = r, center = Offset(cx, cy))

        val outerL = Path().apply {
            moveTo(cx, cy - size.height * 0.4f)
            cubicTo(cx - size.width * 0.34f, cy - size.height * 0.4f, cx - size.width * 0.36f, cy + size.height * 0.4f, cx, cy + size.height * 0.4f)
        }
        val outerR = Path().apply {
            moveTo(cx, cy - size.height * 0.4f)
            cubicTo(cx + size.width * 0.34f, cy - size.height * 0.4f, cx + size.width * 0.36f, cy + size.height * 0.4f, cx, cy + size.height * 0.4f)
        }
        val innerL = Path().apply {
            moveTo(cx, cy - size.height * 0.25f)
            cubicTo(cx - size.width * 0.22f, cy - size.height * 0.25f, cx - size.width * 0.22f, cy + size.height * 0.25f, cx, cy + size.height * 0.25f)
        }
        val innerR = Path().apply {
            moveTo(cx, cy - size.height * 0.25f)
            cubicTo(cx + size.width * 0.22f, cy - size.height * 0.25f, cx + size.width * 0.22f, cy + size.height * 0.25f, cx, cy + size.height * 0.25f)
        }
        drawPath(outerL, color, style = stroke)
        drawPath(outerR, color, style = stroke)
        drawPath(innerL, color.copy(alpha = 0.10f), style = stroke)
        drawPath(innerR, color.copy(alpha = 0.10f), style = stroke)
        drawLine(
            color = color.copy(alpha = 0.14f),
            start = Offset(cx, cy - size.height * 0.45f),
            end = Offset(cx, cy + size.height * 0.45f),
            strokeWidth = 1.4f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
        )
    }
}

/** Energy band gap (Eg) and spin-up / spin-down arrows glyph for the Quizzes tab. */
@Composable
fun BandGapSpinGlyph(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 5f))
        drawLine(AuroraCyanLight.copy(alpha = 0.4f), Offset(0f, h * 0.22f), Offset(w, h * 0.22f), strokeWidth = 2f, pathEffect = dash)
        drawLine(AuroraCyanLight.copy(alpha = 0.4f), Offset(0f, h * 0.78f), Offset(w, h * 0.78f), strokeWidth = 2f)

        // Spin up
        val x1 = w * 0.28f
        drawLine(AuroraCyan.copy(alpha = 0.85f), Offset(x1, h * 0.72f), Offset(x1, h * 0.28f), strokeWidth = 3f, cap = StrokeCap.Round)
        drawLine(AuroraCyan.copy(alpha = 0.85f), Offset(x1 - 7f, h * 0.40f), Offset(x1, h * 0.28f), strokeWidth = 3f, cap = StrokeCap.Round)
        drawLine(AuroraCyan.copy(alpha = 0.85f), Offset(x1 + 7f, h * 0.40f), Offset(x1, h * 0.28f), strokeWidth = 3f, cap = StrokeCap.Round)

        // Spin down
        val x2 = w * 0.62f
        drawLine(AuroraViolet.copy(alpha = 0.85f), Offset(x2, h * 0.28f), Offset(x2, h * 0.72f), strokeWidth = 3f, cap = StrokeCap.Round)
        drawLine(AuroraViolet.copy(alpha = 0.85f), Offset(x2 - 7f, h * 0.60f), Offset(x2, h * 0.72f), strokeWidth = 3f, cap = StrokeCap.Round)
        drawLine(AuroraViolet.copy(alpha = 0.85f), Offset(x2 + 7f, h * 0.60f), Offset(x2, h * 0.72f), strokeWidth = 3f, cap = StrokeCap.Round)
    }
}

/** Bloch wavefunction psi(x) glyph for the Notes tab. */
@Composable
fun BlochWaveGlyph(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path()
        val steps = 60
        for (i in 0..steps) {
            val t = i.toFloat() / steps.toFloat()
            val x = t * w
            val y = h * 0.5f - sin(t * 4.0 * PI).toFloat() * h * 0.36f
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color = AuroraViolet.copy(alpha = 0.62f), style = Stroke(width = 2.6f, cap = StrokeCap.Round))
    }
}

/** Hexagonal Bravais lattice watermark for the Account tab. */
@Composable
fun HexagonalLatticeWatermark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val outerR = minOf(size.width, size.height) * 0.42f
        val innerR = outerR * 0.56f
        val stroke = Stroke(width = 1.8f)
        val c = AuroraCyan.copy(alpha = 0.16f)

        fun buildHex(r: Float): Path = Path().apply {
            for (k in 0 until 6) {
                val angle = (60.0 * k - 90.0) * PI / 180.0
                val x = cx + r * cos(angle).toFloat()
                val y = cy + r * sin(angle).toFloat()
                if (k == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }

        drawPath(buildHex(outerR), c, style = stroke)
        drawPath(buildHex(innerR), c.copy(alpha = 0.10f), style = stroke)

        for (k in 0 until 6) {
            val angle = (60.0 * k - 90.0) * PI / 180.0
            val x = cx + outerR * cos(angle).toFloat()
            val y = cy + outerR * sin(angle).toFloat()
            drawCircle(c.copy(alpha = 0.25f), radius = 3.5f, center = Offset(x, y))
        }
    }
}

/** Rotating Bohr atomic orbital watermark used in the background backdrop. */
@Composable
fun BohrOrbitalArt(
    angleDeg: Float,
    modifier: Modifier = Modifier,
    alpha: Float = 0.12f
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rx = size.width * 0.42f
        val ry = size.height * 0.16f
        val stroke = Stroke(width = 1.8f)
        rotate(degrees = angleDeg, pivot = Offset(cx, cy)) {
            listOf(0f, 60f, -60f).forEach { rot ->
                rotate(degrees = rot, pivot = Offset(cx, cy)) {
                    drawOval(
                        color = AuroraCyan.copy(alpha = alpha),
                        topLeft = Offset(cx - rx, cy - ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = stroke
                    )
                }
            }
            drawCircle(color = AuroraCyan.copy(alpha = alpha * 2.2f), radius = size.minDimension * 0.035f, center = Offset(cx, cy))
            drawCircle(color = AuroraViolet.copy(alpha = alpha * 3f), radius = size.minDimension * 0.02f, center = Offset(cx + rx, cy))
        }
    }
}
