package com.example.player

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.util.Log
import com.example.data.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Reproductor híbrido real:
 * - Si la canción tiene `audioUrl` HTTPS válida, utiliza Android `MediaPlayer` para reproducir audio real.
 * - Si la canción es una maqueta DEMO sin URL externa, genera un loop ambiental cálido sintetizado
 *   vía `AudioTrack` en tiempo real para que el usuario pruebe controles, progreso y volumen honestamente.
 */
class AudioPlayerEngine(
    private val onProgressUpdate: (positionSec: Int, durationSec: Int) -> Unit,
    private val onTrackCompleted: () -> Unit,
    private val onStatusUpdate: (isBuffering: Boolean, isStreamAudio: Boolean, error: String?) -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var mediaPlayer: MediaPlayer? = null
    private var synthJob: Job? = null
    private var progressJob: Job? = null

    @Volatile
    private var currentVolume: Float = 0.75f

    @Volatile
    private var synthPlaying: Boolean = false

    @Volatile
    private var synthPositionSamples: Long = 0L

    @Volatile
    private var currentDurationSec: Int = 90

    private var usingStreamMode: Boolean = false

    fun loadAndPlay(song: Song) {
        stopInternal()
        currentDurationSec = song.durationSeconds.toInt().coerceAtLeast(30)
        val url = song.audioUrl.trim()
        if (url.startsWith("https://") || url.startsWith("http://")) {
            startStream(url)
        } else {
            startDemoSynth(currentDurationSec)
        }
    }

    private fun startStream(url: String) {
        usingStreamMode = true
        onStatusUpdate(true, true, null)
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setVolume(currentVolume, currentVolume)
                setOnPreparedListener { player ->
                    val dur = (player.duration / 1000).coerceAtLeast(1)
                    currentDurationSec = dur
                    onStatusUpdate(false, true, null)
                    player.start()
                    startStreamProgressLoop()
                }
                setOnCompletionListener {
                    onTrackCompleted()
                }
                setOnErrorListener { _, what, extra ->
                    Log.w("AudioPlayerEngine", "MediaPlayer error: what=$what extra=$extra")
                    onStatusUpdate(false, false, "No se pudo reproducir la URL de audio; cambiando a vista demo.")
                    startDemoSynth(currentDurationSec)
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            Log.e("AudioPlayerEngine", "Failed to initialize stream", e)
            onStatusUpdate(false, false, "URL de audio inválida o sin conexión.")
            startDemoSynth(currentDurationSec)
        }
    }

    private fun startStreamProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null) {
                    try {
                        if (mp.isPlaying) {
                            val pos = (mp.currentPosition / 1000).coerceAtLeast(0)
                            val dur = (mp.duration / 1000).coerceAtLeast(currentDurationSec)
                            onProgressUpdate(pos, dur)
                        }
                    } catch (_: IllegalStateException) {
                        break
                    }
                }
                delay(350L)
            }
        }
    }

    private fun startDemoSynth(durationSeconds: Int) {
        usingStreamMode = false
        synthPositionSamples = 0L
        synthPlaying = true
        onStatusUpdate(false, false, null)

        val sampleRate = 22050
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)

        synthJob = scope.launch {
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

                // Warm minor-9th urban ambient chord progression (Hz)
                val chords = arrayOf(
                    doubleArrayOf(110.0, 164.81, 220.0, 261.63), // Am7
                    doubleArrayOf(87.31, 130.81, 174.61, 220.0), // Fmaj7
                    doubleArrayOf(98.0, 146.83, 196.0, 246.94),  // G6
                    doubleArrayOf(82.41, 123.47, 164.81, 196.0)  // Em7
                )
                val bufferSize = 1024
                val buffer = ShortArray(bufferSize)
                val totalSamples = durationSeconds.toLong() * sampleRate

                var lastReportMs = 0L
                while (isActive) {
                    if (!synthPlaying) {
                        delay(80L)
                        continue
                    }
                    val currentSampleBase = synthPositionSamples
                    if (currentSampleBase >= totalSamples) {
                        onTrackCompleted()
                        break
                    }
                    for (i in 0 until bufferSize) {
                        val s = currentSampleBase + i
                        val t = s.toDouble() / sampleRate.toDouble()
                        val chordIdx = ((t / 4.0).toInt()) % chords.size
                        val beatPos = (t % 4.0) / 4.0
                        val env = sin(PI * beatPos).coerceIn(0.12, 1.0)
                        val chord = chords[chordIdx]
                        var sampleVal = 0.0
                        for (freq in chord) {
                            sampleVal += sin(2.0 * PI * freq * t)
                        }
                        // Soft subtle low pulse
                        val pulse = sin(2.0 * PI * (chord[0] / 2.0) * t) * 0.45
                        val mixed = ((sampleVal / chord.size) * 0.65 + pulse * 0.35) * env * 0.14 * currentVolume
                        buffer[i] = (mixed * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    track.write(buffer, 0, bufferSize)
                    synthPositionSamples += bufferSize

                    val now = System.currentTimeMillis()
                    if (now - lastReportMs >= 250L) {
                        lastReportMs = now
                        val posSec = (synthPositionSamples / sampleRate).toInt().coerceAtMost(durationSeconds)
                        onProgressUpdate(posSec, durationSeconds)
                    }
                }
            } catch (e: Exception) {
                Log.w("AudioPlayerEngine", "Synth playback stopped: ${e.message}")
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {}
            }
        }
    }

    fun resume() {
        if (usingStreamMode) {
            try {
                mediaPlayer?.start()
            } catch (_: Exception) {}
        } else {
            synthPlaying = true
        }
    }

    fun pause() {
        if (usingStreamMode) {
            try {
                mediaPlayer?.pause()
            } catch (_: Exception) {}
        } else {
            synthPlaying = false
        }
    }

    fun seekTo(seconds: Int) {
        val target = seconds.coerceIn(0, currentDurationSec)
        if (usingStreamMode) {
            try {
                mediaPlayer?.seekTo(target * 1000)
            } catch (_: Exception) {}
        } else {
            synthPositionSamples = target.toLong() * 22050L
        }
        onProgressUpdate(target, currentDurationSec)
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        currentVolume = clamped
        if (usingStreamMode) {
            try {
                mediaPlayer?.setVolume(clamped, clamped)
            } catch (_: Exception) {}
        }
    }

    private fun stopInternal() {
        synthPlaying = false
        synthJob?.cancel()
        synthJob = null
        progressJob?.cancel()
        progressJob = null
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {}
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null
    }

    fun release() {
        stopInternal()
        scope.cancel()
    }
}
