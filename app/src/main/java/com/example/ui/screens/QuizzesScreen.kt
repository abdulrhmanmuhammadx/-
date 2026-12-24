package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.GlassSoundEngine
import com.example.audio.GlassSoundType
import com.example.data.CourseSeedData
import com.example.data.Lecture
import com.example.data.LectureProgress
import com.example.ui.components.AccentGradientButton
import com.example.ui.components.AnimatedModalEntry
import com.example.ui.components.BandGapSpinGlyph
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassModalCard
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraCyanBorder
import com.example.ui.theme.AuroraCyanLight
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.AuroraTextMuted
import com.example.ui.theme.AuroraTextPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private const val SECONDS_PER_QUESTION = 25

private fun formatExamTime(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}

@Composable
fun QuizzesScreen(
    progressList: List<LectureProgress>,
    onStartQuiz: (Lecture) -> Unit
) {
    val withQuiz = remember { CourseSeedData.lectures.filter { it.quiz.isNotEmpty() } }
    val scoreMap = remember(progressList) { progressList.associate { it.lectureId to it.bestScore } }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "قسم الاختبارات",
                    style = MaterialTheme.typography.titleMedium,
                    color = AuroraCyanLight
                )
                BandGapSpinGlyph(modifier = Modifier.size(width = 64.dp, height = 30.dp))
            }
            Text(
                text = "اختبر معلوماتك بعد كل محاضرة بنمط صح أو خطأ مع تصحيح الكلمة الخاطئة",
                style = MaterialTheme.typography.bodySmall,
                color = AuroraTextMuted
            )
        }

        withQuiz.forEachIndexed { idx, lecture ->
            val sub = CourseSeedData.subjects.firstOrNull { it.id == lecture.subjectId }
            val best = scoreMap[lecture.id] ?: 0
            val hasScore = scoreMap.containsKey(lecture.id) && best > 0

            StaggeredEntrance(index = idx) {
                GlassCard(
                    glowColor = if (hasScore) AuroraEmerald else AuroraCyan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_list_item_${lecture.id}")
                ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = sub?.name ?: "مقرر جامعي",
                            style = MaterialTheme.typography.labelSmall,
                            color = AuroraCyan
                        )
                        Text(
                            text = lecture.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        val totalSec = (lecture.quiz.size * SECONDS_PER_QUESTION).coerceAtLeast(30)
                        Text(
                            text = buildString {
                                append("${lecture.quiz.size} أسئلة • ${formatExamTime(totalSec)}")
                                if (hasScore) append(" • أعلى نتيجة: $best%")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hasScore) AuroraEmerald else AuroraTextMuted
                        )
                    }

                    AccentGradientButton(
                        onClick = { onStartQuiz(lecture) },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("start_quiz_${lecture.id}")
                    ) {
                        Text("ابدأ", style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                }
            }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizModalDialog(
    lecture: Lecture,
    onDismiss: () -> Unit,
    onFinishScore: (Int) -> Unit
) {
    val questions = lecture.quiz
    val totalSeconds = remember(lecture.id, questions.size) {
        (questions.size * SECONDS_PER_QUESTION).coerceAtLeast(30)
    }
    var attemptId by remember(lecture.id) { mutableIntStateOf(0) }
    var qIndex by remember(lecture.id, attemptId) { mutableIntStateOf(0) }
    var score by remember(lecture.id, attemptId) { mutableIntStateOf(0) }
    var stepState by remember(lecture.id, attemptId, qIndex) { mutableStateOf("ask") } // ask | pick_word | feedback
    var feedbackText by remember(lecture.id, attemptId, qIndex) { mutableStateOf("") }
    var feedbackCorrect by remember(lecture.id, attemptId, qIndex) { mutableStateOf(false) }
    var pickedWordIndex by remember(lecture.id, attemptId, qIndex) { mutableIntStateOf(-1) }
    var scoreSaved by remember(lecture.id, attemptId) { mutableStateOf(false) }
    var remainingSeconds by remember(lecture.id, attemptId) { mutableIntStateOf(totalSeconds) }
    var isTimedOut by remember(lecture.id, attemptId) { mutableStateOf(false) }

    val isExamFinished = qIndex >= questions.size || isTimedOut

    // Live countdown ticker — stops immediately when finished or timed out
    LaunchedEffect(lecture.id, attemptId, isExamFinished) {
        if (isExamFinished) return@LaunchedEffect
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
            if (remainingSeconds in 1..5) {
                GlassSoundEngine.play(GlassSoundType.CLICK)
            }
        }
        if (remainingSeconds == 0) {
            isTimedOut = true
            GlassSoundEngine.play(GlassSoundType.ALARM)
        }
    }

    val timeRatio = (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    val isCritical = !isExamFinished && remainingSeconds in 1..10
    val isWarning = !isExamFinished && !isCritical && (remainingSeconds <= 20 || timeRatio <= 0.40f)

    // Escalating pulse & micro-shake for critical countdown warnings
    val warnPulseTransition = rememberInfiniteTransition(label = "exam_timer_pulse")
    val pulseFactor by warnPulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isCritical) 1.07f else if (isWarning) 1.03f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isCritical) 360 else 720,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "timer_pulse_factor"
    )
    val criticalGlowAlpha by warnPulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.90f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "timer_border_glow"
    )

    val shakeOffsetX = remember { Animatable(0f) }
    LaunchedEffect(remainingSeconds, isCritical) {
        if (isCritical && remainingSeconds in 1..10) {
            shakeOffsetX.snapTo(0f)
            shakeOffsetX.animateTo(5f, tween(55))
            shakeOffsetX.animateTo(-5f, tween(65))
            shakeOffsetX.animateTo(3f, tween(55))
            shakeOffsetX.animateTo(0f, tween(65))
        }
    }

    val timerAccent by animateColorAsState(
        targetValue = when {
            isTimedOut || isCritical -> AuroraRose
            isWarning -> AuroraAmber
            else -> AuroraCyanLight
        },
        animationSpec = tween(280),
        label = "timer_accent_color"
    )
    val modalBorderColor by animateColorAsState(
        targetValue = when {
            isTimedOut -> AuroraRose.copy(alpha = 0.72f)
            isCritical -> AuroraRose.copy(alpha = criticalGlowAlpha)
            isWarning -> AuroraAmber.copy(alpha = 0.62f)
            else -> AuroraCyan.copy(alpha = 0.45f)
        },
        animationSpec = tween(240),
        label = "modal_timer_border"
    )
    val animatedTimeFill by animateFloatAsState(
        targetValue = timeRatio,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "time_drain_bar"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    when {
                        isCritical -> Color(0xC2120408)
                        isTimedOut -> Color(0xC414040A)
                        else -> Color(0xB802050D)
                    }
                )
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val targetProgress = if (questions.isNotEmpty()) {
                (if (isExamFinished) 1f else qIndex.toFloat() / questions.size).coerceIn(0f, 1f)
            } else 0f
            val animatedProgress by animateFloatAsState(
                targetValue = targetProgress,
                animationSpec = tween(360),
                label = "quiz_progress"
            )
            AnimatedModalEntry(
                modifier = Modifier.fillMaxWidth()
            ) {
            GlassModalCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationX = shakeOffsetX.value.dp.toPx()
                    }
                    .verticalScroll(rememberScrollState()),
                borderColor = modalBorderColor
            ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "اختبر معلوماتك: ${lecture.title}",
                            style = MaterialTheme.typography.titleSmall,
                            color = AuroraCyanLight,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                isTimedOut -> "انتهى وقت الاختبار"
                                qIndex >= questions.size -> "اكتمل الاختبار"
                                else -> "السؤال ${qIndex + 1} من ${questions.size}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isTimedOut) AuroraRose else AuroraTextMuted
                        )
                    }

                    // Glass Countdown Timer Pill
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = if (isCritical || isWarning) pulseFactor else 1f
                                    scaleY = if (isCritical || isWarning) pulseFactor else 1f
                                }
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(timerAccent.copy(alpha = if (isCritical) 0.22f else 0.14f))
                                .border(
                                    width = if (isCritical) 1.5.dp else 1.dp,
                                    color = timerAccent.copy(alpha = if (isCritical) criticalGlowAlpha else 0.55f),
                                    shape = androidx.compose.foundation.shape.CircleShape
                                )
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                .testTag("quiz_timer_pill"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (isCritical || isTimedOut) Icons.Rounded.WarningAmber else Icons.Rounded.Timer,
                                contentDescription = "الوقت المتبقي",
                                tint = timerAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            AnimatedContent(
                                targetState = formatExamTime(remainingSeconds),
                                transitionSpec = {
                                    (slideInVertically(tween(200)) { it / 2 } + fadeIn(tween(180))) togetherWith
                                        (slideOutVertically(tween(180)) { -it / 2 } + fadeOut(tween(140)))
                                },
                                label = "quiz_timer_digits"
                            ) { labelText ->
                                Text(
                                    text = labelText,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = timerAccent
                                )
                            }
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق الاختبار", tint = AuroraTextPrimary)
                    }
                }

                // Dual animated tracks: Time remaining drain bar (top) + Question progress bar (thin bottom)
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.08f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedTimeFill)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    when {
                                        isTimedOut || isCritical -> Brush.horizontalGradient(
                                            listOf(AuroraRose, Color(0xFFFF4D6D))
                                        )
                                        isWarning -> Brush.horizontalGradient(
                                            listOf(AuroraAmber, Color(0xFFF97316))
                                        )
                                        else -> Brush.horizontalGradient(
                                            listOf(AuroraCyan, AuroraEmerald)
                                        )
                                    }
                                )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.06f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .height(3.dp)
                                .clip(RoundedCornerShape(50))
                                .background(AuroraCyanLight.copy(alpha = 0.7f))
                        )
                    }
                }

                // Animated visual warning banner as time runs out
                AnimatedVisibility(
                    visible = isWarning || isCritical,
                    enter = expandVertically(tween(240)) + fadeIn(tween(220)),
                    exit = shrinkVertically(tween(200)) + fadeOut(tween(180))
                ) {
                    val bannerColor = if (isCritical) AuroraRose else AuroraAmber
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(bannerColor.copy(alpha = if (isCritical) 0.18f else 0.13f))
                            .border(1.dp, bannerColor.copy(alpha = if (isCritical) criticalGlowAlpha else 0.5f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("quiz_timer_warning"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = bannerColor,
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer {
                                    scaleX = if (isCritical) pulseFactor else 1f
                                    scaleY = if (isCritical) pulseFactor else 1f
                                }
                        )
                        Text(
                            text = if (isCritical) {
                                "أسرع! بقي $remainingSeconds ثوانٍ فقط على انتهاء الاختبار"
                            } else {
                                "تنبيه: الوقت ينفد تدريجياً، حاول إتمام الأسئلة المتبقية"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = bannerColor
                        )
                    }
                }

                AnimatedContent(
                    targetState = when {
                        isTimedOut -> "timeout"
                        qIndex >= questions.size -> "done"
                        else -> "$qIndex:$stepState"
                    },
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInVertically(tween(240)) { it / 16 }) togetherWith
                            (fadeOut(tween(150)) + slideOutVertically(tween(180)) { -it / 20 })
                    },
                    label = "quiz_step_anim"
                ) { animState ->
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (animState == "timeout" || isTimedOut) {
                    val pct = if (questions.isNotEmpty()) ((score.toFloat() / questions.size) * 100f).roundToInt() else 0
                    if (!scoreSaved) {
                        scoreSaved = true
                        onFinishScore(pct)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = AuroraRose,
                            modifier = Modifier.size(52.dp)
                        )
                        Text(
                            text = "انتهى الوقت!",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                            color = AuroraRose,
                            modifier = Modifier.testTag("quiz_timeout_title")
                        )
                        Text(
                            text = "$pct%",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            color = AuroraAmber
                        )
                        Text(
                            text = "أجبت بشكل صحيح على $score من ${questions.size} قبل انتهاء الوقت",
                            style = MaterialTheme.typography.titleSmall,
                            color = AuroraTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GlassButton(
                                onClick = { attemptId++ },
                                borderColor = AuroraCyan.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quiz_retry_button")
                            ) {
                                Icon(Icons.Rounded.Replay, contentDescription = null, tint = AuroraCyanLight, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("إعادة المحاولة", style = MaterialTheme.typography.labelLarge, color = AuroraCyanLight)
                            }
                            AccentGradientButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quiz_done_button")
                            ) {
                                Text("حسناً", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                        }
                    }
                } else if (animState == "done" || qIndex >= questions.size) {
                    val pct = if (questions.isNotEmpty()) ((score.toFloat() / questions.size) * 100f).roundToInt() else 0
                    if (!scoreSaved) {
                        scoreSaved = true
                        onFinishScore(pct)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = AuroraEmerald,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "$pct%",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            color = AuroraEmerald
                        )
                        Text(
                            text = "أجبت بشكل صحيح على $score من ${questions.size}",
                            style = MaterialTheme.typography.titleSmall,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "الوقت المتبقي: ${formatExamTime(remainingSeconds)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AuroraCyanLight
                        )
                        AccentGradientButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .testTag("quiz_done_button")
                        ) {
                            Text("حسناً", style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }
                } else {
                    val q = questions[qIndex]
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = q.statement,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                            color = AuroraTextPrimary
                        )
                    }

                    when (stepState) {
                        "ask" -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GlassButton(
                                    onClick = {
                                        if (q.statementIsTrue) {
                                            score++
                                            feedbackCorrect = true
                                            feedbackText = "إجابة صحيحة! العبارة دقيقة."
                                            GlassSoundEngine.play(GlassSoundType.ALARM)
                                        } else {
                                            feedbackCorrect = false
                                            feedbackText = "إجابة غير دقيقة. الكلمة الخاطئة هي «${q.wrongWord}» والتصحيح: «${q.correction}»."
                                        }
                                        stepState = "feedback"
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    borderColor = AuroraEmerald.copy(alpha = 0.45f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("quiz_true_button")
                                ) {
                                    Text("صح", style = MaterialTheme.typography.titleSmall, color = AuroraEmerald)
                                }

                                GlassButton(
                                    onClick = {
                                        if (!q.statementIsTrue && q.wrongWord.isNotBlank()) {
                                            stepState = "pick_word"
                                        } else {
                                            feedbackCorrect = false
                                            feedbackText = "إجابة غير دقيقة. العبارة صحيحة علمياً."
                                            stepState = "feedback"
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    borderColor = AuroraRose.copy(alpha = 0.45f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("quiz_false_button")
                                ) {
                                    Text("خطأ", style = MaterialTheme.typography.titleSmall, color = AuroraRose)
                                }
                            }
                        }

                        "pick_word" -> {
                            val words = remember(q.statement) { q.statement.split(Regex("\\s+")).filter { it.isNotBlank() } }
                            Text(
                                text = "أحسنت! انقر الآن على الكلمة الخاطئة لتصحيحها:",
                                style = MaterialTheme.typography.labelLarge,
                                color = AuroraCyanLight
                            )
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.04f))
                                    .border(1.dp, AuroraCyanBorder, RoundedCornerShape(16.dp))
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                words.forEachIndexed { idx, word ->
                                    Box(
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                                            .clickable {
                                                val clean = { s: String -> s.replace(Regex("[.,،؛:!?()«»\"']"), "").trim() }
                                                val target = clean(q.wrongWord)
                                                val picked = clean(word)
                                                pickedWordIndex = idx
                                                if (picked == target || picked.contains(target) || target.contains(picked)) {
                                                    score++
                                                    feedbackCorrect = true
                                                    feedbackText = "ممتاز! التصحيح الصحيح: «${q.correction}»."
                                                    GlassSoundEngine.play(GlassSoundType.ALARM)
                                                } else {
                                                    feedbackCorrect = false
                                                    feedbackText = "ليست هذه. الكلمة الخاطئة هي «${q.wrongWord}» والتصحيح: «${q.correction}»."
                                                }
                                                stepState = "feedback"
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = word,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = AuroraTextPrimary
                                        )
                                    }
                                }
                            }
                        }

                        "feedback" -> {
                            val fbColor = if (feedbackCorrect) AuroraEmerald else AuroraRose
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(fbColor.copy(alpha = 0.14f))
                                    .border(1.dp, fbColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = feedbackText,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = fbColor
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            AccentGradientButton(
                                onClick = { qIndex++ },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_next_button")
                            ) {
                                Text(
                                    text = if (qIndex + 1 < questions.size) "السؤال التالي" else "عرض النتيجة",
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
        }
        }
    }
}
