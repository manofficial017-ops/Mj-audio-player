package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.MainViewModel
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.MissingAudioBottomSheet
import com.example.ui.components.NowPlayingOverlay
import com.example.ui.screens.AiChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.theme.MoonwalkPlayerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MoonwalkPlayerTheme(darkTheme = true) {
                MoonwalkAppRoot()
            }
        }
    }
}

@Composable
fun MoonwalkAppRoot(viewModel: MainViewModel = viewModel()) {
    val albums by viewModel.albums.collectAsStateWithLifecycle()
    val songs by viewModel.songs.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedAlbumId by viewModel.selectedAlbumId.collectAsStateWithLifecycle()
    val selectedPlaylistId by viewModel.selectedPlaylistId.collectAsStateWithLifecycle()
    val isPlayerExpanded by viewModel.isPlayerExpanded.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val libraryFilter by viewModel.libraryFilter.collectAsStateWithLifecycle()
    val selectedAiMode by viewModel.selectedAiMode.collectAsStateWithLifecycle()
    val isAiGenerating by viewModel.isAiGenerating.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val missingAudioSong by viewModel.missingAudioPromptSong.collectAsStateWithLifecycle()
    val playlistPickerSong by viewModel.playlistPickerSong.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    val multiAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
        onResult = { uris -> viewModel.importMultipleAudioFiles(uris) }
    )

    val folderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
        onResult = { uri -> viewModel.importFolderTree(uri) }
    )

    val singleAudioLinkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri -> viewModel.linkSingleFileToTargetSong(uri) }
    )

    LaunchedEffect(statusBanner) {
        val msg = statusBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.dismissStatusBanner()
    }

    LaunchedEffect(playbackState.errorMessage) {
        val err = playbackState.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(err)
        viewModel.clearPlayerError()
    }

    val navItems = listOf(
        Triple(AppTab.HOME, stringResource(R.string.nav_home), Icons.Rounded.Home),
        Triple(AppTab.LIBRARY, stringResource(R.string.nav_library), Icons.Rounded.LibraryMusic),
        Triple(AppTab.PLAYLISTS, stringResource(R.string.nav_playlists), Icons.AutoMirrored.Rounded.QueueMusic),
        Triple(AppTab.AI_CHAT, stringResource(R.string.nav_ai_chat), Icons.Rounded.AutoAwesome)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (playbackState.currentSong != null && !isPlayerExpanded) {
                        MiniPlayerBar(
                            playbackState = playbackState,
                            onExpand = { viewModel.setPlayerExpanded(true) },
                            onTogglePlay = { viewModel.togglePlayPause() },
                            onNext = { viewModel.skipNext() }
                        )
                    }
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            navItems.forEach { (tab, label, icon) ->
                                NavigationBarItem(
                                    selected = selectedTab == tab,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("nav_tab_${tab.name}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        navItems.forEach { (tab, label, icon) ->
                            NavigationRailItem(
                                selected = selectedTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("rail_tab_${tab.name}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (selectedTab) {
                        AppTab.HOME -> HomeScreen(
                            albums = albums,
                            songs = songs,
                            playbackState = playbackState,
                            onImportFiles = { multiAudioLauncher.launch(arrayOf("audio/*")) },
                            onImportFolder = { folderLauncher.launch(null) },
                            onShufflePlayOffline = { viewModel.playAllOfflineShuffle() },
                            onSoundCheck = { viewModel.playOfflineSoundCheck() },
                            onOpenAlbum = { albumId -> viewModel.openAlbum(albumId) },
                            onPlaySong = { song, queue -> viewModel.onSongTapped(song, queue) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onLinkFileForSong = { song ->
                                viewModel.prepareLinkTargetSong(song.id)
                                singleAudioLinkLauncher.launch(arrayOf("audio/*"))
                            },
                            onAddToPlaylist = { viewModel.openPlaylistPicker(it) }
                        )

                        AppTab.LIBRARY -> LibraryScreen(
                            albums = albums,
                            songs = songs,
                            selectedAlbumId = selectedAlbumId,
                            searchQuery = searchQuery,
                            filter = libraryFilter,
                            playbackState = playbackState,
                            onSearchChange = { viewModel.updateSearchQuery(it) },
                            onFilterChange = { viewModel.setLibraryFilter(it) },
                            onSelectAlbum = { viewModel.openAlbum(it) },
                            onCloseAlbum = { viewModel.closeAlbum() },
                            onPlaySong = { song, queue -> viewModel.onSongTapped(song, queue) },
                            onPlayCollection = { viewModel.playCollection(it) },
                            onImportFolder = { folderLauncher.launch(null) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onLinkFileForSong = { song ->
                                viewModel.prepareLinkTargetSong(song.id)
                                singleAudioLinkLauncher.launch(arrayOf("audio/*"))
                            },
                            onAddToPlaylist = { viewModel.openPlaylistPicker(it) }
                        )

                        AppTab.PLAYLISTS -> PlaylistsScreen(
                            playlists = playlists,
                            selectedPlaylistId = selectedPlaylistId,
                            playbackState = playbackState,
                            onSelectPlaylist = { viewModel.openPlaylist(it) },
                            onClosePlaylist = { viewModel.closePlaylist() },
                            onCreatePlaylist = { name, desc -> viewModel.createPlaylist(name, desc) },
                            onDeletePlaylist = { viewModel.deletePlaylist(it) },
                            onPlayCollection = { viewModel.playCollection(it) },
                            onPlaySong = { song, queue -> viewModel.onSongTapped(song, queue) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onLinkFileForSong = { song ->
                                viewModel.prepareLinkTargetSong(song.id)
                                singleAudioLinkLauncher.launch(arrayOf("audio/*"))
                            },
                            onAddToPlaylist = { viewModel.openPlaylistPicker(it) },
                            onRemoveFromPlaylist = { pId, sId -> viewModel.removeSongFromPlaylist(pId, sId) }
                        )

                        AppTab.AI_CHAT -> AiChatScreen(
                            messages = chatMessages,
                            selectedMode = selectedAiMode,
                            isGenerating = isAiGenerating,
                            firebaseNotice = viewModel.aiFirebaseNotice,
                            systemRole = viewModel.aiSystemRole,
                            onSelectMode = { viewModel.selectAiMode(it) },
                            onSendMessage = { viewModel.sendChatMessage(it) },
                            onClearChat = { viewModel.clearChatHistory() }
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isPlayerExpanded && playbackState.currentSong != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            NowPlayingOverlay(
                playbackState = playbackState,
                onDismiss = { viewModel.setPlayerExpanded(false) },
                onTogglePlay = { viewModel.togglePlayPause() },
                onSeek = { viewModel.seekTo(it) },
                onNext = { viewModel.skipNext() },
                onPrevious = { viewModel.skipPrevious() },
                onToggleShuffle = { viewModel.toggleShuffle() },
                onCycleRepeat = { viewModel.cycleRepeatMode() },
                onSpeedSelected = { viewModel.setPlaybackSpeed(it) },
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onSelectQueueSong = { song -> viewModel.onSongTapped(song, playbackState.queue) },
                onAddToPlaylist = { viewModel.openPlaylistPicker(it) }
            )
        }

        missingAudioSong?.let { targetSong ->
            MissingAudioBottomSheet(
                song = targetSong,
                isSoundCheckPlaying = playbackState.isSoundCheckPlaying,
                onDismiss = { viewModel.dismissMissingAudioPrompt() },
                onLinkSingleFile = {
                    viewModel.prepareLinkTargetSong(targetSong.id)
                    singleAudioLinkLauncher.launch(arrayOf("audio/*"))
                },
                onImportFolder = {
                    viewModel.dismissMissingAudioPrompt()
                    folderLauncher.launch(null)
                },
                onSoundCheck = { viewModel.playOfflineSoundCheck() }
            )
        }

        playlistPickerSong?.let { targetSong ->
            AddToPlaylistDialog(
                song = targetSong,
                playlists = playlists,
                onDismiss = { viewModel.dismissPlaylistPicker() },
                onSelectPlaylist = { playlistId ->
                    viewModel.addSongToPlaylist(playlistId, targetSong.id)
                },
                onCreateNew = { newName ->
                    viewModel.createPlaylistAndAddSong(newName, targetSong.id)
                }
            )
        }
    }
}
