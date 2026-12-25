package com.dhun.music.playback

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.dhun.music.model.Album
import com.dhun.music.model.PlayerStatus
import com.dhun.music.model.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [35])
class AlbumPlaybackQueueTest {

    private val albumA = Album(name = "Album A", artist = "Artist", songCount = 3)
    private val albumB = Album(name = "Album B", artist = "Artist", songCount = 2)

    private val a1 = song(1L, "A1", "Album A")
    private val a2 = song(2L, "A2", "Album A")
    private val a3 = song(3L, "A3", "Album A")
    private val b1 = song(4L, "B1", "Album B")
    private val b2 = song(5L, "B2", "Album B")
    private val allSongs = listOf(a1, a2, a3, b1, b2)
    private val albums = listOf(albumA, albumB)

    private lateinit var playbackManager: AudioPlaybackManager

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        playbackManager = AudioPlaybackManager.getInstance(context)
        playbackManager.clearQueue()
    }

    @Test
    fun selectingTrackStartsWithThatTrackThenRemainingTracksInSameAlbumOrder() {
        val queue = buildAlbumPlaybackQueue(albums, allSongs, "Album A", a2)

        assertEquals(listOf(a2.id, a3.id, b1.id, b2.id), queue.map { it.id })
    }

    @Test
    fun completingSelectedAlbumContinuesWithFirstTrackOfNextDisplayedAlbum() {
        val queue = buildAlbumPlaybackQueue(albums, allSongs, "Album A", a3)

        assertEquals(listOf(b1.id, b2.id), queue.drop(1).map { it.id })
        assertEquals(b1.id, queue[1].id)
    }

    @Test
    fun completingLastTrackStopsPlaybackWhenQueueIsExhausted() {
        playbackManager.playSong(b2, listOf(b2))
        playbackManager.handleTrackCompletion()

        assertEquals(PlayerStatus.PAUSED, playbackManager.playbackInfo.value.status)
        assertEquals(0L, playbackManager.playbackInfo.value.currentPositionMs)
        assertEquals(b2.id, playbackManager.playbackInfo.value.currentSong?.id)
        assertTrue(playbackManager.playbackInfo.value.queueIndex == 0)
    }

    private fun song(id: Long, title: String, album: String) = Song(
        id = id,
        title = title,
        artist = "Artist",
        album = album,
        durationMs = 120_000L,
        contentUri = "file:///dummy/$title.mp3"
    )
}
