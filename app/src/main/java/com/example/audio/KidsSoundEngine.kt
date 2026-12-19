package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class KidsSoundEngine(context: Context) : TextToSpeech.OnInitListener {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var voiceEnabled: Boolean = true

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            tts?.setPitch(1.18f)
            tts?.setSpeechRate(0.95f)
            ttsReady = true
        }
    }

    fun speak(text: String) {
        if (!voiceEnabled || !ttsReady) return
        runCatching {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "zoocalc_${System.nanoTime()}")
        }
    }

    fun playDigit(digit: Int) {
        val scale = doubleArrayOf(
            261.63, // C4
            293.66, // D4
            329.63, // E4
            349.23, // F4
            392.00, // G4
            440.00, // A4
            493.88, // B4
            523.25, // C5
            587.33, // D5
            659.25  // E5
        )
        val freq = scale[digit.coerceIn(0, 9)]
        playNotes(listOf(freq to 120))
    }

    fun playCountPop(count: Int) {
        val base = 330.0 + ((count.coerceAtLeast(1) - 1) % 10) * 42.0
        playNotes(listOf(base to 95))
    }

    fun playOperator() {
        playNotes(listOf(440.0 to 70, 554.37 to 90))
    }

    fun playClear() {
        playNotes(listOf(420.0 to 75, 310.0 to 95))
    }

    fun playSuccessFanfare() {
        playNotes(
            listOf(
                523.25 to 95,
                659.25 to 95,
                783.99 to 110,
                1046.50 to 210
            )
        )
    }

    fun playGentleBoing() {
        playNotes(listOf(280.0 to 110, 220.0 to 130))
    }

    fun playBuddyChime() {
        playNotes(listOf(587.33 to 80, 783.99 to 120))
    }

    private fun playNotes(notes: List<Pair<Double, Int>>) {
        if (!soundEnabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
                if (totalSamples <= 0) return@runCatching
                val pcm = ShortArray(totalSamples)
                var offset = 0
                for ((freq, durationMs) in notes) {
                    val count = (sampleRate * durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val attack = (i / 120.0).coerceAtMost(1.0)
                        val decay = exp(-6.5 * t)
                        val wave = sin(2.0 * PI * freq * t) + 0.25 * sin(4.0 * PI * freq * t)
                        val sample = (wave * attack * decay * 0.42 * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        pcm[offset + i] = sample.toShort()
                    }
                    offset += count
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
                val totalMs = notes.sumOf { it.second } + 80L
                Thread.sleep(totalMs)
                track.stop()
                track.release()
            }
        }
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        scope.cancel()
    }
}
