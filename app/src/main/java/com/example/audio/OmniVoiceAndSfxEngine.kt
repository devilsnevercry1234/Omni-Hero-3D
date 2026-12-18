package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

/**
 * Character voice synthesis using on-device Android TextToSpeech with unique
 * pitch/rate profiles per alien, Ben, Gwen, Max, Kevin, Azmuth, Rook, and all villains,
 * paired with procedural PCM AudioTrack SFX for crisp Omnitrix & combat audio.
 */
class OmniVoiceAndSfxEngine(
    context: Context,
    private val onCaption: (speaker: String, text: String) -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    var voiceEnabled: Boolean = true
    var soundEnabled: Boolean = true

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                ttsReady = true
            }
        }
    }

    fun speak(speaker: String, text: String, pitch: Float = 1.0f, rate: Float = 1.05f, interrupt: Boolean = true) {
        onCaption(speaker, text)
        if (!voiceEnabled || !ttsReady) return
        try {
            tts?.setPitch(pitch.coerceIn(0.42f, 1.85f))
            tts?.setSpeechRate(rate.coerceIn(0.75f, 1.45f))
            val mode = if (interrupt) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            tts?.speak(text, mode, null, "omni_${System.nanoTime()}")
        } catch (_: Exception) {
        }
    }

    fun playDialClick() = playToneSweep(680f, 1180f, 55, 0.22f)
    fun playTransformSlam() {
        playToneSweep(240f, 880f, 180, 0.35f)
        scope.launch {
            kotlinx.coroutines.delay(90)
            playToneSweep(980f, 160f, 260, 0.30f)
        }
    }
    fun playStrikeHit(combo: Int = 1) {
        val base = 160f + (combo.coerceAtMost(8) * 28f)
        playToneSweep(base, 65f, 85, 0.32f)
    }
    fun playSpecialBlast() = playToneSweep(520f, 180f, 210, 0.34f)
    fun playUltimateNova() {
        playToneSweep(140f, 1100f, 260, 0.36f)
        scope.launch {
            kotlinx.coroutines.delay(140)
            playToneSweep(620f, 95f, 360, 0.38f)
        }
    }
    fun playBossRoar() = playToneSweep(140f, 58f, 420, 0.40f)
    fun playDodge() = playToneSweep(340f, 620f, 95, 0.18f)
    fun playCoin() = playToneSweep(880f, 1320f, 90, 0.22f)
    fun playVictory() {
        scope.launch {
            playToneSync(523f, 523f, 110, 0.26f)
            playToneSync(659f, 659f, 110, 0.26f)
            playToneSync(784f, 784f, 130, 0.28f)
            playToneSync(1046f, 1046f, 260, 0.32f)
        }
    }
    fun playAchievement() {
        scope.launch {
            playToneSync(784f, 988f, 120, 0.24f)
            playToneSync(1046f, 1318f, 220, 0.28f)
        }
    }

    private fun playToneSweep(startHz: Float, endHz: Float, durationMs: Int, volume: Float) {
        if (!soundEnabled) return
        scope.launch { playToneSync(startHz, endHz, durationMs, volume) }
    }

    private fun playToneSync(startHz: Float, endHz: Float, durationMs: Int, volume: Float) {
        if (!soundEnabled) return
        try {
            val sampleRate = 22050
            val numSamples = (sampleRate * (durationMs / 1000f)).toInt().coerceAtLeast(120)
            val pcm = ShortArray(numSamples)
            var phase = 0.0
            for (i in 0 until numSamples) {
                val t = i.toFloat() / numSamples
                val freq = startHz + (endHz - startHz) * t
                phase += 2.0 * PI * freq / sampleRate
                val env = (1f - t) * (if (t < 0.08f) t / 0.08f else 1f)
                pcm[i] = (sin(phase) * Short.MAX_VALUE * volume * env).toInt().toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((durationMs + 40).toLong())
            track.stop()
            track.release()
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }
}
