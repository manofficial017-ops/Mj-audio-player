package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiModelTier
import com.example.data.ai.AiRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.audio.AudioImporter
import com.example.data.audio.OfflineAudioPlayer
import com.example.data.audio.PlaybackState
import com.example.data.local.AlbumEntity
import com.example.data.local.AppDatabase
import com.example.data.local.ChatMessageEntity
import com.example.data.local.MusicRepository
import com.example.data.local.PlaylistWithSongs
import com.example.data.local.SongEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    HOME,
    LIBRARY,
    PLAYLISTS,
    AI_CHAT
}

enum class LibraryFilter {
    ALL,
    OFFLINE_READY,
    FAVORITES
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = MusicRepository(db.musicDao())
    private val importer = AudioImporter(application, repository)
    private val aiRepository: AiRepository = PlaceholderAiRepository()

    private val audioPlayer = OfflineAudioPlayer(
        context = application,
        scope = viewModelScope,
        onSongStarted = { songId ->
            viewModelScope.launch {
                repository.incrementPlayCount(songId)
            }
        }
    )

    val albums: StateFlow<List<AlbumEntity>> = repository.albums
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val songs: StateFlow<List<SongEntity>> = repository.allSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<PlaylistWithSongs>> = repository.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.chatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playbackState: StateFlow<PlaybackState> = audioPlayer.state

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _selectedAlbumId = MutableStateFlow<String?>(null)
    val selectedAlbumId: StateFlow<String?> = _selectedAlbumId.asStateFlow()

    private val _selectedPlaylistId = MutableStateFlow<Long?>(null)
    val selectedPlaylistId: StateFlow<Long?> = _selectedPlaylistId.asStateFlow()

    private val _isPlayerExpanded = MutableStateFlow(false)
    val isPlayerExpanded: StateFlow<Boolean> = _isPlayerExpanded.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _libraryFilter = MutableStateFlow(LibraryFilter.ALL)
    val libraryFilter: StateFlow<LibraryFilter> = _libraryFilter.asStateFlow()

    private val _selectedAiMode = MutableStateFlow(AiModelTier.STANDARD)
    val selectedAiMode: StateFlow<AiModelTier> = _selectedAiMode.asStateFlow()

    private val _isAiGenerating = MutableStateFlow(false)
    val isAiGenerating: StateFlow<Boolean> = _isAiGenerating.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _missingAudioPromptSong = MutableStateFlow<SongEntity?>(null)
    val missingAudioPromptSong: StateFlow<SongEntity?> = _missingAudioPromptSong.asStateFlow()

    private val _linkTargetSongId = MutableStateFlow<String?>(null)
    val linkTargetSongId: StateFlow<String?> = _linkTargetSongId.asStateFlow()

    private val _playlistPickerSong = MutableStateFlow<SongEntity?>(null)
    val playlistPickerSong: StateFlow<SongEntity?> = _playlistPickerSong.asStateFlow()

    val aiFirebaseNotice: String = aiRepository.requiresFirebaseNotice
    val aiSystemRole: String = aiRepository.systemInstruction

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun openAlbum(albumId: String) {
        _selectedAlbumId.value = albumId
        _selectedTab.value = AppTab.LIBRARY
    }

    fun closeAlbum() {
        _selectedAlbumId.value = null
    }

    fun openPlaylist(playlistId: Long) {
        _selectedPlaylistId.value = playlistId
        _selectedTab.value = AppTab.PLAYLISTS
    }

    fun closePlaylist() {
        _selectedPlaylistId.value = null
    }

    fun setPlayerExpanded(expanded: Boolean) {
        _isPlayerExpanded.value = expanded
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setLibraryFilter(filter: LibraryFilter) {
        _libraryFilter.value = filter
    }

    fun dismissStatusBanner() {
        _statusBanner.value = null
    }

    fun clearPlayerError() {
        audioPlayer.clearError()
    }

    fun onSongTapped(song: SongEntity, queueContext: List<SongEntity>) {
        if (song.audioUri.isNullOrBlank()) {
            _missingAudioPromptSong.value = song
        } else {
            audioPlayer.playSong(song, queueContext)
        }
    }

    fun dismissMissingAudioPrompt() {
        _missingAudioPromptSong.value = null
    }

    fun prepareLinkTargetSong(songId: String) {
        _linkTargetSongId.value = songId
    }

    fun playAllOfflineShuffle() {
        val playable = songs.value.filter { !it.audioUri.isNullOrBlank() }
        if (playable.isEmpty()) {
            _statusBanner.value = "استورد ملفاتك الصوتية أولاً لتشغيل المكتبة عشوائياً أوفلاين."
            return
        }
        val shuffled = playable.shuffled()
        audioPlayer.playSong(shuffled.first(), shuffled)
        _isPlayerExpanded.value = true
    }

    fun playCollection(collectionSongs: List<SongEntity>) {
        val playable = collectionSongs.filter { !it.audioUri.isNullOrBlank() }
        if (playable.isEmpty()) {
            _statusBanner.value = "لا توجد ملفات صوتية مرتبطة في هذه المجموعة بعد. اضغط استيراد للربط."
            return
        }
        audioPlayer.playSong(playable.first(), playable)
    }

    fun togglePlayPause() = audioPlayer.togglePlayPause()
    fun seekTo(positionMs: Long) = audioPlayer.seekTo(positionMs)
    fun skipNext() = audioPlayer.skipNext()
    fun skipPrevious() = audioPlayer.skipPrevious()
    fun toggleShuffle() = audioPlayer.toggleShuffle()
    fun cycleRepeatMode() = audioPlayer.cycleRepeatMode()
    fun setPlaybackSpeed(speed: Float) = audioPlayer.setPlaybackSpeed(speed)
    fun playOfflineSoundCheck() = audioPlayer.playOfflineSoundCheck()

    fun toggleFavorite(song: SongEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(song)
            val updated = song.copy(isFavorite = !song.isFavorite)
            audioPlayer.updateCurrentSongMetadata(updated)
        }
    }

    fun importMultipleAudioFiles(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val result = importer.importMultipleFiles(uris)
            _statusBanner.value = when {
                result.totalSuccess > 0 ->
                    "تم تجهيز ${result.totalSuccess} أغنية أوفلاين (${result.linkedToCatalog} مرتبطة بالكتالوج، ${result.addedAsCustom} مستوردة)."
                else -> "لم يتم العثور على ملفات صوتية جديدة للاستيراد."
            }
        }
    }

    fun importFolderTree(treeUri: Uri?) {
        if (treeUri == null) return
        viewModelScope.launch {
            val result = importer.importFolderTree(treeUri)
            _statusBanner.value = when {
                result.totalSuccess > 0 ->
                    "تم مسح المجلد وتجهيز ${result.totalSuccess} أغنية أوفلاين (${result.linkedToCatalog} مطابقة للكتالوج)!"
                else -> "المجلد المحدد لا يحتوي على ملفات صوتية مدعومة جديدة."
            }
        }
    }

    fun linkSingleFileToTargetSong(uri: Uri?) {
        val songId = _linkTargetSongId.value ?: return
        _linkTargetSongId.value = null
        if (uri == null) return
        viewModelScope.launch {
            importer.linkSingleFileToSong(songId, uri)
            _missingAudioPromptSong.value = null
            _statusBanner.value = "تم ربط الملف الصوتي بالأغنية وحفظه للعمل أوفلاين!"
            val refreshed = repository.getAllSongsOnce().firstOrNull { it.id == songId }
            if (refreshed != null) {
                audioPlayer.playSong(refreshed, songs.value)
            }
        }
    }

    fun unlinkAudio(song: SongEntity) {
        viewModelScope.launch {
            if (song.isImportedCustom) {
                repository.deleteImportedSong(song.id)
                _statusBanner.value = "تم حذف الملف المستورد من القائمة."
            } else {
                repository.unlinkAudioFromSong(song.id)
                _statusBanner.value = "تم إلغاء ربط الملف الصوتي."
            }
        }
    }

    fun openPlaylistPicker(song: SongEntity) {
        _playlistPickerSong.value = song
    }

    fun dismissPlaylistPicker() {
        _playlistPickerSong.value = null
    }

    fun createPlaylist(name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createPlaylist(name, description)
            _statusBanner.value = "تم إنشاء قائمة التشغيل «${name.trim()}»."
        }
    }

    fun createPlaylistAndAddSong(name: String, songId: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = repository.createPlaylist(name, "")
            repository.addSongToPlaylist(id, songId)
            _playlistPickerSong.value = null
            _statusBanner.value = "تم إنشاء «${name.trim()}» وإضافة الأغنية إليها."
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            if (_selectedPlaylistId.value == playlistId) {
                _selectedPlaylistId.value = null
            }
            repository.deletePlaylist(playlistId)
        }
    }

    fun addSongToPlaylist(playlistId: Long, songId: String) {
        viewModelScope.launch {
            repository.addSongToPlaylist(playlistId, songId)
            _playlistPickerSong.value = null
            _statusBanner.value = "تمت إضافة الأغنية إلى قائمة التشغيل."
        }
    }

    fun removeSongFromPlaylist(playlistId: Long, songId: String) {
        viewModelScope.launch {
            repository.removeSongFromPlaylist(playlistId, songId)
        }
    }

    fun selectAiMode(tier: AiModelTier) {
        _selectedAiMode.value = tier
    }

    fun sendChatMessage(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _isAiGenerating.value) return
        val mode = _selectedAiMode.value
        val currentHistory = chatMessages.value
        val allSongs = songs.value
        val readyCount = allSongs.count { !it.audioUri.isNullOrBlank() }

        viewModelScope.launch {
            _isAiGenerating.value = true
            try {
                repository.addChatMessage(
                    ChatMessageEntity(
                        role = "user",
                        text = clean,
                        modelLabel = mode.arabicTitle,
                        isHighThinking = mode.isHighThinking,
                        isPlaceholder = false
                    )
                )
                val reply = aiRepository.generateReply(
                    history = currentHistory,
                    userPrompt = clean,
                    modelTier = mode,
                    offlineReadyCount = readyCount,
                    totalCatalogCount = allSongs.size
                )
                repository.addChatMessage(
                    ChatMessageEntity(
                        role = "model",
                        text = reply.text,
                        modelLabel = "${reply.modelTier.arabicTitle} • ${reply.modelTier.modelId}",
                        isHighThinking = reply.modelTier.isHighThinking,
                        isPlaceholder = reply.isPlaceholder
                    )
                )
            } finally {
                _isAiGenerating.value = false
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearChatHistory()
        }
    }

    override fun onCleared() {
        audioPlayer.release()
        super.onCleared()
    }
}
