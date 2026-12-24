package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.GlassSoundEngine
import com.example.audio.GlassSoundType
import com.example.data.CourseSeedData
import com.example.data.Lecture
import com.example.data.LectureComment
import com.example.media.EncryptedVideoVault
import com.example.ui.theme.AuroraAmber
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraCyanLight
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.AuroraTextMuted
import com.example.ui.theme.AuroraTextPrimary
import com.example.ui.theme.AuroraViolet
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun YouTubeLectureThumbnail(
    lecture: Lecture,
    isCompleted: Boolean,
    isLocked: Boolean,
    isSeqLocked: Boolean,
    quizScore: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val downloadedQuality = remember(lecture.id) {
        EncryptedVideoVault.findDownloadedQuality(context, lecture.id)
    }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val posterPalette = remember(lecture.order) {
        when (lecture.order % 4) {
            1 -> listOf(Color(0xFF0A1428), Color(0xFF102A4A), Color(0xFF0D2036))
            2 -> listOf(Color(0xFF110F29), Color(0xFF211A4C), Color(0xFF0C1830))
            3 -> listOf(Color(0xFF091B26), Color(0xFF0D3342), Color(0xFF0A1526))
            else -> listOf(Color(0xFF121024), Color(0xFF1A254B), Color(0xFF0B1424))
        }
    }
    val accent = remember(lecture.order) {
        when (lecture.order % 4) {
            1 -> AuroraCyan
            2 -> AuroraViolet
            3 -> AuroraTeal
            else -> AuroraIndigo
        }
    }
    val statusColor = when {
        isCompleted -> AuroraEmerald
        isLocked -> Color(0xFF94A3B8)
        else -> AuroraCyanLight
    }
    val statusLabel = when {
        isCompleted -> "مكتملة ✓"
        lecture.lockedByAdmin -> "مقفلة من الإدارة"
        isSeqLocked -> "أكمل السابقة أولاً"
        else -> "متاحة للمشاهدة"
    }

    val progressFraction = when {
        isCompleted -> 1f
        quizScore > 0 -> (quizScore / 100f).coerceIn(0.1f, 0.95f)
        else -> 0f
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
            .background(Brush.linearGradient(posterPalette))
            .graphicsLayer {
                alpha = if (isLocked) 0.78f else 1f
                scaleX = if (pressed) 0.99f else 1f
                scaleY = if (pressed) 0.99f else 1f
            }
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(color = accent),
                onClick = onClick
            )
    ) {
        if (lecture.thumbnailUrl.isNotBlank()) {
            AsyncImage(
                model = lecture.thumbnailUrl,
                contentDescription = lecture.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle bottom/top gradient vignettes for badge contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color(0x66050810),
                            0.35f to Color.Transparent,
                            0.72f to Color(0x28050810),
                            1f to Color(0xBB050810)
                        )
                    )
            )
        } else {
            // Cinematic luxury fallback poster when no custom thumbnail is uploaded yet
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                            radius = 650f
                        )
                    )
            )
            Image(
                painter = painterResource(id = R.drawable.brand_logo_calligraphy),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(22.dp)
                    .graphicsLayer { alpha = 0.14f }
            )
            Text(
                text = "%02d".format(lecture.order),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 68.sp,
                    fontWeight = FontWeight.Black
                ),
                color = accent.copy(alpha = 0.16f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 10.dp)
            )
        }

        // Centered frosted glass Play / Lock orb
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(58.dp)
                .clip(CircleShape)
                .background(
                    if (isLocked) Color(0xB3080D18) else Color(0xB80A1222)
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (isLocked) 0.22f else 0.55f),
                            accent.copy(alpha = if (isLocked) 0.12f else 0.35f)
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.PlayArrow,
                contentDescription = if (isLocked) "محاضرة مقفلة" else "تشغيل المحاضرة",
                tint = if (isLocked) Color(0xFF94A3B8) else Color.White,
                modifier = Modifier.size(30.dp)
            )
        }

        // Top row: status badge + Cloudflare source chip
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xB8060B16))
                    .border(0.8.dp, statusColor.copy(alpha = 0.55f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = statusColor
                )
            }

            if (downloadedQuality != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xB8060B16))
                        .border(0.8.dp, AuroraEmerald.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EnhancedEncryption,
                        contentDescription = "محمّل مشفر",
                        tint = AuroraEmerald,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = downloadedQuality,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = AuroraEmerald
                    )
                }
            }
        }

        // Bottom YouTube-style duration pill
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xD8040812))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = lecture.duration,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                ),
                color = Color.White
            )
        }

        // Slim bottom YouTube watch progress bar
        if (progressFraction > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.16f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction)
                        .height(3.dp)
                        .background(
                            if (isCompleted) AuroraEmerald else AuroraCyan
                        )
                )
            }
        }
    }
}

@Composable
fun YouTubeLectureCard(
    lecture: Lecture,
    isCompleted: Boolean,
    isLocked: Boolean,
    isSeqLocked: Boolean,
    quizScore: Int,
    hasScore: Boolean,
    currentUid: String,
    observeComments: (String) -> Flow<List<LectureComment>>,
    onAddComment: (lectureId: String, text: String) -> Unit,
    onDeleteComment: (lectureId: String, commentId: String) -> Unit,
    onPlayClick: () -> Unit,
    onOpenQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    var commentsExpanded by remember(lecture.id) { mutableStateOf(false) }

    GlassCard(
        shape = RoundedCornerShape(24.dp),
        borderColor = if (isCompleted) AuroraEmerald.copy(alpha = 0.30f) else Color(0x28FFFFFF),
        glowColor = if (isCompleted) AuroraEmerald else AuroraCyan,
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("lecture_card_${lecture.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Large 16:9 YouTube-style thumbnail
            YouTubeLectureThumbnail(
                lecture = lecture,
                isCompleted = isCompleted,
                isLocked = isLocked,
                isSeqLocked = isSeqLocked,
                quizScore = quizScore,
                onClick = onPlayClick,
                modifier = Modifier.testTag(if (isLocked) "lecture_locked_${lecture.id}" else "lecture_play_${lecture.id}")
            )

            // 2. Title + Teacher avatar + Metadata underneath thumbnail
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlayClick() },
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xCC0C1424))
                            .border(1.dp, AuroraCyan.copy(alpha = 0.40f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.brand_logo_calligraphy),
                            contentDescription = CourseSeedData.TEACHER_NAME,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(30.dp)
                                .padding(2.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = lecture.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = AuroraTextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${CourseSeedData.TEACHER_NAME} • المحاضرة ${lecture.order}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AuroraTextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (hasScore) {
                                Text(
                                    text = "$quizScore%",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    color = AuroraEmerald,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(AuroraEmerald.copy(alpha = 0.14f))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // 3. Action bar: Comments toggle + Quiz button + Watch status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassButton(
                        onClick = {
                            GlassSoundEngine.play(GlassSoundType.CLICK)
                            commentsExpanded = !commentsExpanded
                        },
                        shape = RoundedCornerShape(14.dp),
                        borderColor = if (commentsExpanded) AuroraCyan.copy(alpha = 0.55f) else Color(0x28FFFFFF),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lecture_comments_toggle_${lecture.id}")
                    ) {
                        Icon(
                            imageVector = if (commentsExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.ChatBubbleOutline,
                            contentDescription = "التعليقات",
                            tint = if (commentsExpanded) AuroraCyanLight else AuroraTextPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (commentsExpanded) "إخفاء التعليقات" else "التعليقات",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (commentsExpanded) AuroraCyanLight else AuroraTextPrimary,
                            maxLines = 1
                        )
                    }

                    if (lecture.quiz.isNotEmpty() && !isLocked) {
                        GlassButton(
                            onClick = onOpenQuiz,
                            shape = RoundedCornerShape(14.dp),
                            borderColor = AuroraEmerald.copy(alpha = 0.42f),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lecture_quiz_btn_${lecture.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Psychology,
                                contentDescription = "اختبر معلوماتي",
                                tint = AuroraEmerald,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "اختبر معلوماتي",
                                style = MaterialTheme.typography.labelMedium,
                                color = AuroraEmerald,
                                maxLines = 1
                            )
                        }
                    } else if (isCompleted) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = AuroraEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Text("مكتملة", style = MaterialTheme.typography.labelSmall, color = AuroraEmerald)
                        }
                    }
                }

                // 4. Inline expandable YouTube-style comments area under the lecture
                AnimatedVisibility(
                    visible = commentsExpanded,
                    enter = expandVertically(tween(240)) + fadeIn(tween(200)),
                    exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                ) {
                    val commentsFlow = remember(lecture.id) { observeComments(lecture.id) }
                    val comments by commentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                        LectureCommentsSection(
                            lectureId = lecture.id,
                            comments = comments,
                            currentUid = currentUid,
                            onAddComment = { text -> onAddComment(lecture.id, text) },
                            onDeleteComment = { commentId -> onDeleteComment(lecture.id, commentId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LectureCommentsSection(
    lectureId: String,
    comments: List<LectureComment>,
    currentUid: String,
    onAddComment: (String) -> Unit,
    onDeleteComment: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember(lectureId) { mutableStateOf("") }
    val timeFmt = remember { SimpleDateFormat("MM/dd HH:mm", Locale.getDefault()) }

    val submit = {
        val text = draft.trim()
        if (text.isNotEmpty()) {
            GlassSoundEngine.play(GlassSoundType.CLICK)
            onAddComment(text)
            draft = ""
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChatBubbleOutline,
                    contentDescription = null,
                    tint = AuroraCyanLight,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "التعليقات",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = AuroraTextPrimary
                )
            }
            Text(
                text = "${comments.size}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = AuroraCyanLight,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(AuroraCyan.copy(alpha = 0.14f))
                    .padding(horizontal = 9.dp, vertical = 2.dp)
            )
        }

        // Write a comment row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0x99121B2B))
                .border(0.8.dp, Color(0x28FFFFFF), RoundedCornerShape(18.dp))
                .padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { if (it.length <= 1000) draft = it },
                placeholder = {
                    Text(
                        text = "اكتب تعليقاً...",
                        style = MaterialTheme.typography.bodySmall,
                        color = AuroraTextMuted.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { submit() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = AuroraTextPrimary,
                    unfocusedTextColor = AuroraTextPrimary,
                    cursorColor = AuroraCyanLight,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("lecture_comment_input_$lectureId")
            )
            IconButton(
                onClick = submit,
                enabled = draft.isNotBlank(),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("lecture_comment_send_$lectureId")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "إرسال التعليق",
                    tint = if (draft.isNotBlank()) AuroraCyanLight else AuroraTextMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (comments.isEmpty()) {
            Text(
                text = "لا توجد تعليقات",
                style = MaterialTheme.typography.bodySmall,
                color = AuroraTextMuted,
                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                comments.forEach { comment ->
                    val timeText = comment.createdAt?.toDate()?.let { timeFmt.format(it) }.orEmpty()
                    val canDelete = comment.authorId == currentUid

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (comment.authorIsTeacher) AuroraAmber.copy(alpha = 0.08f)
                                else Color(0x55121B2B)
                            )
                            .border(
                                0.7.dp,
                                if (comment.authorIsTeacher) AuroraAmber.copy(alpha = 0.32f)
                                else Color(0x16FFFFFF),
                                RoundedCornerShape(16.dp)
                            )
                            .padding(start = 10.dp, end = if (canDelete) 2.dp else 10.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(
                                    if (comment.authorIsTeacher) AuroraAmber.copy(alpha = 0.16f)
                                    else Color.White.copy(alpha = 0.08f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!comment.authorAvatarUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = comment.authorAvatarUrl,
                                    contentDescription = comment.authorName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = if (comment.authorIsTeacher) Icons.Rounded.School else Icons.Rounded.Person,
                                    contentDescription = comment.authorName,
                                    tint = if (comment.authorIsTeacher) AuroraAmber else AuroraCyanLight,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = comment.authorName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = if (comment.authorIsTeacher) AuroraAmber else AuroraCyanLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (comment.authorIsTeacher) {
                                    Text(
                                        text = "الأستاذ",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = AuroraAmber,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(AuroraAmber.copy(alpha = 0.16f))
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                                if (timeText.isNotEmpty()) {
                                    Text(
                                        text = timeText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                        color = AuroraTextMuted.copy(alpha = 0.7f)
                                    )
                                }
                            }
                            Text(
                                text = comment.text,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp
                                ),
                                color = AuroraTextPrimary
                            )
                        }

                        if (canDelete) {
                            IconButton(
                                onClick = { onDeleteComment(comment.id) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "حذف التعليق",
                                    tint = AuroraRose.copy(alpha = 0.78f),
                                    modifier = Modifier.size(16.dp)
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
fun UpNextVideoRow(
    lecture: Lecture,
    isCompleted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val downloadedQ = remember(lecture.id) {
        EncryptedVideoVault.findDownloadedQuality(context, lecture.id)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x660D1524))
            .border(0.7.dp, Color(0x1EFFFFFF), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
            .testTag("up_next_lecture_${lecture.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Box(
            modifier = Modifier
                .width(126.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0A1424)),
            contentAlignment = Alignment.Center
        ) {
            if (lecture.thumbnailUrl.isNotBlank()) {
                AsyncImage(
                    model = lecture.thumbnailUrl,
                    contentDescription = lecture.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.brand_logo_calligraphy),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(44.dp)
                        .graphicsLayer { alpha = 0.22f }
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xD8040812))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = lecture.duration,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = lecture.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = 19.sp
                ),
                color = AuroraTextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "المحاضرة ${lecture.order}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AuroraTextMuted
                )
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "مكتملة",
                        tint = AuroraEmerald,
                        modifier = Modifier.size(14.dp)
                    )
                }
                if (downloadedQ != null) {
                    Icon(
                        imageVector = Icons.Rounded.EnhancedEncryption,
                        contentDescription = "محمّل مشفر",
                        tint = AuroraCyanLight,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

