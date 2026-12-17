package com.example.data.audio

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import com.example.data.local.CatalogSeed
import com.example.data.local.MusicRepository
import com.example.data.local.SongEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID

data class ImportResult(
    val linkedToCatalog: Int,
    val addedAsCustom: Int,
    val failedCount: Int
) {
    val totalSuccess: Int get() = linkedToCatalog + addedAsCustom
}

class AudioImporter(
    private val context: Context,
    private val repository: MusicRepository
) {
    private val audioExtensions = setOf("mp3", "m4a", "flac", "wav", "ogg", "aac", "opus")

    suspend fun importMultipleFiles(uris: List<Uri>): ImportResult = withContext(Dispatchers.IO) {
        if (uris.isEmpty()) return@withContext ImportResult(0, 0, 0)
        uris.forEach { uri ->
            tryTakePersistablePermission(uri)
        }
        importUriBatch(uris)
    }

    suspend fun importFolderTree(treeUri: Uri): ImportResult = withContext(Dispatchers.IO) {
        tryTakePersistablePermission(treeUri)
        val collected = mutableListOf<Uri>()
        val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
        collectAudioUrisFromTree(treeUri, rootDocId, collected, depth = 0)
        if (collected.isEmpty()) {
            return@withContext ImportResult(0, 0, 0)
        }
        importUriBatch(collected)
    }

    suspend fun linkSingleFileToSong(songId: String, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        tryTakePersistablePermission(uri)
        val metadata = readMetadata(uri)
        repository.linkAudioToSong(
            songId = songId,
            uri = uri.toString(),
            durationMs = metadata.durationMs.coerceAtLeast(1_000L)
        )
        true
    }

    private fun tryTakePersistablePermission(uri: Uri) {
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Some document providers only grant temporary read access; ignore gracefully.
        }
    }

    private fun collectAudioUrisFromTree(
        treeUri: Uri,
        parentDocId: String,
        out: MutableList<Uri>,
        depth: Int
    ) {
        if (depth > 4 || out.size >= 400) return
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE
        )
        try {
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                while (cursor.moveToNext()) {
                    val docId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
                    val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx).orEmpty() else ""
                    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                        collectAudioUrisFromTree(treeUri, docId, out, depth + 1)
                    } else if (isAudioCandidate(mime, name)) {
                        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                        out.add(docUri)
                    }
                }
            }
        } catch (_: Exception) {
            // Ignore unreadable directories.
        }
    }

    private fun isAudioCandidate(mime: String, name: String): Boolean {
        if (mime.startsWith("audio/")) return true
        val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return ext in audioExtensions
    }

    private suspend fun importUriBatch(uris: List<Uri>): ImportResult {
        val existingSongs = repository.getAllSongsOnce()
        val catalogMap = existingSongs
            .filter { !it.isImportedCustom }
            .associateBy { normalizeTitle(it.title) }
        val existingUris = existingSongs.mapNotNull { it.audioUri }.toHashSet()

        var linked = 0
        var custom = 0
        var failed = 0
        var customOrder = existingSongs.count { it.isImportedCustom } + 1

        for (uri in uris) {
            val uriString = uri.toString()
            if (uriString in existingUris) continue
            try {
                val meta = readMetadata(uri)
                val candidates = listOfNotNull(
                    meta.title,
                    meta.fileNameWithoutExt
                ).map { normalizeTitle(it) }.filter { it.isNotBlank() }

                val matchedSong = candidates.firstNotNullOfOrNull { candidate ->
                    catalogMap[candidate] ?: catalogMap.entries.firstOrNull { (key, _) ->
                        key.length >= 4 && (candidate.contains(key) || key.contains(candidate))
                    }?.value
                }

                if (matchedSong != null) {
                    repository.linkAudioToSong(
                        songId = matchedSong.id,
                        uri = uriString,
                        durationMs = if (meta.durationMs > 0) meta.durationMs else matchedSong.durationMs
                    )
                    existingUris.add(uriString)
                    linked++
                } else {
                    repository.ensureImportedAlbumExists()
                    val displayTitle = meta.title?.takeIf { it.isNotBlank() }
                        ?: meta.fileNameWithoutExt?.takeIf { it.isNotBlank() }
                        ?: "Track $customOrder"
                    val artistName = meta.artist?.takeIf { it.isNotBlank() } ?: "Michael Jackson"
                    val song = SongEntity(
                        id = "custom_${UUID.randomUUID()}",
                        albumId = CatalogSeed.IMPORTED_ALBUM_ID,
                        title = displayTitle,
                        artist = artistName,
                        trackNumber = customOrder++,
                        durationMs = meta.durationMs.coerceAtLeast(1_000L),
                        releaseYear = 2025,
                        triviaAr = "ملف صوتي مستورد من جهازك للتشغيل المباشر بدون إنترنت.",
                        audioUri = uriString,
                        isImportedCustom = true
                    )
                    repository.upsertImportedSong(song)
                    existingUris.add(uriString)
                    custom++
                }
            } catch (_: Exception) {
                failed++
            }
        }
        return ImportResult(linked, custom, failed)
    }

    private data class AudioFileMetadata(
        val title: String?,
        val artist: String?,
        val durationMs: Long,
        val fileNameWithoutExt: String?
    )

    private fun readMetadata(uri: Uri): AudioFileMetadata {
        val fileName = resolveDisplayName(uri)
        val baseName = fileName
            ?.substringBeforeLast('.')
            ?.replace(Regex("^\\d{1,3}[\\s._-]+"), "")
            ?.replace(Regex("(?i)^michael\\s+jackson[\\s_-]+"), "")
            ?.trim()

        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            AudioFileMetadata(title, artist, duration, baseName)
        } catch (_: Exception) {
            AudioFileMetadata(null, null, 0L, baseName)
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        } catch (_: Exception) {
            uri.lastPathSegment
        }
    }

    private fun normalizeTitle(raw: String): String {
        return raw.lowercase(Locale.ROOT)
            .replace(Regex("^\\d{1,3}[\\s._-]+"), "")
            .replace(Regex("(?i)michael\\s*jackson"), "")
            .replace(Regex("\\([^)]*\\)"), "")
            .replace(Regex("[^a-z0-9\\u0600-\\u06FF]"), "")
    }
}
