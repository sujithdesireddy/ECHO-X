package com.echox.app.playback

import com.echox.app.model.Track

data class QueueState(
    val tracks: List<Track> = emptyList(),
    val currentIndex: Int = -1,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val shuffleEnabled: Boolean = false
) {
    val currentTrack: Track?
        get() = tracks.getOrNull(currentIndex)

    val isEmpty: Boolean
        get() = tracks.isEmpty()
}
