package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

enum class GlassSoundType {
    HOVER,
    DOCK,
    CLICK,
    ALARM
}

/**
 * Synthesizes soft crystalline UI chimes and realistic quiet keyboard keystroke sounds
 * directly in memory without bundling external audio files.
 */
object GlassSoundEngine {
    private const val SAMPLE_RATE = 22050
    private val PENTATONIC = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.00, 1046.50)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var enabled: Boolean = true

    @Volatile
    private var lastPlayMs: Long = 0L

    @Volatile
    private var lastKeystrokeMs: Long = 0L

    @Volatile
    private var noteIdx: Int = 0

    // Pre-synthesized bank of realistic soft laptop/mechanical keystrokes (zero GC churn while typing)
    private val keystrokeBank: List<ShortArray> by lazy {
        val configs = listOf(
            KeyConfig(bodyFreq = 195.0, clickFreq = 2650.0, durationSec = 0.026, gain = 0.22, seed = 101),
            KeyConfig(bodyFreq = 212.0, clickFreq = 2900.0, durationSec = 0.024, gain = 0.20, seed = 202),
            KeyConfig(bodyFreq = 182.0, clickFreq = 2400.0, durationSec = 0.027, gain = 0.21, seed = 303),
            KeyConfig(bodyFreq = 228.0, clickFreq = 3150.0, durationSec = 0.023, gain = 0.19, seed = 404),
            KeyConfig(bodyFreq = 204.0, clickFreq = 2780.0, durationSec = 0.025, gain = 0.21, seed = 505),
            KeyConfig(bodyFreq = 188.0, clickFreq = 2520.0, durationSec = 0.026, gain = 0.20, seed = 606)
        )
        configs.map { synthRealisticKeystroke(it) }
    }

    private val spacebarSound: ShortArray by lazy {
        synthRealisticKeystroke(
            KeyConfig(bodyFreq = 138.0, clickFreq = 1750.0, durationSec = 0.036, gain = 0.24, seed = 909)
        )
    }

    private data class KeyConfig(
        val bodyFreq: Double,
        val clickFreq: Double,
        val durationSec: Double,
        val gain: Double,
        val seed: Int
    )

    fun play(type: GlassSoundType = GlassSoundType.CLICK) {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if ((type == GlassSoundType.HOVER || type == GlassSoundType.DOCK) && now - lastPlayMs < 95L) {
            return
        }
        lastPlayMs = now

        scope.launch {
            runCatching {
                val pcm = when (type) {
                    GlassSoundType.HOVER -> {
                        val f = PENTATONIC[noteIdx++ % PENTATONIC.size]
                        synthDrop(f, 0.16, 0.10, f * 1.04)
                    }
                    GlassSoundType.DOCK -> {
                        val f = PENTATONIC[(noteIdx++ + 2) % PENTATONIC.size]
                        synthDrop(f, 0.22, 0.13, f * 1.06)
                    }
                    GlassSoundType.CLICK -> {
                        mix(
                            synthDrop(523.25, 0.16, 0.14, 659.25),
                            synthDrop(783.99, 0.22, 0.10, 880.00, delaySec = 0.03)
                        )
                    }
                    GlassSoundType.ALARM -> {
                        val a = synthDrop(523.25, 0.28, 0.14, 523.25)
                        val b = synthDrop(659.25, 0.30, 0.12, 659.25, delaySec = 0.08)
                        val c = synthDrop(783.99, 0.36, 0.11, 783.99, delaySec = 0.16)
                        val d = synthDrop(1046.50, 0.44, 0.10, 1046.50, delaySec = 0.24)
                        mix(mix(a, b), mix(c, d))
                    }
                }
                playPcm(pcm)
            }
        }
    }

    /**
     * Plays a subtle, realistic tactile keyboard press sound while Alpha B types.
     * Throttled softly to sound natural and never clip or stack unpleasantly.
     */
    fun playKeystroke(isSpace: Boolean = false) {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (now - lastKeystrokeMs < 46L) return
        lastKeystrokeMs = now

        scope.launch {
            runCatching {
                val pcm = if (isSpace) {
                    spacebarSound
                } else {
                    val idx = Random.nextInt(keystrokeBank.size)
                    keystrokeBank[idx]
                }
                playPcm(pcm)
            }
        }
    }

    /**
     * Models a physical keycap strike:
     * 1) Ultra-short band-shaped micro-noise transient (plastic/switch tactile snap)
     * 2) Rapidly damped resonant keycap/chassis thock
     * 3) Tiny secondary bottom-out bounce click 4ms later
     */
    private fun synthRealisticKeystroke(cfg: KeyConfig): ShortArray {
        val totalSamples = (cfg.durationSec * SAMPLE_RATE).toInt().coerceAtLeast(120)
        val out = ShortArray(totalSamples)
        val rng = Random(cfg.seed)
        var lowPassNoise = 0.0
        var prevRaw = 0.0
        var bodyPhase = 0.0
        var snapPhase = 0.0

        for (i in 0 until totalSamples) {
            val tSec = i.toDouble() / SAMPLE_RATE
            val p = i.toDouble() / totalSamples.toDouble()

            // Crisp tactile snap transient (decays in ~3.5ms)
            val rawNoise = rng.nextDouble(-1.0, 1.0)
            lowPassNoise = lowPassNoise * 0.58 + rawNoise * 0.42
            val highBandNoise = rawNoise - prevRaw
            prevRaw = rawNoise
            val snapEnv = exp(-tSec * 620.0)
            val snap = (highBandNoise * 0.55 + lowPassNoise * 0.45) * snapEnv

            // Keycap click harmonic ping (decays in ~4ms)
            snapPhase += 2.0 * PI * cfg.clickFreq / SAMPLE_RATE
            val clickPing = sin(snapPhase) * exp(-tSec * 520.0) * 0.32

            // Warm damped chassis thock (gives realistic body instead of harsh tick)
            val bodyFreqSweep = cfg.bodyFreq * (1.0 - 0.25 * p)
            bodyPhase += 2.0 * PI * bodyFreqSweep / SAMPLE_RATE
            val bodyEnv = exp(-tSec * 145.0)
            val body = sin(bodyPhase) * bodyEnv * 0.62

            // Subtle micro-bounce 4.5ms after initial hit
            val bounceDt = tSec - 0.0045
            val bounce = if (bounceDt > 0.0) {
                rawNoise * exp(-bounceDt * 750.0) * 0.22
            } else {
                0.0
            }

            // Very soft attack ramp (0.3ms) to prevent digital pop
            val attack = (i / (SAMPLE_RATE * 0.0003)).coerceAtMost(1.0)
            val sample = (snap * 0.72 + clickPing + body + bounce) * attack * cfg.gain
            out[i] = (sample * Short.MAX_VALUE)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return out
    }

    private fun synthDrop(
        startFreq: Double,
        durationSec: Double,
        volume: Double,
        endFreq: Double,
        delaySec: Double = 0.0
    ): ShortArray {
        val delaySamples = (delaySec * SAMPLE_RATE).toInt()
        val activeSamples = (durationSec * SAMPLE_RATE).toInt()
        val out = ShortArray(delaySamples + activeSamples)
        var phase = 0.0
        var overPhase = 0.0
        for (i in 0 until activeSamples) {
            val p = i.toDouble() / activeSamples.toDouble()
            val freq = startFreq * (endFreq / startFreq).pow(p)
            phase += 2.0 * PI * freq / SAMPLE_RATE
            overPhase += 2.0 * PI * (freq * 2.005) / SAMPLE_RATE
            val attack = (i / (SAMPLE_RATE * 0.012)).coerceAtMost(1.0)
            val decay = exp(-p * 5.2)
            val sample = (sin(phase) + 0.16 * sin(overPhase)) * attack * decay * volume
            out[delaySamples + i] = (sample * Short.MAX_VALUE)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return out
    }

    private fun mix(a: ShortArray, b: ShortArray): ShortArray {
        val len = maxOf(a.size, b.size)
        val out = ShortArray(len)
        for (i in 0 until len) {
            val v = (if (i < a.size) a[i].toInt() else 0) + (if (i < b.size) b[i].toInt() else 0)
            out[i] = v.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun playPcm(pcm: ShortArray) {
        val bufferBytes = pcm.size * 2
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferBytes)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(pcm, 0, pcm.size)
        track.setNotificationMarkerPosition(pcm.size)
        track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
            override fun onMarkerReached(t: AudioTrack?) {
                runCatching { t?.release() }
            }
            override fun onPeriodicNotification(t: AudioTrack?) = Unit
        })
        track.play()
    }
}
