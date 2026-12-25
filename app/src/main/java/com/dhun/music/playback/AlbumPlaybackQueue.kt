package com.dhun.music.playback

import com.dhun.music.model.Album
import com.dhun.music.model.Song

/**
 * Builds the album-tab playback queue in the same order albums and tracks are displayed.
 * Tracks before the selected song are skipped; following tracks in the selected album
 * and all tracks in subsequent albums remain in the queue.
 */
internal fun buildAlbumPlaybackQueue(
    albums: List<Album>,
    allSongs: List<Song>,
    selectedAlbumName: String,
    selectedSong: Song
): List<Song> {
    val selectedAlbumIndex = albums.indexOfFirst { it.name == selectedAlbumName }
    if (selectedAlbumIndex < 0) return emptyList()

    val orderedSongs = albums.drop(selectedAlbumIndex)
        .flatMap { album -> allSongs.filter { it.album == album.name } }
    val selectedSongIndex = orderedSongs.indexOfFirst { it.id == selectedSong.id }
    if (selectedSongIndex < 0) return emptyList()

    return orderedSongs.drop(selectedSongIndex)
}
