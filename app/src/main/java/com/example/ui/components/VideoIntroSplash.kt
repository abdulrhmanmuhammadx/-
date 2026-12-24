package com.example.ui.components

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ui.theme.AuroraCyanBorder
import com.example.ui.theme.AuroraCyanLight
import com.example.ui.theme.AuroraTextPrimary
import kotlinx.coroutines.delay

/**
 * Full-bleed edge-to-edge intro video splash screen using TextureView + MediaPlayer
 * with smooth center-crop scaling, lifecycle handling, mute toggle, and skip action.
 */
@Composable
fun VideoIntroSplash(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnFinish by rememberUpdatedState(onFinish)

    var isMuted by remember { mutableStateOf(false) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var videoWidth by remember { mutableIntStateOf(0) }
    var videoHeight by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    val finishOnce: () -> Unit = {
        if (!finished) {
            finished = true
            currentOnFinish()
        }
    }

    // Safety fallback so users are never stuck if an emulator/device stalls decoding
    LaunchedEffect(Unit) {
        delay(12_000L)
        finishOnce()
    }

    // Sync mute state cleanly whenever toggled
    LaunchedEffect(isMuted, mediaPlayerRef) {
        val vol = if (isMuted) 0f else 1f
        runCatching { mediaPlayerRef?.setVolume(vol, vol) }
    }

    // Pause/resume cleanly with app lifecycle
    DisposableEffect(lifecycleOwner, mediaPlayerRef) {
        val observer = LifecycleEventObserver { _, event ->
            val mp = mediaPlayerRef ?: return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_PAUSE -> runCatching {
                    if (mp.isPlaying) mp.pause()
                }
                Lifecycle.Event.ON_RESUME -> runCatching {
                    if (!finished && !mp.isPlaying) mp.start()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Ensure full player cleanup on exit
    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                mediaPlayerRef?.stop()
                mediaPlayerRef?.release()
            }
            mediaPlayerRef = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF03060E))
    ) {
        AndroidView(
            factory = { ctx ->
                TextureView(ctx).apply {
                    val textureView = this
                    isOpaque = false
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        private var surfaceRef: Surface? = null

                        override fun onSurfaceTextureAvailable(
                            texture: SurfaceTexture,
                            viewW: Int,
                            viewH: Int
                        ) {
                            val surface = Surface(texture)
                            surfaceRef = surface
                            runCatching {
                                val mp = MediaPlayer().apply {
                                    setAudioAttributes(
                                        AudioAttributes.Builder()
                                            .setUsage(AudioAttributes.USAGE_MEDIA)
                                            .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                                            .build()
                                    )
                                    val uri = Uri.parse("android.resource://${ctx.packageName}/${R.raw.intro_splash}")
                                    setDataSource(ctx, uri)
                                    setSurface(surface)
                                    isLooping = false
                                    val vol = if (isMuted) 0f else 1f
                                    setVolume(vol, vol)
                                    setOnVideoSizeChangedListener { _, w, h ->
                                        videoWidth = w
                                        videoHeight = h
                                        applyCenterCropTransform(textureView, w, h)
                                    }
                                    setOnPreparedListener { prepared ->
                                        videoWidth = prepared.videoWidth
                                        videoHeight = prepared.videoHeight
                                        applyCenterCropTransform(textureView, videoWidth, videoHeight)
                                        prepared.start()
                                    }
                                    setOnCompletionListener {
                                        finishOnce()
                                    }
                                    setOnErrorListener { _, _, _ ->
                                        finishOnce()
                                        true
                                    }
                                    prepareAsync()
                                }
                                mediaPlayerRef = mp
                            }.onFailure {
                                finishOnce()
                            }
                        }

                        override fun onSurfaceTextureSizeChanged(
                            texture: SurfaceTexture,
                            viewW: Int,
                            viewH: Int
                        ) {
                            applyCenterCropTransform(textureView, videoWidth, videoHeight)
                        }

                        override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
                            runCatching {
                                mediaPlayerRef?.setSurface(null)
                                mediaPlayerRef?.release()
                            }
                            mediaPlayerRef = null
                            surfaceRef?.release()
                            surfaceRef = null
                            return true
                        }

                        override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Subtle vignette so Skip & Mute controls remain legible over highlights
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0x55000000),
                        0.18f to Color.Transparent,
                        0.80f to Color.Transparent,
                        1f to Color(0x7A02050D)
                    )
                )
        )

        // Top-end mute toggle button (48.dp touch target)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 12.dp, end = 16.dp)
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0x66060B1A))
                .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                .clickable { isMuted = !isMuted }
                .testTag("intro_mute_button"),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = isMuted,
                transitionSpec = {
                    (fadeIn() + scaleIn(initialScale = 0.7f)) togetherWith
                        (fadeOut() + scaleOut(targetScale = 0.7f))
                },
                label = "intro_mute_icon"
            ) { muted ->
                Icon(
                    imageVector = if (muted) {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    },
                    contentDescription = if (muted) "تشغيل صوت المقدمة" else "كتم صوت المقدمة",
                    tint = if (muted) AuroraTextPrimary.copy(alpha = 0.72f) else AuroraCyanLight,
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        // Bottom skip pill
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            GlassButton(
                onClick = { finishOnce() },
                borderColor = AuroraCyanBorder.copy(alpha = 0.65f),
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("splash_skip_button")
            ) {
                Text(
                    text = "تخطي المقدمة ❮",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = AuroraCyanLight
                )
            }
        }
    }
}

private fun applyCenterCropTransform(
    textureView: TextureView,
    videoWidth: Int,
    videoHeight: Int
) {
    val viewWidth = textureView.width.toFloat()
    val viewHeight = textureView.height.toFloat()
    if (viewWidth <= 0f || viewHeight <= 0f || videoWidth <= 0 || videoHeight <= 0) return

    val scaleX: Float
    val scaleY: Float
    val viewRatio = viewWidth / viewHeight
    val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()

    if (videoRatio > viewRatio) {
        scaleX = videoRatio / viewRatio
        scaleY = 1f
    } else {
        scaleX = 1f
        scaleY = viewRatio / videoRatio
    }

    val matrix = Matrix().apply {
        setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
    }
    textureView.setTransform(matrix)
}
