package com.example.data.local

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class MusicRepository(private val dao: MusicDao) {
    val albums: Flow<List<AlbumEntity>> = dao.observeAlbums()
    val allSongs: Flow<List<SongEntity>> = dao.observeAllSongs()
    val playlists: Flow<List<PlaylistWithSongs>> = dao.observePlaylistsWithSongs()
    val chatMessages: Flow<List<ChatMessageEntity>> = dao.observeChatMessages()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.countAlbums() == 0) {
            dao.insertAlbums(CatalogSeed.albums)
            dao.insertSongsIgnore(CatalogSeed.songs)
        } else {
            // Ensure any new catalog entries are present without overwriting user audio URIs
            dao.insertAlbums(CatalogSeed.albums)
            dao.insertSongsIgnore(CatalogSeed.songs)
        }
        if (dao.countPlaylists() == 0) {
            val playlistId = dao.insertPlaylist(
                PlaylistEntity(
                    name = "أعظم روائع المسرح",
                    description = "مختارات من أشهر أغاني مايكل جاكسون للحفلات"
                )
            )
            listOf(
                "album_thriller_billie_jean",
                "album_thriller_thriller",
                "album_thriller_beat_it",
                "album_bad_smooth_criminal",
                "album_bad_man_in_the_mirror",
                "album_dangerous_black_or_white",
                "album_history_earth_song"
            ).forEach { songId ->
                dao.addSongToPlaylist(PlaylistSongCrossRef(playlistId = playlistId, songId = songId))
            }
        }
    }

    suspend fun getAllSongsOnce(): List<SongEntity> = withContext(Dispatchers.IO) {
        dao.getAllSongsOnce()
    }

    suspend fun ensureImportedAlbumExists() = withContext(Dispatchers.IO) {
        dao.upsertAlbum(
            AlbumEntity(
                id = CatalogSeed.IMPORTED_ALBUM_ID,
                title = "Imported Offline Audio",
                arabicSubtitle = "أغاني مستوردة من الجهاز",
                releaseYear = 2025,
                eraTag = "Local Device",
                descriptionAr = "ملفات صوتية محلية مستوردة مباشرة من ذاكرة جهازك للتشغيل بدون إنترنت.",
                accentColorHex = 0xFF3DDC84
            )
        )
    }

    suspend fun linkAudioToSong(songId: String, uri: String, durationMs: Long) {
        dao.linkAudioToSong(songId, uri, durationMs)
    }

    suspend fun unlinkAudioFromSong(songId: String) {
        dao.unlinkAudioFromSong(songId)
    }

    suspend fun upsertImportedSong(song: SongEntity) {
        dao.upsertSong(song)
    }

    suspend fun deleteImportedSong(songId: String) {
        dao.deleteImportedSong(songId)
    }

    suspend fun toggleFavorite(song: SongEntity) {
        dao.setFavorite(song.id, !song.isFavorite)
    }

    suspend fun incrementPlayCount(songId: String) {
        dao.incrementPlayCount(songId)
    }

    suspend fun createPlaylist(name: String, description: String = ""): Long {
        return dao.insertPlaylist(PlaylistEntity(name = name.trim(), description = description.trim()))
    }

    suspend fun deletePlaylist(playlistId: Long) {
        dao.deletePlaylist(playlistId)
    }

    suspend fun addSongToPlaylist(playlistId: Long, songId: String) {
        dao.addSongToPlaylist(PlaylistSongCrossRef(playlistId = playlistId, songId = songId))
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: String) {
        dao.removeSongFromPlaylist(playlistId, songId)
    }

    suspend fun addChatMessage(message: ChatMessageEntity) {
        dao.insertChatMessage(message)
    }

    suspend fun clearChatHistory() {
        dao.clearChatMessages()
    }
}
