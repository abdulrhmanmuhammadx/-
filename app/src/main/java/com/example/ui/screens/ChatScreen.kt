package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.GlassSoundEngine
import com.example.audio.GlassSoundType
import com.example.data.CourseSeedData
import com.example.data.DirectMessage
import com.example.data.GroupMessage
import com.example.ui.components.AnimatedModalEntry
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassModalCard
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraCyanLight
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.AuroraViolet
import java.text.SimpleDateFormat
import java.util.Locale

// Restful, eye-comfortable calm slate-obsidian palette
private val ChatCanvasTop = Color(0xFF0E1420)
private val ChatCanvasBottom = Color(0xFF0A0F18)
private val ChatSurfaceSoft = Color(0xFF161E2D)
private val ChatOwnPill = Color(0xFF1B2538)
private val ChatTextBody = Color(0xFFDCE4EF)
private val ChatTextMuted = Color(0xFF94A3B8)
private val ChatAccentIce = Color(0xFF93BDD4)
private val ChatAccentLavender = Color(0xFFB4A8D8)
private val ChatDivider = Color(0x16FFFFFF)
private val ChatGlassRim = Color(0x28FFFFFF)
private val ChatGlassFill = Color(0x99121B2B)
private val ChatGlassActive = Color(0xCC22314A)

@Composable
fun ChatScreen(
    currentUid: String,
    currentUserName: String,
    currentUserAvatarUrl: String?,
    groupMessages: List<GroupMessage>,
    directMessages: List<DirectMessage>,
    hasUnreadTeacherReply: Boolean,
    isSending: Boolean,
    onSendGroupMessage: (String) -> Unit,
    onDeleteGroupMessage: (String) -> Unit,
    onSendDirectMessage: (String) -> Unit,
    onDeleteDirectMessage: (String) -> Unit,
    onMarkDirectRead: () -> Unit,
    onBack: (() -> Unit)? = null,
    onOpenAiTutor: (() -> Unit)? = null,
    initialSubTab: Int = 0,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by rememberSaveable { mutableIntStateOf(initialSubTab) }
    var draft by remember { mutableStateOf("") }
    var showRulesDialog by remember { mutableStateOf(initialSubTab == 0) }
    var hasShownGroupRulesThisVisit by remember { mutableStateOf(initialSubTab == 0) }
    val groupListState = rememberLazyListState()
    val directListState = rememberLazyListState()
    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    LaunchedEffect(selectedSubTab, hasUnreadTeacherReply) {
        if (selectedSubTab == 1 && hasUnreadTeacherReply) {
            onMarkDirectRead()
        }
        if (selectedSubTab == 0 && !hasShownGroupRulesThisVisit) {
            hasShownGroupRulesThisVisit = true
            showRulesDialog = true
        }
    }

    LaunchedEffect(groupMessages.size, selectedSubTab) {
        if (selectedSubTab == 0 && groupMessages.isNotEmpty()) {
            runCatching { groupListState.animateScrollToItem(groupMessages.lastIndex) }
        }
    }

    LaunchedEffect(directMessages.size, selectedSubTab) {
        if (selectedSubTab == 1 && directMessages.isNotEmpty()) {
            runCatching { directListState.animateScrollToItem(directMessages.lastIndex) }
        }
    }

    val submit: () -> Unit = {
        val text = draft.trim()
        if (text.isNotEmpty() && !isSending) {
            GlassSoundEngine.play(GlassSoundType.CLICK)
            if (selectedSubTab == 0) onSendGroupMessage(text) else onSendDirectMessage(text)
            draft = ""
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ChatCanvasTop, ChatCanvasBottom)))
    ) {
        // Full-screen extra-large teacher calligraphy watermark centered behind the entire chat
        Image(
            painter = painterResource(id = R.drawable.brand_logo_calligraphy),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = 0.13f
                    scaleX = 1.24f
                    scaleY = 1.24f
                }
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Luxury frosted glass top bar keeping Group Chat and Ask Teacher side-by-side at top of screen
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xD80A101C),
                                Color(0xA80C1320)
                            )
                        )
                    )
                    .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onBack != null) {
                        IconButton(
                            onClick = {
                                GlassSoundEngine.play(GlassSoundType.CLICK)
                                onBack()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ChatGlassFill)
                                .border(0.8.dp, ChatGlassRim, CircleShape)
                                .testTag("chat_fullscreen_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "العودة",
                                tint = ChatTextBody,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(ChatGlassFill)
                            .border(
                                width = 0.9.dp,
                                brush = Brush.verticalGradient(
                                    listOf(Color(0x36FFFFFF), Color(0x12FFFFFF))
                                ),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ChatSubTabButton(
                            label = "المحادثة الجماعية",
                            icon = Icons.Rounded.Forum,
                            selected = selectedSubTab == 0,
                            showBadge = false,
                            onClick = {
                                GlassSoundEngine.play(GlassSoundType.CLICK)
                                selectedSubTab = 0
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_tab_group")
                        )
                        ChatSubTabButton(
                            label = "راسل الأستاذ",
                            icon = Icons.Rounded.SupportAgent,
                            selected = selectedSubTab == 1,
                            showBadge = hasUnreadTeacherReply && selectedSubTab != 1,
                            onClick = {
                                GlassSoundEngine.play(GlassSoundType.CLICK)
                                selectedSubTab = 1
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_tab_teacher")
                        )
                    }
                }

                // Minimal status strip right beneath the top segmented toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                if (selectedSubTab == 0) AuroraEmerald.copy(alpha = 0.85f) else AuroraAmber.copy(alpha = 0.88f)
                            )
                    )
                    Icon(
                        imageVector = if (selectedSubTab == 0) Icons.Rounded.Forum else Icons.Rounded.School,
                        contentDescription = null,
                        tint = if (selectedSubTab == 0) ChatAccentIce else AuroraAmber.copy(alpha = 0.88f),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (selectedSubTab == 0) {
                            "للدراسة والمواد فقط"
                        } else {
                            "محادثة خاصة مع ${CourseSeedData.TEACHER_NAME}"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = ChatTextBody.copy(alpha = 0.90f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (selectedSubTab == 0) {
                        IconButton(
                            onClick = {
                                GlassSoundEngine.play(GlassSoundType.CLICK)
                                showRulesDialog = true
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_rules_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Gavel,
                                contentDescription = "تعليمات المحادثة الجماعية",
                                tint = AuroraAmber,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = if (selectedSubTab == 0) "${groupMessages.size}" else "${directMessages.size}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = ChatTextMuted
                    )
                }
            }

            HorizontalDivider(
                color = ChatDivider,
                thickness = 0.75.dp
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {

                AnimatedContent(
                    targetState = selectedSubTab,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInVertically(tween(240)) { it / 22 }) togetherWith
                            (fadeOut(tween(150)) + slideOutVertically(tween(180)) { -it / 26 })
                    },
                    modifier = Modifier.fillMaxSize(),
                    label = "chat_subtab_transition"
                ) { tab ->
                    if (tab == 0) {
                        if (groupMessages.isEmpty()) {
                            EmptyChatNotice(
                                title = "لا توجد رسائل بعد",
                                subtitle = "ابدأ النقاش واسأل زملاءك أو الأستاذ أي سؤال دراسي!",
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            LazyColumn(
                                state = groupListState,
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                items(groupMessages, key = { it.id }) { msg ->
                                    val timeText = msg.createdAt?.toDate()?.let { timeFmt.format(it) }.orEmpty()
                                    Box(modifier = Modifier.animateItem()) {
                                        ChatMessageBubble(
                                            senderName = msg.senderName,
                                            avatarUrl = msg.senderAvatarUrl,
                                            text = msg.text,
                                            timeLabel = timeText,
                                            isMine = msg.senderId == currentUid,
                                            isTeacher = msg.isTeacher,
                                            canDelete = msg.senderId == currentUid,
                                            onDelete = { onDeleteGroupMessage(msg.id) }
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        if (directMessages.isEmpty()) {
                            EmptyChatNotice(
                                title = "محادثتك الخاصة مع الأستاذ",
                                subtitle = "أرسل سؤالك هنا بشكل خاص وسيصلك رد ${CourseSeedData.TEACHER_NAME} مباشرةً في هذه النافذة.",
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            LazyColumn(
                                state = directListState,
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                items(directMessages, key = { it.id }) { msg ->
                                    val timeText = msg.createdAt?.toDate()?.let { timeFmt.format(it) }.orEmpty()
                                    Box(modifier = Modifier.animateItem()) {
                                        ChatMessageBubble(
                                            senderName = if (msg.isTeacher) CourseSeedData.TEACHER_NAME else currentUserName,
                                            avatarUrl = if (msg.isTeacher) null else currentUserAvatarUrl,
                                            text = msg.text,
                                            timeLabel = timeText,
                                            isMine = msg.senderId == currentUid,
                                            isTeacher = msg.isTeacher,
                                            canDelete = msg.senderId == currentUid,
                                            onDelete = { onDeleteDirectMessage(msg.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // Frosted floating composer dock edge-to-edge at bottom of full-screen chat
            ChatComposerRow(
                value = draft,
                onValueChange = { draft = it },
                placeholder = if (selectedSubTab == 0) "اكتب سؤالك الدراسي للمجموعة..." else "اكتب سؤالك الخاص للأستاذ...",
                isSending = isSending,
                onSend = submit,
                inputTag = "chat_message_input",
                sendTag = "chat_send_button",
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            )
        }

        if (showRulesDialog) {
            GroupChatRulesDialog(
                onAcknowledge = {
                    GlassSoundEngine.play(GlassSoundType.CLICK)
                    showRulesDialog = false
                },
                onAskTeacher = {
                    GlassSoundEngine.play(GlassSoundType.CLICK)
                    showRulesDialog = false
                    selectedSubTab = 1
                },
                onOpenAiTutor = onOpenAiTutor?.let { openAi ->
                    {
                        GlassSoundEngine.play(GlassSoundType.CLICK)
                        showRulesDialog = false
                        openAi()
                    }
                }
            )
        }
    }
}

@Composable
private fun GroupChatRulesDialog(
    onAcknowledge: () -> Unit,
    onAskTeacher: () -> Unit,
    onOpenAiTutor: (() -> Unit)? = null
) {
    Dialog(
        onDismissRequest = onAcknowledge,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xD903060E))
                .padding(horizontal = 18.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedModalEntry(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
            ) {
                GlassModalCard(
                    shape = RoundedCornerShape(28.dp),
                    borderColor = AuroraRose.copy(alpha = 0.55f),
                    contentPadding = PaddingValues(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .testTag("group_chat_rules_dialog")
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(AuroraRose.copy(alpha = 0.16f))
                                .border(1.2.dp, AuroraRose.copy(alpha = 0.65f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = "تنبيه مهم",
                                tint = AuroraRose,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Text(
                            text = "تنبيه مهم قبل الدخول إلى المحادثة الجماعية",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 24.sp
                            ),
                            color = ChatTextBody,
                            textAlign = TextAlign.Center
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0x99121B2B))
                                .border(0.9.dp, AuroraRose.copy(alpha = 0.32f), RoundedCornerShape(18.dp))
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                        ) {
                            Text(
                                text = "تُخصَّص هذه المحادثة الجماعية حصراً للأمور الدراسية ومناقشة المواد فقط، ويُمنع منعاً باتاً كتابة أي رسالة لا تخص الدراسة أو المواد، أو التطرّق إلى القضايا العامة أو الدينية أو الطائفية، أو مناقشة أي فكرة خارج نطاق الدراسة، أو التكلّم عن أي مدرّس أو دكتور، أو القيام بأي تصرّف غير لائق أو استخدام عبارات نابية أو مسيئة.\n\nتُطبَّق العقوبات بحزم عند المخالفة: في المخالفات الجسيمة يتم حظر الجهاز بالكامل ومنع الدخول إلى التطبيق نهائياً حتى من أي حساب آخر، أمّا المخالفات البسيطة فيترتّب عليها الحظر من المحادثة الجماعية لفترة محدّدة.\n\nوالأولى دائماً توجيه سؤالك أولاً إلى المساعد الذكي «ألفا بي» أو إلى الأستاذ مباشرةً.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 14.sp,
                                    lineHeight = 23.sp
                                ),
                                color = ChatTextBody,
                                textAlign = TextAlign.Start
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (onOpenAiTutor != null) {
                                GlassButton(
                                    onClick = onOpenAiTutor,
                                    borderColor = AuroraViolet.copy(alpha = 0.55f),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("rules_ask_alpha_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = "اسأل ألفا بي",
                                        tint = AuroraViolet,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "اسأل ألفا بي",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChatTextBody,
                                        maxLines = 1
                                    )
                                }
                            }

                            GlassButton(
                                onClick = onAskTeacher,
                                borderColor = AuroraAmber.copy(alpha = 0.55f),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("rules_ask_teacher_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SupportAgent,
                                    contentDescription = "راسل الأستاذ",
                                    tint = AuroraAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "راسل الأستاذ",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AuroraAmber,
                                    maxLines = 1
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(AuroraCyan, AuroraCyanLight)
                                    )
                                )
                                .clickable(onClick = onAcknowledge)
                                .padding(vertical = 13.dp)
                                .testTag("group_rules_accept_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF06101D),
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = "قرأت التنبيه وأوافق على الالتزام",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color(0xFF06101D)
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
internal fun ChatSubTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    showBadge: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 460f),
        label = "chat_subtab_scale"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) ChatTextBody else ChatTextMuted,
        animationSpec = tween(220),
        label = "chat_subtab_color"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) ChatGlassActive else Color.Transparent,
        animationSpec = tween(220),
        label = "chat_subtab_bg"
    )
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .then(
                if (selected) {
                    Modifier.border(
                        width = 0.8.dp,
                        color = ChatGlassRim,
                        shape = RoundedCornerShape(16.dp)
                    )
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(color = ChatAccentIce),
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (showBadge) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(AuroraRose)
            )
        }
    }
}

@Composable
internal fun EmptyChatNotice(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(top = 34.dp, start = 24.dp, end = 24.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = ChatTextBody.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ChatTextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Calm borderless message entry:
 * - No outer box border or glaring specular rims.
 * - Own messages sit in a soft muted slate pill; others & teacher messages flow cleanly on the canvas.
 */
@Composable
internal fun ChatMessageBubble(
    senderName: String,
    avatarUrl: String?,
    text: String,
    timeLabel: String,
    isMine: Boolean,
    isTeacher: Boolean,
    canDelete: Boolean,
    onDelete: () -> Unit
) {
    val entranceProgress = remember(senderName, timeLabel, text) { Animatable(0f) }
    LaunchedEffect(Unit) {
        entranceProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.84f, stiffness = 360f)
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = entranceProgress.value.coerceIn(0f, 1f)
                translationY = (1f - entranceProgress.value) * 14f
            },
        horizontalArrangement = if (isMine) Arrangement.Start else Arrangement.End,
        verticalAlignment = Alignment.Top
    ) {
        if (!isMine) {
            Box(
                modifier = Modifier
                    .padding(end = 8.dp, top = 2.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (isTeacher) AuroraAmber.copy(alpha = 0.14f) else ChatSurfaceSoft),
                contentAlignment = Alignment.Center
            ) {
                if (!avatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = senderName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = if (isTeacher) Icons.Rounded.School else Icons.Rounded.Person,
                        contentDescription = senderName,
                        tint = if (isTeacher) AuroraAmber.copy(alpha = 0.9f) else ChatAccentIce,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        Column(
            modifier = if (isMine) {
                Modifier
                    .widthIn(max = 290.dp)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 6.dp, bottomEnd = 18.dp))
                    .background(ChatOwnPill.copy(alpha = 0.86f))
                    .padding(start = 13.dp, end = 13.dp, top = 9.dp, bottom = if (canDelete) 2.dp else 9.dp)
            } else {
                Modifier
                    .widthIn(max = 295.dp)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            },
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = senderName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (isTeacher) AuroraAmber.copy(alpha = 0.92f) else ChatAccentIce,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isTeacher) {
                    Text(
                        text = "الأستاذ",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = AuroraAmber,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AuroraAmber.copy(alpha = 0.14f))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isTeacher && !isMine) {
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height(22.dp)
                            .clip(RoundedCornerShape(50))
                            .background(AuroraAmber.copy(alpha = 0.55f))
                    )
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 23.sp
                    ),
                    color = ChatTextBody
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = ChatTextMuted.copy(alpha = 0.72f)
                )
                if (canDelete) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "حذف الرسالة",
                            tint = AuroraRose.copy(alpha = 0.72f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ChatComposerRow(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isSending: Boolean,
    onSend: () -> Unit,
    inputTag: String,
    sendTag: String,
    modifier: Modifier = Modifier
) {
    val canSend = value.isNotBlank() && !isSending
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xC8141E30), Color(0xE00C1322))
                )
            )
            .border(
                width = 0.9.dp,
                brush = Brush.verticalGradient(
                    listOf(Color(0x32FFFFFF), Color(0x12FFFFFF))
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    color = ChatTextMuted.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            singleLine = true,
            enabled = !isSending,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSend() }),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                disabledBorderColor = Color.Transparent,
                focusedTextColor = ChatTextBody,
                unfocusedTextColor = ChatTextBody,
                cursorColor = ChatAccentIce,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent
            ),
            modifier = Modifier
                .weight(1f)
                .testTag(inputTag)
        )

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(
                    if (canSend) {
                        Brush.linearGradient(
                            listOf(ChatAccentIce.copy(alpha = 0.85f), ChatAccentLavender.copy(alpha = 0.80f))
                        )
                    } else {
                        Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.04f))
                        )
                    }
                )
                .clickable(enabled = canSend, onClick = onSend)
                .testTag(sendTag),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Send,
                contentDescription = "إرسال",
                tint = if (canSend) Color(0xFF0A111D) else ChatTextMuted.copy(alpha = 0.45f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
