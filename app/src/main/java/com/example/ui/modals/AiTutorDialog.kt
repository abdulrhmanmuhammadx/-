package com.example.ui.modals

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Summarize
import androidx.compose.material.icons.rounded.TipsAndUpdates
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.ai.AiTutorUiState
import com.example.audio.GlassSoundEngine
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import com.example.audio.GlassSoundType
import com.example.data.AiChatMessage
import com.example.data.CourseSeedData
import com.example.ui.components.AlphaPhysicsTypingEmblem
import com.example.ui.components.AlphaPhysicsWaveBar
import com.example.ui.components.AlphaWhoAmIDialog
import com.example.ui.components.AlphaWhoAmISidePill
import com.example.ui.components.PulsingQuotaStatusDot
import com.example.ui.components.quotaStatusColor
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraRose
import kotlinx.coroutines.delay

// Restful, eye-comfortable calm slate-obsidian palette (eliminates harsh halation & glare)
private val CalmBackdropScrim = Color(0xCC06090F)
private val CalmCanvasTop = Color(0xFF0E1420)
private val CalmCanvasBottom = Color(0xFF0A0F18)
private val CalmSurfaceSoft = Color(0xFF161E2D)
private val CalmUserPill = Color(0xFF1B2538)
private val CalmTextBody = Color(0xFFDCE4EF)
private val CalmTextSecondary = Color(0xFF94A3B8)
private val CalmAccentIce = Color(0xFF93BDD4)
private val CalmAccentLavender = Color(0xFFB4A8D8)
private val CalmDivider = Color(0x14FFFFFF)

private val MARKDOWN_LINK_REGEX = Regex("\\[([^]]+)]\\(([^)]+)\\)")
private val BOLD_SEGMENT_REGEX = Regex("\\*\\*(.+?)\\*\\*")
private val HEADING_PREFIX_REGEX = Regex("(?m)^#{1,6}\\s*")
private val WORD_TOKEN_REGEX = Regex("\\S+\\s*")

/** Renders clean Arabic text with soft bold highlights and strips raw markdown symbols. */
private fun formatRichArabicText(raw: String): AnnotatedString {
    val cleanedLinks = MARKDOWN_LINK_REGEX.replace(raw) { match ->
        val label = match.groupValues[1].trim()
        val url = match.groupValues[2].trim()
        if (label.isNotEmpty() && url.isNotEmpty()) "$label: $url" else label
    }
    val withBoldSource = HEADING_PREFIX_REGEX.replace(cleanedLinks, "")
        .replace(Regex("(?m)^\\*\\s+"), "• ")

    if (!BOLD_SEGMENT_REGEX.containsMatchIn(withBoldSource)) {
        return AnnotatedString(withBoldSource.replace("**", ""))
    }

    return buildAnnotatedString {
        var cursor = 0
        for (match in BOLD_SEGMENT_REGEX.findAll(withBoldSource)) {
            if (match.range.first > cursor) {
                append(withBoldSource.substring(cursor, match.range.first).replace("**", ""))
            }
            val start = length
            append(match.groupValues[1])
            addStyle(
                style = SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFFB8D8EB)),
                start = start,
                end = length
            )
            cursor = match.range.last + 1
        }
        if (cursor < withBoldSource.length) {
            append(withBoldSource.substring(cursor).replace("**", ""))
        }
    }
}

/** Splits text at whole-word boundaries so Arabic cursive ligatures remain intact during reveal. */
private fun computeWordEndIndices(text: String): List<Int> {
    if (text.isEmpty()) return emptyList()
    val ends = ArrayList<Int>()
    for (match in WORD_TOKEN_REGEX.findAll(text)) {
        ends.add(match.range.last + 1)
    }
    if (ends.isEmpty() || ends.last() < text.length) {
        ends.add(text.length)
    }
    return ends
}

@Composable
fun AiTutorDialog(
    uiState: AiTutorUiState,
    onSendQuestion: (question: String, imageUri: Uri?) -> Unit,
    onInputError: (String) -> Unit,
    onClearError: () -> Unit,
    onClearChat: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }
    var attachedImageUri by remember { mutableStateOf<Uri?>(null) }
    var showWhoAmI by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    // Seamless streaming -> final message reveal handoff (zero flash, zero replay)
    val revealedIds = remember { mutableStateMapOf<String, Boolean>() }
    val handoffStartWords = remember { mutableStateMapOf<String, Int>() }
    val liveStreamingWordCount = remember { mutableIntStateOf(0) }
    var initializedExisting by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!initializedExisting) {
            // Let any welcome message type out gradually with sound; keep older Q&A instant
            uiState.messages.forEach { msg ->
                if (!msg.id.startsWith("welcome")) {
                    revealedIds[msg.id] = true
                }
            }
            initializedExisting = true
        }
    }

    var wasLoading by remember { mutableStateOf(uiState.isLoading) }
    LaunchedEffect(uiState.isLoading, uiState.messages.size) {
        if (uiState.isLoading && !wasLoading) {
            liveStreamingWordCount.intValue = 0
        } else if (!uiState.isLoading && wasLoading) {
            val latest = uiState.messages.lastOrNull()
            if (latest != null && !latest.fromUser && !latest.isError && revealedIds[latest.id] != true) {
                val totalWords = computeWordEndIndices(formatRichArabicText(latest.text).text).size
                val currentWords = liveStreamingWordCount.intValue.coerceIn(0, totalWords)
                if (currentWords >= totalWords) {
                    revealedIds[latest.id] = true
                } else {
                    handoffStartWords[latest.id] = currentWords
                }
            }
        }
        wasLoading = uiState.isLoading
    }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            GlassSoundEngine.play(GlassSoundType.CLICK)
            attachedImageUri = uri
        }
    }

    // Free system Arabic speech-to-text (no RECORD_AUDIO permission required)
    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()?.trim().orEmpty()
            if (spoken.isNotEmpty()) {
                draft = if (draft.isBlank()) spoken else "${draft.trimEnd()} $spoken"
                GlassSoundEngine.play(GlassSoundType.CLICK)
            }
        }
    }

    val startVoiceInput: () -> Unit = {
        GlassSoundEngine.play(GlassSoundType.CLICK)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "تحدث بسؤالك لألفا بي...")
        }
        runCatching { voiceLauncher.launch(intent) }.onFailure {
            onInputError("خدمة الكتابة بالصوت غير متوفرة على هذا الجهاز حالياً.")
        }
    }

    val itemCount = uiState.messages.size + if (uiState.isLoading) 1 else 0
    LaunchedEffect(itemCount) {
        if (itemCount > 0) {
            runCatching { listState.animateScrollToItem(itemCount - 1) }
        }
    }

    val submit: () -> Unit = {
        val text = draft.trim()
        val img = attachedImageUri
        if ((text.isNotEmpty() || img != null) && !uiState.isLoading && !uiState.isDailyLimitReached) {
            GlassSoundEngine.play(GlassSoundType.CLICK)
            liveStreamingWordCount.intValue = 0
            onSendQuestion(text, img)
            draft = ""
            attachedImageUri = null
        } else if (uiState.isDailyLimitReached) {
            onInputError("وصلت إلى الحد اليومي (${uiState.dailyQuestionsLimit} سؤالاً). يتجدد رصيدك تلقائياً غداً.")
        }
    }

    val handleResetChat: () -> Unit = {
        GlassSoundEngine.play(GlassSoundType.CLICK)
        liveStreamingWordCount.intValue = 0
        handoffStartWords.clear()
        revealedIds.clear()
        onClearChat()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        // True full-screen edge-to-edge calm slate-obsidian chat canvas
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(CalmCanvasTop, CalmCanvasBottom))
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
                    // Minimalist Calm Header with frosted glass αP logo
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(CalmSurfaceSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.brand_logo_alpha_p),
                                contentDescription = "ألفا بي",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(34.dp)
                                    .padding(1.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "ألفا بي",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    ),
                                    color = CalmTextBody
                                )
                                PulsingQuotaStatusDot(
                                    remainingFraction = uiState.quotaRemainingFraction,
                                    sizeDp = 7.dp,
                                    modifier = Modifier.testTag("ai_quota_status_dot")
                                )
                                AlphaWhoAmISidePill(
                                    onClick = { showWhoAmI = true }
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = uiState.lectureContext.ifBlank { "مساعدك الدراسي الذكي" },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = CalmTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                val quotaColor = quotaStatusColor(uiState.quotaRemainingFraction)
                                Text(
                                    text = if (uiState.isDailyLimitReached) {
                                        "0/${uiState.dailyQuestionsLimit} • انتهى اليوم"
                                    } else {
                                        "متبقٍ ${uiState.remainingQuestions}/${uiState.dailyQuestionsLimit}"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = quotaColor,
                                    maxLines = 1,
                                    modifier = Modifier.testTag("ai_quota_counter_label")
                                )
                            }
                        }

                        HeaderMinimalIconButton(
                            icon = Icons.Rounded.RestartAlt,
                            contentDescription = "محادثة جديدة",
                            tint = CalmTextSecondary,
                            enabled = !uiState.isLoading && uiState.messages.size > 1,
                            onClick = handleResetChat,
                            modifier = Modifier.testTag("ai_tutor_reset")
                        )
                        HeaderMinimalIconButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "إغلاق ألفا بي",
                            tint = CalmTextBody,
                            enabled = true,
                            onClick = onDismiss,
                            modifier = Modifier.testTag("ai_tutor_close")
                        )
                    }

                    HorizontalDivider(color = CalmDivider, thickness = 1.dp)

                    // Calm soft quick prompt pills (borderless)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QuickPromptChip(
                            label = "اشرح الفكرة الرئيسية",
                            icon = Icons.Rounded.AutoAwesome,
                            enabled = !uiState.isLoading && !uiState.isDailyLimitReached,
                            onClick = {
                                val prompt = if (uiState.lectureContext.isNotBlank()) {
                                    "اشرح لي الفكرة الرئيسية في محاضرة: ${uiState.lectureContext}"
                                } else {
                                    "اشرح لي كيف تساعدني في دراسة مقرراتي الجامعية"
                                }
                                liveStreamingWordCount.intValue = 0
                                onSendQuestion(prompt, null)
                            }
                        )
                        QuickPromptChip(
                            label = "مصائد الامتحان",
                            icon = Icons.Rounded.TipsAndUpdates,
                            enabled = !uiState.isLoading && !uiState.isDailyLimitReached,
                            onClick = {
                                val prompt = if (uiState.lectureContext.isNotBlank()) {
                                    "ما هي أهم مصائد الامتحان والأخطاء الشائعة في: ${uiState.lectureContext}؟"
                                } else {
                                    "كيف أتجنب مصائد الامتحان والأخطاء الشائعة في المواد الجامعية؟"
                                }
                                liveStreamingWordCount.intValue = 0
                                onSendQuestion(prompt, null)
                            }
                        )
                        QuickPromptChip(
                            label = "لخّص القوانين",
                            icon = Icons.Rounded.Summarize,
                            enabled = !uiState.isLoading && !uiState.isDailyLimitReached,
                            onClick = {
                                val prompt = if (uiState.lectureContext.isNotBlank()) {
                                    "لخّص أهم القوانين والواحدات في: ${uiState.lectureContext}"
                                } else {
                                    "كيف ألخّص قوانين المقرر قبل الامتحان بفعالية؟"
                                }
                                liveStreamingWordCount.intValue = 0
                                onSendQuestion(prompt, null)
                            }
                        )
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(AuroraEmerald.copy(alpha = 0.11f))
                                .clickable {
                                    GlassSoundEngine.play(GlassSoundType.CLICK)
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(CourseSeedData.WHATSAPP_URL))
                                        )
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("ai_tutor_whatsapp"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChatBubbleOutline,
                                contentDescription = "واتساب",
                                tint = AuroraEmerald.copy(alpha = 0.85f),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "واتساب",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = AuroraEmerald.copy(alpha = 0.9f)
                            )
                        }
                    }

                    // Error banner (calm soft tint, no harsh border)
                    AnimatedVisibility(
                        visible = !uiState.errorMessage.isNullOrBlank(),
                        enter = fadeIn(tween(180)) + expandVertically(),
                        exit = fadeOut(tween(140)) + shrinkVertically()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(AuroraRose.copy(alpha = 0.12f))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = AuroraRose.copy(alpha = 0.9f),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = uiState.errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = CalmTextBody,
                                modifier = Modifier.weight(1f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(onClick = onClearError) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "إخفاء التنبيه",
                                    tint = AuroraRose.copy(alpha = 0.85f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Open Borderless Chat Canvas with FULL-CANVAS Large αP Watermark
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        // Pure full-screen teacher calligraphy watermark (no text underneath)
                        Image(
                            painter = painterResource(id = R.drawable.brand_logo_calligraphy),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    alpha = 0.12f
                                    scaleX = 1.18f
                                    scaleY = 1.18f
                                }
                        )

                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            contentPadding = PaddingValues(top = 8.dp, bottom = 18.dp)
                        ) {
                            items(uiState.messages, key = { it.id }) { msg ->
                                val isUnrevealedWelcome = msg.id.startsWith("welcome") && revealedIds[msg.id] != true
                                val shouldReveal = !msg.fromUser &&
                                    !msg.isError &&
                                    revealedIds[msg.id] != true &&
                                    (isUnrevealedWelcome || handoffStartWords.containsKey(msg.id))
                                val startWords = handoffStartWords[msg.id] ?: 0
                                Box(modifier = Modifier.animateItem()) {
                                    BorderlessChatEntry(
                                        message = msg,
                                        animateWordReveal = shouldReveal,
                                        initialWordCount = startWords,
                                        onRevealProgressed = {
                                            runCatching {
                                                if (!listState.isScrollInProgress) {
                                                    listState.requestScrollToItem(
                                                        index = (uiState.messages.size - 1).coerceAtLeast(0),
                                                        scrollOffset = 10000
                                                    )
                                                }
                                            }
                                        },
                                        onRevealFinished = {
                                            revealedIds[msg.id] = true
                                            handoffStartWords.remove(msg.id)
                                        }
                                    )
                                }
                            }
                            if (uiState.isLoading) {
                                item(key = "streaming_entry") {
                                    Box(modifier = Modifier.animateItem()) {
                                        AlphaBPhysicsStreamingEntry(
                                            text = uiState.streamingText,
                                            onWordCountChanged = { count ->
                                                liveStreamingWordCount.intValue = count
                                                if (count % 4 == 0 && !listState.isScrollInProgress) {
                                                    val targetIdx = uiState.messages.size
                                                    runCatching {
                                                        listState.requestScrollToItem(
                                                            index = targetIdx,
                                                            scrollOffset = 10000
                                                        )
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Attached Image Preview Chip above composer
                    AnimatedVisibility(
                        visible = attachedImageUri != null,
                        enter = fadeIn(tween(180)) + expandVertically(),
                        exit = fadeOut(tween(140)) + shrinkVertically()
                    ) {
                        val previewUri = attachedImageUri
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CalmSurfaceSoft)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AsyncImage(
                                model = previewUri,
                                contentDescription = "الصورة المرفقة",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "صورة مرفقة للسؤال",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = CalmAccentIce
                                )
                                Text(
                                    text = "أضف سؤالك أو اضغط زر الإرسال لتحليلها",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CalmTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { attachedImageUri = null },
                                modifier = Modifier.testTag("ai_remove_image_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "إزالة الصورة",
                                    tint = AuroraRose.copy(alpha = 0.85f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Soft Matte Borderless Composer Dock (Image • Input • Mic • Icon-only Send)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(CalmSurfaceSoft)
                            .padding(horizontal = 6.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ComposerIconButton(
                            icon = Icons.Rounded.Image,
                            contentDescription = "إرفاق صورة",
                            tint = if (attachedImageUri != null) CalmAccentIce else CalmTextSecondary,
                            enabled = !uiState.isLoading && !uiState.isDailyLimitReached,
                            highlighted = attachedImageUri != null,
                            onClick = {
                                GlassSoundEngine.play(GlassSoundType.CLICK)
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("ai_attach_image_button")
                        )

                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = {
                                Text(
                                    text = when {
                                        uiState.isDailyLimitReached -> "انتهى الحد اليومي (50 سؤالاً) — يتجدد غداً"
                                        attachedImageUri != null -> "اسأل عن الصورة..."
                                        else -> "اسأل ألفا بي..."
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                                    color = CalmTextSecondary.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            singleLine = true,
                            enabled = !uiState.isLoading && !uiState.isDailyLimitReached,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { submit() }),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                disabledBorderColor = Color.Transparent,
                                focusedTextColor = CalmTextBody,
                                unfocusedTextColor = CalmTextBody,
                                cursorColor = CalmAccentIce,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_tutor_input")
                        )

                        ComposerIconButton(
                            icon = Icons.Rounded.Mic,
                            contentDescription = "الكتابة بالصوت",
                            tint = CalmAccentLavender,
                            enabled = !uiState.isLoading && !uiState.isDailyLimitReached,
                            highlighted = false,
                            onClick = startVoiceInput,
                            modifier = Modifier.testTag("ai_voice_input_button")
                        )

                        val canSend = (draft.isNotBlank() || attachedImageUri != null) && !uiState.isLoading && !uiState.isDailyLimitReached
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(
                                    if (canSend) {
                                        Brush.linearGradient(
                                            listOf(CalmAccentIce.copy(alpha = 0.85f), CalmAccentLavender.copy(alpha = 0.80f))
                                        )
                                    } else {
                                        Brush.linearGradient(
                                            listOf(Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.04f))
                                        )
                                    }
                                )
                                .clickable(enabled = canSend, onClick = submit)
                                .testTag("ai_tutor_send"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "إرسال",
                                tint = if (canSend) Color(0xFF0A111D) else CalmTextSecondary.copy(alpha = 0.45f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
        }

        if (showWhoAmI) {
            AlphaWhoAmIDialog(
                onStartChat = { showWhoAmI = false },
                onDismiss = { showWhoAmI = false }
            )
        }
    }
}

@Composable
private fun HeaderMinimalIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(48.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (enabled) 0.06f else 0.02f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) tint else tint.copy(alpha = 0.35f),
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun QuickPromptChip(
    label: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(50))
            .background(CalmSurfaceSoft)
            .clickable(enabled = enabled) {
                GlassSoundEngine.play(GlassSoundType.CLICK)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) CalmAccentIce else CalmTextSecondary.copy(alpha = 0.4f),
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
            color = if (enabled) CalmTextBody.copy(alpha = 0.9f) else CalmTextSecondary.copy(alpha = 0.5f),
            maxLines = 1
        )
    }
}

/**
 * Calm word-by-word Arabic reveal with whole-word soft fade-in
 * and a delicate translucent ice-blue cursor pill.
 */
@Composable
private fun PacedArabicRevealText(
    rawText: String,
    initialWordCount: Int,
    showCursorWhileIdle: Boolean,
    onWordCountChanged: (Int) -> Unit = {},
    onRevealComplete: () -> Unit = {}
) {
    val formatted = remember(rawText) { formatRichArabicText(rawText) }
    val wordEnds = remember(formatted.text) { computeWordEndIndices(formatted.text) }
    val totalWords = wordEnds.size

    var revealedWords by remember { mutableIntStateOf(initialWordCount.coerceAtLeast(0)) }
    val activeWordAlpha = remember { Animatable(1f) }
    var isActivelyRevealing by remember { mutableStateOf(false) }

    val cursorAlpha by rememberInfiniteTransition(label = "alpha_b_cursor").animateFloat(
        initialValue = 0.20f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(560, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_blink"
    )

    LaunchedEffect(totalWords) {
        if (revealedWords > totalWords) {
            revealedWords = totalWords
            onWordCountChanged(revealedWords)
        }
        if (revealedWords < totalWords) {
            isActivelyRevealing = true
            while (revealedWords < totalWords) {
                val backlog = totalWords - revealedWords
                val step = when {
                    backlog > 65 -> 3
                    backlog > 30 -> 2
                    else -> 1
                }
                val nextCount = (revealedWords + step).coerceAtMost(totalWords)
                revealedWords = nextCount
                onWordCountChanged(nextCount)

                // Realistic soft keyboard keystroke sound synchronized to each revealed word
                val latestCharIdx = (wordEnds[nextCount - 1] - 1).coerceAtLeast(0)
                val endsWithSpace = formatted.text.getOrNull(latestCharIdx)?.isWhitespace() == true
                GlassSoundEngine.playKeystroke(isSpace = endsWithSpace && (nextCount % 3 == 0))

                activeWordAlpha.snapTo(0.20f)
                val fadeMs = when {
                    backlog > 50 -> 50
                    backlog > 20 -> 80
                    else -> 130
                }
                activeWordAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = fadeMs, easing = FastOutSlowInEasing)
                )

                val pauseMs = when {
                    backlog > 50 -> 14L
                    backlog > 20 -> 24L
                    else -> 38L
                }
                delay(pauseMs)
            }
            isActivelyRevealing = false
            onRevealComplete()
        } else {
            isActivelyRevealing = false
            activeWordAlpha.snapTo(1f)
            onRevealComplete()
        }
    }

    val hopTransition = rememberInfiniteTransition(label = "alpha_p_hop")
    val hopY by hopTransition.animateFloat(
        initialValue = 0f,
        targetValue = -5.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(290, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hop_y"
    )
    val hopTilt by hopTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(580, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hop_tilt"
    )

    val inlineContent = remember(hopY, hopTilt) {
        mapOf(
            "moving_alpha_p" to InlineTextContent(
                placeholder = Placeholder(
                    width = 28.sp,
                    height = 24.sp,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationY = hopY.dp.toPx()
                            rotationZ = hopTilt
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.brand_logo_alpha_p),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        )
    }

    val safeWordCount = revealedWords.coerceIn(0, totalWords)
    val showMovingEmblem = isActivelyRevealing || showCursorWhileIdle
    val displayText = if (safeWordCount == 0) {
        AnnotatedString("")
    } else {
        val endIdx = wordEnds[safeWordCount - 1]
        val prevEndIdx = if (safeWordCount >= 2) wordEnds[safeWordCount - 2] else 0
        val currentAlpha = activeWordAlpha.value

        buildAnnotatedString {
            append(formatted.subSequence(0, endIdx))
            if (isActivelyRevealing && currentAlpha < 0.99f && prevEndIdx < endIdx) {
                addStyle(
                    style = SpanStyle(color = CalmTextBody.copy(alpha = currentAlpha)),
                    start = prevEndIdx,
                    end = endIdx
                )
            }
            if (showMovingEmblem) {
                append(" ")
                appendInlineContent("moving_alpha_p", "[αP]")
            }
        }
    }

    Text(
        text = displayText,
        inlineContent = inlineContent,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 14.5.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.Normal
        ),
        color = CalmTextBody
    )
}

/**
 * Clean borderless chat layout:
 * - Alpha B answers flow directly on the calm canvas with NO frame or border.
 * - User questions sit in a soft, borderless muted slate pill.
 */
@Composable
private fun BorderlessChatEntry(
    message: AiChatMessage,
    animateWordReveal: Boolean = false,
    initialWordCount: Int = 0,
    onRevealProgressed: () -> Unit = {},
    onRevealFinished: () -> Unit = {}
) {
    val entranceProgress = remember(message.id) { Animatable(0f) }
    LaunchedEffect(message.id) {
        entranceProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.84f, stiffness = 360f)
        )
    }

    val motionModifier = Modifier.graphicsLayer {
        alpha = entranceProgress.value.coerceIn(0f, 1f)
        translationY = (1f - entranceProgress.value) * 14f
    }

    if (message.fromUser) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(motionModifier),
            horizontalArrangement = Arrangement.Start
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 6.dp, bottomEnd = 18.dp))
                    .background(CalmUserPill.copy(alpha = 0.88f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!message.imageUri.isNullOrBlank()) {
                    AsyncImage(
                        model = Uri.parse(message.imageUri),
                        contentDescription = "صورة السؤال",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp, max = 210.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.5.sp,
                        lineHeight = 23.sp
                    ),
                    color = CalmTextBody
                )
            }
        }
    } else if (message.isError) {
        Text(
            text = message.text,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp, lineHeight = 22.sp),
            color = AuroraRose.copy(alpha = 0.90f),
            modifier = Modifier
                .fillMaxWidth()
                .then(motionModifier)
                .clip(RoundedCornerShape(14.dp))
                .background(AuroraRose.copy(alpha = 0.10f))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        )
    } else {
        // Completely FRAMELESS Alpha B editorial response directly on the calm canvas
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(motionModifier)
                .animateContentSize(spring(dampingRatio = 0.86f, stiffness = 360f))
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (animateWordReveal) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(CalmAccentIce)
                    )
                    Text(
                        text = "ألفا بي • جارٍ الإجابة...",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = CalmAccentIce.copy(alpha = 0.88f)
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.brand_logo_alpha_p),
                        contentDescription = "ألفا بي",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "ألفا بي",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = CalmAccentIce
                    )
                }
            }

            if (animateWordReveal) {
                PacedArabicRevealText(
                    rawText = message.text,
                    initialWordCount = initialWordCount,
                    showCursorWhileIdle = false,
                    onWordCountChanged = { count ->
                        if (count % 4 == 0) onRevealProgressed()
                    },
                    onRevealComplete = onRevealFinished
                )
            } else {
                val formattedText = remember(message.text) { formatRichArabicText(message.text) }
                Text(
                    text = formattedText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.5.sp,
                        lineHeight = 25.5.sp
                    ),
                    color = CalmTextBody
                )
            }
        }
    }
}

/**
 * Borderless live streaming response displaying the animated frosted-glass αP
 * physics emblem (rotating electron orbits, solid-state crystal hexagon, and wave packet).
 */
@Composable
private fun AlphaBPhysicsStreamingEntry(
    text: String,
    onWordCountChanged: (Int) -> Unit
) {
    val entranceProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entranceProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.84f, stiffness = 360f)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = entranceProgress.value.coerceIn(0f, 1f)
                translationY = (1f - entranceProgress.value) * 14f
            }
            .animateContentSize(spring(dampingRatio = 0.86f, stiffness = 360f))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (text.isBlank()) {
            // Centered elegant thinking showcase: αP emblem beside «جارٍ الإجابة...»
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AlphaPhysicsTypingEmblem(size = 76.dp, active = true)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "جارٍ الإجابة...",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp
                            ),
                            color = CalmAccentIce
                        )
                        Text(
                            text = "ألفا بي يجهّز الشرح الآن",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = CalmTextSecondary
                        )
                    }
                }
                AlphaPhysicsWaveBar(
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height(22.dp)
                )
            }
        } else {
            // Compact live status header; the hopping αP icon travels inline right ahead of the text!
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(CalmAccentIce)
                )
                Text(
                    text = "ألفا بي • جارٍ الإجابة...",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = CalmAccentIce.copy(alpha = 0.88f)
                )
            }

            PacedArabicRevealText(
                rawText = text,
                initialWordCount = 0,
                showCursorWhileIdle = true,
                onWordCountChanged = onWordCountChanged
            )

            AlphaPhysicsWaveBar(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(16.dp)
            )
        }
    }
}

@Composable
private fun ComposerIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    enabled: Boolean,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(
                if (highlighted) CalmAccentIce.copy(alpha = 0.16f) else Color.Transparent
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else CalmTextSecondary.copy(alpha = 0.40f),
            modifier = Modifier.size(21.dp)
        )
    }
}
