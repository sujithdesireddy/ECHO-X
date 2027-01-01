package com.echox.app.playback

import com.echox.app.model.Track
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class QueueControllerTest {
    private val tracks = listOf(
        Track("one", "One", "Artist", "Album", "1:00"),
        Track("two", "Two", "Artist", "Album", "2:00"),
        Track("three", "Three", "Artist", "Album", "3:00")
    )

    @Test
    fun startsAtRequestedTrackAndMovesForward() {
        val queue = QueueController()
        queue.setQueue(tracks, startIndex = 1)

        assertEquals("two", queue.state.currentTrack?.id)
        assertEquals("three", queue.next()?.id)
    }

    @Test
    fun stopsAtEndWhenRepeatIsOff() {
        val queue = QueueController()
        queue.setQueue(tracks, startIndex = 2)

        assertNull(queue.next())
        assertEquals("three", queue.state.currentTrack?.id)
    }

    @Test
    fun repeatAllWrapsToBeginning() {
        val queue = QueueController()
        queue.setQueue(tracks, startIndex = 2)
        queue.setRepeatMode(RepeatMode.ALL)

        assertEquals("one", queue.next()?.id)
    }

    @Test
    fun repeatOneKeepsCurrentTrack() {
        val queue = QueueController()
        queue.setQueue(tracks, startIndex = 1)
        queue.setRepeatMode(RepeatMode.ONE)

        assertEquals("two", queue.next()?.id)
        assertEquals(1, queue.state.currentIndex)
    }

    @Test
    fun shuffleChoosesAnotherTrack() {
        val queue = QueueController(kotlin.random.Random(7))
        queue.setQueue(tracks, startIndex = 0)
        queue.toggleShuffle()

        val next = queue.next()

        assertEquals(false, next?.id == "one")
        assertEquals(true, queue.state.shuffleEnabled)
    }

    @Test
    fun previousWrapsWhenRepeatAllIsEnabled() {
        val queue = QueueController()
        queue.setQueue(tracks, startIndex = 0)
        queue.setRepeatMode(RepeatMode.ALL)

        assertEquals("three", queue.previous()?.id)
    }

    @Test
    fun requestedStartIndexIsClamped() {
        val queue = QueueController()
        queue.setQueue(tracks, startIndex = 99)

        assertEquals("three", queue.state.currentTrack?.id)
    }

    @Test
    fun emptyQueueDoesNotCrash() {
        val queue = QueueController()

        assertNull(queue.next())
        assertNull(queue.previous())
        assertEquals(true, queue.state.isEmpty)
    }
}
