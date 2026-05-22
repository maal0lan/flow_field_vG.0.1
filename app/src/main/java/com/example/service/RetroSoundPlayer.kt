package com.example.service

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

object RetroSoundPlayer {
    private const val SAMPLE_RATE = 22050
    private var isMusicPlaying = false
    private var musicJob: Job? = null
    var isSoundEnabledCallback: () -> Boolean = { true }

    // Wave Types
    private const val WAVE_SQUARE = 0
    private const val WAVE_TRIANGLE = 1
    private const val WAVE_SINE = 2

    /**
     * Play a sequence of notes.
     * Each pair is (Frequency in Hz, Duration in Ms).
     */
    fun playSoundEffect(notes: List<Pair<Float, Int>>, waveType: Int = WAVE_SQUARE) {
        if (!isSoundEnabledCallback()) return
        Thread {
            try {
                val totalDurationMs = notes.sumOf { it.second }
                val numSamples = (SAMPLE_RATE * (totalDurationMs / 1000.0)).toInt()
                if (numSamples <= 0) return@Thread
                val buffer = ShortArray(numSamples)

                var sampleIndex = 0
                for ((freq, durMs) in notes) {
                    val durSamples = (SAMPLE_RATE * (durMs / 1000.0)).toInt()
                    val angularFrequency = 2.0 * Math.PI * freq / SAMPLE_RATE
                    for (i in 0 until durSamples) {
                        if (sampleIndex >= numSamples) break
                        
                        val angle = angularFrequency * i
                        val value = when (waveType) {
                            WAVE_SQUARE -> {
                                if (sin(angle) >= 0.0) 6000.toShort() else (-6000).toShort()
                            }
                            WAVE_TRIANGLE -> {
                                val normAngle = (angle % (2.0 * Math.PI)) / (2.0 * Math.PI)
                                val triVal = if (normAngle < 0.25) {
                                    normAngle * 4.0
                                } else if (normAngle < 0.75) {
                                    2.0 - (normAngle * 4.0)
                                } else {
                                    (normAngle * 4.0) - 4.0
                                }
                                (triVal * 7000).toInt().toShort()
                            }
                            else -> {
                                (sin(angle) * 7000).toInt().toShort()
                            }
                        }
                        buffer[sampleIndex++] = value
                    }
                }

                val audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                audioTrack.write(buffer, 0, sampleIndex)
                audioTrack.play()
                
                Thread.sleep(totalDurationMs.toLong() + 50)
                audioTrack.stop()
                audioTrack.release()
            } catch (e: Exception) {
                Log.e("RetroSoundPlayer", "Error synthesizing sound effect", e)
            }
        }.start()
    }

    /**
     * Starts looping chiptune music on a background execution thread.
     */
    fun startChiptuneMusic(scope: CoroutineScope) {
        if (isMusicPlaying) return
        isMusicPlaying = true
        musicJob = scope.launch(Dispatchers.Default) {
            // High-tempo playful retro base arpeggio (C Major -> A minor -> F Major -> G Major)
            val baseMelody = listOf(
                // C Major
                261.63f, 329.63f, 392.00f, 523.25f, 392.00f, 329.63f,
                // A minor
                220.00f, 261.63f, 329.63f, 440.00f, 329.63f, 261.63f,
                // F Major
                174.61f, 220.00f, 261.63f, 349.23f, 261.63f, 220.00f,
                // G Major
                196.00f, 246.94f, 293.66f, 392.00f, 293.66f, 246.94f
            )

            while (isMusicPlaying) {
                if (!isSoundEnabledCallback()) {
                    delay(500)
                    continue
                }
                for (note in baseMelody) {
                    if (!isMusicPlaying) break
                    if (!isSoundEnabledCallback()) {
                        delay(200)
                        continue
                    }
                    // Play a quick triangle-wave bass/arpeggio note (triangle wave sounds smooth/retro)
                    playQuickSynthNote(note, 180, WAVE_TRIANGLE)
                    delay(200)
                }
            }
        }
    }

    /**
     * Stop background chiptune music.
     */
    fun stopChiptuneMusic() {
        isMusicPlaying = false
        musicJob?.cancel()
        musicJob = null
    }

    private fun playQuickSynthNote(freq: Float, durMs: Int, waveType: Int) {
        try {
            val numSamples = (SAMPLE_RATE * (durMs / 1000.0)).toInt()
            if (numSamples <= 0) return
            val buffer = ShortArray(numSamples)
            val angularFrequency = 2.0 * Math.PI * freq / SAMPLE_RATE

            for (i in 0 until numSamples) {
                val angle = angularFrequency * i
                val value = when (waveType) {
                    WAVE_SQUARE -> if (sin(angle) >= 0) 1500.toShort() else (-1500).toShort() // low level
                    WAVE_TRIANGLE -> {
                        val normAngle = (angle % (2.0 * Math.PI)) / (2.0 * Math.PI)
                        val triVal = if (normAngle < 0.25) normAngle * 4.0 else if (normAngle < 0.75) 2.0 - (normAngle * 4.0) else (normAngle * 4.0) - 4.0
                        (triVal * 1600).toInt().toShort() // low level chiptune music volume
                    }
                    else -> (sin(angle) * 1200).toInt().toShort()
                }
                buffer[i] = value
            }

            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()
            Thread {
                try {
                    Thread.sleep(durMs.toLong() + 30)
                    audioTrack.stop()
                    audioTrack.release()
                } catch (e: Exception) {}
            }.start()
        } catch (e: Exception) {}
    }

    // Preset Sound: Start Timer (ascend chord)
    fun playStartTimer() {
        playSoundEffect(
            listOf(
                Pair(523.25f, 70), // C5
                Pair(659.25f, 70), // E5
                Pair(783.99f, 70), // G5
                Pair(1046.50f, 150) // C6
            ), WAVE_SQUARE
        )
    }

    // Preset Sound: Stop/Pause Timer (descend chord)
    fun playStopTimer() {
        playSoundEffect(
            listOf(
                Pair(783.99f, 70), // G5
                Pair(659.25f, 70), // E5
                Pair(523.25f, 150) // C5
            ), WAVE_SQUARE
        )
    }

    // Preset Sound: Focus Quest Complete! (Level Up Epic Fanfare)
    fun playFocusComplete() {
        playSoundEffect(
            listOf(
                Pair(523.25f, 90), // C5
                Pair(523.25f, 90), 
                Pair(523.25f, 90), 
                Pair(659.25f, 140), // E5
                Pair(523.25f, 140), 
                Pair(659.25f, 140), 
                Pair(783.99f, 250), // G5
                Pair(1046.50f, 400) // C6
            ), WAVE_SQUARE
        )
    }

    // Preset Sound: Break Complete! (Cheerful digital chime)
    fun playBreakComplete() {
        playSoundEffect(
            listOf(
                Pair(659.25f, 100), // E5
                Pair(783.99f, 100), // G5
                Pair(1046.50f, 100), // C6
                Pair(1318.51f, 250) // E6
            ), WAVE_SQUARE
        )
    }

    // Preset Sound: Task Mark Completed (Level Up single chiptune ping)
    fun playTaskComplete() {
        playSoundEffect(
            listOf(
                Pair(440.00f, 60), // A4
                Pair(554.37f, 60), // C#5
                Pair(659.25f, 60), // E5
                Pair(880.00f, 180) // A5
            ), WAVE_TRIANGLE
        )
    }

    // Preset Sound: General UI tap/add (pleasant digital click)
    fun playUiClick() {
        playSoundEffect(
            listOf(
                Pair(880.00f, 30),
                Pair(1200.00f, 40)
            ), WAVE_SQUARE
        )
    }
}
