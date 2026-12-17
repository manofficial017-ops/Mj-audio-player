package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.audio.PlaybackState
import com.example.data.local.AlbumEntity
import com.example.data.local.SongEntity
import com.example.ui.LibraryFilter
import com.example.ui.components.SongRowItem
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.StageObsidian

@Composable
fun LibraryScreen(
    albums: List<AlbumEntity>,
    songs: List<SongEntity>,
    selectedAlbumId: String?,
    searchQuery: String,
    filter: LibraryFilter,
    playbackState: PlaybackState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (LibraryFilter) -> Unit,
    onSelectAlbum: (String) -> Unit,
    onCloseAlbum: () -> Unit,
    onPlaySong: (SongEntity, List<SongEntity>) -> Unit,
    onPlayCollection: (List<SongEntity>) -> Unit,
    onImportFolder: () -> Unit,
    onToggleFavorite: (SongEntity) -> Unit,
    onLinkFileForSong: (SongEntity) -> Unit,
    onAddToPlaylist: (SongEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (selectedAlbumId != null) {
        val album = albums.firstOrNull { it.id == selectedAlbumId }
        if (album != null) {
            AlbumDetailView(
                album = album,
                albumSongs = songs.filter { it.albumId == album.id },
                playbackState = playbackState,
                onBack = onCloseAlbum,
                onPlaySong = onPlaySong,
                onPlayCollection = onPlayCollection,
                onImportFolder = onImportFolder,
                onToggleFavorite = onToggleFavorite,
                onLinkFileForSong = onLinkFileForSong,
                onAddToPlaylist = onAddToPlaylist,
                modifier = modifier
            )
            return
        }
    }

    val filteredSongs = remember(songs, searchQuery, filter) {
        songs.filter { song ->
            val matchesFilter = when (filter) {
                LibraryFilter.ALL -> true
                LibraryFilter.OFFLINE_READY -> !song.audioUri.isNullOrBlank()
                LibraryFilter.FAVORITES -> song.isFavorite
            }
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                song.title.lowercase().contains(q) ||
                song.artist.lowercase().contains(q) ||
                song.releaseYear.toString().contains(q) ||
                song.triviaAr.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "مكتبة الأغاني والألبومات",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("ابحث باسم الأغنية أو السنة...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = stringResource(R.string.cd_close))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_search_input")
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = filter == LibraryFilter.ALL,
                        onClick = { onFilterChange(LibraryFilter.ALL) },
                        label = { Text("الكل (${songs.size})") },
                        modifier = Modifier.testTag("filter_all")
                    )
                    FilterChip(
                        selected = filter == LibraryFilter.OFFLINE_READY,
                        onClick = { onFilterChange(LibraryFilter.OFFLINE_READY) },
                        label = { Text("جاهز أوفلاين (${songs.count { !it.audioUri.isNullOrBlank() }})") },
                        modifier = Modifier.testTag("filter_ready")
                    )
                    FilterChip(
                        selected = filter == LibraryFilter.FAVORITES,
                        onClick = { onFilterChange(LibraryFilter.FAVORITES) },
                        label = { Text("المفضلة (${songs.count { it.isFavorite }})") },
                        modifier = Modifier.testTag("filter_favorites")
                    )
                }
            }

            if (searchQuery.isBlank() && filter == LibraryFilter.ALL) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(albums, key = { it.id }) { album ->
                            val count = songs.count { it.albumId == album.id }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectAlbum(album.id) }
                                    .testTag("library_album_pill_${album.id}"),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Text(
                                        text = album.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${album.releaseYear} • $count أغنية",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (filteredSongs.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (filter == LibraryFilter.OFFLINE_READY)
                                    "لم تستورد ملفات صوتية بعد"
                                else
                                    "لا توجد نتائج مطابقة",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "اضغط استيراد مجلد أو استيراد ملفات لإضافة أغانيك المحلية للتشغيل أوفلاين.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = onImportFolder) {
                                Icon(Icons.Rounded.FolderOpen, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("استيراد مجلد الأغاني")
                            }
                        }
                    }
                }
            } else {
                items(filteredSongs, key = { it.id }) { song ->
                    SongRowItem(
                        song = song,
                        isCurrent = playbackState.currentSong?.id == song.id,
                        isPlaying = playbackState.isPlaying,
                        onPlayTap = { onPlaySong(song, filteredSongs) },
                        onFavoriteTap = { onToggleFavorite(song) },
                        onLinkFileTap = { onLinkFileForSong(song) },
                        onAddToPlaylistTap = { onAddToPlaylist(song) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AlbumDetailView(
    album: AlbumEntity,
    albumSongs: List<SongEntity>,
    playbackState: PlaybackState,
    onBack: () -> Unit,
    onPlaySong: (SongEntity, List<SongEntity>) -> Unit,
    onPlayCollection: (List<SongEntity>) -> Unit,
    onImportFolder: () -> Unit,
    onToggleFavorite: (SongEntity) -> Unit,
    onLinkFileForSong: (SongEntity) -> Unit,
    onAddToPlaylist: (SongEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val accent = Color(album.accentColorHex)
    val readyCount = albumSongs.count { !it.audioUri.isNullOrBlank() }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_era_golden_vinyl),
                        contentDescription = stringResource(R.string.cd_album_art),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        accent.copy(alpha = 0.35f),
                                        StageObsidian.copy(alpha = 0.85f),
                                        StageObsidian
                                    )
                                )
                            )
                    )
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .testTag("album_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${album.releaseYear} • ${album.eraTag}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                        Text(
                            text = album.title,
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White
                        )
                        Text(
                            text = album.descriptionAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onPlayCollection(albumSongs) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("album_play_all_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تشغيل الألبوم ($readyCount)")
                    }
                    FilledTonalButton(
                        onClick = onImportFolder,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("album_import_button")
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("استيراد للربط")
                    }
                }
            }

            item {
                Text(
                    text = "قائمة المسارات (${albumSongs.size}) • $readyCount جاهز أوفلاين",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (readyCount > 0) EmeraldReady else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            items(albumSongs, key = { it.id }) { song ->
                SongRowItem(
                    song = song,
                    isCurrent = playbackState.currentSong?.id == song.id,
                    isPlaying = playbackState.isPlaying,
                    onPlayTap = { onPlaySong(song, albumSongs) },
                    onFavoriteTap = { onToggleFavorite(song) },
                    onLinkFileTap = { onLinkFileForSong(song) },
                    onAddToPlaylistTap = { onAddToPlaylist(song) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}
