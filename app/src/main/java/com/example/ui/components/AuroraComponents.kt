package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.audio.GlassSoundEngine
import com.example.audio.GlassSoundType
import com.example.ui.theme.AuroraBg
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraCyanBorder
import com.example.ui.theme.AuroraCyanLight
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.AuroraTextMuted
import com.example.ui.theme.AuroraTextPrimary
import com.example.ui.theme.AuroraViolet
import kotlinx.coroutines.delay

/** Cascading spring entrance animation for cards, list items, and sections. */
@Composable
fun StaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    stepDelayMs: Long = 55L,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((index.coerceAtMost(8)) * stepDelayMs)
        visible = true
    }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "stagger_alpha_$index"
    )
    val offsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 22f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "stagger_y_$index"
    )
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.97f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "stagger_scale_$index"
    )
    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha
            translationY = offsetY.dp.toPx()
            scaleX = scale
            scaleY = scale
        }
    ) {
        content()
    }
}

/** Smooth spring pop-in wrapper for dialogs and modal cards. */
@Composable
fun AnimatedModalEntry(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val scale by animateFloatAsState(
        targetValue = if (shown) 1f else 0.92f,
        animationSpec = spring(dampingRatio = 0.74f, stiffness = 420f),
        label = "modal_entry_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "modal_entry_alpha"
    )
    val offsetY by animateFloatAsState(
        targetValue = if (shown) 0f else 18f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 380f),
        label = "modal_entry_y"
    )
    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha
            scaleX = scale
            scaleY = scale
            translationY = offsetY.dp.toPx()
        }
    ) {
        content()
    }
}

/** Delicate 3-dot wave typing indicator for AI Tutor responses. */
@Composable
fun AnimatedTypingDots(
    modifier: Modifier = Modifier,
    dotColor: Color = AuroraCyanLight
) {
    val transition = rememberInfiniteTransition(label = "typing_dots")
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { i ->
            val phase by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(650, delayMillis = i * 160, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_$i"
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .graphicsLayer {
                        translationY = (-4f * phase).dp.toPx()
                        alpha = 0.4f + 0.6f * phase
                        scaleX = 0.85f + 0.25f * phase
                        scaleY = 0.85f + 0.25f * phase
                    }
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}

/** Minimal, calm luxury smoked-obsidian backdrop free of distracting drawings. */
@Composable
fun AuroraBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "aurora_ambient")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_drift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0F1A), Color(0xFF070B14), Color(0xFF050810))
                )
            )
    ) {
        // Two ultra-subtle, wide atmospheric light pools solely to let frosted glass cards separate cleanly
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF3E6A8C).copy(alpha = 0.22f),
                        Color(0xFF1F334D).copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.20f + 0.08f * drift), h * (0.14f + 0.04f * drift)),
                    radius = w * 0.92f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF4B4376).copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.82f - 0.08f * drift), h * (0.72f - 0.05f * drift)),
                    radius = w * 0.88f
                )
            )
        }

        content()
    }
}

/**
 * Luxury frosted-crystal Glassmorphism card with a soft diffuse backing halo that
 * cleanly separates the card from the background, balanced smoked tint, diagonal
 * frosted reflection sheen, and dual-edge specular rim.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    borderColor: Color = Color.White.copy(alpha = 0.18f),
    glowColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 22.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.72f),
                spotColor = (glowColor ?: Color(0xFF7FA6C4)).copy(alpha = 0.20f)
            )
            .clip(shape)
            // Soft outer frosted-diffusion base separating card from backdrop cleanly
            .background(Color(0xFF0A101D).copy(alpha = 0.56f))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xB322304C), // Frosted top-left mist
                        Color(0x9E141E33), // Translucent smoked mid-glass
                        Color(0xAD0E1526)  // Rich deep bottom crystal
                    ),
                    start = Offset.Zero,
                    end = Offset(720f, 920f)
                )
            )
            .drawBehind {
                // Soft inner frosted depth veil
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.10f),
                            Color.White.copy(alpha = 0.03f),
                            Color.Transparent
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width * 0.70f, size.height * 0.55f)
                    )
                )
                // Optional subtle colored internal refraction
                if (glowColor != null) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowColor.copy(alpha = 0.16f), Color.Transparent),
                            center = Offset(size.width * 0.18f, 0f),
                            radius = size.width * 0.80f
                        )
                    )
                }
                // Crisp frosted top specular lip
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.42f),
                            (glowColor ?: Color(0xFFA9CCE3)).copy(alpha = 0.34f),
                            Color.Transparent
                        )
                    ),
                    start = Offset(size.width * 0.08f, 1.dp.toPx()),
                    end = Offset(size.width * 0.92f, 1.dp.toPx()),
                    strokeWidth = 1.dp.toPx()
                )
                // Delicate bottom crystal rim
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    ),
                    start = Offset(size.width * 0.18f, size.height - 1.dp.toPx()),
                    end = Offset(size.width * 0.82f, size.height - 1.dp.toPx()),
                    strokeWidth = 0.8.dp.toPx()
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.28f),
                        borderColor.copy(alpha = 0.20f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = shape
            )
            .padding(contentPadding),
        content = content
    )
}

/** High-depth frosted smoked-crystal modal card for crisp separation from blurred backdrops. */
@Composable
fun GlassModalCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    borderColor: Color = Color(0xFF93BDD4).copy(alpha = 0.32f),
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 32.dp,
                shape = shape,
                ambientColor = Color.Black,
                spotColor = Color(0xFF6B9BB8).copy(alpha = 0.22f)
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xEB1A243B), Color(0xF0101829), Color(0xF50B111E))
                )
            )
            .drawBehind {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width * 0.65f, size.height * 0.40f)
                    )
                )
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.42f), Color(0xFFA9CCE3).copy(alpha = 0.38f), Color.Transparent)
                    ),
                    start = Offset(size.width * 0.10f, 1.dp.toPx()),
                    end = Offset(size.width * 0.90f, 1.dp.toPx()),
                    strokeWidth = 1.2.dp.toPx()
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.26f), borderColor, Color.White.copy(alpha = 0.08f))
                ),
                shape = shape
            )
            .padding(contentPadding),
        content = content
    )
}

/** Secondary subtle surface pill/button with spring press feedback and >= 48dp touch height. */
@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(50),
    borderColor: Color = Color.White.copy(alpha = 0.12f),
    minHeight: Dp = 48.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 520f),
        label = "glass_btn_scale"
    )
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .heightIn(min = minHeight)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.09f), Color.White.copy(alpha = 0.04f))
                )
            )
            .border(1.dp, if (enabled) borderColor else Color.White.copy(alpha = 0.06f), shape)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = ripple(color = AuroraCyan),
                onClick = {
                    GlassSoundEngine.play(GlassSoundType.CLICK)
                    onClick()
                }
            )
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        content = content
    )
}

/** Primary luminous Cyan-Indigo-Violet gradient CTA button with ambient shimmer and spring feedback. */
@Composable
fun AccentGradientButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    minHeight: Dp = 48.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 520f),
        label = "accent_btn_scale"
    )
    val shimmer = rememberInfiniteTransition(label = "cta_shimmer")
    val shimmerX by shimmer.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, delayMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cta_shimmer_x"
    )
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .heightIn(min = minHeight)
            .shadow(
                elevation = if (enabled) 12.dp else 0.dp,
                shape = shape,
                ambientColor = AuroraCyan.copy(alpha = 0.30f),
                spotColor = AuroraIndigo.copy(alpha = 0.42f)
            )
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = if (enabled) {
                        listOf(Color(0xFF28B5F6), Color(0xFF5C6CF2), Color(0xFF936FFA))
                    } else {
                        listOf(Color(0x55334155), Color(0x55334155))
                    }
                )
            )
            .then(
                if (enabled) {
                    Modifier.drawBehind {
                        val center = size.width * shimmerX
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.22f), Color.Transparent),
                                startX = center - size.width * 0.25f,
                                endX = center + size.width * 0.25f
                            )
                        )
                    }
                } else Modifier
            )
            .border(1.dp, Color.White.copy(alpha = if (enabled) 0.26f else 0.06f), shape)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = ripple(color = Color.White),
                onClick = {
                    GlassSoundEngine.play(GlassSoundType.CLICK)
                    onClick()
                }
            )
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        content = content
    )
}

enum class MainTab(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    HOME("home", "الرئيسية", Icons.Rounded.Home, Icons.Outlined.Home),
    CHAT("chat", "المحادثة", Icons.Rounded.Forum, Icons.Outlined.Forum),
    QUIZZES("quizzes", "الاختبارات", Icons.Rounded.TaskAlt, Icons.Outlined.TaskAlt),
    NOTES("notes", "ملاحظاتي", Icons.Rounded.EditNote, Icons.Outlined.EditNote),
    ACCOUNT("account", "حسابي", Icons.Rounded.AccountCircle, Icons.Outlined.AccountCircle)
}

/** Sleek floating capsule 5-tab dock with animated glowing indicator pill and spring magnification. */
@Composable
fun MagneticBottomDock(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
    showChatBadge: Boolean = false
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .shadow(28.dp, RoundedCornerShape(30.dp), ambientColor = Color.Black, spotColor = Color(0xFF7FA6C4).copy(alpha = 0.26f))
                .clip(RoundedCornerShape(30.dp))
                .background(Brush.verticalGradient(listOf(Color(0xB81E2B46), Color(0xCC0E1626))))
                .drawBehind {
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.40f), Color(0xFFA9CCE3).copy(alpha = 0.34f), Color.Transparent)
                        ),
                        start = Offset(size.width * 0.12f, 1.dp.toPx()),
                        end = Offset(size.width * 0.88f, 1.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                .border(
                    1.dp,
                    Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.06f))
                    ),
                    RoundedCornerShape(30.dp)
                )
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.12f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = 440f),
                    label = "dock_scale_${tab.route}"
                )
                val liftDp by animateFloatAsState(
                    targetValue = if (isSelected) -2f else 0f,
                    animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
                    label = "dock_lift_${tab.route}"
                )
                val tintColor by animateColorAsState(
                    targetValue = if (isSelected) AuroraCyanLight else AuroraTextMuted.copy(alpha = 0.8f),
                    animationSpec = tween(220),
                    label = "dock_tint_${tab.route}"
                )
                val indicatorWidth by animateDpAsState(
                    targetValue = if (isSelected) 20.dp else 0.dp,
                    animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
                    label = "dock_dot_${tab.route}"
                )
                val pillShape = RoundedCornerShape(22.dp)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .testTag("nav_tab_${tab.route}")
                        .clip(pillShape)
                        .then(
                            if (isSelected) {
                                Modifier.background(
                                    Brush.verticalGradient(
                                        listOf(AuroraCyan.copy(alpha = 0.18f), AuroraViolet.copy(alpha = 0.10f))
                                    )
                                )
                            } else Modifier
                        )
                        .clickable {
                            GlassSoundEngine.play(GlassSoundType.DOCK)
                            onSelectTab(tab)
                        }
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Icon(
                            imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                            contentDescription = tab.label,
                            tint = tintColor,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationY = liftDp.dp.toPx()
                                }
                        )
                        if (tab == MainTab.CHAT && showChatBadge && !isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(AuroraRose)
                            )
                        }
                    }
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                        ),
                        color = if (isSelected) AuroraTextPrimary else AuroraTextMuted.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                    // Sliding-feel glowing underline capsule
                    Box(
                        modifier = Modifier
                            .width(indicatorWidth)
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(listOf(AuroraCyan, AuroraViolet))
                            )
                    )
                }
            }
        }
    }
}

/** Interactive floating glass AI quick-ask button with rotating aurora ring and spring bounce. */
@Composable
fun FloatingAlphaGlassFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 460f),
        label = "fab_scale"
    )
    val transition = rememberInfiniteTransition(label = "fab_aurora")
    val ringAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(5500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fab_ring_rot"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fab_breathe"
    )

    Box(
        modifier = modifier
            .size(56.dp)
            .graphicsLayer {
                scaleX = scale * breathe
                scaleY = scale * breathe
            }
            .shadow(18.dp, CircleShape, ambientColor = AuroraViolet.copy(alpha = 0.45f), spotColor = AuroraCyan.copy(alpha = 0.55f))
            .clip(CircleShape)
            .drawBehind {
                rotate(ringAngle) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(AuroraCyan, AuroraViolet, AuroraTeal, AuroraIndigo, AuroraCyan)
                        )
                    )
                }
            }
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = Color.White),
                onClick = {
                    GlassSoundEngine.play(GlassSoundType.CLICK)
                    onClick()
                }
            )
            .padding(2.dp)
            .testTag("floating_alpha_fab"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xE6142040), Color(0xF00B1226))
                    )
                )
                .drawBehind {
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.45f), Color.Transparent)
                        ),
                        start = Offset(size.width * 0.2f, 2.dp.toPx()),
                        end = Offset(size.width * 0.8f, 2.dp.toPx()),
                        strokeWidth = 1.2.dp.toPx()
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.brand_logo_alpha_p),
                contentDescription = "اسأل ألفا بي",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(38.dp)
                    .padding(1.dp)
            )
        }
    }
}

/**
 * Tiny sleek frosted-glass side pill that extends directly from the Alpha B logo
 * displaying «من أنا؟ ؟؟». Clicking it opens the AlphaWhoAmIDialog popover.
 */
@Composable
fun AlphaWhoAmISidePill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "who_am_i_pill")
    val nudge by transition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "who_am_i_nudge"
    )
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer { translationX = nudge.dp.toPx() }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    GlassSoundEngine.play(GlassSoundType.CLICK)
                    onClick()
                }
            )
            .testTag("alpha_who_am_i_pill"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .shadow(14.dp, RoundedCornerShape(50), ambientColor = Color.Black, spotColor = Color(0xFF7FA6C4).copy(alpha = 0.25f))
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(Color(0xC81D2942), Color(0xBD121B2E))))
                .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "من أنا؟ ؟؟",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                ),
                color = Color(0xFFE2ECF5),
                maxLines = 1
            )
        }
    }
}

/**
 * Smoked-crystal frosted modal displaying Alpha B's identity and strict course-only purpose.
 */
@Composable
fun AlphaWhoAmIDialog(
    onStartChat: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x8804070E))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedModalEntry {
                GlassModalCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    shape = RoundedCornerShape(28.dp),
                    contentPadding = PaddingValues(22.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AlphaPhysicsTypingEmblem(size = 76.dp, active = true)
                        Text(
                            text = "من أنا؟ • ألفا بي",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = AuroraTextPrimary
                        )
                        Text(
                            text = "ألفا بي — من تطوير الأستاذ عبد الرحمن محمد، مساعد ذكي مخصّص ومُدرّب للإجابة عن أسئلة المواد والمقررات الدراسية فقط، ولا يقبل الإجابة عن الأسئلة الجانبية أو الخارجة عن نطاق الدراسة.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                lineHeight = 23.sp
                            ),
                            color = Color(0xFFD5DFEC),
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GlassButton(
                                onClick = onDismiss,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "إغلاق",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AuroraTextMuted
                                )
                            }
                            AccentGradientButton(
                                onClick = onStartChat,
                                modifier = Modifier.weight(1.2f)
                            ) {
                                Text(
                                    text = "اسألني الآن",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
