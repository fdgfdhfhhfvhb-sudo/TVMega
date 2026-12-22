package com.example.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.database.FavoriteMusicEntity
import com.example.data.models.AppVersionInfo
import com.example.data.models.ContentType
import com.example.data.models.Episode
import com.example.data.models.LiveChannel
import com.example.data.models.MediaCardItem
import com.example.data.models.Movie
import com.example.data.models.MusicPlaylist
import com.example.data.models.MusicTrack
import com.example.data.models.Season
import com.example.data.models.Series
import com.example.data.models.UserProfile
import com.example.data.network.NetworkMonitor
import com.example.data.repositories.CatalogRepository
import com.example.data.repositories.CatalogSnapshot
import com.example.data.repositories.UserDataRepository
import com.example.data.settings.AppPreferencesState
import com.example.data.settings.PreferencesManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MusicPlayerState(
    val queue: List<MusicTrack> = emptyList(),
    val currentIndex: Int = 0,
    val shuffleEnabled: Boolean = false,
    val repeatEnabled: Boolean = false,
) {
    val currentTrack: MusicTrack? get() = queue.getOrNull(currentIndex)
}

data class VideoPlayerRequest(
    val contentId: String,
    val contentType: ContentType,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val videoUrl: String,
    val episodeList: List<Episode> = emptyList(),
    val currentEpisodeIndex: Int = 0,
    val seasonNumber: Int? = null,
    val startPositionMs: Long = 0L,
) {
    fun toMediaCardItem(): MediaCardItem = MediaCardItem(
        id = contentId,
        contentType = contentType,
        titleEn = titleEn,
        titleFr = titleFr,
        titleAr = titleAr,
        posterUrl = posterUrl,
        backdropUrl = backdropUrl,
    )
}

data class SearchResults(
    val query: String = "",
    val movies: List<Movie> = emptyList(),
    val series: List<Series> = emptyList(),
    val channels: List<LiveChannel> = emptyList(),
    val tracks: List<MusicTrack> = emptyList(),
) {
    val isEmpty: Boolean
        get() = movies.isEmpty() && series.isEmpty() && channels.isEmpty() && tracks.isEmpty()
}

@OptIn(ExperimentalCoroutinesApi::class)
class TVMegaViewModel(
    private val catalogRepository: CatalogRepository,
    private val userDataRepository: UserDataRepository,
    private val preferencesManager: PreferencesManager,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {

    val prefsState: StateFlow<AppPreferencesState> = preferencesManager.state
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppPreferencesState())

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    private val _prefsLoaded = MutableStateFlow(false)
    val prefsLoaded: StateFlow<Boolean> = _prefsLoaded.asStateFlow()

    private val _catalog = MutableStateFlow(CatalogSnapshot())
    val catalog: StateFlow<CatalogSnapshot> = _catalog.asStateFlow()

    private val _isCatalogLoading = MutableStateFlow(false)
    val isCatalogLoading: StateFlow<Boolean> = _isCatalogLoading.asStateFlow()

    private val _catalogError = MutableStateFlow<String?>(null)
    val catalogError: StateFlow<String?> = _catalogError.asStateFlow()

    /**
     * Only becomes true when an actual network-dependent catalog fetch fails because the device
     * has no connectivity. Never shown on startup when online or as a preview.
     */
    private val _showOfflineScreen = MutableStateFlow(false)
    val showOfflineScreen: StateFlow<Boolean> = _showOfflineScreen.asStateFlow()

    private val _availableUpdate = MutableStateFlow<AppVersionInfo?>(null)
    val availableUpdate: StateFlow<AppVersionInfo?> = _availableUpdate.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow(SearchResults())
    val searchResults: StateFlow<SearchResults> = _searchResults.asStateFlow()

    private val _selectedLiveChannel = MutableStateFlow<LiveChannel?>(null)
    val selectedLiveChannel: StateFlow<LiveChannel?> = _selectedLiveChannel.asStateFlow()

    private val _activeVideoRequest = MutableStateFlow<VideoPlayerRequest?>(null)
    val activeVideoRequest: StateFlow<VideoPlayerRequest?> = _activeVideoRequest.asStateFlow()

    private val _musicPlayerState = MutableStateFlow(MusicPlayerState())
    val musicPlayerState: StateFlow<MusicPlayerState> = _musicPlayerState.asStateFlow()

    private val _selectedPlaylist = MutableStateFlow<MusicPlaylist?>(null)
    val selectedPlaylist: StateFlow<MusicPlaylist?> = _selectedPlaylist.asStateFlow()

    val watchlist: StateFlow<List<MediaCardItem>> = prefsState
        .flatMapLatest { prefs ->
            val pid = prefs.profile?.profileId
            if (pid.isNullOrBlank()) flowOf(emptyList())
            else userDataRepository.observeWatchlist(pid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchHistory: StateFlow<List<MediaCardItem>> = prefsState
        .flatMapLatest { prefs ->
            val pid = prefs.profile?.profileId
            if (pid.isNullOrBlank()) flowOf(emptyList())
            else userDataRepository.observeWatchHistory(pid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val continueWatching: StateFlow<List<MediaCardItem>> = prefsState
        .flatMapLatest { prefs ->
            val pid = prefs.profile?.profileId
            if (pid.isNullOrBlank()) flowOf(emptyList())
            else userDataRepository.observeContinueWatching(pid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteMusic: StateFlow<List<FavoriteMusicEntity>> = prefsState
        .flatMapLatest { prefs ->
            val pid = prefs.profile?.profileId
            if (pid.isNullOrBlank()) flowOf(emptyList())
            else userDataRepository.observeFavoriteMusic(pid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            preferencesManager.getSnapshot()
            _prefsLoaded.value = true
        }
        refreshCatalog(forceRefresh = false)
        // Automatically reload when connectivity returns after an offline error
        viewModelScope.launch {
            var wasOffline = false
            networkMonitor.isOnline.collect { online ->
                if (!online) {
                    wasOffline = true
                } else if (wasOffline && (_showOfflineScreen.value || !_catalog.value.loadedFromNetwork)) {
                    wasOffline = false
                    refreshCatalog(forceRefresh = true)
                }
            }
        }
    }

    fun refreshCatalog(forceRefresh: Boolean = true) {
        viewModelScope.launch {
            if (!networkMonitor.checkCurrentConnectivity() && !_catalog.value.loadedFromNetwork) {
                _showOfflineScreen.value = true
                _catalogError.value = "No internet connection"
                _isCatalogLoading.value = false
                return@launch
            }
            _isCatalogLoading.value = true
            _catalogError.value = null
            val result = catalogRepository.loadFullCatalog(forceRefresh = forceRefresh)
            _catalog.value = result.snapshot
            if (result.isOfflineError && !result.snapshot.loadedFromNetwork) {
                _showOfflineScreen.value = true
                _catalogError.value = result.errorMessage
            } else {
                _showOfflineScreen.value = false
                _catalogError.value = result.errorMessage
                val latest = result.snapshot.latestVersion
                if (latest != null && latest.versionCode > BuildConfig.VERSION_CODE) {
                    _availableUpdate.value = latest
                }
            }
            _isCatalogLoading.value = false
            if (_searchQuery.value.isNotBlank()) {
                performSearch(_searchQuery.value)
            }
        }
    }

    fun dismissOfflineScreenIfConnected() {
        if (networkMonitor.checkCurrentConnectivity()) {
            _showOfflineScreen.value = false
            refreshCatalog(forceRefresh = true)
        }
    }

    fun dismissUpdateDialog() {
        _availableUpdate.value = null
    }

    fun setLanguage(code: String) {
        viewModelScope.launch { preferencesManager.setLanguage(code) }
    }

    fun completeOnboarding() {
        viewModelScope.launch { preferencesManager.completeOnboarding() }
    }

    fun saveProfile(
        name: String,
        username: String,
        avatarIndex: Int,
        avatarUrl: String? = null,
        onComplete: () -> Unit = {},
    ) {
        viewModelScope.launch {
            userDataRepository.saveProfile(name, username, avatarIndex, avatarUrl)
            onComplete()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        performSearch(query)
    }

    fun performSearch(rawQuery: String) {
        val q = rawQuery.trim().lowercase()
        val snap = _catalog.value
        if (q.isEmpty()) {
            _searchResults.value = SearchResults()
            return
        }
        val movies = snap.movies.filter { m ->
            matches(q, m.titleEn, m.titleFr, m.titleAr, m.descriptionEn, m.descriptionFr, m.descriptionAr)
        }
        val series = snap.series.filter { s ->
            matches(q, s.titleEn, s.titleFr, s.titleAr, s.descriptionEn, s.descriptionFr, s.descriptionAr)
        }
        val channels = snap.liveChannels.filter { c ->
            matches(
                q, c.titleEn, c.titleFr, c.titleAr,
                c.descriptionEn, c.descriptionFr, c.descriptionAr, c.category.orEmpty(),
            )
        }
        val tracks = snap.musicTracks.filter { t ->
            matches(q, t.titleEn, t.titleFr, t.titleAr, t.artist, t.album)
        }
        _searchResults.value = SearchResults(
            query = rawQuery,
            movies = movies,
            series = series,
            channels = channels,
            tracks = tracks,
        )
    }

    private fun matches(query: String, vararg fields: String): Boolean =
        fields.any { it.isNotBlank() && it.lowercase().contains(query) }

    suspend fun loadSeasonsAndEpisodes(seriesId: String): Pair<List<Season>, List<Episode>> =
        catalogRepository.loadSeasonsAndEpisodes(seriesId)

    fun isInWatchlistFlow(contentId: String, contentType: ContentType) =
        prefsState.flatMapLatest { prefs ->
            val pid = prefs.profile?.profileId
            if (pid.isNullOrBlank()) flowOf(false)
            else userDataRepository.isInWatchlist(pid, contentId, contentType)
        }

    fun toggleWatchlist(item: MediaCardItem, currentlySaved: Boolean) {
        val profile = prefsState.value.profile ?: return
        viewModelScope.launch {
            if (currentlySaved) {
                userDataRepository.removeFromWatchlist(profile, item.id, item.contentType)
            } else {
                userDataRepository.addToWatchlist(profile, item)
            }
        }
    }

    fun removeFromWatchlist(contentId: String, contentType: ContentType) {
        val profile = prefsState.value.profile ?: return
        viewModelScope.launch {
            userDataRepository.removeFromWatchlist(profile, contentId, contentType)
        }
    }

    /**
     * Only invoked by the active VideoPlayerScreen once playback actually starts.
     */
    fun recordPlaybackProgress(
        item: MediaCardItem,
        positionMs: Long,
        durationMs: Long,
        episodeId: String? = null,
        episodeNumber: Int? = null,
        seasonNumber: Int? = null,
    ) {
        val profile = prefsState.value.profile ?: return
        viewModelScope.launch {
            userDataRepository.recordPlaybackProgress(
                profile = profile,
                item = item,
                positionMs = positionMs,
                durationMs = durationMs,
                episodeId = episodeId,
                episodeNumber = episodeNumber,
                seasonNumber = seasonNumber,
            )
        }
    }

    fun removeFromHistory(contentId: String, contentType: ContentType) {
        val profile = prefsState.value.profile ?: return
        viewModelScope.launch {
            userDataRepository.removeFromHistory(profile, contentId, contentType)
        }
    }

    fun clearHistory() {
        val profile = prefsState.value.profile ?: return
        viewModelScope.launch { userDataRepository.clearHistory(profile) }
    }

    suspend fun getResumePosition(contentId: String, contentType: ContentType): Long {
        val pid = prefsState.value.profile?.profileId ?: return 0L
        return userDataRepository.getSavedPosition(pid, contentId, contentType)
    }

    fun selectLiveChannel(channel: LiveChannel) {
        _selectedLiveChannel.value = channel
    }

    fun prepareMoviePlayback(movie: Movie, trailerOnly: Boolean = false) {
        val url = if (trailerOnly) movie.trailerUrl else movie.videoUrl
        if (url.isNullOrBlank()) return
        viewModelScope.launch {
            val resumePos = if (trailerOnly) 0L else getResumePosition(movie.id, ContentType.MOVIE)
            _activeVideoRequest.value = VideoPlayerRequest(
                contentId = movie.id,
                contentType = ContentType.MOVIE,
                titleEn = movie.titleEn,
                titleFr = movie.titleFr,
                titleAr = movie.titleAr,
                posterUrl = movie.posterUrl,
                backdropUrl = movie.backdropUrl,
                videoUrl = url,
                startPositionMs = resumePos,
            )
        }
    }

    fun prepareEpisodePlayback(
        series: Series,
        episodes: List<Episode>,
        episodeIndex: Int,
        seasonNumber: Int?,
    ) {
        val ep = episodes.getOrNull(episodeIndex) ?: return
        val url = ep.videoUrl ?: return
        viewModelScope.launch {
            val resumePos = getResumePosition(series.id, ContentType.SERIES)
            _activeVideoRequest.value = VideoPlayerRequest(
                contentId = series.id,
                contentType = ContentType.SERIES,
                titleEn = "${series.titleEn} • E${ep.episodeNumber} ${ep.titleEn}",
                titleFr = "${series.titleFr} • E${ep.episodeNumber} ${ep.titleFr}",
                titleAr = "${series.titleAr} • ح${ep.episodeNumber} ${ep.titleAr}",
                posterUrl = series.posterUrl,
                backdropUrl = ep.thumbnailUrl ?: series.backdropUrl,
                videoUrl = url,
                episodeList = episodes,
                currentEpisodeIndex = episodeIndex,
                seasonNumber = seasonNumber,
                startPositionMs = resumePos,
            )
        }
    }

    fun playEpisodeAtIndex(index: Int) {
        val current = _activeVideoRequest.value ?: return
        val ep = current.episodeList.getOrNull(index) ?: return
        val url = ep.videoUrl ?: return
        val baseTitle = current.titleEn.substringBefore(" • ")
        _activeVideoRequest.value = current.copy(
            titleEn = "$baseTitle • E${ep.episodeNumber} ${ep.titleEn}",
            titleFr = "${current.titleFr.substringBefore(" • ")} • E${ep.episodeNumber} ${ep.titleFr}",
            titleAr = "${current.titleAr.substringBefore(" • ")} • ح${ep.episodeNumber} ${ep.titleAr}",
            backdropUrl = ep.thumbnailUrl ?: current.backdropUrl,
            videoUrl = url,
            currentEpisodeIndex = index,
            startPositionMs = 0L,
        )
    }

    fun startMusicQueue(tracks: List<MusicTrack>, startIndex: Int = 0, shuffle: Boolean = false) {
        if (tracks.isEmpty()) return
        val ordered = if (shuffle) tracks.shuffled() else tracks
        val safeIdx = startIndex.coerceIn(0, ordered.lastIndex)
        _musicPlayerState.value = _musicPlayerState.value.copy(
            queue = ordered,
            currentIndex = safeIdx,
            shuffleEnabled = shuffle,
        )
    }

    fun nextTrack() {
        val state = _musicPlayerState.value
        if (state.queue.isEmpty()) return
        val nextIdx = if (state.shuffleEnabled && state.queue.size > 1) {
            (state.queue.indices - state.currentIndex).random()
        } else {
            (state.currentIndex + 1) % state.queue.size
        }
        _musicPlayerState.value = state.copy(currentIndex = nextIdx)
    }

    fun previousTrack() {
        val state = _musicPlayerState.value
        if (state.queue.isEmpty()) return
        val prevIdx = if (state.currentIndex > 0) state.currentIndex - 1 else state.queue.lastIndex
        _musicPlayerState.value = state.copy(currentIndex = prevIdx)
    }

    fun toggleShuffle() {
        val state = _musicPlayerState.value
        _musicPlayerState.value = state.copy(shuffleEnabled = !state.shuffleEnabled)
    }

    fun toggleRepeat() {
        val state = _musicPlayerState.value
        _musicPlayerState.value = state.copy(repeatEnabled = !state.repeatEnabled)
    }

    fun toggleFavoriteMusic(track: MusicTrack) {
        val profile = prefsState.value.profile ?: return
        val currentlyFav = favoriteMusic.value.any { it.trackId == track.id }
        viewModelScope.launch {
            userDataRepository.toggleFavoriteMusic(profile, track, currentlyFav)
        }
    }

    fun selectPlaylist(playlist: MusicPlaylist) {
        _selectedPlaylist.value = playlist
    }

    fun getActiveProfile(): UserProfile? = prefsState.value.profile

    override fun onCleared() {
        super.onCleared()
        networkMonitor.unregister()
    }

    class Factory(
        private val catalogRepository: CatalogRepository,
        private val userDataRepository: UserDataRepository,
        private val preferencesManager: PreferencesManager,
        private val networkMonitor: NetworkMonitor,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TVMegaViewModel(
                catalogRepository = catalogRepository,
                userDataRepository = userDataRepository,
                preferencesManager = preferencesManager,
                networkMonitor = networkMonitor,
            ) as T
        }
    }
}
