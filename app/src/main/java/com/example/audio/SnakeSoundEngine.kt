package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SnakeSoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var enabled: Boolean = true

    fun playEat() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(587.33, 65, 0.28), // D5
                ToneSpec(880.00, 95, 0.30)  // A5
            )
        )
    }

    fun playTurn() {
        if (!enabled) return
        playSequence(listOf(ToneSpec(320.0, 28, 0.10)))
    }

    fun playButton() {
        if (!enabled) return
        playSequence(listOf(ToneSpec(520.0, 42, 0.16)))
    }

    fun playLevelComplete() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(523.25, 85, 0.26),  // C5
                ToneSpec(659.25, 85, 0.26),  // E5
                ToneSpec(783.99, 95, 0.28),  // G5
                ToneSpec(1046.50, 190, 0.30) // C6
            )
        )
    }

    fun playGameOver() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(392.00, 110, 0.24), // G4
                ToneSpec(349.23, 120, 0.24), // F4
                ToneSpec(293.66, 130, 0.24), // D4
                ToneSpec(220.00, 220, 0.26)  // A3
            )
        )
    }

    fun release() {
        scope.cancel()
    }

    private fun playSequence(notes: List<ToneSpec>) {
        scope.launch {
            try {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@launch

                val pcm = ShortArray(totalSamples)
                var offset = 0
                for (note in notes) {
                    val count = (sampleRate * note.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val progress = i.toDouble() / count.coerceAtLeast(1)
                        val attack = (progress * 14.0).coerceAtMost(1.0)
                        val decay = exp(-progress * 3.6)
                        val envelope = attack * decay
                        val wave = sin(2.0 * PI * note.freqHz * t) +
                            0.22 * sin(4.0 * PI * note.freqHz * t)
                        val sample = (wave * envelope * note.volume * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        pcm[offset + i] = sample.toShort()
                    }
                    offset += count
                }

                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val byteSize = maxOf(minBuf, pcm.size * 2)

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
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = notes.sumOf { it.durationMs.toLong() } + 80L
                kotlinx.coroutines.delay(sleepMs)
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Gracefully ignore audio errors on devices/emulators without audio output
            }
        }
    }

    private data class ToneSpec(
        val freqHz: Double,
        val durationMs: Int,
        val volume: Double
    )
}
