package com.lumetime.app.core

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.Random
import kotlin.concurrent.thread

/**
 * Zero-asset procedural warm brown-noise generator using Android AudioTrack.
 * Generates soft soothing ambient noise purely in memory while active and stops immediately on dismiss.
 */
object FocusAmbientSoundEngine {

    @Volatile
    private var playing: Boolean = false
    private var workerThread: Thread? = null

    fun isPlaying(): Boolean = playing

    fun toggle(): Boolean {
        if (playing) {
            stop()
            return false
        }
        start()
        return true
    }

    @Synchronized
    fun start() {
        if (playing) return
        playing = true
        workerThread = thread(start = true, isDaemon = true, name = "LumeTimeBrownNoise") {
            val sampleRate = 22050
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            var track: AudioTrack? = null
            try {
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()
                val shortBuf = ShortArray(minBuf / 2)
                val rng = Random()
                var lastOut = 0.0
                while (playing) {
                    for (i in shortBuf.indices) {
                        val white = rng.nextDouble() * 2.0 - 1.0
                        lastOut = (lastOut + 0.025 * white) / 1.025
                        val clamped = (lastOut * 2.2).coerceIn(-0.6, 0.6)
                        shortBuf[i] = (clamped * 3200.0).toInt().toShort()
                    }
                    if (playing) {
                        track.write(shortBuf, 0, shortBuf.size)
                    }
                }
            } catch (_: Throwable) {
                playing = false
            } finally {
                runCatching { track?.stop() }
                runCatching { track?.release() }
            }
        }
    }

    @Synchronized
    fun stop() {
        playing = false
        workerThread = null
    }
}
