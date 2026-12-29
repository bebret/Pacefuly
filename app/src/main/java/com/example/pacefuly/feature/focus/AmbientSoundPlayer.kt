package com.example.pacefuly.feature.focus

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pemutar ambient sound yang disintesis langsung di perangkat, jadi tetap
 * berfungsi offline tanpa file audio. Buffer pendek diulang memakai loop
 * point AudioTrack supaya hemat baterai.
 */
internal class AmbientSoundPlayer {

    private var track: AudioTrack? = null
    private var buildJob: Job? = null
    private var fadeJob: Job? = null
    private var current: AmbientSound = AmbientSound.None

    fun setSound(scope: CoroutineScope, sound: AmbientSound, volume: Float = DEFAULT_VOLUME) {
        if (sound == current) return
        current = sound
        buildJob?.cancel()
        fadeJob?.cancel()

        track?.let { previous ->
            track = null
            fadeJob = scope.launch(Dispatchers.Default) { fadeAndRelease(previous, volume) }
        }

        if (sound == AmbientSound.None) return

        buildJob = scope.launch(Dispatchers.Default) {
            val samples = synthesize(sound)
            if (!isActive || current != sound) return@launch

            val fresh = createLoopingTrack(samples) ?: return@launch
            if (!isActive || current != sound) {
                fresh.release()
                return@launch
            }

            track?.release()
            track = fresh
            fresh.setVolume(0f)
            fresh.play()
            fadeIn(fresh, volume)
        }
    }

    fun release() {
        buildJob?.cancel()
        fadeJob?.cancel()
        buildJob = null
        fadeJob = null
        current = AmbientSound.None
        track?.let {
            runCatching { it.stop() }
            runCatching { it.release() }
        }
        track = null
    }

    private suspend fun fadeIn(track: AudioTrack, target: Float) {
        val steps = 18
        for (step in 1..steps) {
            if (this.track !== track) return
            runCatching { track.setVolume(target * step / steps) }
            delay(70)
        }
    }

    private suspend fun fadeAndRelease(track: AudioTrack, from: Float) {
        val steps = 8
        for (step in steps downTo 1) {
            runCatching { track.setVolume(from * step / steps) }
            delay(55)
        }
        runCatching { track.stop() }
        runCatching { track.release() }
    }

    private fun createLoopingTrack(samples: ShortArray): AudioTrack? = runCatching {
        val bufferSize = samples.size * Short.SIZE_BYTES
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(bufferSize)
            .build()
        track.write(samples, 0, samples.size)
        track.setLoopPoints(0, samples.size, -1)
        track
    }.getOrNull()

    private fun synthesize(sound: AmbientSound): ShortArray {
        val count = SAMPLE_RATE * LOOP_SECONDS
        val buffer = FloatArray(count)
        val random = Random(sound.ordinal + 11)
        when (sound) {
            AmbientSound.Rain -> rain(buffer, random)
            AmbientSound.Wind -> wind(buffer, random)
            AmbientSound.Cafe -> cafe(buffer, random)
            AmbientSound.None -> Unit
        }
        return ShortArray(count) { index ->
            (buffer[index].coerceIn(-1f, 1f) * PEAK).toInt().toShort()
        }
    }

    /** Hujan: hiss pita tinggi plus bunyi tetes yang tersebar. */
    private fun rain(out: FloatArray, random: Random) {
        var low = 0f
        for (index in out.indices) {
            val white = random.nextFloat() * 2f - 1f
            low += 0.08f * (white - low)
            out[index] = (white - low) * 0.20f + low * 0.08f
        }
        repeat(80) {
            val start = random.nextInt(out.size)
            val length = (SAMPLE_RATE * (0.03f + random.nextFloat() * 0.05f)).toInt()
            val amp = 0.03f + random.nextFloat() * 0.06f
            val freq = 1400f + random.nextFloat() * 2200f
            for (offset in 0 until length) {
                val frame = ((start + offset) % out.size)
                val envelope = exp(-6f * offset / length)
                out[frame] += sin(TWO_PI * freq * offset / SAMPLE_RATE).toFloat() * envelope * amp
            }
        }
    }

    /** Angin: derau coklat dengan gelombang amplitudo lambat yang mulus saat loop. */
    private fun wind(out: FloatArray, random: Random) {
        var brown = 0f
        val swellHz = 2f / LOOP_SECONDS
        for (index in out.indices) {
            val white = random.nextFloat() * 2f - 1f
            brown = (brown + 0.02f * white) * 0.997f
            val seconds = index.toFloat() / SAMPLE_RATE
            val swell = 0.55f + 0.45f * sin(TWO_PI * swellHz * seconds).toFloat()
            out[index] = brown * 3.2f * 0.34f * swell
        }
    }

    /** Kafe: gemuruh rendah dengan murmur lembut dan denting gelas yang jarang. */
    private fun cafe(out: FloatArray, random: Random) {
        var mid = 0f
        var low = 0f
        val murmurHz = 3f / LOOP_SECONDS
        for (index in out.indices) {
            val white = random.nextFloat() * 2f - 1f
            mid += 0.05f * (white - mid)
            low += 0.01f * (mid - low)
            val seconds = index.toFloat() / SAMPLE_RATE
            val murmur = 0.6f + 0.4f * sin(TWO_PI * murmurHz * seconds + 0.7f).toFloat()
            out[index] = (mid * 0.5f + low * 1.2f) * 0.62f * murmur
        }
        repeat(8) {
            val start = random.nextInt(out.size)
            val length = (SAMPLE_RATE * 0.25f).toInt()
            val freq = 1900f + random.nextFloat() * 1500f
            val amp = 0.015f + random.nextFloat() * 0.015f
            for (offset in 0 until length) {
                val frame = ((start + offset) % out.size)
                val envelope = exp(-10f * offset / length)
                out[frame] += sin(TWO_PI * freq * offset / SAMPLE_RATE).toFloat() * envelope * amp
            }
        }
    }

    private companion object {
        const val SAMPLE_RATE = 22_050
        const val LOOP_SECONDS = 12
        const val PEAK = 32_000f
        const val DEFAULT_VOLUME = 0.38f
        const val TWO_PI = 2.0 * PI
    }
}
