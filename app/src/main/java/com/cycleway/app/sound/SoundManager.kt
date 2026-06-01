package com.cycleway.app.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin

class SoundManager(context: Context) {

    enum class SoundEvent {
        TURN_UPCOMING,
        TURN_NOW,
        BACK_ON_TRACK,
        PROXIMITY_NEAR,
        ARRIVED
    }

    private var soundEnabled = true
    private val sampleRate = 44100
    private val audioTracks = mutableMapOf<SoundEvent, List<AudioTrack>>()

    init {
        buildAllTracks()
    }

    private fun buildAllTracks() {
        audioTracks[SoundEvent.TURN_UPCOMING] = listOf(
            buildAudioTrack(generateTone(880f, 120, 0.5f))
        )
        audioTracks[SoundEvent.TURN_NOW] = listOf(
            buildAudioTrack(generateTone(1046f, 150, 0.75f)),
            buildAudioTrack(generateTone(1046f, 150, 0.75f))
        )
        audioTracks[SoundEvent.BACK_ON_TRACK] = listOf(
            buildAudioTrack(generateTone(659f, 100, 0.55f)),
            buildAudioTrack(generateTone(784f, 100, 0.55f)),
            buildAudioTrack(generateTone(1046f, 100, 0.55f))
        )
        audioTracks[SoundEvent.PROXIMITY_NEAR] = listOf(
            buildAudioTrack(generateTone(1174f, 200, 0.45f))
        )
        audioTracks[SoundEvent.ARRIVED] = listOf(
            buildAudioTrack(generateTone(1046f, 180, 0.7f)),
            buildAudioTrack(generateTone(1174f, 180, 0.7f)),
            buildAudioTrack(generateTone(1318f, 180, 0.7f)),
            buildAudioTrack(generateTone(1568f, 180, 0.7f))
        )
    }

    suspend fun play(event: SoundEvent) {
        if (!soundEnabled) return

        withContext(Dispatchers.Default) {
            val tracks = audioTracks[event] ?: return@withContext
            when (event) {
                SoundEvent.TURN_UPCOMING -> playSingleTone(tracks[0])
                SoundEvent.TURN_NOW -> {
                    playSingleTone(tracks[0])
                    delay(80)
                    playSingleTone(tracks[1])
                }
                SoundEvent.BACK_ON_TRACK -> {
                    playSingleTone(tracks[0])
                    delay(80)
                    playSingleTone(tracks[1])
                    delay(80)
                    playSingleTone(tracks[2])
                }
                SoundEvent.PROXIMITY_NEAR -> playSingleTone(tracks[0])
                SoundEvent.ARRIVED -> {
                    playSingleTone(tracks[0])
                    delay(100)
                    playSingleTone(tracks[1])
                    delay(100)
                    playSingleTone(tracks[2])
                    delay(300)
                    playSingleTone(tracks[3])
                }
            }
        }
    }

    private fun playSingleTone(track: AudioTrack) {
        track.play()
        Thread.sleep(track.bufferSizeInFrames * 1000L / sampleRate + 50)
        track.stop()
        track.flush()
    }

    private fun generateTone(
        frequencyHz: Float,
        durationMs: Int,
        amplitudeFraction: Float = 0.6f,
        fadeInMs: Int = 10,
        fadeOutMs: Int = 30
    ): ShortArray {
        val numSamples = (sampleRate * durationMs / 1000.0).toInt()
        val samples = ShortArray(numSamples)
        val fadeInSamples = (sampleRate * fadeInMs / 1000.0).toInt()
        val fadeOutSamples = (sampleRate * fadeOutMs / 1000.0).toInt()

        for (i in samples.indices) {
            val raw = sin(2.0 * PI * frequencyHz * i / sampleRate)
            val envelope = when {
                i < fadeInSamples -> i.toDouble() / fadeInSamples
                i > numSamples - fadeOutSamples -> (numSamples - i).toDouble() / fadeOutSamples
                else -> 1.0
            }
            samples[i] = (raw * envelope * amplitudeFraction * Short.MAX_VALUE).toInt().toShort()
        }
        return samples
    }

    private fun buildAudioTrack(samples: ShortArray): AudioTrack {
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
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
        track.write(samples, 0, samples.size, AudioTrack.WRITE_BLOCKING)
        return track
    }

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
    }

    fun release() {
        audioTracks.values.flatten().forEach { it.release() }
        audioTracks.clear()
    }
}
