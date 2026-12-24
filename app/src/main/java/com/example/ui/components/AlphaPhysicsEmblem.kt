package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

// Soft eye-comfortable frosted glass palette matching the αP & Abdulrahman crystal logos
private val CrystalSilver = Color(0xFFE3ECF5)
private val CrystalCyan = Color(0xFF8CC5E3)
private val CrystalLavender = Color(0xFFB7A6E2)

/**
 * Animated frosted-glass Alpha-P physics emblem displayed while Alpha B is thinking or typing.
 * Renders tilted elliptical electron orbits with glowing trailing pearls, a slowly rotating
 * solid-state hexagonal crystal ring, and soft drifting photon nodes around the αP monogram.
 */
@Composable
fun AlphaPhysicsTypingEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 74.dp,
    active: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "alpha_physics_emblem")

    val orbitPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (active) 3600 else 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_phase"
    )
    val latticeRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lattice_rotation"
    )
    val floatY by transition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_float"
    )
    val breatheScale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_breathe"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val maxR = this.size.minDimension / 2f

            // Soft frosted glass halo behind the logo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CrystalCyan.copy(alpha = if (active) 0.14f else 0.08f),
                        CrystalLavender.copy(alpha = if (active) 0.07f else 0.03f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = maxR * 0.98f
                ),
                radius = maxR * 0.98f,
                center = Offset(cx, cy)
            )

            // Delicate rotating solid-state hexagonal crystal ring
            val hexRadius = maxR * 0.90f
            val hexPath = Path()
            val rotRad = latticeRotation * (PI / 180.0)
            for (i in 0 until 6) {
                val angle = rotRad + (i * PI / 3.0)
                val x = cx + (hexRadius * cos(angle)).toFloat()
                val y = cy + (hexRadius * sin(angle)).toFloat()
                if (i == 0) hexPath.moveTo(x, y) else hexPath.lineTo(x, y)
            }
            hexPath.close()
            drawPath(
                path = hexPath,
                color = CrystalSilver.copy(alpha = 0.14f),
                style = Stroke(width = 1.1f)
            )
            // Tiny crystal vertex nodes
            for (i in 0 until 6) {
                val angle = rotRad + (i * PI / 3.0)
                val vx = cx + (hexRadius * cos(angle)).toFloat()
                val vy = cy + (hexRadius * sin(angle)).toFloat()
                drawCircle(
                    color = if (i % 2 == 0) CrystalCyan.copy(alpha = 0.36f) else CrystalLavender.copy(alpha = 0.32f),
                    radius = (maxR * 0.038f).coerceAtLeast(1.8f),
                    center = Offset(vx, vy)
                )
            }

            // Helper to draw a tilted 3D-feel elliptical electron orbit + fading comet trail + pearl
            fun drawElectronOrbit(
                tiltDegrees: Float,
                rx: Float,
                ry: Float,
                speedMultiplier: Float,
                phaseOffset: Float,
                baseColor: Color,
                trailColor: Color
            ) {
                val tiltRad = tiltDegrees * (PI / 180.0)
                val cosT = cos(tiltRad).toFloat()
                val sinT = sin(tiltRad).toFloat()

                fun pointOnOrbit(t: Float): Offset {
                    val lx = rx * cos(t)
                    val ly = ry * sin(t)
                    return Offset(
                        x = cx + lx * cosT - ly * sinT,
                        y = cy + lx * sinT + ly * cosT
                    )
                }

                // Full frosted orbit track
                val orbitPath = Path()
                val segments = 56
                for (i in 0..segments) {
                    val theta = (i.toFloat() / segments) * (2f * PI).toFloat()
                    val p = pointOnOrbit(theta)
                    if (i == 0) orbitPath.moveTo(p.x, p.y) else orbitPath.lineTo(p.x, p.y)
                }
                orbitPath.close()
                drawPath(
                    path = orbitPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            baseColor.copy(alpha = 0.42f),
                            trailColor.copy(alpha = 0.16f),
                            CrystalSilver.copy(alpha = 0.36f)
                        ),
                        start = Offset(cx - rx, cy - ry),
                        end = Offset(cx + rx, cy + ry)
                    ),
                    style = Stroke(width = (maxR * 0.034f).coerceAtLeast(1.2f))
                )

                // Electron comet trail
                val headAngle = orbitPhase * speedMultiplier + phaseOffset
                val trailSteps = 10
                val trailSpan = 0.85f
                for (s in trailSteps downTo 1) {
                    val frac = s.toFloat() / trailSteps
                    val p1 = pointOnOrbit(headAngle - frac * trailSpan)
                    val p2 = pointOnOrbit(headAngle - (frac - 1f / trailSteps) * trailSpan)
                    drawLine(
                        color = trailColor.copy(alpha = (1f - frac) * 0.58f),
                        start = p1,
                        end = p2,
                        strokeWidth = (maxR * 0.055f * (1f - frac * 0.65f)).coerceAtLeast(1.2f),
                        cap = StrokeCap.Round
                    )
                }

                // Glowing pearlescent electron particle
                val head = pointOnOrbit(headAngle)
                drawCircle(
                    color = baseColor.copy(alpha = 0.28f),
                    radius = (maxR * 0.145f).coerceAtLeast(4f),
                    center = head
                )
                drawCircle(
                    color = CrystalSilver.copy(alpha = 0.96f),
                    radius = (maxR * 0.068f).coerceAtLeast(2.2f),
                    center = head
                )
            }

            // Three intersecting frosted orbits representing atomic/solid-state physics
            drawElectronOrbit(
                tiltDegrees = -28f,
                rx = maxR * 0.84f,
                ry = maxR * 0.34f,
                speedMultiplier = 1f,
                phaseOffset = 0.2f,
                baseColor = CrystalCyan,
                trailColor = CrystalLavender
            )
            drawElectronOrbit(
                tiltDegrees = 32f,
                rx = maxR * 0.82f,
                ry = maxR * 0.33f,
                speedMultiplier = -1f,
                phaseOffset = 2.3f,
                baseColor = CrystalLavender,
                trailColor = CrystalCyan
            )
            drawElectronOrbit(
                tiltDegrees = 88f,
                rx = maxR * 0.72f,
                ry = maxR * 0.28f,
                speedMultiplier = 2f,
                phaseOffset = 4.1f,
                baseColor = CrystalSilver,
                trailColor = CrystalCyan
            )
        }

        // Center Alpha-P crystal monogram gently floating inside the orbits
        Image(
            painter = painterResource(id = R.drawable.brand_logo_alpha_p),
            contentDescription = "ألفا بي",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(size * 0.62f)
                .graphicsLayer {
                    translationY = floatY.dp.toPx()
                    scaleX = breatheScale
                    scaleY = breatheScale
                }
        )
    }
}

/**
 * Serene frosted-glass quantum wave-packet (Gaussian-modulated standing wave)
 * rendered smoothly beneath Alpha B's live thinking/typing indicator.
 */
@Composable
fun AlphaPhysicsWaveBar(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "alpha_physics_wave")
    val wavePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val midY = h / 2f
        val samples = 64

        val primaryPath = Path()
        val secondaryPath = Path()

        for (i in 0..samples) {
            val u = i.toFloat() / samples // 0..1
            val x = u * w
            val centered = (u - 0.5f) * 2f // -1..1
            // Smooth Gaussian envelope so wave tapers calmly at both ends
            val envelope = exp((-centered * centered * 3.2f).toDouble()).toFloat()

            val y1 = midY + sin(u * 4.5f * PI.toFloat() - wavePhase) * (h * 0.34f) * envelope
            val y2 = midY + sin(u * 3.5f * PI.toFloat() + wavePhase * 1.15f) * (h * 0.24f) * envelope

            if (i == 0) {
                primaryPath.moveTo(x, y1)
                secondaryPath.moveTo(x, y2)
            } else {
                primaryPath.lineTo(x, y1)
                secondaryPath.lineTo(x, y2)
            }
        }

        // Secondary soft lavender harmonic
        drawPath(
            path = secondaryPath,
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    CrystalLavender.copy(alpha = 0.40f),
                    CrystalCyan.copy(alpha = 0.35f),
                    Color.Transparent
                )
            ),
            style = Stroke(width = 1.6f, cap = StrokeCap.Round)
        )

        // Primary frosted sky-cyan wave packet
        drawPath(
            path = primaryPath,
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    CrystalCyan.copy(alpha = 0.72f),
                    CrystalSilver.copy(alpha = 0.80f),
                    CrystalLavender.copy(alpha = 0.55f),
                    Color.Transparent
                )
            ),
            style = Stroke(width = 2.2f, cap = StrokeCap.Round)
        )
    }
}
