package com.example.audio

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

@OptIn(UnstableApi::class)
class YasinAudioManager(
    context: Context,
    private val scope: CoroutineScope
) {
    private val appContext = context.applicationContext

    private val httpDataSourceFactory = DefaultHttpDataSource.Factory()
        .setAllowCrossProtocolRedirects(true)
        .setConnectTimeoutMs(10_000)
        .setReadTimeoutMs(15_000)

    private val cache: SimpleCache = AudioCacheHolder.getCache(appContext)

    private val cacheDataSourceFactory = CacheDataSource.Factory()
        .setCache(cache)
        .setUpstreamDataSourceFactory(httpDataSourceFactory)
        .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(appContext)
        .setMediaSourceFactory(DefaultMediaSourceFactory(cacheDataSourceFactory))
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
                .build(),
            true
        )
        .build()

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var arabicTtsSupported = false
    private var indonesianTtsSupported = false

    private var currentQueue: List<AudioTrackItem> = emptyList()
    private var currentIndex: Int = 0
    private var downloadJob: Job? = null
    private var currentQari: QariOption = QariOption.ALAFASY

    private val _playbackState = MutableStateFlow(AudioPlaybackState())
    val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    init {
        initExoPlayerListener()
        initTextToSpeech()
        refreshCachedYasinCount(currentQari)
    }

    private fun initExoPlayerListener() {
        exoPlayer.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        _playbackState.update { it.copy(isBuffering = true, errorMessage = null) }
                    }
                    Player.STATE_READY -> {
                        _playbackState.update { it.copy(isBuffering = false, errorMessage = null) }
                    }
                    Player.STATE_ENDED -> {
                        if (!_playbackState.value.isUsingTts) {
                            advanceQueue()
                        }
                    }
                    Player.STATE_IDLE -> {
                        _playbackState.update { it.copy(isBuffering = false) }
                    }
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (!_playbackState.value.isUsingTts) {
                    _playbackState.update { it.copy(isPlaying = isPlaying) }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val track = _playbackState.value.activeTrack
                val hasInternet = isNetworkAvailable()
                val msg = if (!hasInternet) {
                    "Tidak ada koneksi internet. Hubungkan internet atau unduh audio Surah Yasin untuk diputar offline."
                } else {
                    "Gagal memutar audio (${track?.title ?: ""}). Coba lagi atau ganti Qari di pengaturan."
                }
                _playbackState.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = msg
                    )
                }
            }
        })
    }

    private fun initTextToSpeech() {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                val arLocale = Locale.forLanguageTag("ar")
                val idLocale = Locale.forLanguageTag("id-ID")
                arabicTtsSupported = (tts?.isLanguageAvailable(arLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED) >= TextToSpeech.LANG_AVAILABLE
                indonesianTtsSupported = (tts?.isLanguageAvailable(idLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED) >= TextToSpeech.LANG_AVAILABLE
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _playbackState.update {
                            it.copy(isPlaying = true, isBuffering = false, errorMessage = null)
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        scope.launch(Dispatchers.Main) {
                            if (_playbackState.value.isUsingTts && _playbackState.value.activeTrack?.id == utteranceId) {
                                advanceQueue()
                            }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        scope.launch(Dispatchers.Main) {
                            _playbackState.update {
                                it.copy(
                                    isPlaying = false,
                                    isBuffering = false,
                                    errorMessage = "Suara perangkat tidak tersedia untuk bacaan ini."
                                )
                            }
                        }
                    }
                })
            }
        }
    }

    fun playQueue(queue: List<AudioTrackItem>, startIndex: Int = 0) {
        if (queue.isEmpty()) return
        currentQueue = queue
        currentIndex = startIndex.coerceIn(0, queue.lastIndex)
        playCurrentIndex()
    }

    fun playSingle(track: AudioTrackItem) {
        playQueue(listOf(track), 0)
    }

    private fun playCurrentIndex() {
        val track = currentQueue.getOrNull(currentIndex) ?: return
        stopInternalPlayers()

        when (val source = track.source) {
            is AudioSourceType.Murottal -> {
                _playbackState.update {
                    it.copy(
                        activeTrack = track,
                        isPlaying = true,
                        isBuffering = true,
                        isUsingTts = false,
                        queueIndex = currentIndex,
                        queueSize = currentQueue.size,
                        errorMessage = null
                    )
                }
                val mediaItems = source.urls.map { MediaItem.fromUri(it) }
                exoPlayer.setMediaItems(mediaItems)
                exoPlayer.setPlaybackSpeed(_playbackState.value.playbackSpeed)
                exoPlayer.prepare()
                exoPlayer.play()
                refreshCachedYasinCount(currentQari)
            }
            is AudioSourceType.Speech -> {
                if (!ttsReady) {
                    _playbackState.update {
                        it.copy(
                            activeTrack = track,
                            isPlaying = false,
                            isBuffering = false,
                            isUsingTts = true,
                            queueIndex = currentIndex,
                            queueSize = currentQueue.size,
                            errorMessage = "Mesin suara perangkat sedang disiapkan, coba ketuk putar sekali lagi."
                        )
                    }
                    return
                }
                val engine = tts ?: return
                val textToSpeak: String
                if (arabicTtsSupported) {
                    engine.language = Locale.forLanguageTag("ar")
                    textToSpeak = source.arabicText
                } else if (indonesianTtsSupported) {
                    engine.language = Locale.forLanguageTag("id-ID")
                    textToSpeak = source.indonesianText
                } else {
                    engine.language = Locale.getDefault()
                    textToSpeak = source.indonesianText
                }
                engine.setSpeechRate(_playbackState.value.playbackSpeed)

                _playbackState.update {
                    it.copy(
                        activeTrack = track,
                        isPlaying = true,
                        isBuffering = false,
                        isUsingTts = true,
                        queueIndex = currentIndex,
                        queueSize = currentQueue.size,
                        errorMessage = null
                    )
                }
                val params = Bundle()
                engine.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, params, track.id)
            }
        }
    }

    private fun advanceQueue() {
        if (currentIndex + 1 < currentQueue.size) {
            currentIndex += 1
            playCurrentIndex()
        } else {
            _playbackState.update { it.copy(isPlaying = false, isBuffering = false) }
        }
    }

    fun togglePlayPause() {
        val state = _playbackState.value
        val active = state.activeTrack ?: return
        if (state.isUsingTts) {
            if (state.isPlaying) {
                tts?.stop()
                _playbackState.update { it.copy(isPlaying = false) }
            } else {
                playCurrentIndex()
            }
        } else {
            if (exoPlayer.isPlaying) {
                exoPlayer.pause()
            } else {
                if (exoPlayer.playbackState == Player.STATE_ENDED || exoPlayer.playbackState == Player.STATE_IDLE) {
                    playQueue(currentQueue.ifEmpty { listOf(active) }, currentIndex)
                } else {
                    exoPlayer.play()
                }
            }
        }
    }

    fun skipNext() {
        if (currentIndex + 1 < currentQueue.size) {
            currentIndex += 1
            playCurrentIndex()
        }
    }

    fun skipPrevious() {
        if (currentIndex - 1 >= 0) {
            currentIndex -= 1
            playCurrentIndex()
        }
    }

    fun stop() {
        stopInternalPlayers()
        _playbackState.update {
            it.copy(
                activeTrack = null,
                isPlaying = false,
                isBuffering = false,
                isUsingTts = false,
                errorMessage = null
            )
        }
    }

    fun clearError() {
        _playbackState.update { it.copy(errorMessage = null) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val safeSpeed = speed.coerceIn(0.75f, 1.5f)
        exoPlayer.setPlaybackSpeed(safeSpeed)
        tts?.setSpeechRate(safeSpeed)
        _playbackState.update { it.copy(playbackSpeed = safeSpeed) }
    }

    fun updateQari(qari: QariOption) {
        currentQari = qari
        refreshCachedYasinCount(qari)
    }

    fun refreshCachedYasinCount(qari: QariOption) {
        scope.launch(Dispatchers.IO) {
            var cached = 0
            for (ayah in 1..83) {
                val url = AudioUrlMapper.yasinAyahUrl(qari, ayah)
                if (cache.isCached(url, 0L, 1L)) {
                    cached++
                }
            }
            _playbackState.update { it.copy(cachedYasinCount = cached) }
        }
    }

    fun downloadYasinOffline(qari: QariOption) {
        if (downloadJob?.isActive == true) return
        if (!isNetworkAvailable()) {
            _playbackState.update {
                it.copy(errorMessage = "Perlu koneksi internet untuk mengunduh audio Surah Yasin.")
            }
            return
        }
        downloadJob = scope.launch {
            _playbackState.update { it.copy(downloadProgress = 0.01f, errorMessage = null) }
            val total = 83
            var completed = 0
            var failed = false
            withContext(Dispatchers.IO) {
                val dataSource = cacheDataSourceFactory.createDataSourceForDownloading()
                val buffer = ByteArray(16 * 1024)
                for (ayah in 1..total) {
                    val url = AudioUrlMapper.yasinAyahUrl(qari, ayah)
                    if (!cache.isCached(url, 0L, 1L)) {
                        try {
                            val dataSpec = DataSpec.Builder().setUri(url).build()
                            dataSource.open(dataSpec)
                            while (dataSource.read(buffer, 0, buffer.size) != -1) {
                                // Reading through CacheDataSource writes directly into SimpleCache
                            }
                        } catch (_: Exception) {
                            failed = true
                        } finally {
                            try {
                                dataSource.close()
                            } catch (_: Exception) {
                            }
                        }
                    }
                    completed++
                    _playbackState.update {
                        it.copy(
                            downloadProgress = completed.toFloat() / total.toFloat(),
                            cachedYasinCount = if (!failed) completed else it.cachedYasinCount
                        )
                    }
                }
            }
            refreshCachedYasinCount(qari)
            _playbackState.update {
                it.copy(
                    downloadProgress = null,
                    errorMessage = if (failed) "Sebagian audio gagal diunduh. Periksa koneksi lalu coba lagi." else null
                )
            }
        }
    }

    private fun stopInternalPlayers() {
        exoPlayer.stop()
        exoPlayer.clearMediaItems()
        tts?.stop()
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun release() {
        downloadJob?.cancel()
        exoPlayer.release()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}

@OptIn(UnstableApi::class)
private object AudioCacheHolder {
    @Volatile
    private var instance: SimpleCache? = null

    fun getCache(context: Context): SimpleCache {
        return instance ?: synchronized(this) {
            instance ?: SimpleCache(
                File(context.cacheDir, "murottal_cache"),
                LeastRecentlyUsedCacheEvictor(100L * 1024L * 1024L),
                StandaloneDatabaseProvider(context)
            ).also { instance = it }
        }
    }
}
