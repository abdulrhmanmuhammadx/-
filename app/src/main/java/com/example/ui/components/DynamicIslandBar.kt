package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.GlassSoundEngine
import com.example.audio.GlassSoundType
import com.example.data.CourseSeedData
import java.util.Calendar
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraCyanBorder
import com.example.ui.theme.AuroraCyanLight
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.AuroraTextMuted
import com.example.ui.theme.AuroraTextPrimary
import com.example.ui.theme.AuroraViolet

enum class IslandAlertKind {
    NEWS,
    MESSAGE,
    SUCCESS,
    INFO,
    WARNING,
    ERROR,
    AI
}

data class IslandNotification(
    val id: Long,
    val title: String,
    val message: String,
    val kind: IslandAlertKind = IslandAlertKind.INFO,
    val durationMs: Long = 4000L,
    val actionType: IslandActionType = IslandActionType.NONE
)

enum class IslandActionType {
    NONE,
    OPEN_GROUP_CHAT,
    OPEN_TEACHER_CHAT,
    OPEN_NEWS_EXPAND
}

private enum class IslandVisualMode {
    COMPACT,
    NOTIFICATION,
    EXPANDED
}

private fun IslandAlertKind.accentColor(): Color = when (this) {
    IslandAlertKind.NEWS -> AuroraAmber
    IslandAlertKind.MESSAGE -> AuroraCyan
    IslandAlertKind.SUCCESS -> AuroraEmerald
    IslandAlertKind.INFO -> AuroraCyanLight
    IslandAlertKind.WARNING -> AuroraAmber
    IslandAlertKind.ERROR -> AuroraRose
    IslandAlertKind.AI -> AuroraViolet
}

private fun IslandAlertKind.icon(): ImageVector = when (this) {
    IslandAlertKind.NEWS -> Icons.Rounded.Campaign
    IslandAlertKind.MESSAGE -> Icons.Rounded.Forum
    IslandAlertKind.SUCCESS -> Icons.Rounded.CheckCircle
    IslandAlertKind.INFO -> Icons.Rounded.NotificationsActive
    IslandAlertKind.WARNING -> Icons.Rounded.NotificationsActive
    IslandAlertKind.ERROR -> Icons.Rounded.ErrorOutline
    IslandAlertKind.AI -> Icons.Rounded.AutoAwesome
}

/**
 * Interactive, physics-driven Dynamic Island top bar for the student shell.
 * Morphs seamlessly between Compact Pill, Auto-Expanding Notification Banner,
 * and Interactive Expanded Control Card with live admin news ticker support.
 */
private val DAILY_STUDY_TIPS = listOf(
    "قسّم دراستك إلى جلسات تركيز 25 دقيقة مع استراحة قصيرة 5 دقائق لتثبيت الفهم.",
    "ابدأ بمراجعة القوانين الأساسية قبل حل المسائل، ثم اختبر نفسك دون النظر للحل.",
    "اكتب الملاحظات بأسلوبك المختصر؛ التلخيص الذاتي يرفع التذكّر بأكثر من الضعف.",
    "عند الوقوع في خطأ بالاختبار، دوّن سبب الخطأ حتى تتجنب تكراره في الامتحان.",
    "راجع المفاهيم الصعبة مساءً ثم أعدها سريعاً صباح اليوم التالي لترسيخها.",
    "اربط كل قانون فيزيائي بوحدته القياسية ودلالته الفيزيائية لتفادي مصائد المسائل.",
    "خصّص آخر 15 دقيقة من يومك الدراسي لتحديد مهام الغد بوضوح وهدوء."
)

@Composable
fun DynamicIslandTopBar(
    announcement: String?,
    activeNotification: IslandNotification?,
    isExpanded: Boolean,
    showUnreadBadge: Boolean,
    completedLecturesCount: Int,
    avgQuizScorePct: Int?,
    activeAlarmsCount: Int,
    uiSoundEnabled: Boolean,
    onToggleExpanded: (Boolean) -> Unit,
    onNotificationClick: (IslandNotification) -> Unit,
    onOpenQuizzes: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenTeacherChat: () -> Unit,
    onOpenGroupChat: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier,
    aiQuotaRemainingFraction: Float = 1f
) {
    val cleanNews = announcement?.trim()?.takeIf { it.isNotEmpty() }
    val mode = when {
        isExpanded -> IslandVisualMode.EXPANDED
        activeNotification != null -> IslandVisualMode.NOTIFICATION
        else -> IslandVisualMode.COMPACT
    }

    val accentColor by animateColorAsState(
        targetValue = when (mode) {
            IslandVisualMode.NOTIFICATION -> activeNotification?.kind?.accentColor() ?: AuroraCyan
            IslandVisualMode.EXPANDED -> if (cleanNews != null) AuroraAmber else AuroraCyan
            IslandVisualMode.COMPACT -> when {
                showUnreadBadge -> AuroraAmber
                cleanNews != null -> AuroraAmber
                else -> AuroraCyan
            }
        },
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "island_accent_color"
    )

    // Elastic liquid bounce whenever a notification arrives or mode changes
    val popScale = remember { Animatable(1f) }
    LaunchedEffect(activeNotification?.id, mode) {
        if (activeNotification != null || mode == IslandVisualMode.EXPANDED) {
            popScale.snapTo(0.93f)
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.56f,
                    stiffness = 460f
                )
            )
        }
    }

    // Subtle press spring for tactile Dynamic Island feel
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "island_press_scale"
    )

    // Subtle breathing glow halo
    val ambientTransition = rememberInfiniteTransition(label = "island_ambient")
    val glowPulse by ambientTransition.animateFloat(
        initialValue = 0.30f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "island_glow_pulse"
    )

    val cornerRadius by animateDpAsState(
        targetValue = when (mode) {
            IslandVisualMode.COMPACT -> 28.dp
            IslandVisualMode.NOTIFICATION -> 28.dp
            IslandVisualMode.EXPANDED -> 32.dp
        },
        animationSpec = spring(dampingRatio = 0.70f, stiffness = 360f),
        label = "island_corner"
    )

    val horizontalPad by animateDpAsState(
        targetValue = when (mode) {
            IslandVisualMode.COMPACT -> 24.dp
            IslandVisualMode.NOTIFICATION -> 14.dp
            IslandVisualMode.EXPANDED -> 12.dp
        },
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 340f),
        label = "island_hpad"
    )

    // Auto-collapse progress bar for notifications
    val timerProgress = remember(activeNotification?.id) { Animatable(1f) }
    LaunchedEffect(activeNotification?.id) {
        if (activeNotification != null) {
            timerProgress.snapTo(1f)
            timerProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = activeNotification.durationMs.toInt().coerceAtLeast(1500),
                    easing = LinearEasing
                )
            )
        }
    }

    val shape = RoundedCornerShape(cornerRadius)
    val combinedScale = popScale.value * pressScale

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPad, vertical = 6.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = combinedScale
                    scaleY = combinedScale
                }
                .then(
                    when (mode) {
                        IslandVisualMode.COMPACT -> Modifier.widthIn(min = 216.dp, max = 330.dp)
                        IslandVisualMode.NOTIFICATION -> Modifier
                            .fillMaxWidth()
                            .widthIn(max = 460.dp)
                        IslandVisualMode.EXPANDED -> Modifier
                            .fillMaxWidth()
                            .widthIn(max = 500.dp)
                    }
                )
                .shadow(
                    elevation = if (mode == IslandVisualMode.COMPACT) 14.dp else 24.dp,
                    shape = shape,
                    ambientColor = accentColor.copy(alpha = 0.42f * glowPulse),
                    spotColor = accentColor.copy(alpha = 0.48f * glowPulse)
                )
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xF704070F),
                            Color(0xF5070B16),
                            Color(0xFA03050B)
                        )
                    )
                )
                .border(
                    width = if (mode == IslandVisualMode.COMPACT) 1.dp else 1.25.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            accentColor.copy(alpha = if (mode == IslandVisualMode.COMPACT) 0.42f + 0.25f * glowPulse else 0.78f),
                            Color.White.copy(alpha = 0.16f),
                            accentColor.copy(alpha = if (mode == IslandVisualMode.COMPACT) 0.22f else 0.45f)
                        )
                    ),
                    shape = shape
                )
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = 0.68f,
                        stiffness = 360f
                    )
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = mode != IslandVisualMode.EXPANDED
                ) {
                    GlassSoundEngine.play(GlassSoundType.CLICK)
                    if (mode == IslandVisualMode.NOTIFICATION && activeNotification != null) {
                        onNotificationClick(activeNotification)
                    } else {
                        onToggleExpanded(true)
                    }
                }
                .testTag("dynamic_island_bar")
        ) {
            AnimatedContent(
                targetState = mode,
                transitionSpec = {
                    (fadeIn(tween(200)) + scaleIn(tween(240), initialScale = 0.90f)) togetherWith
                        (fadeOut(tween(130)) + scaleOut(tween(150), targetScale = 0.94f))
                },
                label = "island_mode_content"
            ) { currentMode ->
                when (currentMode) {
                    IslandVisualMode.COMPACT -> {
                        CompactIslandContent(
                            announcement = cleanNews,
                            showUnreadBadge = showUnreadBadge,
                            completedLecturesCount = completedLecturesCount,
                            avgQuizScorePct = avgQuizScorePct,
                            accentColor = accentColor,
                            glowPulse = glowPulse,
                            aiQuotaRemainingFraction = aiQuotaRemainingFraction
                        )
                    }

                    IslandVisualMode.NOTIFICATION -> {
                        val notif = activeNotification
                        if (notif != null) {
                            NotificationIslandContent(
                                notification = notif,
                                progress = timerProgress.value,
                                accentColor = accentColor
                            )
                        } else {
                            CompactIslandContent(
                                announcement = cleanNews,
                                showUnreadBadge = showUnreadBadge,
                                completedLecturesCount = completedLecturesCount,
                                avgQuizScorePct = avgQuizScorePct,
                                accentColor = accentColor,
                                glowPulse = glowPulse,
                                aiQuotaRemainingFraction = aiQuotaRemainingFraction
                            )
                        }
                    }

                    IslandVisualMode.EXPANDED -> {
                        ExpandedIslandContent(
                            announcement = cleanNews,
                            completedLecturesCount = completedLecturesCount,
                            avgQuizScorePct = avgQuizScorePct,
                            activeAlarmsCount = activeAlarmsCount,
                            uiSoundEnabled = uiSoundEnabled,
                            showUnreadBadge = showUnreadBadge,
                            onCollapse = {
                                GlassSoundEngine.play(GlassSoundType.CLICK)
                                onToggleExpanded(false)
                            },
                            onOpenQuizzes = {
                                onToggleExpanded(false)
                                onOpenQuizzes()
                            },
                            onOpenNotes = {
                                onToggleExpanded(false)
                                onOpenNotes()
                            },
                            onOpenTeacherChat = {
                                onToggleExpanded(false)
                                onOpenTeacherChat()
                            },
                            onOpenGroupChat = {
                                onToggleExpanded(false)
                                onOpenGroupChat()
                            },
                            onToggleSound = onToggleSound
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactIslandContent(
    announcement: String?,
    showUnreadBadge: Boolean,
    completedLecturesCount: Int,
    avgQuizScorePct: Int?,
    accentColor: Color,
    glowPulse: Float,
    aiQuotaRemainingFraction: Float = 1f
) {
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        // Left: Crisp circular logo bezel
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .border(1.dp, accentColor.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.brand_logo_calligraphy),
                contentDescription = CourseSeedData.TEACHER_NAME,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF070C1B))
                    .padding(3.dp)
            )
        }

        // Center: Live announcement marquee OR useful live progress summary
        Column(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.Center
        ) {
            if (announcement != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = AuroraAmber,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = announcement,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = AuroraTextPrimary,
                        maxLines = 1,
                        modifier = Modifier
                            .widthIn(max = 195.dp)
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                initialDelayMillis = 1200,
                                repeatDelayMillis = 2200,
                                velocity = 34.dp
                            )
                    )
                }
            } else {
                val summaryText = when {
                    completedLecturesCount > 0 && avgQuizScorePct != null ->
                        "إنجازك: $completedLecturesCount محاضرة • $avgQuizScorePct%"
                    completedLecturesCount > 0 ->
                        "أتممت $completedLecturesCount محاضرة • اضغط للأقسام"
                    else ->
                        "آخر الأخبار والتحديثات • اضغط"
                }
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    ),
                    color = AuroraTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Right: Live breathing pulsing status dot (Green -> Yellow -> Red based on daily AI quota)
        val quotaColor = quotaStatusColor(aiQuotaRemainingFraction)
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (showUnreadBadge) AuroraRose.copy(alpha = 0.14f) else quotaColor.copy(alpha = 0.14f))
                .border(0.8.dp, if (showUnreadBadge) AuroraRose.copy(alpha = 0.45f) else quotaColor.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            when {
                showUnreadBadge -> {
                    LivePulseDot(color = AuroraRose, pulse = glowPulse, sizeDp = 9f)
                }
                announcement != null -> {
                    MiniEqualizerBars(color = AuroraAmber)
                }
                else -> {
                    PulsingQuotaStatusDot(
                        remainingFraction = aiQuotaRemainingFraction,
                        sizeDp = 7.5.dp,
                        modifier = Modifier.testTag("island_quota_status_dot")
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationIslandContent(
    notification: IslandNotification,
    progress: Float,
    accentColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Glowing icon bubble
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.34f),
                                accentColor.copy(alpha = 0.10f)
                            )
                        )
                    )
                    .border(1.2.dp, accentColor.copy(alpha = 0.72f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = notification.kind.icon(),
                    contentDescription = notification.title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = notification.title,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        ),
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                }
                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    ),
                    color = AuroraTextPrimary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            MiniEqualizerBars(color = accentColor)
        }

        // Bottom shrinking lifetime indicator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(Color.White.copy(alpha = 0.06f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(accentColor.copy(alpha = 0.55f), accentColor)
                        )
                    )
            )
        }
    }
}

@Composable
private fun ExpandedIslandContent(
    announcement: String?,
    completedLecturesCount: Int,
    avgQuizScorePct: Int?,
    activeAlarmsCount: Int,
    uiSoundEnabled: Boolean,
    showUnreadBadge: Boolean,
    onCollapse: () -> Unit,
    onOpenQuizzes: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenTeacherChat: () -> Unit,
    onOpenGroupChat: () -> Unit,
    onToggleSound: () -> Unit
) {
    val dailyTip = remember {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        DAILY_STUDY_TIPS[day % DAILY_STUDY_TIPS.size]
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header Row: Platform Hub + compact Mute Toggle + Collapse
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.brand_logo_calligraphy),
                contentDescription = CourseSeedData.TEACHER_NAME,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF080F22))
                    .border(1.dp, AuroraCyanBorder, RoundedCornerShape(12.dp))
                    .padding(4.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "مركز المتابعة والأخبار",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    ),
                    color = AuroraTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = CourseSeedData.TEACHER_NAME,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = AuroraCyanLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Compact Sound Toggle (48dp touch target)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleSound)
                    .testTag("toggle_ui_sound"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.07f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (uiSoundEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = if (uiSoundEnabled) "كتم الأصوات" else "تفعيل الأصوات",
                        tint = if (uiSoundEnabled) AuroraCyanLight else AuroraTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onCollapse)
                    .testTag("dynamic_island_collapse"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.07f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = "طي الشريط",
                        tint = AuroraTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Latest News & Announcements Card (always present so students immediately see updates)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (announcement != null) AuroraAmber.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.05f)
                )
                .border(
                    1.dp,
                    if (announcement != null) AuroraAmber.copy(alpha = 0.40f) else Color.White.copy(alpha = 0.08f),
                    RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Campaign,
                contentDescription = "آخر الأخبار",
                tint = if (announcement != null) AuroraAmber else AuroraCyanLight,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(19.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (announcement != null) "آخر الأخبار والتحديثات" else "أخبار المنصة",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (announcement != null) AuroraAmber else AuroraCyanLight
                )
                Text(
                    text = announcement ?: "لا توجد أخبار عاجلة حالياً — استمر في مراجعة محاضراتك واختباراتك.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = AuroraTextPrimary.copy(alpha = 0.92f),
                        lineHeight = 18.sp
                    ),
                    textAlign = TextAlign.Start
                )
            }
        }

        // Live Academic Progress Summary (3 useful real-time stats)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IslandStatTile(
                label = "محاضرات منجزة",
                value = "$completedLecturesCount",
                accent = AuroraEmerald,
                modifier = Modifier.weight(1f)
            )
            IslandStatTile(
                label = "متوسط الاختبار",
                value = avgQuizScorePct?.let { "$it%" } ?: "—",
                accent = AuroraCyanLight,
                modifier = Modifier.weight(1f)
            )
            IslandStatTile(
                label = "منبّهات نشطة",
                value = "$activeAlarmsCount",
                accent = AuroraViolet,
                modifier = Modifier.weight(1f)
            )
        }

        // Useful Educational Quick Sections (replacing duplicate Account/AI buttons)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IslandQuickAction(
                label = "الاختبارات",
                accent = AuroraCyanLight,
                onClick = onOpenQuizzes,
                modifier = Modifier
                    .weight(1f)
                    .testTag("island_open_quizzes"),
                iconContent = {
                    Icon(
                        imageVector = Icons.Rounded.Quiz,
                        contentDescription = "الاختبارات",
                        tint = AuroraCyanLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
            IslandQuickAction(
                label = "ملاحظاتي",
                accent = AuroraEmerald,
                onClick = onOpenNotes,
                modifier = Modifier
                    .weight(1f)
                    .testTag("island_open_notes"),
                iconContent = {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = "ملاحظاتي",
                        tint = AuroraEmerald,
                        modifier = Modifier.size(19.dp)
                    )
                }
            )
            IslandQuickAction(
                label = "الأستاذ",
                accent = if (showUnreadBadge) AuroraRose else AuroraAmber,
                onClick = onOpenTeacherChat,
                modifier = Modifier
                    .weight(1f)
                    .testTag("island_open_teacher_chat"),
                iconContent = {
                    Icon(
                        imageVector = Icons.Rounded.SupportAgent,
                        contentDescription = "راسل الأستاذ",
                        tint = if (showUnreadBadge) AuroraRose else AuroraAmber,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
            IslandQuickAction(
                label = "المجموعة",
                accent = AuroraViolet,
                onClick = onOpenGroupChat,
                modifier = Modifier
                    .weight(1f)
                    .testTag("island_open_group_chat"),
                iconContent = {
                    Icon(
                        imageVector = Icons.Rounded.Forum,
                        contentDescription = "المحادثة الجماعية",
                        tint = AuroraViolet,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
        }

        // Daily Study Tip Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.04f))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = null,
                tint = AuroraAmber.copy(alpha = 0.85f),
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = dailyTip,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                ),
                color = AuroraTextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun IslandStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.08f))
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Black,
                fontSize = 14.sp
            ),
            color = accent,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
            color = AuroraTextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun IslandQuickAction(
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.10f))
            .clickable {
                GlassSoundEngine.play(GlassSoundType.CLICK)
                onClick()
            }
            .padding(horizontal = 4.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        iconContent()
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            color = AuroraTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LivePulseDot(
    color: Color,
    pulse: Float,
    sizeDp: Float
) {
    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size((sizeDp * 2.1f).dp)
                .graphicsLayer {
                    scaleX = 0.75f + 0.45f * pulse
                    scaleY = 0.75f + 0.45f * pulse
                    alpha = (1f - pulse * 0.55f).coerceIn(0.15f, 0.7f)
                }
                .clip(CircleShape)
                .background(color)
        )
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/** Tiny animated 3-bar living wave reminiscent of Dynamic Island active pills. */
@Composable
private fun MiniEqualizerBars(color: Color) {
    val transition = rememberInfiniteTransition(label = "island_wave")
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val speeds = listOf(480, 390, 560)
        val mins = listOf(4f, 6f, 5f)
        val maxs = listOf(13f, 16f, 12f)
        repeat(3) { idx ->
            val h by transition.animateFloat(
                initialValue = mins[idx],
                targetValue = maxs[idx],
                animationSpec = infiniteRepeatable(
                    animation = tween(speeds[idx], delayMillis = idx * 80, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "eq_bar_$idx"
            )
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height(h.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}
