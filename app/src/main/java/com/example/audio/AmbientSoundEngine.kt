package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.AmbientSoundType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Fully offline procedural audio synthesizer using Android AudioTrack.
 * Generates soft ambient soundscapes (rain, ocean waves, brown noise, wind, singing bowl)
 * with zero external audio files or internet access.
 */
class AmbientSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var playbackJob: Job? = null

    @Volatile
    private var targetVolume: Float = 0.6f

    @Volatile
    private var fadeMultiplier: Float = 1.0f

    @Volatile
    private var currentSound: AmbientSoundType? = null

    fun play(type: AmbientSoundType, volume: Float = targetVolume) {
        stop()
        targetVolume = volume.coerceIn(0f, 1f)
        fadeMultiplier = 1.0f
        currentSound = type

        playbackJob = scope.launch {
            val sampleRate = 22050
            val chunkSamples = 1024
            val minBufferBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(chunkSamples * 4)

            val track = runCatching {
                AudioTrack.Builder()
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
                    .setBufferSizeInBytes(minBufferBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            val buffer = ShortArray(chunkSamples)
            var lastBrown = 0.0
            var lp1 = 0.0
            var lp2 = 0.0
            var b0 = 0.0
            var b1 = 0.0
            var b2 = 0.0
            var sampleIndex = 0L
            var currentGain = 0.0

            try {
                track.play()
                while (isActive) {
                    val goalGain = (targetVolume * fadeMultiplier).toDouble()
                    for (i in 0 until chunkSamples) {
                        currentGain += (goalGain - currentGain) * 0.0008
                        val t = sampleIndex.toDouble() / sampleRate
                        val raw = when (type) {
                            AmbientSoundType.BROWN_NOISE -> {
                                val white = Random.nextDouble(-1.0, 1.0)
                                lastBrown = (lastBrown + 0.024 * white) / 1.024
                                (lastBrown * 3.4).coerceIn(-0.9, 0.9)
                            }
                            AmbientSoundType.RAIN -> {
                                // Pink-ish noise with subtle droplet shimmer
                                val white = Random.nextDouble(-1.0, 1.0)
                                b0 = 0.997 * b0 + white * 0.029
                                b1 = 0.985 * b1 + white * 0.032
                                b2 = 0.950 * b2 + white * 0.048
                                val pink = (b0 + b1 + b2 + white * 0.08) * 1.4
                                lp1 += 0.22 * (pink - lp1)
                                val drop = if (Random.nextDouble() < 0.0009) {
                                    Random.nextDouble(-0.35, 0.35)
                                } else 0.0
                                ((lp1 + drop) * 0.72).coerceIn(-0.9, 0.9)
                            }
                            AmbientSoundType.OCEAN -> {
                                val white = Random.nextDouble(-1.0, 1.0)
                                lastBrown = (lastBrown + 0.03 * white) / 1.03
                                lp1 += 0.09 * (lastBrown * 3.0 + white * 0.22 - lp1)
                                val wave = 0.32 + 0.68 * (0.5 + 0.5 * sin(2.0 * PI * t / 11.0))
                                val subWave = 0.85 + 0.15 * sin(2.0 * PI * t / 7.3)
                                (lp1 * wave * subWave * 1.35).coerceIn(-0.9, 0.9)
                            }
                            AmbientSoundType.WIND -> {
                                val white = Random.nextDouble(-1.0, 1.0)
                                lp1 += 0.06 * (white - lp1)
                                lp2 += 0.02 * (lp1 - lp2)
                                val breeze = lp1 - lp2
                                val swell = 0.4 + 0.6 * (0.5 + 0.5 * sin(2.0 * PI * t / 9.5))
                                (breeze * 2.8 * swell).coerceIn(-0.9, 0.9)
                            }
                            AmbientSoundType.SINGING_BOWL -> {
                                val f1 = 174.0 // grounding warm drone
                                val f2 = 175.4 // soft 1.4 Hz shimmer
                                val f3 = 348.0 // gentle octave
                                val env = 0.65 + 0.35 * (0.5 + 0.5 * sin(2.0 * PI * t / 8.0))
                                val tone = (
                                    0.46 * sin(2.0 * PI * f1 * t) +
                                        0.34 * sin(2.0 * PI * f2 * t) +
                                        0.16 * sin(2.0 * PI * f3 * t)
                                    ) * env
                                (tone * 0.48).coerceIn(-0.9, 0.9)
                            }
                        }
                        buffer[i] = (raw * currentGain * 22000.0).toInt().coerceIn(-32767, 32767).toShort()
                        sampleIndex++
                    }
                    track.write(buffer, 0, chunkSamples)
                }
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    fun setVolume(volume: Float) {
        targetVolume = volume.coerceIn(0f, 1f)
    }

    fun setFadeMultiplier(multiplier: Float) {
        fadeMultiplier = multiplier.coerceIn(0f, 1f)
    }

    fun stop() {
        currentSound = null
        playbackJob?.cancel()
        playbackJob = null
    }

    fun playGentleChime() {
        scope.launch {
            val sampleRate = 22050
            val durationMs = 1100
            val totalSamples = (sampleRate * durationMs) / 1000
            val samples = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                val attack = (t / 0.03).coerceAtMost(1.0)
                val decay = kotlin.math.exp(-3.4 * t)
                val wave = 0.55 * sin(2.0 * PI * 432.0 * t) +
                    0.30 * sin(2.0 * PI * 648.0 * t) +
                    0.15 * sin(2.0 * PI * 864.0 * t)
                samples[i] = (wave * attack * decay * 14000.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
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
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            }.getOrNull() ?: return@launch

            try {
                track.write(samples, 0, samples.size)
                track.play()
                kotlinx.coroutines.delay(durationMs.toLong() + 150L)
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }
}
