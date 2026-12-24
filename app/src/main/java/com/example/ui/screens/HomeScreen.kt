package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.AccessAlarm
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.data.CourseConfig
import com.example.data.CourseSeedData
import com.example.data.CustomLecture
import com.example.data.CustomSubject
import com.example.data.ExamAlarm
import com.example.data.Lecture
import com.example.data.LectureComment
import com.example.data.LectureOverride
import com.example.data.LectureProgress
import com.example.data.withOverride
import com.example.ui.components.AccentGradientButton
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.MagneticDipoleWatermark
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.YouTubeLectureCard
import kotlinx.coroutines.flow.Flow
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraCyanBorder
import com.example.ui.theme.AuroraCyanLight
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.AuroraTextMuted
import com.example.ui.theme.AuroraTextPrimary
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    courseConfig: CourseConfig?,
    lectureOverrides: List<LectureOverride>,
    customSubjects: List<CustomSubject> = emptyList(),
    customLectures: List<CustomLecture> = emptyList(),
    alarms: List<ExamAlarm>,
    progressList: List<LectureProgress>,
    currentUid: String,
    selectedYearId: String?,
    selectedSubjectId: String?,
    onSelectYear: (String?) -> Unit,
    onSelectSubject: (String?) -> Unit,
    onOpenLecture: (Lecture) -> Unit,
    onOpenQuiz: (Lecture) -> Unit,
    observeLectureComments: (String) -> Flow<List<LectureComment>>,
    onAddLectureComment: (lectureId: String, text: String) -> Unit,
    onDeleteLectureComment: (lectureId: String, commentId: String) -> Unit,
    onAddAlarm: (name: String, whenLabel: String, triggerEpochMs: Long) -> Unit,
    onToggleAlarm: (alarmId: String, enabled: Boolean) -> Unit,
    onDeleteAlarm: (alarmId: String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val allSubjects = remember(customSubjects) {
        CourseSeedData.subjects + customSubjects.map { it.toSubject() }
    }
    val allLecturesRaw = remember(customLectures) {
        CourseSeedData.lectures + customLectures.map { it.toLecture() }
    }
    val overrideMap = remember(lectureOverrides) {
        lectureOverrides.associateBy { it.lectureId }
    }
    val completedIds = remember(progressList) {
        progressList.filter { it.completed }.map { it.lectureId }.toSet()
    }
    val scoreMap = remember(progressList) {
        progressList.associate { it.lectureId to it.bestScore }
    }

    val navKey = when {
        selectedYearId == null -> "years"
        selectedSubjectId == null -> "subjects:$selectedYearId"
        else -> "lectures:$selectedSubjectId"
    }

    AnimatedContent(
        targetState = navKey,
        transitionSpec = {
            (fadeIn(tween(240)) + slideInVertically(tween(260)) { it / 18 } + scaleIn(tween(260), initialScale = 0.97f)) togetherWith
                (fadeOut(tween(170)) + slideOutVertically(tween(190)) { -it / 24 } + scaleOut(tween(190), targetScale = 0.98f))
        },
        label = "home_drilldown_transition"
    ) { currentKey ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (currentKey == "years") {
                StaggeredEntrance(index = 0) {
                    ExamCountdownCard(
                        title = courseConfig?.countdownTitle ?: CourseSeedData.DEFAULT_COUNTDOWN_TITLE,
                        targetEpochMs = courseConfig?.countdownTargetEpochMs ?: CourseSeedData.defaultCountdownEpochMs(),
                        alarms = alarms,
                        onAddAlarm = onAddAlarm,
                        onToggleAlarm = onToggleAlarm,
                        onDeleteAlarm = onDeleteAlarm
                    )
                }

                StaggeredEntrance(index = 1) {
                    HomeBannerCard(
                        imageUrl = courseConfig?.bannerImageUrl,
                        caption = courseConfig?.bannerCaption ?: "منصة جامعية للمحاضرات والاختبارات"
                    )
                }

                val totalLectures = allLecturesRaw.size.coerceAtLeast(1)
                val completedCount = completedIds.size
                val quizzesDone = progressList.count { it.bestScore > 0 }
                val rawProgress = (completedCount.toFloat() / totalLectures).coerceIn(0f, 1f)
                val animProgress by animateFloatAsState(
                    targetValue = rawProgress,
                    animationSpec = tween(700, easing = FastOutSlowInEasing),
                    label = "home_progress_fill"
                )
                val pct = (rawProgress * 100f).toInt()

                StaggeredEntrance(index = 2) {
                    GlassCard(
                        glowColor = AuroraTeal,
                        borderColor = AuroraTeal.copy(alpha = 0.28f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_progress_card")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "تقدّمك الدراسي",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = AuroraTextPrimary
                                    )
                                    Text(
                                        text = "$completedCount من $totalLectures محاضرة • $quizzesDone اختبار منجز",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AuroraTextMuted
                                    )
                                }
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = AuroraTeal,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(AuroraTeal.copy(alpha = 0.14f))
                                        .border(1.dp, AuroraTeal.copy(alpha = 0.36f), RoundedCornerShape(50))
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.08f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(if (rawProgress <= 0f) 0.04f else animProgress)
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(AuroraCyan, AuroraTeal, AuroraEmerald)
                                            )
                                        )
                                )
                            }
                        }
                    }
                }

                StaggeredEntrance(index = 3) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "السنوات الدراسية",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = AuroraTextPrimary
                        )
                    }
                }

                val yearAccents = remember {
                    listOf(AuroraCyan, AuroraViolet, AuroraTeal, AuroraIndigo)
                }

                CourseSeedData.years.chunked(2).forEachIndexed { rowIdx, rowYears ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowYears.forEachIndexed { colIdx, year ->
                            val yearIdx = rowIdx * 2 + colIdx
                            val subCount = allSubjects.count { it.yearId == year.id }
                            val accent = yearAccents[yearIdx % yearAccents.size]
                            val interactionSource = remember { MutableInteractionSource() }
                            val isPressed by interactionSource.collectIsPressedAsState()
                            val scale by animateFloatAsState(
                                targetValue = if (isPressed) 0.95f else 1f,
                                animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
                                label = "year_card_scale"
                            )
                            StaggeredEntrance(
                                index = 3 + yearIdx,
                                modifier = Modifier.weight(1f)
                            ) {
                                GlassCard(
                                    borderColor = accent.copy(alpha = 0.30f),
                                    glowColor = accent,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                        }
                                        .testTag("year_card_${year.id}")
                                        .clickable(
                                            interactionSource = interactionSource,
                                            indication = null,
                                            onClick = { onSelectYear(year.id) }
                                        )
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(15.dp))
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(accent.copy(alpha = 0.28f), accent.copy(alpha = 0.08f))
                                                    )
                                                )
                                                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(15.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.School,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(23.dp)
                                            )
                                        }
                                        Text(
                                            text = year.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = AuroraTextPrimary
                                        )
                                        Text(
                                            text = year.desc,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AuroraTextMuted,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "$subCount مادة",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = accent,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(accent.copy(alpha = 0.14f))
                                                    .border(1.dp, accent.copy(alpha = 0.34f), RoundedCornerShape(50))
                                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                                contentDescription = null,
                                                tint = accent.copy(alpha = 0.9f),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val activeYearId = if (currentKey.startsWith("subjects:")) {
                    currentKey.removePrefix("subjects:")
                } else {
                    val sid = currentKey.removePrefix("lectures:")
                    allSubjects.firstOrNull { it.id == sid }?.yearId ?: selectedYearId
                }
                val activeSubId = if (currentKey.startsWith("lectures:")) {
                    currentKey.removePrefix("lectures:")
                } else null
                val year = CourseSeedData.years.firstOrNull { it.id == activeYearId }
                val sub = allSubjects.firstOrNull { it.id == activeSubId }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassButton(
                        onClick = {
                            if (activeSubId != null) onSelectSubject(null) else onSelectYear(null)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("home_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "رجوع",
                            tint = AuroraCyanLight,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("رجوع", style = MaterialTheme.typography.labelMedium, color = AuroraCyanLight)
                    }
                    Text(
                        text = buildString {
                            append(year?.name.orEmpty())
                            if (sub != null) append(" › ${sub.name}")
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = AuroraTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                when {
                    activeSubId == null -> {
                        val subjects = allSubjects.filter { it.yearId == activeYearId }
                        if (subjects.isEmpty()) {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "لا توجد مواد",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AuroraTextMuted,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp)
                                )
                            }
                        } else {
                            subjects.forEach { subject ->
                                val lecs = allLecturesRaw.filter { it.subjectId == subject.id }
                                val done = lecs.count { it.id in completedIds }
                                val subInteraction = remember { MutableInteractionSource() }
                                val subPressed by subInteraction.collectIsPressedAsState()
                                val subScale by animateFloatAsState(
                                    targetValue = if (subPressed) 0.97f else 1f,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                    label = "subject_card_scale"
                                )
                                GlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .graphicsLayer {
                                            scaleX = subScale
                                            scaleY = subScale
                                        }
                                        .testTag("subject_card_${subject.id}")
                                        .clickable(
                                            interactionSource = subInteraction,
                                            indication = null,
                                            onClick = { onSelectSubject(subject.id) }
                                        )
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(AuroraCyan.copy(alpha = 0.16f))
                                                .border(1.dp, AuroraCyan.copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MenuBook,
                                                contentDescription = null,
                                                tint = AuroraCyanLight,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = subject.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${subject.teacher} • $done/${lecs.size} مكتملة",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AuroraTextMuted
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                            contentDescription = "فتح المادة",
                                            tint = AuroraCyan
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        val lectures = allLecturesRaw
                            .filter { it.subjectId == activeSubId }
                            .sortedBy { it.order }
                            .map { it.withOverride(overrideMap[it.id]) }
                        if (lectures.isEmpty()) {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "لا توجد محاضرات",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AuroraTextMuted,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp)
                                )
                            }
                        } else {
                            lectures.forEachIndexed { idx, lecture ->
                                val isDone = lecture.id in completedIds
                                val prevDone = idx == 0 || lectures[idx - 1].id in completedIds
                                val isSeqLocked = !lecture.lockedByAdmin && !prevDone
                                val locked = lecture.lockedByAdmin || isSeqLocked
                                val qScore = scoreMap[lecture.id] ?: 0
                                val hasScore = scoreMap.containsKey(lecture.id) && qScore > 0

                                YouTubeLectureCard(
                                    lecture = lecture,
                                    isCompleted = isDone,
                                    isLocked = locked,
                                    isSeqLocked = isSeqLocked,
                                    quizScore = qScore,
                                    hasScore = hasScore,
                                    currentUid = currentUid,
                                    observeComments = observeLectureComments,
                                    onAddComment = onAddLectureComment,
                                    onDeleteComment = onDeleteLectureComment,
                                    onPlayClick = {
                                        if (locked) {
                                            onShowToast(
                                                if (lecture.lockedByAdmin) "هذه المحاضرة مقفلة"
                                                else "أكمل المحاضرة السابقة أولاً"
                                            )
                                        } else {
                                            onOpenLecture(lecture)
                                        }
                                    },
                                    onOpenQuiz = { onOpenQuiz(lecture) }
                                )
                            }
                        }
                }
            }
        }
    }
}
}

@Composable
private fun ExamCountdownCard(
    title: String,
    targetEpochMs: Long,
    alarms: List<ExamAlarm>,
    onAddAlarm: (name: String, whenLabel: String, triggerEpochMs: Long) -> Unit,
    onToggleAlarm: (alarmId: String, enabled: Boolean) -> Unit,
    onDeleteAlarm: (alarmId: String) -> Unit
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val diff = (targetEpochMs - nowMs).coerceAtLeast(0L)
    val days = (diff / 86_400_000L).toInt()
    val hours = ((diff % 86_400_000L) / 3_600_000L).toInt()
    val mins = ((diff % 3_600_000L) / 60_000L).toInt()
    val secs = ((diff % 60_000L) / 1_000L).toInt()

    var showComposer by remember { mutableStateOf(false) }
    var isAlarmsExpanded by remember { mutableStateOf(false) } // Collapsed by default!
    var alarmName by remember { mutableStateOf("") }
    var leadMenuOpen by remember { mutableStateOf(false) }
    var selectedLead by remember { mutableStateOf("1d") }

    val leadOptions = listOf(
        "1d" to "قبل يوم",
        "3d" to "قبل 3 أيام",
        "1w" to "قبل أسبوع",
        "1h" to "قبل ساعة"
    )
    val arrowRot by animateFloatAsState(
        targetValue = if (isAlarmsExpanded) 180f else 0f,
        animationSpec = tween(220),
        label = "alarm_arrow_rot"
    )

    val pulseTransition = rememberInfiniteTransition(label = "live_dot")
    val livePulse by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_pulse"
    )

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowColor = AuroraCyan
    ) {
        MagneticDipoleWatermark(
            modifier = Modifier
                .size(130.dp)
                .align(Alignment.TopEnd)
                .graphicsLayer {
                    translationX = 24.dp.toPx()
                    translationY = (-24).dp.toPx()
                }
        )

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .graphicsLayer {
                                    alpha = livePulse
                                    scaleX = 0.85f + 0.35f * livePulse
                                    scaleY = 0.85f + 0.35f * livePulse
                                }
                                .clip(CircleShape)
                                .background(AuroraCyan)
                        )
                        Text(
                            text = "مؤقت الامتحانات النظرية",
                            style = MaterialTheme.typography.labelSmall,
                            color = AuroraCyanLight
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                GlassButton(
                    onClick = { showComposer = !showComposer },
                    modifier = Modifier.testTag("toggle_alarm_composer_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = "تعيين منبه",
                        tint = AuroraCyanLight,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تعيين منبه", style = MaterialTheme.typography.labelMedium, color = AuroraCyanLight)
                }
            }

            // Force LTR for countdown numbers
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CountdownBox(value = "%02d".format(days), label = "يوم", modifier = Modifier.weight(1f))
                    CountdownBox(value = "%02d".format(hours), label = "ساعة", modifier = Modifier.weight(1f))
                    CountdownBox(value = "%02d".format(mins), label = "دقيقة", modifier = Modifier.weight(1f))
                    CountdownBox(value = "%02d".format(secs), label = "ثانية", modifier = Modifier.weight(1f))
                }
            }

            AnimatedVisibility(visible = showComposer, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    OutlinedTextField(
                        value = alarmName,
                        onValueChange = { alarmName = it.take(60) },
                        label = { Text("تسمية المنبه", style = MaterialTheme.typography.labelSmall) },
                        placeholder = { Text("مثال: مراجعة الفصل الأول", style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AuroraCyan,
                            unfocusedBorderColor = AuroraCyanBorder,
                            focusedTextColor = AuroraTextPrimary,
                            unfocusedTextColor = AuroraTextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("alarm_name_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            val currentLabel = leadOptions.firstOrNull { it.first == selectedLead }?.second ?: "قبل يوم"
                            GlassButton(
                                onClick = { leadMenuOpen = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(currentLabel, style = MaterialTheme.typography.labelMedium, color = AuroraTextPrimary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = AuroraCyanLight, modifier = Modifier.size(16.dp))
                            }
                            DropdownMenu(expanded = leadMenuOpen, onDismissRequest = { leadMenuOpen = false }) {
                                leadOptions.forEach { (key, lbl) ->
                                    DropdownMenuItem(
                                        text = { Text(lbl) },
                                        onClick = {
                                            selectedLead = key
                                            leadMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }

                        AccentGradientButton(
                            onClick = {
                                val offsetMs = when (selectedLead) {
                                    "3d" -> 3L * 86_400_000L
                                    "1w" -> 7L * 86_400_000L
                                    "1h" -> 3_600_000L
                                    else -> 86_400_000L
                                }
                                val label = leadOptions.firstOrNull { it.first == selectedLead }?.second ?: "قبل يوم"
                                val trigger = maxOf(System.currentTimeMillis(), targetEpochMs - offsetMs)
                                onAddAlarm(alarmName.trim(), "$label من الامتحان", trigger)
                                alarmName = ""
                                showComposer = false
                                isAlarmsExpanded = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_alarm_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("حفظ المنبه", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            // Collapsed-by-default toggle arrow row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { isAlarmsExpanded = !isAlarmsExpanded }
                    .padding(horizontal = 4.dp)
                    .testTag("alarms_toggle_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.AccessAlarm, contentDescription = null, tint = AuroraCyanLight, modifier = Modifier.size(18.dp))
                    Text("المنبهات المحفوظة", style = MaterialTheme.typography.labelLarge)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AuroraCyan.copy(alpha = 0.18f))
                            .border(1.dp, AuroraCyan.copy(alpha = 0.35f), RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = alarms.size.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = AuroraCyanLight
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (isAlarmsExpanded) "إخفاء المنبهات" else "عرض المنبهات",
                    tint = AuroraCyan,
                    modifier = Modifier.graphicsLayer { rotationZ = arrowRot }
                )
            }

            AnimatedVisibility(visible = isAlarmsExpanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (alarms.isEmpty()) {
                        Text(
                            text = "لا توجد منبهات",
                            style = MaterialTheme.typography.labelSmall,
                            color = AuroraTextMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.04f))
                                .padding(12.dp)
                        )
                    } else {
                        alarms.forEach { alarm ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .border(
                                        1.dp,
                                        if (alarm.enabled) AuroraCyan.copy(alpha = 0.32f) else Color.White.copy(alpha = 0.08f),
                                        RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(alarm.name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(alarm.whenLabel, style = MaterialTheme.typography.labelSmall, color = AuroraCyanLight.copy(alpha = 0.8f))
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    GlassButton(
                                        onClick = { onToggleAlarm(alarm.id, !alarm.enabled) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = if (alarm.enabled) "مفعّل" else "موقوف",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (alarm.enabled) AuroraEmerald else AuroraTextMuted
                                        )
                                    }
                                    IconButton(onClick = { onDeleteAlarm(alarm.id) }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "حذف المنبه", tint = AuroraRose, modifier = Modifier.size(18.dp))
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

@Composable
private fun CountdownBox(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.08f), AuroraCyan.copy(alpha = 0.03f)))
            )
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        AnimatedContent(
            targetState = value,
            transitionSpec = {
                (slideInVertically(tween(260)) { it / 2 } + fadeIn(tween(220))) togetherWith
                    (slideOutVertically(tween(220)) { -it / 2 } + fadeOut(tween(180)))
            },
            label = "countdown_digit_$label"
        ) { target ->
            Text(
                text = target,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp,
                color = AuroraTextPrimary
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = AuroraTextMuted
        )
    }
}

@Composable
private fun HomeBannerCard(
    imageUrl: String?,
    caption: String?
) {
    val zoomTransition = rememberInfiniteTransition(label = "banner_zoom")
    val bannerScale by zoomTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "banner_ken_burns"
    )

    GlassCard(
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_banner_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            if (!imageUrl.isNullOrBlank() && imageUrl.startsWith("https://")) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = caption ?: "إعلان المقرر",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = bannerScale
                            scaleY = bannerScale
                        }
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.aurora_banner_default_1797954104896),
                    contentDescription = caption ?: "بانر المنصة الجامعية",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = bannerScale
                            scaleY = bannerScale
                        }
                )
            }
            if (!caption.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC050811)))
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
