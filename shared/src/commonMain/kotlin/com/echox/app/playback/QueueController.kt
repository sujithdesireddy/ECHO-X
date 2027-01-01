package com.echox.app.playback

import com.echox.app.model.Track
import kotlin.random.Random

/**
 * Platform-independent queue rules. Audio decoding and playback remain in platform engines.
 * The controller never starts playback; it only selects the next item in the queue.
 */
class QueueController(
    private val random: Random = Random.Default
) {
    var state: QueueState = QueueState()
        private set

    fun setQueue(tracks: List<Track>, startIndex: Int = 0) {
        state = when {
            tracks.isEmpty() -> QueueState()
            else -> QueueState(
                tracks = tracks.toList(),
                currentIndex = startIndex.coerceIn(0, tracks.lastIndex)
            )
        }
    }

    fun clear() {
        state = QueueState()
    }

    fun setRepeatMode(mode: RepeatMode) {
        state = state.copy(repeatMode = mode)
    }

    fun toggleShuffle() {
        state = state.copy(shuffleEnabled = !state.shuffleEnabled)
    }

    fun next(): Track? {
        val current = state.currentTrack ?: return null
        if (state.repeatMode == RepeatMode.ONE) return current

        val nextIndex = when {
            state.shuffleEnabled && state.tracks.size > 1 -> {
                val candidates = state.tracks.indices.filter { it != state.currentIndex }
                candidates[random.nextInt(candidates.size)]
            }
            state.currentIndex < state.tracks.lastIndex -> state.currentIndex + 1
            state.repeatMode == RepeatMode.ALL -> 0
            else -> return null
        }

        state = state.copy(currentIndex = nextIndex)
        return state.currentTrack
    }

    fun previous(): Track? {
        val current = state.currentTrack ?: return null
        if (state.shuffleEnabled && state.tracks.size > 1) {
            val candidates = state.tracks.indices.filter { it != state.currentIndex }
            val index = candidates[random.nextInt(candidates.size)]
            state = state.copy(currentIndex = index)
            return state.currentTrack
        }

        val previousIndex = when {
            state.currentIndex > 0 -> state.currentIndex - 1
            state.repeatMode == RepeatMode.ALL && state.tracks.isNotEmpty() -> state.tracks.lastIndex
            else -> return current
        }
        state = state.copy(currentIndex = previousIndex)
        return state.currentTrack
    }
}
