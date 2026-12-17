package com.example.data.audio

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import com.example.data.local.SongEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin

enum class RepeatMode {
    OFF, ALL, ONE
}

data class PlaybackState(
    val currentSong: SongEntity? = null,
    val queue: List<SongEntity> = emptyList(),
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val isShuffle: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val albumArtBitmap: Bitmap? = null,
    val errorMessage: String? = null,
    val isSoundCheckPlaying: Boolean = false
)

class OfflineAudioPlayer(
    private val context: Context,
    private val scope: CoroutineScope,
    private val onSongStarted: (String) -> Unit
) {
    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var soundCheckJob: Job? = null

    fun playSong(song: SongEntity, queue: List<SongEntity>) {
        val uriString = song.audioUri
        if (uriString.isNullOrBlank()) {
            _state.update {
                it.copy(
                    currentSong = song,
                    queue = queue,
                    isPlaying = false,
                    positionMs = 0L,
                    durationMs = song.durationMs,
                    albumArtBitmap = null,
                    errorMessage = "لا يوجد ملف صوتي مرتبط بهذه الأغنية بعد. يمكنك استيراد ملفك المحلي الآن."
                )
            }
            return
        }

        stopSoundCheck()
        releasePlayer()

        val targetQueue = queue.ifEmpty { listOf(song) }
        _state.update {
            it.copy(
                currentSong = song,
                queue = targetQueue,
                isPlaying = false,
                positionMs = 0L,
                durationMs = song.durationMs,
                errorMessage = null
            )
        }

        scope.launch {
            val art = extractAlbumArt(Uri.parse(uriString))
            _state.update { it.copy(albumArtBitmap = art) }
        }

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(context, Uri.parse(uriString))
                setOnPreparedListener { mp ->
                    val speed = _state.value.playbackSpeed
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && speed != 1.0f) {
                        try {
                            mp.playbackParams = mp.playbackParams.setSpeed(speed)
                        } catch (_: Exception) {
                        }
                    }
                    mp.start()
                    _state.update {
                        it.copy(
                            isPlaying = true,
                            durationMs = mp.duration.toLong().coerceAtLeast(song.durationMs),
                            positionMs = 0L,
                            errorMessage = null
                        )
                    }
                    onSongStarted(song.id)
                    startProgressTicker()
                }
                setOnCompletionListener {
                    handleCompletion()
                }
                setOnErrorListener { _, _, _ ->
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            errorMessage = "تعذر تشغيل الملف الصوتي. تأكد من صلاحية الملف المحلي."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    errorMessage = "تعذر فتح الملف الصوتي أوفلاين: ${e.localizedMessage ?: "خطأ غير معروف"}"
                )
            }
        }
    }

    fun togglePlayPause() {
        val current = _state.value.currentSong ?: return
        val mp = mediaPlayer
        if (mp == null) {
            playSong(current, _state.value.queue)
            return
        }
        try {
            if (mp.isPlaying) {
                mp.pause()
                progressJob?.cancel()
                _state.update { it.copy(isPlaying = false) }
            } else {
                mp.start()
                _state.update { it.copy(isPlaying = true, errorMessage = null) }
                startProgressTicker()
            }
        } catch (_: Exception) {
            playSong(current, _state.value.queue)
        }
    }

    fun seekTo(positionMs: Long) {
        val mp = mediaPlayer ?: return
        try {
            val clamped = positionMs.coerceIn(0L, _state.value.durationMs.coerceAtLeast(0L))
            mp.seekTo(clamped.toInt())
            _state.update { it.copy(positionMs = clamped) }
        } catch (_: Exception) {
        }
    }

    fun skipNext() {
        val stateVal = _state.value
        val playable = stateVal.queue.filter { !it.audioUri.isNullOrBlank() }
        if (playable.isEmpty()) return

        val nextSong = if (stateVal.isShuffle && playable.size > 1) {
            playable.filter { it.id != stateVal.currentSong?.id }.randomOrNull() ?: playable.first()
        } else {
            val idx = playable.indexOfFirst { it.id == stateVal.currentSong?.id }
            val nextIdx = if (idx == -1 || idx + 1 >= playable.size) 0 else idx + 1
            playable[nextIdx]
        }
        playSong(nextSong, stateVal.queue)
    }

    fun skipPrevious() {
        val stateVal = _state.value
        if (stateVal.positionMs > 4_000L) {
            seekTo(0L)
            return
        }
        val playable = stateVal.queue.filter { !it.audioUri.isNullOrBlank() }
        if (playable.isEmpty()) return

        val idx = playable.indexOfFirst { it.id == stateVal.currentSong?.id }
        val prevIdx = if (idx <= 0) playable.lastIndex else idx - 1
        playSong(playable[prevIdx], stateVal.queue)
    }

    fun setPlaybackSpeed(speed: Float) {
        _state.update { it.copy(playbackSpeed = speed) }
        val mp = mediaPlayer ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val wasPlaying = mp.isPlaying
                mp.playbackParams = mp.playbackParams.setSpeed(speed)
                if (!wasPlaying) mp.pause()
            } catch (_: Exception) {
            }
        }
    }

    fun toggleShuffle() {
        _state.update { it.copy(isShuffle = !it.isShuffle) }
    }

    fun cycleRepeatMode() {
        _state.update {
            val next = when (it.repeatMode) {
                RepeatMode.OFF -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.OFF
            }
            it.copy(repeatMode = next)
        }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun updateCurrentSongMetadata(updated: SongEntity) {
        _state.update { stateVal ->
            val refreshedQueue = stateVal.queue.map { if (it.id == updated.id) updated else it }
            val refreshedCurrent = if (stateVal.currentSong?.id == updated.id) updated else stateVal.currentSong
            stateVal.copy(currentSong = refreshedCurrent, queue = refreshedQueue)
        }
    }

    /**
     * Generates a clean 3.2-second offline PCM funk-chord sound check via AudioTrack
     * so users can verify offline speaker output without faking any copyrighted track.
     */
    fun playOfflineSoundCheck() {
        if (_state.value.isSoundCheckPlaying) {
            stopSoundCheck()
            return
        }
        soundCheckJob?.cancel()
        soundCheckJob = scope.launch(Dispatchers.IO) {
            _state.update { it.copy(isSoundCheckPlaying = true) }
            val sampleRate = 22050
            val durationSec = 3.2
            val totalSamples = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(totalSamples)
            // Warm A-minor 7th groove pulse (220Hz, 261.6Hz, 329.6Hz, 392Hz)
            val chord = doubleArrayOf(220.0, 261.63, 329.63, 392.0)
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                val beatEnv = (0.35 + 0.65 * kotlin.math.abs(sin(PI * t * 2.0))).coerceIn(0.0, 1.0)
                val fadeOut = ((totalSamples - i).toDouble() / (sampleRate * 0.4)).coerceIn(0.0, 1.0)
                var sample = 0.0
                for (freq in chord) {
                    sample += sin(2.0 * PI * freq * t)
                }
                pcm[i] = ((sample / chord.size) * 0.35 * beatEnv * fadeOut * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }

            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, pcm.size * 2))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                delay(3300L)
            } catch (_: Exception) {
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {
                }
                _state.update { it.copy(isSoundCheckPlaying = false) }
            }
        }
    }

    private fun stopSoundCheck() {
        soundCheckJob?.cancel()
        soundCheckJob = null
        _state.update { it.copy(isSoundCheckPlaying = false) }
    }

    private fun handleCompletion() {
        val stateVal = _state.value
        val current = stateVal.currentSong ?: return
        if (stateVal.repeatMode == RepeatMode.ONE) {
            playSong(current, stateVal.queue)
            return
        }
        val playable = stateVal.queue.filter { !it.audioUri.isNullOrBlank() }
        if (playable.isEmpty()) {
            _state.update { it.copy(isPlaying = false, positionMs = 0L) }
            return
        }
        val idx = playable.indexOfFirst { it.id == current.id }
        val hasNext = idx != -1 && idx + 1 < playable.size
        if (hasNext || stateVal.repeatMode == RepeatMode.ALL || stateVal.isShuffle) {
            skipNext()
        } else {
            _state.update { it.copy(isPlaying = false, positionMs = 0L) }
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null) {
                    try {
                        if (mp.isPlaying) {
                            _state.update {
                                it.copy(
                                    positionMs = mp.currentPosition.toLong(),
                                    durationMs = mp.duration.toLong().coerceAtLeast(it.durationMs)
                                )
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
                delay(250L)
            }
        }
    }

    private suspend fun extractAlbumArt(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val bytes = retriever.embeddedPicture ?: return@withContext null
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        stopSoundCheck()
        releasePlayer()
    }

    private fun releasePlayer() {
        progressJob?.cancel()
        progressJob = null
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }
}
