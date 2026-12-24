package com.example.ui.modals

import android.annotation.SuppressLint
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Web
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CourseSeedData
import com.example.data.Lecture
import com.example.data.LectureComment
import com.example.media.EncryptedVideoVault
import com.example.media.GoogleDriveVideoResolver
import com.example.ui.components.GlassButton
import com.example.ui.components.LectureCommentsSection
import com.example.ui.components.UpNextVideoRow
import com.example.ui.theme.AuroraBgDeep
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraCyanLight
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraRose
import com.example.ui.theme.AuroraTextMuted
import com.example.ui.theme.AuroraTextPrimary
import com.example.ui.theme.AuroraViolet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.io.File

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VideoPlayerDialog(
    lecture: Lecture,
    otherLectures: List<Lecture> = emptyList(),
    completedIds: Set<String> = emptySet(),
    currentUid: String,
    isCompleted: Boolean,
    observeComments: (String) -> Flow<List<LectureComment>>,
    onAddComment: (lectureId: String, text: String) -> Unit,
    onDeleteComment: (lectureId: String, commentId: String) -> Unit,
    onMarkComplete: () -> Unit,
    onOpenQuiz: () -> Unit,
    onAskGemini: (String) -> Unit,
    onSelectLecture: (Lecture) -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val qualityOptions = remember(
        lecture.id,
        lecture.driveUrl,
        lecture.driveUrl720,
        lecture.driveUrl480,
        lecture.driveUrl360
    ) {
        GoogleDriveVideoResolver.buildQualityOptions(lecture)
    }

    var selectedQualityKey by remember(lecture.id, qualityOptions) {
        mutableStateOf(qualityOptions.firstOrNull()?.key ?: "1080p")
    }
    var qualityMenuOpen by remember { mutableStateOf(false) }

    val activeOption = remember(qualityOptions, selectedQualityKey) {
        qualityOptions.firstOrNull { it.key == selectedQualityKey } ?: qualityOptions.firstOrNull()
    }
    val resolved = activeOption?.resolved ?: remember(lecture.driveUrl) {
        GoogleDriveVideoResolver.resolve(lecture.driveUrl)
    }

    // Encrypted offline vault state
    var downloadedQuality by remember(lecture.id) {
        mutableStateOf(EncryptedVideoVault.findDownloadedQuality(context, lecture.id))
    }
    var isDownloading by remember(lecture.id) { mutableStateOf(false) }
    var downloadProgress by remember(lecture.id) { mutableIntStateOf(0) }
    var downloadError by remember(lecture.id) { mutableStateOf<String?>(null) }

    // Decrypted temporary file for offline playback (deleted on dispose!)
    var decryptedFile by remember(lecture.id) { mutableStateOf<File?>(null) }
    var useWebEmbed by remember(lecture.id, selectedQualityKey) {
        mutableStateOf(false)
    }
    var isBuffering by remember(lecture.id, selectedQualityKey, useWebEmbed) {
        mutableStateOf(resolved.hasAnySource || downloadedQuality != null)
    }
    var playbackError by remember(lecture.id, selectedQualityKey) { mutableStateOf<String?>(null) }
    var videoViewRef by remember(lecture.id) { mutableStateOf<VideoView?>(null) }

    // Reset scroll & decrypt offline copy if present for this lecture
    LaunchedEffect(lecture.id, downloadedQuality) {
        scrollState.scrollTo(0)
        val dq = downloadedQuality
        if (dq != null && (selectedQualityKey == dq || qualityOptions.isEmpty())) {
            isBuffering = true
            val res = EncryptedVideoVault.decryptToTempPlayback(context, lecture.id, dq)
            res.onSuccess { file ->
                decryptedFile = file
                useWebEmbed = false
                playbackError = null
            }.onFailure {
                decryptedFile = null
                isBuffering = false
            }
        } else {
            decryptedFile = null
        }
    }

    DisposableEffect(lecture.id) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
            EncryptedVideoVault.clearTempPlayback(context, lecture.id)
        }
    }

    val commentsFlow = remember(lecture.id) { observeComments(lecture.id) }
    val comments by commentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    val filteredOthers = remember(lecture.id, otherLectures) {
        otherLectures.filter { it.id != lecture.id }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(AuroraBgDeep, Color(0xFF060B17), Color(0xFF04070F))
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // 1. Edge-to-edge pinned 16:9 Watch Stage (Full width like YouTube!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                val activeOfflineFile = decryptedFile?.takeIf { it.exists() }
                val streamUrl = activeOfflineFile?.let { Uri.fromFile(it).toString() }
                    ?: resolved.directStreamUrl

                when {
                    // Case A: Google Drive WebView Embed Player (fallback or toggled)
                    useWebEmbed && resolved.embedPreviewUrl.isNotBlank() && activeOfflineFile == null -> {
                        key(resolved.embedPreviewUrl) {
                            AndroidView(
                                factory = { ctx ->
                                    WebView(ctx).apply {
                                        layoutParams = ViewGroup.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT
                                        )
                                        setBackgroundColor(android.graphics.Color.BLACK)
                                        settings.javaScriptEnabled = true
                                        settings.domStorageEnabled = true
                                        settings.mediaPlaybackRequiresUserGesture = false
                                        webChromeClient = WebChromeClient()
                                        webViewClient = object : WebViewClient() {
                                            override fun onPageFinished(view: WebView?, url: String?) {
                                                isBuffering = false
                                            }
                                        }
                                        loadUrl(resolved.embedPreviewUrl)
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        if (isBuffering) {
                            CircularProgressIndicator(
                                color = AuroraCyanLight,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    // Case B: Direct VideoView (decrypted encrypted vault file OR direct stream URL)
                    streamUrl.isNotBlank() && playbackError == null -> {
                        key(streamUrl) {
                            AndroidView(
                                factory = { ctx ->
                                    VideoView(ctx).apply {
                                        val controller = MediaController(ctx)
                                        controller.setAnchorView(this)
                                        setMediaController(controller)
                                        setVideoURI(Uri.parse(streamUrl))
                                        setOnPreparedListener { mp ->
                                            isBuffering = false
                                            mp.start()
                                        }
                                        setOnCompletionListener {
                                            onMarkComplete()
                                        }
                                        setOnErrorListener { _, _, _ ->
                                            isBuffering = false
                                            if (resolved.embedPreviewUrl.isNotBlank() && activeOfflineFile == null) {
                                                // Seamlessly switch to Google Drive WebView player
                                                useWebEmbed = true
                                            } else {
                                                playbackError = "تعذر تشغيل الفيديو"
                                            }
                                            true
                                        }
                                        videoViewRef = this
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        if (isBuffering) {
                            if (lecture.thumbnailUrl.isNotBlank()) {
                                AsyncImage(
                                    model = lecture.thumbnailUrl,
                                    contentDescription = lecture.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer { alpha = 0.45f }
                                )
                            }
                            CircularProgressIndicator(
                                color = AuroraCyanLight,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    // Case C: Fallback poster when no Drive link is configured yet
                    else -> {
                        if (lecture.thumbnailUrl.isNotBlank()) {
                            AsyncImage(
                                model = lecture.thumbnailUrl,
                                contentDescription = lecture.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = 0.55f }
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.brand_logo_calligraphy),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(120.dp)
                                    .graphicsLayer { alpha = 0.16f }
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Color(0xB3070D18))
                                .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        playbackError?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.labelSmall,
                                color = AuroraRose,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xCC060A14))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Floating Back Button overlay at top-start
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0x88040812))
                        .testTag("video_player_close")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "إغلاق",
                        tint = Color.White
                    )
                }

                // Small Encrypted Offline indicator overlay when playing from vault
                if (activeOfflineFile != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xCC061A16))
                            .border(0.8.dp, AuroraEmerald.copy(alpha = 0.65f), RoundedCornerShape(50))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EnhancedEncryption,
                            contentDescription = "مشفر",
                            tint = AuroraEmerald,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "تشغيل مشفر",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = AuroraEmerald
                        )
                    }
                }
            }

            // 2. Compact Playback Controls Strip (Quality + Encrypted Download + Drive Mode)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xCC0A1120))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Quality Picker Pill
                if (qualityOptions.isNotEmpty()) {
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(0.8.dp, AuroraCyan.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .clickable { qualityMenuOpen = true }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("video_quality_picker")
                        ) {
                            Icon(Icons.Rounded.HighQuality, contentDescription = "الدقة", tint = AuroraCyanLight, modifier = Modifier.size(18.dp))
                            Text(
                                text = selectedQualityKey,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = AuroraTextPrimary
                            )
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = AuroraTextMuted, modifier = Modifier.size(16.dp))
                        }

                        DropdownMenu(
                            expanded = qualityMenuOpen,
                            onDismissRequest = { qualityMenuOpen = false }
                        ) {
                            qualityOptions.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt.label) },
                                    onClick = {
                                        selectedQualityKey = opt.key
                                        playbackError = null
                                        useWebEmbed = false
                                        qualityMenuOpen = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Real Encrypted Offline Download Button
                if (isDownloading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(AuroraCyan.copy(alpha = 0.14f))
                            .border(0.8.dp, AuroraCyan.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        CircularProgressIndicator(color = AuroraCyanLight, strokeWidth = 2.dp, modifier = Modifier.size(15.dp))
                        Text(
                            text = "تشفير $downloadProgress%",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = AuroraCyanLight
                        )
                    }
                } else if (downloadedQuality != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(AuroraEmerald.copy(alpha = 0.14f))
                            .border(0.8.dp, AuroraEmerald.copy(alpha = 0.50f), RoundedCornerShape(50))
                            .clickable {
                                EncryptedVideoVault.deleteEncrypted(context, lecture.id)
                                downloadedQuality = null
                                decryptedFile = null
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("video_delete_encrypted")
                    ) {
                        Icon(Icons.Rounded.EnhancedEncryption, contentDescription = null, tint = AuroraEmerald, modifier = Modifier.size(16.dp))
                        Text(
                            text = "محمّل مشفر ($downloadedQuality)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AuroraEmerald
                        )
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف النسخة المشفرة", tint = AuroraRose, modifier = Modifier.size(15.dp))
                    }
                } else if (resolved.directStreamUrl.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(0.8.dp, Color(0x33FFFFFF), RoundedCornerShape(50))
                            .clickable {
                                isDownloading = true
                                downloadProgress = 0
                                downloadError = null
                                scope.launch {
                                    val res = EncryptedVideoVault.downloadAndEncrypt(
                                        context = context,
                                        lectureId = lecture.id,
                                        qualityKey = selectedQualityKey,
                                        sourceUrl = resolved.directStreamUrl,
                                        driveFileId = resolved.driveFileId,
                                        onProgress = { pct -> downloadProgress = pct }
                                    )
                                    isDownloading = false
                                    res.onSuccess {
                                        downloadedQuality = selectedQualityKey
                                    }.onFailure { err ->
                                        downloadError = err.localizedMessage ?: "تعذر التحميل المشفر"
                                    }
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("video_download_encrypted")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = "تحميل مشفر", tint = AuroraCyanLight, modifier = Modifier.size(17.dp))
                        Text(
                            text = "تحميل مشفر",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = AuroraTextPrimary
                        )
                    }
                }

                // Drive WebView / Direct toggle
                if (resolved.embedPreviewUrl.isNotBlank() && decryptedFile == null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (useWebEmbed) AuroraViolet.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f))
                            .border(0.8.dp, if (useWebEmbed) AuroraViolet else Color(0x28FFFFFF), RoundedCornerShape(50))
                            .clickable {
                                useWebEmbed = !useWebEmbed
                                playbackError = null
                                isBuffering = true
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Web, contentDescription = null, tint = AuroraTextPrimary, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (useWebEmbed) "مباشر" else "مشغل Drive",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AuroraTextPrimary
                        )
                    }
                }
            }

            downloadError?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.labelSmall,
                    color = AuroraRose,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AuroraRose.copy(alpha = 0.12f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            // 3. Scrollable YouTube Watch Body: Title -> Actions -> Comments -> Other Videos
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Title & Teacher Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                            modifier = Modifier.size(30.dp).padding(2.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = lecture.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 23.sp
                            ),
                            color = AuroraTextPrimary
                        )
                        Text(
                            text = "${CourseSeedData.TEACHER_NAME} • المحاضرة ${lecture.order} • ${lecture.duration}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AuroraTextMuted
                        )
                    }
                }

                // Compact Action Pills Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassButton(
                        onClick = onMarkComplete,
                        borderColor = if (isCompleted) AuroraEmerald.copy(alpha = 0.65f) else AuroraCyan.copy(alpha = 0.50f),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                        modifier = Modifier.testTag("video_mark_complete")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (isCompleted) AuroraEmerald else AuroraCyanLight,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isCompleted) "مكتملة" else "إكمال",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isCompleted) AuroraEmerald else AuroraTextPrimary
                        )
                    }

                    GlassButton(
                        onClick = { onAskGemini(lecture.title) },
                        borderColor = AuroraViolet.copy(alpha = 0.55f),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                        modifier = Modifier.testTag("video_ask_gemini")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "اسأل ألفا بي",
                            tint = AuroraViolet,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "اسأل ألفا بي",
                            style = MaterialTheme.typography.labelMedium,
                            color = AuroraTextPrimary
                        )
                    }

                    if (lecture.quiz.isNotEmpty()) {
                        GlassButton(
                            onClick = onOpenQuiz,
                            borderColor = AuroraEmerald.copy(alpha = 0.50f),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                            modifier = Modifier.testTag("video_open_quiz")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Quiz,
                                contentDescription = "اختبر معلوماتي",
                                tint = AuroraEmerald,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "اختبر معلوماتي",
                                style = MaterialTheme.typography.labelMedium,
                                color = AuroraEmerald
                            )
                        }
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.09f))

                // Comments section directly under video
                LectureCommentsSection(
                    lectureId = lecture.id,
                    comments = comments,
                    currentUid = currentUid,
                    onAddComment = { text -> onAddComment(lecture.id, text) },
                    onDeleteComment = { commentId -> onDeleteComment(lecture.id, commentId) }
                )

                // Other Videos section directly under comments
                if (filteredOthers.isNotEmpty()) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.09f))

                    Text(
                        text = "الفيديوهات الأخرى",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = AuroraTextPrimary
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        filteredOthers.forEach { other ->
                            UpNextVideoRow(
                                lecture = other,
                                isCompleted = other.id in completedIds,
                                onClick = { onSelectLecture(other) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
