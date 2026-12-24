package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.audio.GlassSoundEngine
import com.example.audio.GlassSoundType
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private val QuotaGreen = Color(0xFF22C55E)
private val QuotaYellow = Color(0xFFFACC15)
private val QuotaRed = Color(0xFFEF4444)

/**
 * Smoothly shifts from Green (100% remaining) -> Yellow (50% remaining) -> Red (0% remaining).
 */
fun quotaStatusColor(remainingFraction: Float): Color {
    val f = remainingFraction.coerceIn(0f, 1f)
    return if (f >= 0.5f) {
        lerp(QuotaYellow, QuotaGreen, (f - 0.5f) / 0.5f)
    } else {
        lerp(QuotaRed, QuotaYellow, f / 0.5f)
    }
}

/**
 * Continuous pulsing status dot that smoothly transitions Green -> Yellow -> Red
 * and pulses faster as the daily question quota nears exhaustion.
 */
@Composable
fun PulsingQuotaStatusDot(
    remainingFraction: Float,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 8.dp
) {
    val targetColor = quotaStatusColor(remainingFraction)
    val animatedColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "quota_dot_color"
    )
    val pulseDuration = when {
        remainingFraction <= 0f -> 520
        remainingFraction <= 0.25f -> 760
        remainingFraction <= 0.5f -> 1050
        else -> 1400
    }
    val transition = rememberInfiniteTransition(label = "quota_dot_pulse_transition")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = pulseDuration, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "quota_dot_pulse"
    )
    val coreScale by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = pulseDuration / 2, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "quota_dot_core_scale"
    )

    Box(
        modifier = modifier.size(sizeDp * 2.5f),
        contentAlignment = Alignment.Center
    ) {
        // Expanding radar pulse ring
        Box(
            modifier = Modifier
                .size(sizeDp * 2.2f)
                .graphicsLayer {
                    scaleX = 0.55f + 0.65f * pulse
                    scaleY = 0.55f + 0.65f * pulse
                    alpha = (1f - pulse) * 0.72f
                }
                .clip(CircleShape)
                .background(animatedColor)
        )
        // Soft inner glow halo
        Box(
            modifier = Modifier
                .size(sizeDp * 1.45f)
                .graphicsLayer { alpha = 0.35f }
                .clip(CircleShape)
                .background(animatedColor)
        )
        // Vivid pulsing core dot
        Box(
            modifier = Modifier
                .size(sizeDp)
                .graphicsLayer {
                    scaleX = coreScale
                    scaleY = coreScale
                }
                .clip(CircleShape)
                .background(animatedColor)
        )
    }
}

/**
 * Cute animated mini robot mascot that sits beside Alpha B, waves both arms playfully,
 * blinks its expressive visor eyes, floats gently, and triggers a happy wave burst on tap.
 */
@Composable
fun MiniPlayfulRobot(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = Color(0xFF38BDF8),
    waveBurstKey: Int = 0
) {
    val transition = rememberInfiniteTransition(label = "mini_robot_idle")
    val wavePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1550, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "robot_wave_phase"
    )
    val bobY by transition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "robot_bob_y"
    )
    val tilt by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "robot_tilt"
    )
    val antennaGlow by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "robot_antenna_glow"
    )

    // Periodic cute blink
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2800L)
            isBlinking = true
            delay(150L)
            isBlinking = false
        }
    }

    // Playful jump/wave burst on tap
    var burstActive by remember { mutableStateOf(false) }
    LaunchedEffect(waveBurstKey) {
        if (waveBurstKey > 0) {
            burstActive = true
            delay(650L)
            burstActive = false
        }
    }
    val burstScale by animateFloatAsState(
        targetValue = if (burstActive) 1.22f else 1f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = 420f),
        label = "robot_burst_scale"
    )
    val burstLift by animateFloatAsState(
        targetValue = if (burstActive) -10f else 0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 360f),
        label = "robot_burst_lift"
    )

    val leftArmAngle = -28f + sin(wavePhase.toDouble()).toFloat() * (if (burstActive) 48f else 32f)
    val rightArmAngle = 22f + sin(wavePhase.toDouble() + 1.4).toFloat() * (if (burstActive) 44f else 22f)

    Box(
        modifier = modifier
            .size(48.dp)
            .semantics {
                role = Role.Button
                contentDescription = "روبوت ألفا بي المساعد"
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    GlassSoundEngine.play(GlassSoundType.CLICK)
                    onClick()
                }
            )
            .graphicsLayer {
                translationY = (bobY + burstLift).dp.toPx()
                rotationZ = tilt
                scaleX = burstScale
                scaleY = burstScale
            }
            .testTag("alpha_mini_robot"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(42.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f

            // Subtle hover thruster glow underneath
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(cx, h * 0.90f),
                    radius = w * 0.30f
                ),
                topLeft = Offset(cx - w * 0.24f, h * 0.82f),
                size = Size(w * 0.48f, h * 0.14f)
            )

            // Antenna stem
            drawLine(
                color = Color(0xFF94A3B8),
                start = Offset(cx, h * 0.23f),
                end = Offset(cx, h * 0.10f),
                strokeWidth = 2.2f.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Pulsing antenna bulb
            drawCircle(
                color = accentColor.copy(alpha = 0.4f * antennaGlow),
                radius = 5.2f.dp.toPx(),
                center = Offset(cx, h * 0.09f)
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.7f + 0.3f * antennaGlow),
                radius = 2.7f.dp.toPx(),
                center = Offset(cx, h * 0.09f)
            )

            // Left waving arm (shoulder pivot)
            val leftShoulder = Offset(cx - w * 0.21f, h * 0.59f)
            rotate(degrees = leftArmAngle - 20f, pivot = leftShoulder) {
                drawLine(
                    color = Color(0xFFCBD5E1),
                    start = leftShoulder,
                    end = Offset(leftShoulder.x - w * 0.16f, leftShoulder.y - h * 0.11f),
                    strokeWidth = 4.2f.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = Color(0xFF38BDF8),
                    radius = 2.8f.dp.toPx(),
                    center = Offset(leftShoulder.x - w * 0.18f, leftShoulder.y - h * 0.13f)
                )
            }

            // Right playful arm (shoulder pivot)
            val rightShoulder = Offset(cx + w * 0.21f, h * 0.59f)
            rotate(degrees = rightArmAngle + 15f, pivot = rightShoulder) {
                drawLine(
                    color = Color(0xFFCBD5E1),
                    start = rightShoulder,
                    end = Offset(rightShoulder.x + w * 0.16f, rightShoulder.y - h * 0.06f),
                    strokeWidth = 4.2f.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = Color(0xFF38BDF8),
                    radius = 2.8f.dp.toPx(),
                    center = Offset(rightShoulder.x + w * 0.18f, rightShoulder.y - h * 0.07f)
                )
            }

            // Rounded cute torso
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF1F5F9), Color(0xFF94A3B8))
                ),
                topLeft = Offset(cx - w * 0.19f, h * 0.54f),
                size = Size(w * 0.38f, h * 0.28f),
                cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
            )
            // Tiny glowing chest core
            drawCircle(
                color = accentColor.copy(alpha = 0.85f),
                radius = 3.0f.dp.toPx(),
                center = Offset(cx, h * 0.68f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = 1.2f.dp.toPx(),
                center = Offset(cx - 0.5f.dp.toPx(), h * 0.675f)
            )

            // Cute side ear bolts
            drawRoundRect(
                color = Color(0xFF64748B),
                topLeft = Offset(cx - w * 0.31f, h * 0.31f),
                size = Size(w * 0.08f, h * 0.12f),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            drawRoundRect(
                color = Color(0xFF64748B),
                topLeft = Offset(cx + w * 0.23f, h * 0.31f),
                size = Size(w * 0.08f, h * 0.12f),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )

            // Rounded head shell
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFCBD5E1))
                ),
                topLeft = Offset(cx - w * 0.25f, h * 0.21f),
                size = Size(w * 0.50f, h * 0.34f),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )

            // Dark futuristic visor face
            drawRoundRect(
                color = Color(0xFF0B1220),
                topLeft = Offset(cx - w * 0.19f, h * 0.27f),
                size = Size(w * 0.38f, h * 0.22f),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )

            // Expressive eyes (blink periodically!)
            val eyeY = h * 0.36f
            val eyeOffset = w * 0.085f
            if (isBlinking) {
                drawLine(
                    color = accentColor,
                    start = Offset(cx - eyeOffset - 2.6f.dp.toPx(), eyeY),
                    end = Offset(cx - eyeOffset + 2.6f.dp.toPx(), eyeY),
                    strokeWidth = 1.8f.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = accentColor,
                    start = Offset(cx + eyeOffset - 2.6f.dp.toPx(), eyeY),
                    end = Offset(cx + eyeOffset + 2.6f.dp.toPx(), eyeY),
                    strokeWidth = 1.8f.dp.toPx(),
                    cap = StrokeCap.Round
                )
            } else {
                drawCircle(color = accentColor, radius = 2.6f.dp.toPx(), center = Offset(cx - eyeOffset, eyeY))
                drawCircle(color = accentColor, radius = 2.6f.dp.toPx(), center = Offset(cx + eyeOffset, eyeY))
                drawCircle(color = Color.White, radius = 0.9f.dp.toPx(), center = Offset(cx - eyeOffset - 0.8f.dp.toPx(), eyeY - 0.8f.dp.toPx()))
                drawCircle(color = Color.White, radius = 0.9f.dp.toPx(), center = Offset(cx + eyeOffset - 0.8f.dp.toPx(), eyeY - 0.8f.dp.toPx()))
            }

            // Cute happy smile curve
            val smile = Path().apply {
                moveTo(cx - w * 0.06f, h * 0.425f)
                quadraticTo(cx, h * 0.465f, cx + w * 0.06f, h * 0.425f)
            }
            drawPath(
                path = smile,
                color = accentColor.copy(alpha = 0.9f),
                style = Stroke(width = 1.4f.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Backgroundless, freely draggable Alpha B floating emblem with:
 * - Zero circle/box background behind the Alpha B logo itself
 * - A cute playful mini robot standing beside it waving its hands
 * - A sleek "من أنا" banner that periodically slides out from behind the Alpha B logo
 * - Smart horizontal flipping when dragged near the left vs right edge
 */
@Composable
fun DraggableAlphaBMascotOverlay(
    remainingFraction: Float,
    onOpenAiTutor: () -> Unit,
    onOpenWhoAmI: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val navBottomPx = WindowInsets.navigationBars.getBottom(density).toFloat()
    val statusTopPx = WindowInsets.statusBars.getTop(density).toFloat()
    val edgePadPx = with(density) { 10.dp.toPx() }
    val defaultBottomOffsetPx = navBottomPx + with(density) { 92.dp.toPx() }

    val statusColor = quotaStatusColor(remainingFraction)
    var showWhoBanner by remember { mutableStateOf(false) }
    var waveBurstKey by remember { mutableIntStateOf(0) }
    var isDragging by remember { mutableStateOf(false) }
    var didDragMove by remember { mutableStateOf(false) }

    // Periodically slide out the "من أنا" banner from behind Alpha B
    LaunchedEffect(Unit) {
        delay(1400L)
        while (true) {
            showWhoBanner = true
            delay(4200L)
            showWhoBanner = false
            delay(5600L)
        }
    }

    val floatTransition = rememberInfiniteTransition(label = "alpha_b_float")
    val logoBobY by floatTransition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_bob_y"
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val logoScale by animateFloatAsState(
        targetValue = if (pressed || isDragging) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 460f),
        label = "logo_press_scale"
    )

    // Use absolute LTR coordinate space so drag gestures track the finger accurately in Arabic RTL
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier = modifier.fillMaxSize()) {
            val containerWidthPx = with(density) { maxWidth.toPx() }
            val containerHeightPx = with(density) { maxHeight.toPx() }
            var widgetSize by remember { mutableStateOf(IntSize.Zero) }
            var initialized by remember { mutableStateOf(false) }
            var offsetX by remember { mutableFloatStateOf(0f) }
            var offsetY by remember { mutableFloatStateOf(0f) }

            val maxX = (containerWidthPx - widgetSize.width - edgePadPx).coerceAtLeast(edgePadPx)
            val maxY = (containerHeightPx - widgetSize.height - navBottomPx - with(density) { 12.dp.toPx() })
                .coerceAtLeast(statusTopPx + edgePadPx)
            val minY = statusTopPx + with(density) { 56.dp.toPx() }

            LaunchedEffect(widgetSize, containerWidthPx, containerHeightPx) {
                if (widgetSize.width > 0 && widgetSize.height > 0) {
                    if (!initialized) {
                        offsetX = (containerWidthPx - widgetSize.width - edgePadPx).coerceIn(edgePadPx, maxX)
                        offsetY = (containerHeightPx - widgetSize.height - defaultBottomOffsetPx).coerceIn(minY, maxY)
                        initialized = true
                    } else {
                        offsetX = offsetX.coerceIn(edgePadPx, maxX)
                        offsetY = offsetY.coerceIn(minY, maxY)
                    }
                }
            }

            // Flip banner/robot direction so they always extend inward toward screen center
            val centerOnLeft = (offsetX + widgetSize.width / 2f) < (containerWidthPx / 2f)

            val logoContent: @Composable () -> Unit = {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .zIndex(3f)
                        .graphicsLayer {
                            translationY = logoBobY.dp.toPx()
                            scaleX = logoScale
                            scaleY = logoScale
                        }
                        .semantics {
                            role = Role.Button
                            contentDescription = "اسأل ألفا بي"
                        }
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = {
                                if (!didDragMove) {
                                    GlassSoundEngine.play(GlassSoundType.CLICK)
                                    onOpenAiTutor()
                                }
                            }
                        )
                        .testTag("floating_alpha_fab"),
                    contentAlignment = Alignment.Center
                ) {
                    // Pure transparent Alpha B emblem — NO circle, NO border, NO card background
                    Image(
                        painter = painterResource(id = R.drawable.brand_logo_alpha_p),
                        contentDescription = "ألفا بي",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(58.dp)
                    )
                }
            }

            val robotContent: @Composable () -> Unit = {
                MiniPlayfulRobot(
                    accentColor = statusColor,
                    waveBurstKey = waveBurstKey,
                    onClick = {
                        if (!didDragMove) {
                            waveBurstKey += 1
                            showWhoBanner = true
                            onOpenWhoAmI()
                        }
                    },
                    modifier = Modifier.zIndex(2f)
                )
            }

            val bannerContent: @Composable () -> Unit = {
                AnimatedVisibility(
                    visible = showWhoBanner,
                    enter = fadeIn(tween(240)) + slideInHorizontally(
                        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
                        initialOffsetX = { fullWidth -> if (centerOnLeft) -fullWidth else fullWidth }
                    ),
                    exit = fadeOut(tween(200)) + slideOutHorizontally(
                        animationSpec = tween(260, easing = FastOutSlowInEasing),
                        targetOffsetX = { fullWidth -> if (centerOnLeft) -fullWidth else fullWidth }
                    ),
                    modifier = Modifier.zIndex(1f)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        if (!didDragMove) {
                                            GlassSoundEngine.play(GlassSoundType.CLICK)
                                            onOpenWhoAmI()
                                        }
                                    }
                                )
                                .testTag("alpha_who_am_i_pill"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier
                                    .shadow(
                                        elevation = 10.dp,
                                        shape = RoundedCornerShape(50),
                                        ambientColor = Color.Black,
                                        spotColor = statusColor.copy(alpha = 0.35f)
                                    )
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xE01A263D), Color(0xD80F172A))
                                        )
                                    )
                                    .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(50))
                                    .padding(horizontal = 13.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "من أنا؟",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = Color(0xFFF1F5F9),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .align(AbsoluteAlignment.TopLeft)
                    .absoluteOffset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                    .onSizeChanged { widgetSize = it }
                    .graphicsLayer { alpha = if (initialized) 1f else 0f }
                    .pointerInput(containerWidthPx, containerHeightPx, widgetSize) {
                        detectDragGestures(
                            onDragStart = {
                                isDragging = true
                                didDragMove = false
                            },
                            onDragEnd = {
                                isDragging = false
                                didDragMove = false
                            },
                            onDragCancel = {
                                isDragging = false
                                didDragMove = false
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                didDragMove = true
                                val currentMaxX = (containerWidthPx - widgetSize.width - edgePadPx).coerceAtLeast(edgePadPx)
                                val currentMaxY = (containerHeightPx - widgetSize.height - navBottomPx - with(density) { 12.dp.toPx() })
                                    .coerceAtLeast(minY)
                                offsetX = (offsetX + dragAmount.x).coerceIn(edgePadPx, currentMaxX)
                                offsetY = (offsetY + dragAmount.y).coerceIn(minY, currentMaxY)
                            }
                        )
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((-4).dp)
            ) {
                if (centerOnLeft) {
                    // Alpha B on the left -> banner slides out behind it to the right -> robot beside it
                    logoContent()
                    bannerContent()
                    robotContent()
                } else {
                    // Default right side -> robot -> banner sliding out from behind Alpha B -> Alpha B on the right
                    robotContent()
                    bannerContent()
                    logoContent()
                }
            }
        }
    }
}
