package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.sin

class RetroSoundPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var enabled: Boolean = true

    fun beep(freqHz: Int, durationMs: Int = 120) {
        if (!enabled) return
        scope.launch {
            playSquareWave(freqHz, durationMs)
        }
    }

    fun playNesteggChime() {
        if (!enabled) return
        scope.launch {
            playSquareWave(880, 140)
            playSquareWave(1174, 220)
        }
    }

    fun playPeaceChime() {
        if (!enabled) return
        scope.launch {
            playSquareWave(660, 130)
            playSquareWave(880, 200)
        }
    }

    private fun playSquareWave(freqHz: Int, durationMs: Int) {
        try {
            val sampleRate = 22050
            val count = (sampleRate * (durationMs / 1000.0)).toInt().coerceAtLeast(1)
            val samples = ShortArray(count)
            val amplitude = 1600.0
            for (i in 0 until count) {
                val angle = 2.0 * Math.PI * i * freqHz / sampleRate
                val env = 1.0 - (i.toDouble() / count)
                val square = if (sin(angle) >= 0.0) 1.0 else -1.0
                samples[i] = (square * amplitude * env).toInt().toShort()
            }
            val bufferBytes = count * 2
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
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
                .setBufferSizeInBytes(maxOf(minBuf, bufferBytes))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, count)
            track.play()
            Thread.sleep(durationMs.toLong() + 30L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // AudioTrack may be unavailable in headless unit test environments
        }
    }
}
