package com.example.player

import androidx.lifecycle.ViewModel
import com.example.data.model.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PlayerUiState(
    val currentSong: Song? = null,
    val queue: List<Song> = emptyList(),
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isStreamAudio: Boolean = false,
    val positionSec: Int = 0,
    val durationSec: Int = 90,
    val volume: Float = 0.75f,
    val playerExpanded: Boolean = false,
    val errorMessage: String? = null
)

class PlayerViewModel : ViewModel() {
    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private val engine = AudioPlayerEngine(
        onProgressUpdate = { pos, dur ->
            _state.update { it.copy(positionSec = pos, durationSec = dur.coerceAtLeast(1)) }
        },
        onTrackCompleted = {
            skipNext()
        },
        onStatusUpdate = { buffering, isStream, error ->
            _state.update {
                it.copy(
                    isBuffering = buffering,
                    isStreamAudio = isStream,
                    errorMessage = error
                )
            }
        }
    )

    fun playSong(song: Song, newQueue: List<Song>? = null) {
        _state.update { current ->
            val q = when {
                !newQueue.isNullOrEmpty() -> newQueue
                current.queue.any { it.id == song.id } -> current.queue
                else -> current.queue + song
            }
            current.copy(
                currentSong = song,
                queue = q,
                isPlaying = true,
                positionSec = 0,
                durationSec = song.durationSeconds.toInt().coerceAtLeast(30),
                errorMessage = null
            )
        }
        engine.loadAndPlay(song)
    }

    fun addToQueue(song: Song) {
        _state.update { current ->
            if (current.queue.any { it.id == song.id }) current
            else current.copy(queue = current.queue + song)
        }
    }

    fun removeFromQueue(songId: String) {
        _state.update { current ->
            current.copy(queue = current.queue.filterNot { it.id == songId })
        }
    }

    fun togglePlayPause() {
        val current = _state.value
        val song = current.currentSong ?: return
        if (current.isPlaying) {
            engine.pause()
            _state.update { it.copy(isPlaying = false) }
        } else {
            if (current.positionSec == 0 && !current.isBuffering) {
                engine.loadAndPlay(song)
            } else {
                engine.resume()
            }
            _state.update { it.copy(isPlaying = true) }
        }
    }

    fun skipNext() {
        val current = _state.value
        val q = current.queue
        if (q.isEmpty()) return
        val idx = q.indexOfFirst { it.id == current.currentSong?.id }
        val next = q[(idx + 1).mod(q.size)]
        playSong(next, q)
    }

    fun skipPrevious() {
        val current = _state.value
        if (current.positionSec > 4) {
            seekTo(0)
            return
        }
        val q = current.queue
        if (q.isEmpty()) return
        val idx = q.indexOfFirst { it.id == current.currentSong?.id }
        val prev = q[(idx - 1).mod(q.size)]
        playSong(prev, q)
    }

    fun seekTo(seconds: Int) {
        _state.update { it.copy(positionSec = seconds.coerceIn(0, it.durationSec)) }
        engine.seekTo(seconds)
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _state.update { it.copy(volume = clamped) }
        engine.setVolume(clamped)
    }

    fun setExpanded(expanded: Boolean) {
        _state.update { it.copy(playerExpanded = expanded) }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        engine.release()
    }
}
