package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.ai.AiTutorViewModel
import com.example.audio.GlassSoundEngine
import com.example.audio.GlassSoundType
import com.example.data.CourseSeedData
import com.example.data.Lecture
import com.example.data.withOverride
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.mutableLongStateOf
import com.example.ui.components.AuroraBackdrop
import com.example.ui.components.BohrOrbitalArt
import com.example.ui.components.DynamicIslandTopBar
import com.example.ui.components.AlphaWhoAmIDialog
import com.example.ui.components.DraggableAlphaBMascotOverlay
import com.example.ui.components.GlassButton
import com.example.ui.components.IslandActionType
import com.example.ui.components.IslandAlertKind
import com.example.ui.components.IslandNotification
import com.example.ui.components.MagneticBottomDock
import com.example.ui.components.MainTab
import com.example.ui.modals.AiTutorDialog
import com.example.ui.modals.VideoPlayerDialog
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.QuizModalDialog
import com.example.ui.screens.QuizzesScreen
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraBg
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraCyanBorder
import com.example.ui.theme.AuroraCyanLight
import com.example.ui.theme.AuroraTextMuted
import com.example.ui.theme.AuroraTextPrimary
import com.example.ui.theme.AuroraViolet
import kotlinx.coroutines.delay

@Composable
fun MainShell(
    studentViewModel: StudentViewModel,
    aiTutorViewModel: AiTutorViewModel,
    chatViewModel: ChatViewModel,
    currentUid: String,
    userDisplayName: String,
    userEmail: String?,
    userPhotoUrl: String?,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current

    val profile by studentViewModel.profile.collectAsStateWithLifecycle()
    val progressList by studentViewModel.progressList.collectAsStateWithLifecycle()
    val notes by studentViewModel.notes.collectAsStateWithLifecycle()
    val alarms by studentViewModel.alarms.collectAsStateWithLifecycle()
    val courseConfig by studentViewModel.courseConfig.collectAsStateWithLifecycle()
    val lectureOverrides by studentViewModel.lectureOverrides.collectAsStateWithLifecycle()
    val customSubjects by studentViewModel.customSubjects.collectAsStateWithLifecycle()
    val customLectures by studentViewModel.customLectures.collectAsStateWithLifecycle()
    val uiSoundEnabled by studentViewModel.uiSoundEnabled.collectAsStateWithLifecycle()
    val localAvatarUri by studentViewModel.localAvatarUri.collectAsStateWithLifecycle()
    val toastMessage by studentViewModel.toastMessage.collectAsStateWithLifecycle()
    val aiState by aiTutorViewModel.uiState.collectAsStateWithLifecycle()

    val groupMessages by chatViewModel.groupMessages.collectAsStateWithLifecycle()
    val myThread by chatViewModel.myThread.collectAsStateWithLifecycle()
    val myDirectMessages by chatViewModel.myDirectMessages.collectAsStateWithLifecycle()
    val isSendingChat by chatViewModel.isSending.collectAsStateWithLifecycle()
    val chatToast by chatViewModel.toastMessage.collectAsStateWithLifecycle()

    var activeTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var chatInitialSubTab by rememberSaveable { mutableStateOf(0) }
    var selectedYearId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedSubjectId by rememberSaveable { mutableStateOf<String?>(null) }

    var activeVideoLecture by remember { mutableStateOf<Lecture?>(null) }
    var activeQuizLecture by remember { mutableStateOf<Lecture?>(null) }
    var showAiTutor by remember { mutableStateOf(false) }
    var showAlphaWhoAmI by remember { mutableStateOf(false) }

    // Dynamic Island state
    var islandExpanded by remember { mutableStateOf(false) }
    var activeIslandNotification by remember { mutableStateOf<IslandNotification?>(null) }
    var islandSeq by remember { mutableLongStateOf(0L) }
    var lastSeenAnnouncement by rememberSaveable { mutableStateOf<String?>(null) }
    var lastGroupMsgId by remember { mutableStateOf<String?>(null) }
    var lastDirectReplyId by remember { mutableStateOf<String?>(null) }

    val postIslandNotification: (String, String, IslandAlertKind, Long, IslandActionType) -> Unit =
        { title, msg, kind, durationMs, action ->
            islandSeq += 1L
            activeIslandNotification = IslandNotification(
                id = islandSeq,
                title = title,
                message = msg,
                kind = kind,
                durationMs = durationMs,
                actionType = action
            )
        }

    val scrollState = rememberScrollState()

    // Pick & persist one random Alpha B welcome message wording per fresh app install
    LaunchedEffect(Unit) {
        aiTutorViewModel.ensureInstallWelcome(context)
    }

    // Load & sync daily 50-question Alpha B quota per authenticated user
    LaunchedEffect(currentUid) {
        aiTutorViewModel.ensureDailyQuota(context, currentUid)
    }

    // Scroll back to top on tab / drill-down change
    LaunchedEffect(activeTab, selectedYearId, selectedSubjectId) {
        scrollState.scrollTo(0)
        islandExpanded = false
    }

    // Auto-collapse Dynamic Island notification back to compact pill
    LaunchedEffect(activeIslandNotification?.id) {
        val current = activeIslandNotification ?: return@LaunchedEffect
        delay(current.durationMs)
        if (activeIslandNotification?.id == current.id) {
            activeIslandNotification = null
        }
    }

    // Expand Dynamic Island whenever a new admin announcement arrives via Firestore
    val currentAnnouncement = courseConfig?.bannerCaption?.trim()?.takeIf { it.isNotEmpty() }
    LaunchedEffect(currentAnnouncement) {
        if (currentAnnouncement != null && currentAnnouncement != lastSeenAnnouncement) {
            lastSeenAnnouncement = currentAnnouncement
            GlassSoundEngine.play(GlassSoundType.ALARM)
            postIslandNotification(
                "خبر جديد من الإدارة",
                currentAnnouncement,
                IslandAlertKind.NEWS,
                5200L,
                IslandActionType.OPEN_NEWS_EXPAND
            )
        }
    }

    // Route student & chat toasts directly into the Dynamic Island
    LaunchedEffect(toastMessage, chatToast) {
        val incoming = toastMessage?.takeIf { it.isNotBlank() }
        val incomingChat = chatToast?.takeIf { it.isNotBlank() }
        val text = incoming ?: incomingChat ?: return@LaunchedEffect
        val (title, kind) = when {
            text.contains("خطأ") || text.contains("تعذر") -> "تنبيه" to IslandAlertKind.ERROR
            text.contains("أحسنت") || text.contains("تم ") -> "تم بنجاح" to IslandAlertKind.SUCCESS
            text.contains("منبه") || text.contains("تذكير") -> "تذكير" to IslandAlertKind.WARNING
            else -> "إشعار" to IslandAlertKind.INFO
        }
        postIslandNotification(title, text, kind, 3400L, IslandActionType.NONE)
        if (incoming != null) studentViewModel.clearToast() else chatViewModel.clearToast()
    }

    // Expand Dynamic Island on incoming group chat messages when not viewing chat
    val latestGroupMsg = groupMessages.lastOrNull()
    LaunchedEffect(latestGroupMsg?.id) {
        val msg = latestGroupMsg ?: return@LaunchedEffect
        if (lastGroupMsgId == null) {
            lastGroupMsgId = msg.id
            return@LaunchedEffect
        }
        if (msg.id != lastGroupMsgId) {
            lastGroupMsgId = msg.id
            if (msg.senderId != currentUid && activeTab != MainTab.CHAT) {
                GlassSoundEngine.play(GlassSoundType.CLICK)
                val title = if (msg.isTeacher) "إعلان الأستاذ" else "رسالة من ${msg.senderName}"
                val kind = if (msg.isTeacher) IslandAlertKind.NEWS else IslandAlertKind.MESSAGE
                postIslandNotification(title, msg.text, kind, 4400L, IslandActionType.OPEN_GROUP_CHAT)
            }
        }
    }

    // Expand Dynamic Island on incoming private reply from teacher when not viewing chat
    val latestDirectMsg = myDirectMessages.lastOrNull()
    LaunchedEffect(latestDirectMsg?.id) {
        val msg = latestDirectMsg ?: return@LaunchedEffect
        if (lastDirectReplyId == null) {
            lastDirectReplyId = msg.id
            return@LaunchedEffect
        }
        if (msg.id != lastDirectReplyId) {
            lastDirectReplyId = msg.id
            if (msg.isTeacher && activeTab != MainTab.CHAT) {
                GlassSoundEngine.play(GlassSoundType.ALARM)
                postIslandNotification(
                    "رد خاص من الأستاذ",
                    msg.text,
                    IslandAlertKind.NEWS,
                    4800L,
                    IslandActionType.OPEN_TEACHER_CHAT
                )
            }
        }
    }

    // Back button handling for expanded island, drill-down & secondary tabs
    BackHandler(
        enabled = islandExpanded || selectedSubjectId != null || selectedYearId != null || activeTab != MainTab.HOME
    ) {
        when {
            islandExpanded -> islandExpanded = false
            selectedSubjectId != null -> selectedSubjectId = null
            selectedYearId != null -> selectedYearId = null
            activeTab != MainTab.HOME -> activeTab = MainTab.HOME
        }
    }

    val effectiveName = profile?.displayName?.takeIf { it.isNotBlank() } ?: userDisplayName
    val effectivePhoto = localAvatarUri ?: profile?.avatarUrl ?: userPhotoUrl
    val hasOpenModal = showAiTutor || showAlphaWhoAmI || activeVideoLecture != null || activeQuizLecture != null
    val backgroundBlur by animateDpAsState(
        targetValue = if (hasOpenModal) 18.dp else if (islandExpanded) 10.dp else 0.dp,
        animationSpec = tween(220),
        label = "modal_backdrop_blur"
    )

    AuroraBackdrop {
        // Main scrollable content (leaves room for the floating Dynamic Island top bar)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (backgroundBlur > 0.dp) Modifier.blur(backgroundBlur) else Modifier)
                .statusBarsPadding()
        ) {
            if (activeTab != MainTab.CHAT) {
                Spacer(modifier = Modifier.height(64.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        (fadeIn(tween(240)) + slideInVertically(tween(250)) { it / 28 } + scaleIn(tween(250), initialScale = 0.985f)) togetherWith
                            (fadeOut(tween(150)) + slideOutVertically(tween(170)) { -it / 32 } + scaleOut(tween(170), targetScale = 0.99f))
                    },
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                    label = "main_tab_transition"
                ) { tab ->
                    if (tab == MainTab.CHAT) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            ChatScreen(
                                currentUid = currentUid,
                                currentUserName = effectiveName,
                                currentUserAvatarUrl = effectivePhoto,
                                groupMessages = groupMessages,
                                directMessages = myDirectMessages,
                                hasUnreadTeacherReply = myThread?.hasUnreadForStudent == true,
                                isSending = isSendingChat,
                                onSendGroupMessage = { text ->
                                    chatViewModel.sendGroupMessage(effectiveName, profile?.avatarUrl ?: userPhotoUrl, text)
                                },
                                onDeleteGroupMessage = { id -> chatViewModel.deleteGroupMessage(id) },
                                onSendDirectMessage = { text ->
                                    chatViewModel.sendStudentDirectMessage(effectiveName, profile?.avatarUrl ?: userPhotoUrl, text)
                                },
                                onDeleteDirectMessage = { id -> chatViewModel.deleteDirectMessage(currentUid, id) },
                                onMarkDirectRead = { chatViewModel.markMyThreadRead() },
                                onBack = { activeTab = MainTab.HOME },
                                onOpenAiTutor = {
                                    aiTutorViewModel.setLectureContext("")
                                    showAiTutor = true
                                },
                                initialSubTab = chatInitialSubTab,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .navigationBarsPadding()
                                    .imePadding()
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 620.dp)
                                    .verticalScroll(scrollState)
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .navigationBarsPadding()
                                    .padding(bottom = 104.dp)
                            ) {
                                when (tab) {
                                    MainTab.HOME -> HomeScreen(
                                        courseConfig = courseConfig,
                                        lectureOverrides = lectureOverrides,
                                        customSubjects = customSubjects,
                                        customLectures = customLectures,
                                        alarms = alarms,
                                        progressList = progressList,
                                        currentUid = currentUid,
                                        selectedYearId = selectedYearId,
                                        selectedSubjectId = selectedSubjectId,
                                        onSelectYear = { yearId ->
                                            selectedYearId = yearId
                                            selectedSubjectId = null
                                        },
                                        onSelectSubject = { subjectId ->
                                            selectedSubjectId = subjectId
                                        },
                                        onOpenLecture = { lecture -> activeVideoLecture = lecture },
                                        onOpenQuiz = { lecture -> activeQuizLecture = lecture },
                                        observeLectureComments = { lecId ->
                                            studentViewModel.observeLectureComments(lecId)
                                        },
                                        onAddLectureComment = { lecId, text ->
                                            studentViewModel.addLectureComment(
                                                lectureId = lecId,
                                                authorName = effectiveName,
                                                authorAvatarUrl = profile?.avatarUrl ?: userPhotoUrl,
                                                text = text
                                            )
                                        },
                                        onDeleteLectureComment = { lecId, commentId ->
                                            studentViewModel.deleteLectureComment(lecId, commentId)
                                        },
                                        onAddAlarm = { name, whenLabel, epochMs ->
                                            studentViewModel.addAlarm(name, whenLabel, epochMs)
                                        },
                                        onToggleAlarm = { id, enabled ->
                                            studentViewModel.toggleAlarm(id, enabled)
                                        },
                                        onDeleteAlarm = { id ->
                                            studentViewModel.deleteAlarm(id)
                                        },
                                        onShowToast = { msg -> studentViewModel.showToast(msg) }
                                    )

                                    MainTab.QUIZZES -> QuizzesScreen(
                                        progressList = progressList,
                                        onStartQuiz = { lecture -> activeQuizLecture = lecture }
                                    )

                                    MainTab.NOTES -> NotesScreen(
                                        notes = notes,
                                        onAddNote = { title, body -> studentViewModel.addNote(title, body) },
                                        onDeleteNote = { id -> studentViewModel.deleteNote(id) }
                                    )

                                    MainTab.ACCOUNT -> AccountScreen(
                                        displayName = effectiveName,
                                        email = userEmail,
                                        remotePhotoUrl = profile?.avatarUrl ?: userPhotoUrl,
                                        localAvatarUri = localAvatarUri,
                                        progressList = progressList,
                                        onPickAvatarUri = { uri -> studentViewModel.setLocalAvatarUri(uri) },
                                        onSignOut = onSignOut
                                    )

                                    MainTab.CHAT -> Unit
                                }
                            }
                        }
                    }
                }
            }
        }

        // Backgroundless, freely draggable Alpha B + waving mini robot + slide-out "من أنا" banner
        AnimatedVisibility(
            visible = activeTab != MainTab.CHAT,
            enter = fadeIn(tween(240)),
            exit = fadeOut(tween(180)),
            modifier = Modifier
                .fillMaxSize()
                .then(if (backgroundBlur > 0.dp) Modifier.blur(backgroundBlur) else Modifier)
        ) {
            DraggableAlphaBMascotOverlay(
                remainingFraction = aiState.quotaRemainingFraction,
                onOpenAiTutor = {
                    aiTutorViewModel.setLectureContext("")
                    showAiTutor = true
                },
                onOpenWhoAmI = { showAlphaWhoAmI = true }
            )
        }

        // Floating Magnetic Bottom Dock (hidden inside full-screen Chat)
        AnimatedVisibility(
            visible = activeTab != MainTab.CHAT,
            enter = fadeIn(tween(200)) + slideInVertically(tween(220)) { it / 2 },
            exit = fadeOut(tween(150)) + slideOutVertically(tween(180)) { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .then(if (backgroundBlur > 0.dp) Modifier.blur(backgroundBlur) else Modifier)
        ) {
            MagneticBottomDock(
                selectedTab = activeTab,
                showChatBadge = myThread?.hasUnreadForStudent == true,
                onSelectTab = { tab ->
                    if (tab == MainTab.HOME && activeTab == MainTab.HOME) {
                        selectedSubjectId = null
                        selectedYearId = null
                    }
                    activeTab = tab
                }
            )
        }

        // Click-away dimming layer when Dynamic Island is expanded
        AnimatedVisibility(
            visible = islandExpanded,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(160))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x5A02050D))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { islandExpanded = false }
            )
        }

        // Floating Dynamic Island Top Bar (live news ticker + academic progress + study shortcuts)
        val completedLecturesCount = progressList.count { it.completed }
        val scoredQuizzes = progressList.map { it.bestScore }.filter { it > 0 }
        val avgQuizScorePct = if (scoredQuizzes.isNotEmpty()) scoredQuizzes.average().toInt() else null
        val activeAlarmsCount = alarms.count { it.enabled }

        AnimatedVisibility(
            visible = activeTab != MainTab.CHAT,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(150)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .then(if (hasOpenModal) Modifier.blur(18.dp) else Modifier)
        ) {
            DynamicIslandTopBar(
                announcement = currentAnnouncement,
                activeNotification = activeIslandNotification,
                isExpanded = islandExpanded,
                showUnreadBadge = myThread?.hasUnreadForStudent == true,
                completedLecturesCount = completedLecturesCount,
                avgQuizScorePct = avgQuizScorePct,
                activeAlarmsCount = activeAlarmsCount,
                uiSoundEnabled = uiSoundEnabled,
                onToggleExpanded = { expand ->
                    if (expand) activeIslandNotification = null
                    islandExpanded = expand
                },
                onNotificationClick = { notif ->
                    activeIslandNotification = null
                    when (notif.actionType) {
                        IslandActionType.OPEN_GROUP_CHAT -> {
                            chatInitialSubTab = 0
                            activeTab = MainTab.CHAT
                        }
                        IslandActionType.OPEN_TEACHER_CHAT -> {
                            chatInitialSubTab = 1
                            activeTab = MainTab.CHAT
                        }
                        IslandActionType.OPEN_NEWS_EXPAND -> {
                            islandExpanded = true
                        }
                        IslandActionType.NONE -> Unit
                    }
                },
                onOpenQuizzes = { activeTab = MainTab.QUIZZES },
                onOpenNotes = { activeTab = MainTab.NOTES },
                onOpenTeacherChat = {
                    chatInitialSubTab = 1
                    activeTab = MainTab.CHAT
                },
                onOpenGroupChat = {
                    chatInitialSubTab = 0
                    activeTab = MainTab.CHAT
                },
                onToggleSound = { studentViewModel.toggleUiSound() },
                aiQuotaRemainingFraction = aiState.quotaRemainingFraction
            )
        }

        // Modals
        activeVideoLecture?.let { lecture ->
            val overrideMap = remember(lectureOverrides) { lectureOverrides.associateBy { it.lectureId } }
            val completedIdSet = remember(progressList) {
                progressList.filter { it.completed }.map { it.lectureId }.toSet()
            }
            val sameSubjectLectures = remember(lecture.subjectId, customLectures, overrideMap) {
                (CourseSeedData.lectures + customLectures.map { it.toLecture() })
                    .filter { it.subjectId == lecture.subjectId }
                    .sortedBy { it.order }
                    .map { it.withOverride(overrideMap[it.id]) }
            }
            val isCompleted = lecture.id in completedIdSet
            VideoPlayerDialog(
                lecture = lecture,
                otherLectures = sameSubjectLectures,
                completedIds = completedIdSet,
                currentUid = currentUid,
                isCompleted = isCompleted,
                observeComments = { lecId -> studentViewModel.observeLectureComments(lecId) },
                onAddComment = { lecId, text ->
                    studentViewModel.addLectureComment(
                        lectureId = lecId,
                        authorName = effectiveName,
                        authorAvatarUrl = profile?.avatarUrl ?: userPhotoUrl,
                        text = text
                    )
                },
                onDeleteComment = { lecId, commentId ->
                    studentViewModel.deleteLectureComment(lecId, commentId)
                },
                onMarkComplete = {
                    studentViewModel.markLectureComplete(lecture.id)
                },
                onOpenQuiz = {
                    activeVideoLecture = null
                    activeQuizLecture = lecture
                },
                onAskGemini = { title ->
                    activeVideoLecture = null
                    aiTutorViewModel.setLectureContext(title)
                    showAiTutor = true
                },
                onSelectLecture = { next ->
                    activeVideoLecture = next
                },
                onDismiss = { activeVideoLecture = null }
            )
        }

        activeQuizLecture?.let { lecture ->
            QuizModalDialog(
                lecture = lecture,
                onDismiss = { activeQuizLecture = null },
                onFinishScore = { scorePct ->
                    studentViewModel.saveQuizScore(lecture.id, scorePct)
                }
            )
        }

        if (showAlphaWhoAmI) {
            AlphaWhoAmIDialog(
                onStartChat = {
                    showAlphaWhoAmI = false
                    aiTutorViewModel.setLectureContext("")
                    showAiTutor = true
                },
                onDismiss = { showAlphaWhoAmI = false }
            )
        }

        if (showAiTutor) {
            AiTutorDialog(
                uiState = aiState,
                onSendQuestion = { q, imageUri ->
                    aiTutorViewModel.sendQuestion(q, imageUri, context)
                },
                onInputError = { err -> aiTutorViewModel.reportInputError(err) },
                onClearError = { aiTutorViewModel.clearError() },
                onClearChat = { aiTutorViewModel.clearChat() },
                onDismiss = { showAiTutor = false }
            )
        }
    }
}

