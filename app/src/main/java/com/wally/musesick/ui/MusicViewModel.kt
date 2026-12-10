package com.wally.musesick.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import coil.Coil
import coil.request.ImageRequest
import com.wally.musesick.update.AppUpdateInfo
import com.wally.musesick.update.UpdateManager
import androidx.compose.ui.graphics.Color
import com.wally.musesick.model.AppTheme
import com.wally.musesick.model.Album
import com.wally.musesick.model.AlbumStat
import com.wally.musesick.model.Artist
import com.wally.musesick.model.ArtistDetailData
import com.wally.musesick.model.ArtistStat
import com.wally.musesick.model.AudioFormat
import com.wally.musesick.model.DailyListeningBar
import com.wally.musesick.model.GenreStat
import com.wally.musesick.model.MusesickStatsUiState
import com.wally.musesick.model.NewSongReelItem
import com.wally.musesick.model.PlaybackState
import com.wally.musesick.model.PlaybackStatus
import com.wally.musesick.model.RecentSearchItem
import com.wally.musesick.model.RecentSearchType
import com.wally.musesick.model.SearchFilter
import com.wally.musesick.model.SearchResult
import com.wally.musesick.model.StatsMonthTab
import com.wally.musesick.model.Track
import com.wally.musesick.model.TrackStat
import com.wally.musesick.repository.PlaySessionRecord
import com.wally.musesick.player.PlayerManager
import com.wally.musesick.repository.ArtistRepository
import com.wally.musesick.repository.LocalAudioRepository
import com.wally.musesick.repository.YouTubeRepository
import com.wally.musesick.model.Playlist
import com.wally.musesick.model.PlayerStyle
import com.wally.musesick.model.YouTubePlaylistData
import com.wally.musesick.repository.PlaylistRepository
import com.wally.musesick.repository.FavoriteArtistsRepository
import com.wally.musesick.repository.ITunesGenreRepository
import com.wally.musesick.repository.RecentlyPlayedRepository
import com.wally.musesick.repository.SearchHistoryRepository
import com.wally.musesick.repository.SettingsRepository
import com.wally.musesick.repository.PlayCountRepository
import com.wally.musesick.repository.SuggestedPlaylistsRepository
import com.wally.musesick.model.LyricsUiState
import com.wally.musesick.model.SpotifyAccountInfo
import com.wally.musesick.model.SpotifyPlaylistData
import com.wally.musesick.model.UserProfile
import com.wally.musesick.repository.DownloadRepository
import com.wally.musesick.repository.DownloadedTrack
import com.wally.musesick.repository.AnimatedArtworkRepository
import com.wally.musesick.repository.LyricsRepository
import com.wally.musesick.repository.LyricsResult
import com.wally.musesick.repository.SpotifyRepository
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

enum class ScreenState {
    HOME,
    ARTIST_DETAIL,
    ALBUM_DETAIL,
    PLAYLIST_DETAIL,
    ARTIST_MANAGER,
    ARTIST_TRACK_LIST,
    SEARCH,
    RECENTLY_PLAYED,
    SETTINGS,
    SETTINGS_APP_THEME,
    SETTINGS_AUTO_SYNC,
    SETTINGS_PROFILE_MENU,
    SETTINGS_EDIT_PROFILE,
    SETTINGS_STATS
}

enum class ArtistTrackListType {
    SONGS
}

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val ytRepository = YouTubeRepository()
    private val spotifyRepository = SpotifyRepository()
    private val localRepository = LocalAudioRepository(application)
    private val playlistRepository = PlaylistRepository(application)
    private val artistRepository = ArtistRepository(application)
    private val recentlyPlayedRepository = RecentlyPlayedRepository(application)
    private val favoriteArtistsRepository = FavoriteArtistsRepository(application)
    private val searchHistoryRepository = SearchHistoryRepository(application)
    private val settingsRepository = SettingsRepository(application)
    private val playCountRepository = PlayCountRepository(application)
    private val suggestedPlaylistsRepository = SuggestedPlaylistsRepository(application, ytRepository, playCountRepository)
    private val iTunesGenreRepository = ITunesGenreRepository()
    private val lyricsRepository = LyricsRepository(java.io.File(application.cacheDir, "lyrics_cache"))
    private val animatedArtworkRepository = AnimatedArtworkRepository(application)
    private val updateManager = UpdateManager()
    val playerManager = PlayerManager.getInstance(application)
    val downloadRepository = DownloadRepository.getInstance(application, ytRepository)

    val downloadedTracks: StateFlow<Map<String, DownloadedTrack>> = downloadRepository.downloads
    val activeDownloads: StateFlow<Map<String, Float>> = downloadRepository.activeDownloads
    val totalDownloadStorage: StateFlow<String> = downloadRepository.totalStorageFormatted

    private val _isOffline = MutableStateFlow(!isNetworkConnected())
    val isOffline: StateFlow<Boolean> = _isOffline.asStateFlow()

    private val coroutineExceptionHandler = CoroutineExceptionHandler { _, throwable ->
        android.util.Log.e("MusicViewModel", "Coroutine network/runtime exception ignored", throwable)
    }

    // Lyrics State
    private val _lyricsState = MutableStateFlow<LyricsUiState>(LyricsUiState.Idle)
    val lyricsState: StateFlow<LyricsUiState> = _lyricsState.asStateFlow()
    private val lyricsCache = mutableMapOf<String, LyricsUiState>()
    private var lastLyricsTrackId: String? = null

    private val _animatedArtworkUrls = MutableStateFlow<Map<String, String>>(emptyMap())
    val animatedArtworkUrls: StateFlow<Map<String, String>> = _animatedArtworkUrls.asStateFlow()
    private val resolvedAnimatedArtIds = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    // Onboarding & Preferences
    private val _hasCompletedArtistOnboarding = MutableStateFlow(settingsRepository.hasCompletedArtistOnboarding())
    val hasCompletedArtistOnboarding: StateFlow<Boolean> = _hasCompletedArtistOnboarding.asStateFlow()

    private val _playerStyle = MutableStateFlow(settingsRepository.getPlayerStyle())
    val playerStyle: StateFlow<PlayerStyle> = _playerStyle.asStateFlow()

    private val _appTheme = MutableStateFlow(settingsRepository.getAppTheme())
    val appTheme: StateFlow<AppTheme> = _appTheme.asStateFlow()

    private val _appThemeVariant = MutableStateFlow(
        settingsRepository.getAppThemeVariant().ifBlank { _appTheme.value.defaultVariant }
    )
    val appThemeVariant: StateFlow<String> = _appThemeVariant.asStateFlow()

    private val _playerTheme = MutableStateFlow(settingsRepository.getPlayerTheme())
    val playerTheme: StateFlow<AppTheme?> = _playerTheme.asStateFlow()

    private val _playerThemeVariant = MutableStateFlow(
        settingsRepository.getPlayerThemeVariant() ?: _playerTheme.value?.defaultVariant
    )
    val playerThemeVariant: StateFlow<String?> = _playerThemeVariant.asStateFlow()

    private val _customAccentColor = MutableStateFlow(Color(settingsRepository.getCustomAccentColor()))
    val customAccentColor: StateFlow<Color> = _customAccentColor.asStateFlow()

    private val _customThemeImagePath = MutableStateFlow(settingsRepository.getCustomThemeImagePath())
    val customThemeImagePath: StateFlow<String?> = _customThemeImagePath.asStateFlow()

    private val _animationsEnabled = MutableStateFlow(settingsRepository.isAnimationsEnabled())
    val animationsEnabled: StateFlow<Boolean> = _animationsEnabled.asStateFlow()

    private val _suggestedSongsEnabled = MutableStateFlow(settingsRepository.isSuggestedSongsEnabled())
    val suggestedSongsEnabled: StateFlow<Boolean> = _suggestedSongsEnabled.asStateFlow()

    private val _loadingArtistRadioId = MutableStateFlow<String?>(null)
    val loadingArtistRadioId: StateFlow<String?> = _loadingArtistRadioId.asStateFlow()
    private var artistRadioJob: Job? = null

    private val _isSettingsDialogOpen = MutableStateFlow(false)
    val isSettingsDialogOpen: StateFlow<Boolean> = _isSettingsDialogOpen.asStateFlow()

    // Suggested Playlists State
    private val _suggestedPlaylists = MutableStateFlow<List<Playlist>>(emptyList())
    val suggestedPlaylists: StateFlow<List<Playlist>> = _suggestedPlaylists.asStateFlow()

    private val _exploreGenrePlaylists = MutableStateFlow<List<Playlist>>(emptyList())
    val exploreGenrePlaylists: StateFlow<List<Playlist>> = _exploreGenrePlaylists.asStateFlow()

    private val _browseCategoryCovers = MutableStateFlow<Map<String, String>>(emptyMap())
    val browseCategoryCovers: StateFlow<Map<String, String>> = _browseCategoryCovers.asStateFlow()

    private val _suggestedAlbums = MutableStateFlow<List<Album>>(emptyList())
    val suggestedAlbums: StateFlow<List<Album>> = _suggestedAlbums.asStateFlow()

    private val _isLoadingMoreSuggestedAlbums = MutableStateFlow(false)
    val isLoadingMoreSuggestedAlbums: StateFlow<Boolean> = _isLoadingMoreSuggestedAlbums.asStateFlow()
    private var suggestedAlbumsPage = 0

    private val _isSuggestedPlaylistsLoading = MutableStateFlow(false)
    val isSuggestedPlaylistsLoading: StateFlow<Boolean> = _isSuggestedPlaylistsLoading.asStateFlow()

    // New Songs Reels State
    private val _newSongReels = MutableStateFlow<List<NewSongReelItem>>(emptyList())
    val newSongReels: StateFlow<List<NewSongReelItem>> = _newSongReels.asStateFlow()

    private val _isNewSongsLoading = MutableStateFlow(false)
    val isNewSongsLoading: StateFlow<Boolean> = _isNewSongsLoading.asStateFlow()

    private val _isLoadingMoreNewSongs = MutableStateFlow(false)
    val isLoadingMoreNewSongs: StateFlow<Boolean> = _isLoadingMoreNewSongs.asStateFlow()

    private var newSongsPage = 0
    private val resolvingReelKeys = java.util.Collections.synchronizedSet(mutableSetOf<String>())
    private val resolvedReelCache = ConcurrentHashMap<String, NewSongReelItem>()

    // Recently Played State
    private val _recentlyPlayed = MutableStateFlow<List<Track>>(emptyList())
    val recentlyPlayed: StateFlow<List<Track>> = _recentlyPlayed.asStateFlow()

    // Favorite Artists State (Initially empty)
    private val _favoriteArtists = MutableStateFlow<List<Artist>>(emptyList())
    val favoriteArtists: StateFlow<List<Artist>> = _favoriteArtists.asStateFlow()

    // Recent Searches State (Last 20 rich items)
    private val _recentSearches = MutableStateFlow<List<RecentSearchItem>>(emptyList())
    val recentSearches: StateFlow<List<RecentSearchItem>> = _recentSearches.asStateFlow()

    // In-App Update State
    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate.asStateFlow()

    private val _updateInfo = MutableStateFlow<AppUpdateInfo?>(null)
    val updateInfo: StateFlow<AppUpdateInfo?> = _updateInfo.asStateFlow()

    private val _downloadProgress = MutableStateFlow<Float?>(null)
    val downloadProgress: StateFlow<Float?> = _downloadProgress.asStateFlow()

    private val _updateToastMessage = MutableStateFlow<String?>(null)
    val updateToastMessage: StateFlow<String?> = _updateToastMessage.asStateFlow()

    val currentAppVersion: String
        get() = try {
            val pInfo = getApplication<Application>().packageManager.getPackageInfo(getApplication<Application>().packageName, 0)
            pInfo.versionName ?: "1.0.0"
        } catch (e: Exception) {
            "1.0.0"
        }

    val playbackState: StateFlow<PlaybackState> = playerManager.playbackState

    // Optimized playback state for MiniPlayer that strips out 4x/sec position ticks to avoid UI jank
    val miniPlayerPlaybackState: StateFlow<PlaybackState> = playerManager.playbackState
        .map { state ->
            PlaybackState(
                status = state.status,
                currentTrack = state.currentTrack,
                isShuffle = state.isShuffle,
                isRepeat = state.isRepeat
            )
        }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlaybackState())

    val currentPlayingTrackId: StateFlow<String?> = playerManager.playbackState
        .map { it.currentTrack?.id }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val isCurrentTrackPlaying: StateFlow<Boolean> = playerManager.playbackState
        .map { it.isPlaying }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val hasActiveTrack: StateFlow<Boolean> = playerManager.playbackState
        .map { it.currentTrack != null }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val queue: StateFlow<List<Track>> = playerManager.queue

    private val _isQueueReorderable = MutableStateFlow(true)
    val isQueueReorderable: StateFlow<Boolean> = _isQueueReorderable.asStateFlow()

    // Navigation Stack
    private val _currentScreen = MutableStateFlow(ScreenState.HOME)
    val currentScreen: StateFlow<ScreenState> = _currentScreen.asStateFlow()

    private val _selectedTab = MutableStateFlow(0) // 0 = STREAM, 1 = LOCAL, 2 = PLAYLISTS
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    // Playlists State
    private val _playlists = MutableStateFlow<List<Playlist>>(emptyList())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    private val _selectedPlaylist = MutableStateFlow<Playlist?>(null)
    val selectedPlaylist: StateFlow<Playlist?> = _selectedPlaylist.asStateFlow()

    private val _activeArtworkResolutions = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    // YouTube Playlist Import State
    private val _isImportingYtPlaylist = MutableStateFlow(false)
    val isImportingYtPlaylist: StateFlow<Boolean> = _isImportingYtPlaylist.asStateFlow()

    private val _ytPlaylistPreview = MutableStateFlow<YouTubePlaylistData?>(null)
    val ytPlaylistPreview: StateFlow<YouTubePlaylistData?> = _ytPlaylistPreview.asStateFlow()

    private val _ytPlaylistImportError = MutableStateFlow<String?>(null)
    val ytPlaylistImportError: StateFlow<String?> = _ytPlaylistImportError.asStateFlow()

    // Song Context Menu State
    private val _contextMenuTrack = MutableStateFlow<Track?>(null)
    val contextMenuTrack: StateFlow<Track?> = _contextMenuTrack.asStateFlow()

    private val _targetTrackForPlaylist = MutableStateFlow<Track?>(null)
    val targetTrackForPlaylist: StateFlow<Track?> = _targetTrackForPlaylist.asStateFlow()

    private val _isExistingPlaylistSheetOpen = MutableStateFlow(false)
    val isExistingPlaylistSheetOpen: StateFlow<Boolean> = _isExistingPlaylistSheetOpen.asStateFlow()

    private val _isNewPlaylistSheetOpen = MutableStateFlow(false)
    val isNewPlaylistSheetOpen: StateFlow<Boolean> = _isNewPlaylistSheetOpen.asStateFlow()

    // Artists on Home Page
    private val _artists = MutableStateFlow(YouTubeRepository.DEFAULT_INITIAL_ARTISTS)
    val artists: StateFlow<List<Artist>> = _artists.asStateFlow()

    private val _artistSearchQuery = MutableStateFlow("")
    val artistSearchQuery: StateFlow<String> = _artistSearchQuery.asStateFlow()

    private val _artistSearchResults = MutableStateFlow<List<Artist>>(emptyList())
    val artistSearchResults: StateFlow<List<Artist>> = _artistSearchResults.asStateFlow()

    private val _isArtistSearching = MutableStateFlow(false)
    val isArtistSearching: StateFlow<Boolean> = _isArtistSearching.asStateFlow()

    private var artistSearchJob: Job? = null

    // Artist Detail State
    private val _selectedArtist = MutableStateFlow<Artist?>(null)
    val selectedArtist: StateFlow<Artist?> = _selectedArtist.asStateFlow()

    private val _artistAlbums = MutableStateFlow<List<Album>>(emptyList())
    val artistAlbums: StateFlow<List<Album>> = _artistAlbums.asStateFlow()

    private val _artistSongs = MutableStateFlow<List<Track>>(emptyList())
    val artistSongs: StateFlow<List<Track>> = _artistSongs.asStateFlow()

    private var currentArtistDetailData: ArtistDetailData? = null

    private val _artistTrackListType = MutableStateFlow(ArtistTrackListType.SONGS)
    val artistTrackListType: StateFlow<ArtistTrackListType> = _artistTrackListType.asStateFlow()

    private val _allArtistTracks = MutableStateFlow<List<Track>>(emptyList())
    val allArtistTracks: StateFlow<List<Track>> = _allArtistTracks.asStateFlow()

    private val _isAllTracksLoading = MutableStateFlow(false)
    val isAllTracksLoading: StateFlow<Boolean> = _isAllTracksLoading.asStateFlow()

    private val _isArtistLoading = MutableStateFlow(false)
    val isArtistLoading: StateFlow<Boolean> = _isArtistLoading.asStateFlow()

    // Album Detail State
    private val _selectedAlbum = MutableStateFlow<Album?>(null)
    val selectedAlbum: StateFlow<Album?> = _selectedAlbum.asStateFlow()

    private val _albumTracks = MutableStateFlow<List<Track>>(emptyList())
    val albumTracks: StateFlow<List<Track>> = _albumTracks.asStateFlow()

    private val _isAlbumLoading = MutableStateFlow(false)
    val isAlbumLoading: StateFlow<Boolean> = _isAlbumLoading.asStateFlow()

    // Search State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResult = MutableStateFlow(SearchResult())
    val searchResult: StateFlow<SearchResult> = _searchResult.asStateFlow()

    private val _searchSuggestions = MutableStateFlow<List<String>>(emptyList())
    val searchSuggestions: StateFlow<List<String>> = _searchSuggestions.asStateFlow()

    private val _searchFilter = MutableStateFlow(SearchFilter.ALL)
    val searchFilter: StateFlow<SearchFilter> = _searchFilter.asStateFlow()

    private val _isSearchLoading = MutableStateFlow(false)
    val isSearchLoading: StateFlow<Boolean> = _isSearchLoading.asStateFlow()

    // Local Tracks State
    private val _localTracks = MutableStateFlow<List<Track>>(emptyList())
    val localTracks: StateFlow<List<Track>> = _localTracks.asStateFlow()

    private val _isLocalLoading = MutableStateFlow(false)
    val isLocalLoading: StateFlow<Boolean> = _isLocalLoading.asStateFlow()

    private val _localFormatFilter = MutableStateFlow("DEVICE")
    val localFormatFilter: StateFlow<String> = _localFormatFilter.asStateFlow()

    val filteredLocalTracks: StateFlow<List<Track>> = combine(
        _localTracks,
        _localFormatFilter
    ) { all, filter ->
        when (filter) {
            "DOWNLOADED" -> all.filter { downloadRepository.isDownloaded(it.id) }
            "DEVICE" -> all.filter { !downloadRepository.isDownloaded(it.id) }
            else -> all.filter { !downloadRepository.isDownloaded(it.id) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isFullPlayerOpen = MutableStateFlow(false)
    val isFullPlayerOpen: StateFlow<Boolean> = _isFullPlayerOpen.asStateFlow()

    // Offline User Profile (completely decoupled from accounts)
    private val _userProfile = MutableStateFlow(settingsRepository.getUserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    // Musesick Listening Stats (Sound Capsule) State
    private val _musesickStats = MutableStateFlow(MusesickStatsUiState())
    val musesickStats: StateFlow<MusesickStatsUiState> = _musesickStats.asStateFlow()

    // Playlist Link Import State
    private val _isImportingPlaylist = MutableStateFlow(false)
    val isImportingPlaylist: StateFlow<Boolean> = _isImportingPlaylist.asStateFlow()

    // YouTube Music Account & Sync State
    private val _ytAccountInfo = MutableStateFlow<com.wally.musesick.repository.YtAccountInfo?>(
        settingsRepository.getYtUserName()?.let { name ->
            com.wally.musesick.repository.YtAccountInfo(
                name = name,
                handle = settingsRepository.getYtUserHandle() ?: "",
                avatarUrl = settingsRepository.getYtUserAvatarUrl()
            )
        }
    )
    val ytAccountInfo: StateFlow<com.wally.musesick.repository.YtAccountInfo?> = _ytAccountInfo.asStateFlow()

    private val _isSyncingYtAccount = MutableStateFlow(false)
    val isSyncingYtAccount: StateFlow<Boolean> = _isSyncingYtAccount.asStateFlow()

    private val _autoSyncInterval = MutableStateFlow(settingsRepository.getAutoSyncInterval())
    val autoSyncInterval: StateFlow<SettingsRepository.AutoSyncInterval> = _autoSyncInterval.asStateFlow()

    private val _lastPlaylistSyncTime = MutableStateFlow(settingsRepository.getLastPlaylistSyncTime())
    val lastPlaylistSyncTime: StateFlow<Long> = _lastPlaylistSyncTime.asStateFlow()

    private var searchJob: Job? = null
    private var suggestionsJob: Job? = null
    private var detailReturnScreen: ScreenState? = null

    private fun isNetworkConnected(): Boolean {
        return try {
            val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val network = cm?.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            true
        }
    }

    private fun setupNetworkMonitoring() {
        try {
            val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            cm?.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    _isOffline.value = false
                }

                override fun onLost(network: Network) {
                    _isOffline.value = !isNetworkConnected()
                }

                override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                    val hasInternet = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    _isOffline.value = !hasInternet
                }
            })
        } catch (e: Exception) {
            android.util.Log.w("MusicViewModel", "Failed to register network callback", e)
        }
    }

    init {
        setupNetworkMonitoring()
        ytRepository.cookie = settingsRepository.getYtMusicCookie()
        loadArtists()
        loadLocalTracks()
        loadPlaylists()
        loadRecentlyPlayed()
        loadFavoriteArtists()
        loadRecentSearches()
        loadBrowseCategoryCovers()
        observePlaybackForRecentHistory()
        observePlaybackForListeningTime()
        observePlaybackForLyrics()
        observeRecentlyPlayedForAnimatedArt()
        if (!ytRepository.cookie.isNullOrBlank()) {
            val interval = settingsRepository.getAutoSyncInterval()
            val lastSync = settingsRepository.getLastPlaylistSyncTime()
            val now = System.currentTimeMillis()
            if (interval.durationMs != null && (lastSync == 0L || now - lastSync >= interval.durationMs)) {
                refreshYtAccountAndPlaylists(silent = true)
            } else {
                // Still refresh account metadata quietly if missing
                viewModelScope.launch(coroutineExceptionHandler) {
                    try {
                        val fetchedAccount = ytRepository.fetchAccountInfo(fallbackAccountName = settingsRepository.getYtUserName())
                        if (fetchedAccount != null) {
                            settingsRepository.setYtUserName(fetchedAccount.name)
                            settingsRepository.setYtUserHandle(fetchedAccount.handle)
                            settingsRepository.setYtUserAvatarUrl(fetchedAccount.avatarUrl)
                            _ytAccountInfo.value = fetchedAccount
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    private fun observeRecentlyPlayedForAnimatedArt() {
        viewModelScope.launch(coroutineExceptionHandler) {
            _recentlyPlayed.collect { tracks ->
                tracks.take(5).forEach { track ->
                    if (resolvedAnimatedArtIds.add(track.id)) {
                        launch(coroutineExceptionHandler) {
                            val url = animatedArtworkRepository.getAnimatedArtworkUrl(track)
                            if (!url.isNullOrBlank()) {
                                _animatedArtworkUrls.value = _animatedArtworkUrls.value + (track.id to url)
                            }
                        }
                    }
                }
            }
        }
    }

    fun setAutoSyncInterval(interval: SettingsRepository.AutoSyncInterval) {
        settingsRepository.setAutoSyncInterval(interval)
        _autoSyncInterval.value = interval
        if (!ytRepository.cookie.isNullOrBlank() && interval.durationMs != null) {
            val lastSync = settingsRepository.getLastPlaylistSyncTime()
            val now = System.currentTimeMillis()
            if (lastSync == 0L || now - lastSync >= interval.durationMs) {
                refreshYtAccountAndPlaylists(silent = true)
            }
        }
    }

    fun onYtMusicLoginSuccess(cookie: String, fallbackName: String? = null, fallbackAvatarUrl: String? = null) {
        settingsRepository.setYtMusicCookie(cookie)
        ytRepository.cookie = cookie
        refreshYtAccountAndPlaylists(
            silent = false,
            fallbackName = fallbackName,
            fallbackAvatarUrl = fallbackAvatarUrl
        )
    }

    private suspend fun pushLocalPlaylistToYouTube(localPl: Playlist): String? {
        if (ytRepository.cookie.isNullOrBlank()) return null
        val videoIds = localPl.tracks.mapNotNull { track ->
            ytRepository.resolveVideoIdForTrack(track)
        }
        val createdYtId = ytRepository.createYouTubePlaylist(
            title = localPl.title,
            videoIds = videoIds
        )
        if (!createdYtId.isNullOrBlank()) {
            val newSyncedId = "yt_sync_$createdYtId"
            val updatedList = playlistRepository.replacePlaylistId(localPl.id, newSyncedId)
            _playlists.value = updatedList
            if (_selectedPlaylist.value?.id == localPl.id) {
                _selectedPlaylist.value = updatedList.find { it.id == newSyncedId }
            }
            return createdYtId
        }
        return null
    }

    fun refreshYtAccountAndPlaylists(
        silent: Boolean = false,
        fallbackName: String? = null,
        fallbackAvatarUrl: String? = null
    ) {
        if (ytRepository.cookie.isNullOrBlank()) {
            if (!silent) {
                _updateToastMessage.value = "Please log in to YouTube Music first to sync playlists"
            }
            return
        }
        viewModelScope.launch {
            _isSyncingYtAccount.value = true
            try {
                val fetchedAccount = ytRepository.fetchAccountInfo(fallbackAccountName = fallbackName)
                val savedName = settingsRepository.getYtUserName()

                val resolvedName = when {
                    !fetchedAccount?.name.isNullOrBlank() -> fetchedAccount!!.name
                    !fallbackName.isNullOrBlank() -> fallbackName
                    !savedName.isNullOrBlank() -> savedName
                    else -> "YouTube Music User"
                }
                val resolvedHandle = fetchedAccount?.handle
                    ?: settingsRepository.getYtUserHandle()
                    ?: ""
                val resolvedAvatar = fetchedAccount?.avatarUrl
                    ?: fallbackAvatarUrl?.takeIf { it.isNotBlank() }
                    ?: settingsRepository.getYtUserAvatarUrl()

                val info = com.wally.musesick.repository.YtAccountInfo(
                    name = resolvedName,
                    handle = resolvedHandle,
                    avatarUrl = resolvedAvatar
                )
                settingsRepository.setYtUserName(info.name)
                settingsRepository.setYtUserHandle(info.handle)
                settingsRepository.setYtUserAvatarUrl(info.avatarUrl)
                _ytAccountInfo.value = info

                // 1. Fetch existing remote playlists first
                val initialRemotePlaylists = ytRepository.fetchUserLibraryPlaylists().toMutableList()

                // 2. Push any unsynced local playlists (or local changes on synced playlists) to YouTube Music
                val currentLocalPlaylists = playlistRepository.getPlaylists()
                var uploadedCount = 0
                for (localPl in currentLocalPlaylists) {
                    if (!localPl.id.startsWith("yt_sync_")) {
                        // Check if a remote playlist with the same title already exists
                        val existingRemote = initialRemotePlaylists.find {
                            it.title.equals(localPl.title, ignoreCase = true)
                        }
                        if (existingRemote != null) {
                            val newSyncedId = "yt_sync_${existingRemote.id}"
                            val remoteTrackIds = existingRemote.tracks.map { it.id }.toSet()
                            val missingVideoIds = localPl.tracks
                                .mapNotNull { ytRepository.resolveVideoIdForTrack(it) }
                                .filter { it !in remoteTrackIds }
                            if (missingVideoIds.isNotEmpty()) {
                                ytRepository.addVideosToYouTubePlaylist(existingRemote.id, missingVideoIds)
                            }
                            val updatedList = playlistRepository.replacePlaylistId(localPl.id, newSyncedId)
                            _playlists.value = updatedList
                            if (_selectedPlaylist.value?.id == localPl.id) {
                                _selectedPlaylist.value = updatedList.find { it.id == newSyncedId }
                            }
                            uploadedCount++
                        } else {
                            // Create this local playlist on YouTube Music
                            val createdYtId = pushLocalPlaylistToYouTube(localPl)
                            if (createdYtId != null) {
                                uploadedCount++
                            }
                        }
                    } else {
                        // Already a yt_sync_ playlist: push any locally added tracks or title renames
                        val ytPlaylistId = localPl.id.removePrefix("yt_sync_")
                        val matchingRemote = initialRemotePlaylists.find { it.id == ytPlaylistId }
                        if (matchingRemote != null) {
                            if (localPl.title != matchingRemote.title && localPl.title.isNotBlank()) {
                                ytRepository.renameYouTubePlaylist(ytPlaylistId, localPl.title)
                            }
                            val remoteTrackIds = matchingRemote.tracks.map { it.id }.toSet()
                            val missingVideoIds = localPl.tracks
                                .mapNotNull { ytRepository.resolveVideoIdForTrack(it) }
                                .filter { it !in remoteTrackIds }
                            if (missingVideoIds.isNotEmpty()) {
                                ytRepository.addVideosToYouTubePlaylist(ytPlaylistId, missingVideoIds)
                            }
                        }
                    }
                }

                // 3. Re-fetch remote playlists if we pushed changes, then merge with local repository
                val finalRemotePlaylists = if (uploadedCount > 0) {
                    ytRepository.fetchUserLibraryPlaylists().ifEmpty { initialRemotePlaylists }
                } else {
                    initialRemotePlaylists
                }

                val updated = playlistRepository.syncYouTubePlaylists(finalRemotePlaylists)
                _playlists.value = updated
                if (_selectedPlaylist.value != null) {
                    _selectedPlaylist.value = updated.find { it.id == _selectedPlaylist.value?.id }
                }

                val syncNowMs = System.currentTimeMillis()
                settingsRepository.setLastPlaylistSyncTime(syncNowMs)
                _lastPlaylistSyncTime.value = syncNowMs

                val syncedTotal = updated.count { it.id.startsWith("yt_sync_") }
                if (!silent) {
                    _updateToastMessage.value = "Synced $syncedTotal playlists with YouTube Music"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (!silent) {
                    _updateToastMessage.value = "Failed to sync some playlists with YouTube Music"
                }
            } finally {
                _isSyncingYtAccount.value = false
            }
        }
    }

    fun logoutYtMusic() {
        viewModelScope.launch {
            try {
                android.webkit.CookieManager.getInstance().removeAllCookies(null)
                android.webkit.CookieManager.getInstance().flush()
            } catch (_: Exception) {}
            settingsRepository.clearYtAccount()
            ytRepository.cookie = null
            ytRepository.accessToken = null
            ytRepository.profileAccessToken = null
            _ytAccountInfo.value = null
            val updated = playlistRepository.removeSyncedYouTubePlaylists()
            _playlists.value = updated
            _updateToastMessage.value = "Logged out of YouTube Music"
        }
    }

    // --- Offline User Profile Actions ---
    fun openProfileMenu() {
        _currentScreen.value = ScreenState.SETTINGS_PROFILE_MENU
    }

    fun openEditProfile() {
        _currentScreen.value = ScreenState.SETTINGS_EDIT_PROFILE
    }

    fun openMusesickStats() {
        _currentScreen.value = ScreenState.SETTINGS_STATS
        val cal = java.util.Calendar.getInstance()
        val year = _musesickStats.value.selectedYear ?: cal.get(java.util.Calendar.YEAR)
        val month = if (_musesickStats.value.availableYears.isEmpty()) {
            cal.get(java.util.Calendar.MONTH)
        } else {
            _musesickStats.value.selectedMonthIndex
        }
        refreshMusesickStats(year = year, monthIndex = month)
    }

    fun selectStatsYear(year: Int?) {
        val cal = java.util.Calendar.getInstance()
        val curYear = cal.get(java.util.Calendar.YEAR)
        val newMonth = when {
            year == null -> null
            year == curYear -> _musesickStats.value.selectedMonthIndex?.coerceAtMost(cal.get(java.util.Calendar.MONTH))
                ?: cal.get(java.util.Calendar.MONTH)
            else -> _musesickStats.value.selectedMonthIndex ?: 11
        }
        refreshMusesickStats(year = year, monthIndex = newMonth)
    }

    fun selectStatsMonth(monthIndex: Int?) {
        val curYear = _musesickStats.value.selectedYear ?: java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        refreshMusesickStats(year = curYear, monthIndex = monthIndex)
    }

    fun clearListeningStats() {
        viewModelScope.launch {
            playCountRepository.clearCounts()
            refreshMusesickStats(
                year = _musesickStats.value.selectedYear,
                monthIndex = _musesickStats.value.selectedMonthIndex
            )
            _updateToastMessage.value = "Listening stats cleared"
        }
    }

    private var statsEnrichmentJob: Job? = null

    fun refreshMusesickStats(
        year: Int? = _musesickStats.value.selectedYear,
        monthIndex: Int? = _musesickStats.value.selectedMonthIndex
    ) {
        statsEnrichmentJob?.cancel()
        viewModelScope.launch(coroutineExceptionHandler) {
            val cachedOnly = _musesickStats.value.availableYears.isEmpty()
            if (cachedOnly) {
                _musesickStats.value = _musesickStats.value.copy(
                    selectedYear = year,
                    selectedMonthIndex = monthIndex,
                    isLoading = true
                )
            }
            // Pass 1: Instant computation using local files + cached genres/albums (zero network delay)
            val fastResult = withContext(Dispatchers.IO) {
                computeMusesickStats(year, monthIndex, allowNetwork = false)
            }
            _musesickStats.value = fastResult

            // Pass 2: Silently enrich any missing artist genres or track albums in background
            if (!_isOffline.value) {
                statsEnrichmentJob = launch(coroutineExceptionHandler) {
                    val enriched = withContext(Dispatchers.IO) {
                        computeMusesickStats(year, monthIndex, allowNetwork = true)
                    }
                    if (enriched != fastResult &&
                        _musesickStats.value.selectedYear == year &&
                        _musesickStats.value.selectedMonthIndex == monthIndex
                    ) {
                        _musesickStats.value = enriched
                    }
                }
            }
        }
    }

    private fun buildAppleMonthTabs(selectedYear: Int?, nowMs: Long): List<StatsMonthTab> {
        if (selectedYear == null) return emptyList()
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = nowMs }
        val currentYear = cal.get(java.util.Calendar.YEAR)
        val maxMonth = if (selectedYear == currentYear) cal.get(java.util.Calendar.MONTH) else 11
        val shortNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sept", "Oct", "Nov", "Dec")
        val fullNames = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
        val tabs = mutableListOf<StatsMonthTab>()
        for (m in 0..maxMonth) {
            tabs.add(
                StatsMonthTab(
                    monthIndex = m,
                    shortLabel = shortNames[m],
                    fullName = fullNames[m]
                )
            )
        }
        tabs.add(
            StatsMonthTab(
                monthIndex = null,
                shortLabel = "Year",
                fullName = "$selectedYear"
            )
        )
        return tabs
    }

    private suspend fun computeMusesickStats(
        reqYear: Int?,
        reqMonthIndex: Int?,
        allowNetwork: Boolean = false
    ): MusesickStatsUiState {
        val allSessions = playCountRepository.getAllSessions()
        val allRecords = playCountRepository.getAllPlayRecords()
        val now = System.currentTimeMillis()
        val calNow = java.util.Calendar.getInstance().apply { timeInMillis = now }
        val curYear = calNow.get(java.util.Calendar.YEAR)
        val curMonth = calNow.get(java.util.Calendar.MONTH)

        // If user has legacy play_counts.json data before session logging began, synthesize baseline sessions
        val effectiveSessions: List<PlaySessionRecord> = if (allSessions.isEmpty() && allRecords.isNotEmpty()) {
            allRecords.map { rec ->
                val estDuration = if (rec.totalListenedMs > 0L) rec.totalListenedMs
                else (rec.durationMs.takeIf { it > 0L } ?: 180_000L) * rec.playCount
                PlaySessionRecord(
                    trackId = rec.trackId,
                    title = rec.title,
                    artist = rec.artist.ifBlank { "Unknown Artist" },
                    durationMs = rec.durationMs,
                    thumbnailUrl = rec.thumbnailUrl,
                    listenedMs = estDuration,
                    playCount = rec.playCount,
                    timestampMs = rec.lastPlayedAt.takeIf { it > 0L } ?: now
                )
            }
        } else {
            allSessions
        }

        val cal = java.util.Calendar.getInstance()
        val sessionYears = effectiveSessions.map { s ->
            cal.timeInMillis = s.timestampMs
            cal.get(java.util.Calendar.YEAR)
        }.toMutableSet().apply { add(curYear) }
        val availableYears = sessionYears.sortedDescending()

        val selectedYear = reqYear
        val monthTabs = buildAppleMonthTabs(selectedYear, now)
        val selectedMonth = if (selectedYear == null) {
            null
        } else if (reqMonthIndex == null && monthTabs.any { it.monthIndex == null }) {
            null
        } else {
            val maxM = if (selectedYear == curYear) curMonth else 11
            (reqMonthIndex ?: curMonth).coerceIn(0, maxM)
        }

        val periodStartEnd: Pair<Long?, Long?> = when {
            selectedYear == null -> null to null
            selectedMonth == null -> {
                val startC = java.util.Calendar.getInstance().apply {
                    set(selectedYear, 0, 1, 0, 0, 0)
                    set(java.util.Calendar.MILLISECOND, 0)
                }
                val endC = (startC.clone() as java.util.Calendar).apply { add(java.util.Calendar.YEAR, 1) }
                startC.timeInMillis to endC.timeInMillis
            }
            else -> {
                val startC = java.util.Calendar.getInstance().apply {
                    set(selectedYear, selectedMonth, 1, 0, 0, 0)
                    set(java.util.Calendar.MILLISECOND, 0)
                }
                val endC = (startC.clone() as java.util.Calendar).apply { add(java.util.Calendar.MONTH, 1) }
                startC.timeInMillis to endC.timeInMillis
            }
        }

        val prevStartEnd: Pair<Long?, Long?> = when {
            selectedYear == null -> null to null
            selectedMonth == null -> {
                val endC = java.util.Calendar.getInstance().apply {
                    set(selectedYear, 0, 1, 0, 0, 0)
                    set(java.util.Calendar.MILLISECOND, 0)
                }
                val startC = (endC.clone() as java.util.Calendar).apply { add(java.util.Calendar.YEAR, -1) }
                startC.timeInMillis to endC.timeInMillis
            }
            else -> {
                val endC = java.util.Calendar.getInstance().apply {
                    set(selectedYear, selectedMonth, 1, 0, 0, 0)
                    set(java.util.Calendar.MILLISECOND, 0)
                }
                val startC = (endC.clone() as java.util.Calendar).apply { add(java.util.Calendar.MONTH, -1) }
                startC.timeInMillis to endC.timeInMillis
            }
        }

        val (startMs, endMs) = periodStartEnd
        val (prevStartMs, prevEndMs) = prevStartEnd

        val currentWindow = if (startMs == null || endMs == null) {
            effectiveSessions
        } else {
            effectiveSessions.filter { it.timestampMs in startMs until endMs }
        }

        val prevWindow = if (prevStartMs == null || prevEndMs == null) {
            emptyList()
        } else {
            effectiveSessions.filter { it.timestampMs in prevStartMs until prevEndMs }
        }

        val priorHistory = if (startMs == null) {
            emptyList()
        } else {
            effectiveSessions.filter { it.timestampMs < startMs }
        }

        val periodLabel = when {
            selectedYear == null -> "All Time"
            selectedMonth == null -> "$selectedYear"
            else -> monthTabs.firstOrNull { it.monthIndex == selectedMonth }?.fullName ?: "This Month"
        }

        fun resolveSessionMs(s: PlaySessionRecord): Long {
            return if (s.listenedMs > 0L) s.listenedMs
            else {
                val est = if (s.durationMs > 0L) minOf(s.durationMs, 30_000L) else 30_000L
                est * s.playCount.coerceAtLeast(1)
            }
        }

        val totalMs = currentWindow.sumOf { resolveSessionMs(it) }
        val totalMinutes = (totalMs / 60_000L).toInt()
        val totalStreams = currentWindow.sumOf { it.playCount.coerceAtLeast(1) }

        val prevMinutes = (prevWindow.sumOf { resolveSessionMs(it) } / 60_000L).toInt()
        val deltaPercent = if (prevStartMs != null && prevMinutes > 0) {
            (((totalMinutes - prevMinutes).toFloat() / prevMinutes.toFloat()) * 100f).toInt()
        } else null

        val knownArtists = (_favoriteArtists.value + _artists.value).distinctBy { it.name.lowercase() }
        val knownArtistMap = knownArtists.associateBy { it.name.trim().lowercase() }

        val priorArtistKeys = priorHistory.map {
            ITunesGenreRepository.normalizePrimaryArtistName(it.artist).lowercase()
        }.toSet()
        val priorTrackIds = priorHistory.map { it.trackId }.toSet()

        val artistAgg = mutableMapOf<String, Pair<Int, Long>>()
        val artistDisplayNames = mutableMapOf<String, String>()
        val artistFallbackThumb = mutableMapOf<String, String>()

        val trackAgg = mutableMapOf<String, Pair<Int, Long>>()
        val trackLatestSample = mutableMapOf<String, PlaySessionRecord>()

        for (s in currentWindow) {
            val sMs = resolveSessionMs(s)
            val sPlays = s.playCount.coerceAtLeast(1)
            val cleanArtist = ITunesGenreRepository.normalizePrimaryArtistName(s.artist).ifBlank { "Unknown Artist" }
            val aKey = cleanArtist.lowercase()
            artistDisplayNames.putIfAbsent(aKey, cleanArtist)
            if (artistFallbackThumb[aKey].isNullOrBlank() && !s.thumbnailUrl.isNullOrBlank()) {
                artistFallbackThumb[aKey] = s.thumbnailUrl
            }
            val prevA = artistAgg[aKey] ?: (0 to 0L)
            artistAgg[aKey] = (prevA.first + sPlays) to (prevA.second + sMs)

            val prevT = trackAgg[s.trackId] ?: (0 to 0L)
            trackAgg[s.trackId] = (prevT.first + sPlays) to (prevT.second + sMs)
            trackLatestSample[s.trackId] = s
        }

        val newArtistsCount = if (startMs != null) {
            artistAgg.keys.count { it !in priorArtistKeys }
        } else artistAgg.size
        val newTracksCount = if (startMs != null) {
            trackAgg.keys.count { it !in priorTrackIds }
        } else trackAgg.size

        val topArtists = artistAgg.entries
            .sortedWith(compareByDescending<Map.Entry<String, Pair<Int, Long>>> { it.value.second }.thenByDescending { it.value.first })
            .take(15)
            .map { (aKey, pair) ->
                val displayName = artistDisplayNames[aKey] ?: aKey
                val matchedArtist = knownArtistMap[aKey] ?: knownArtists.firstOrNull {
                    displayName.contains(it.name, ignoreCase = true)
                }
                ArtistStat(
                    name = matchedArtist?.name ?: displayName,
                    thumbnailUrl = matchedArtist?.thumbnailUrl ?: artistFallbackThumb[aKey],
                    artistObj = matchedArtist,
                    playCount = pair.first,
                    minutes = (pair.second / 60_000L).toInt().coerceAtLeast(if (pair.first > 0) 1 else 0)
                )
            }

        val recordFormatMap = allRecords.associate { it.trackId to it.audioFormat }
        val topTracks = trackAgg.entries
            .sortedWith(compareByDescending<Map.Entry<String, Pair<Int, Long>>> { it.value.first }.thenByDescending { it.value.second })
            .take(16)
            .mapNotNull { (tId, pair) ->
                val sample = trackLatestSample[tId] ?: return@mapNotNull null
                TrackStat(
                    track = Track(
                        id = sample.trackId,
                        title = sample.title,
                        artist = sample.artist,
                        durationMs = sample.durationMs,
                        thumbnailUrl = sample.thumbnailUrl,
                        audioFormat = recordFormatMap[tId] ?: AudioFormat.YOUTUBE
                    ),
                    playCount = pair.first,
                    minutes = (pair.second / 60_000L).toInt().coerceAtLeast(if (pair.first > 0) 1 else 0)
                )
            }

        // Peak Time of Day
        val timeBuckets = IntArray(4) // 0: Morning, 1: Afternoon, 2: Evening, 3: Late Night
        val activeDays = mutableSetOf<Long>()
        val dailyMsMap = mutableMapOf<Long, Long>()

        for (s in currentWindow) {
            cal.timeInMillis = s.timestampMs
            val hour = cal.get(java.util.Calendar.HOUR_OF_DAY)
            val b = when (hour) {
                in 5..11 -> 0
                in 12..16 -> 1
                in 17..21 -> 2
                else -> 3
            }
            timeBuckets[b] += s.playCount.coerceAtLeast(1)

            cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
            cal.set(java.util.Calendar.MINUTE, 0)
            cal.set(java.util.Calendar.SECOND, 0)
            cal.set(java.util.Calendar.MILLISECOND, 0)
            val dayStart = cal.timeInMillis
            activeDays.add(dayStart)
            dailyMsMap[dayStart] = (dailyMsMap[dayStart] ?: 0L) + resolveSessionMs(s)
        }

        val peakIdx = timeBuckets.indices.maxByOrNull { timeBuckets[it] } ?: 2
        val (peakTimeOfDay, peakHourRange) = when (peakIdx) {
            0 -> "Morning" to "5 AM – 12 PM"
            1 -> "Afternoon" to "12 PM – 5 PM"
            2 -> "Evening" to "5 PM – 10 PM"
            else -> "Late Night" to "10 PM – 5 AM"
        }

        // Consecutive Listening Streak (across all sessions)
        val allDays = effectiveSessions.map { s ->
            cal.timeInMillis = s.timestampMs
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
            cal.set(java.util.Calendar.MINUTE, 0)
            cal.set(java.util.Calendar.SECOND, 0)
            cal.set(java.util.Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }.toSet()
        cal.timeInMillis = now
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        var checkDay = cal.timeInMillis
        val oneDayMs = 24L * 60 * 60 * 1000L
        if (!allDays.contains(checkDay) && allDays.contains(checkDay - oneDayMs)) {
            checkDay -= oneDayMs
        }
        var streak = 0
        while (allDays.contains(checkDay)) {
            streak++
            checkDay -= oneDayMs
        }

        // Daily activity bars (7 days ending at period end or today)
        val dayFmt = java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault())
        val anchorTime = minOf(now, (endMs ?: now) - 1L)
        cal.timeInMillis = anchorTime
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        val anchorStart = cal.timeInMillis
        val rawDaily = (6 downTo 0).map { daysAgo ->
            val d = anchorStart - daysAgo * oneDayMs
            val mins = ((dailyMsMap[d] ?: 0L) / 60_000L).toInt()
            dayFmt.format(java.util.Date(d)).take(1).uppercase() to mins
        }
        val peakDayMins = rawDaily.maxOfOrNull { it.second } ?: 0
        val dailyActivity = rawDaily.map { (lbl, mins) ->
            DailyListeningBar(
                label = lbl,
                minutes = mins,
                isHighlight = peakDayMins > 0 && mins == peakDayMins
            )
        }

        // Top Genres: combine verified iTunes Explore charts, sanitized artist subtitles, and cached iTunes artist genres
        val genreCounts = mutableMapOf<String, Int>()
        val genreArtists = mutableMapOf<String, MutableSet<String>>()
        val exploreTrackToGenre = mutableMapOf<String, String>()
        for (pl in _exploreGenrePlaylists.value) {
            if (!pl.id.startsWith("explore_itunes_")) continue
            val gLabel = ITunesGenreRepository.sanitizeGenreLabel(pl.title.removePrefix("Top ").trim())
            if (!gLabel.isNullOrBlank()) {
                pl.tracks.forEach { t -> exploreTrackToGenre.putIfAbsent(t.id, gLabel) }
            }
        }

        val playedArtistsNeedingLookup = currentWindow.mapNotNull { s ->
            val cleanArtist = ITunesGenreRepository.normalizePrimaryArtistName(s.artist)
            val aKey = cleanArtist.lowercase()
            val matchedArtist = knownArtistMap[aKey] ?: knownArtists.firstOrNull {
                aKey.contains(it.name.lowercase())
            }
            val subGenre = ITunesGenreRepository.sanitizeGenreLabel(matchedArtist?.subtitle)
            if (exploreTrackToGenre[s.trackId] == null && subGenre == null && cleanArtist.isNotBlank()) {
                cleanArtist
            } else null
        }.distinctBy { it.lowercase() }

        val resolvedArtistGenres = if (allowNetwork && playedArtistsNeedingLookup.isNotEmpty()) {
            suggestedPlaylistsRepository.resolveAndCacheArtistGenres(
                artistNames = playedArtistsNeedingLookup,
                fetchMissing = true
            )
        } else {
            suggestedPlaylistsRepository.getCachedArtistGenres()
        }

        for (s in currentWindow) {
            val cleanArtist = ITunesGenreRepository.normalizePrimaryArtistName(s.artist)
            val aKey = cleanArtist.lowercase()
            val matchedArtist = knownArtistMap[aKey] ?: knownArtists.firstOrNull {
                aKey.contains(it.name.lowercase())
            }
            val subGenre = ITunesGenreRepository.sanitizeGenreLabel(matchedArtist?.subtitle)
            val cachedItunesGenre = resolvedArtistGenres[aKey]
                ?: matchedArtist?.name?.lowercase()?.let { resolvedArtistGenres[it] }
            val cleanGenre = ITunesGenreRepository.sanitizeGenreLabel(
                exploreTrackToGenre[s.trackId] ?: cachedItunesGenre ?: subGenre
            )
            if (!cleanGenre.isNullOrBlank()) {
                genreCounts[cleanGenre] = (genreCounts[cleanGenre] ?: 0) + s.playCount.coerceAtLeast(1)
                if (cleanArtist.isNotBlank() && !cleanArtist.equals("Unknown Artist", ignoreCase = true)) {
                    genreArtists.getOrPut(cleanGenre) { linkedSetOf() }.add(cleanArtist)
                }
            }
        }
        val genreTotal = genreCounts.values.sum().coerceAtLeast(1)
        val topGenres = genreCounts.entries
            .sortedByDescending { it.value }
            .take(5)
            .map { (gName, count) ->
                val artistsText = genreArtists[gName]?.take(2)?.joinToString(", ").orEmpty()
                GenreStat(
                    name = gName,
                    playCount = count,
                    percentage = (count.toFloat() / genreTotal.toFloat()).coerceIn(0f, 1f),
                    topArtistsSummary = artistsText
                )
            }

        // Top Albums (resolve collection names via cached iTunes track lookup)
        val albumSeedTracks = topTracks.take(12).map {
            Triple(it.track.id, it.track.title, it.track.artist)
        }
        val trackAlbums = if (allowNetwork && albumSeedTracks.isNotEmpty()) {
            suggestedPlaylistsRepository.resolveAndCacheTrackAlbums(
                tracks = albumSeedTracks,
                fetchMissing = true
            )
        } else {
            suggestedPlaylistsRepository.getCachedTrackAlbums()
        }

        val albumBuckets = mutableMapOf<String, MutableList<Pair<PlaySessionRecord, Long>>>()
        val albumDisplayTitle = mutableMapOf<String, String>()
        val albumDisplayArtist = mutableMapOf<String, String>()
        val albumBestThumb = mutableMapOf<String, String>()
        val albumLeadTrack = mutableMapOf<String, Track>()
        val albumPlayTotals = mutableMapOf<String, Int>()
        val albumMsTotals = mutableMapOf<String, Long>()

        for (s in currentWindow) {
            val cleanArtist = ITunesGenreRepository.normalizePrimaryArtistName(s.artist).ifBlank { "Unknown Artist" }
            val resolvedAlbum = trackAlbums[s.trackId]?.trim()?.takeIf { it.isNotBlank() }
                ?: s.title.trim()
            val albKey = "${resolvedAlbum.lowercase()}|${cleanArtist.lowercase()}"
            albumDisplayTitle.putIfAbsent(albKey, resolvedAlbum)
            albumDisplayArtist.putIfAbsent(albKey, cleanArtist)
            if (albumBestThumb[albKey].isNullOrBlank() && !s.thumbnailUrl.isNullOrBlank()) {
                albumBestThumb[albKey] = s.thumbnailUrl
            }
            if (!albumLeadTrack.containsKey(albKey)) {
                albumLeadTrack[albKey] = Track(
                    id = s.trackId,
                    title = s.title,
                    artist = s.artist,
                    durationMs = s.durationMs,
                    thumbnailUrl = s.thumbnailUrl,
                    audioFormat = recordFormatMap[s.trackId] ?: AudioFormat.YOUTUBE
                )
            }
            albumBuckets.getOrPut(albKey) { mutableListOf() }.add(s to resolveSessionMs(s))
            albumPlayTotals[albKey] = (albumPlayTotals[albKey] ?: 0) + s.playCount.coerceAtLeast(1)
            albumMsTotals[albKey] = (albumMsTotals[albKey] ?: 0L) + resolveSessionMs(s)
        }

        val topAlbums = albumMsTotals.entries
            .sortedWith(compareByDescending<Map.Entry<String, Long>> { it.value }.thenByDescending { albumPlayTotals[it.key] ?: 0 })
            .take(12)
            .map { (albKey, msTotal) ->
                val plays = albumPlayTotals[albKey] ?: 0
                AlbumStat(
                    title = albumDisplayTitle[albKey] ?: "Unknown Album",
                    artist = albumDisplayArtist[albKey] ?: "Artist",
                    thumbnailUrl = albumBestThumb[albKey],
                    playCount = plays,
                    minutes = (msTotal / 60_000L).toInt().coerceAtLeast(if (plays > 0) 1 else 0),
                    leadTrack = albumLeadTrack[albKey]
                )
            }

        return MusesickStatsUiState(
            selectedYear = selectedYear,
            availableYears = availableYears,
            selectedMonthIndex = selectedMonth,
            monthTabs = monthTabs,
            periodLabel = periodLabel,
            isWholeYear = selectedYear == null || selectedMonth == null,
            totalMinutes = totalMinutes,
            previousMinutes = prevMinutes,
            deltaPercent = deltaPercent,
            totalStreams = totalStreams,
            uniqueArtists = artistAgg.size,
            uniqueTracks = trackAgg.size,
            newArtistsCount = newArtistsCount,
            newTracksCount = newTracksCount,
            activeDaysCount = activeDays.size,
            peakTimeOfDay = peakTimeOfDay,
            peakHourRange = peakHourRange,
            streakDays = streak,
            topArtist = topArtists.firstOrNull(),
            topArtists = topArtists,
            topTracks = topTracks,
            topAlbums = topAlbums,
            topGenres = topGenres,
            dailyActivity = dailyActivity,
            isLoading = false
        )
    }

    fun updateUserProfile(name: String, newAvatarUri: Uri? = null, removeAvatar: Boolean = false) {
        viewModelScope.launch {
            var avatarPath = _userProfile.value.avatarPath
            if (removeAvatar) {
                settingsRepository.removeProfileAvatar()
                avatarPath = null
            } else if (newAvatarUri != null) {
                val saved = settingsRepository.saveProfileAvatar(newAvatarUri)
                if (saved != null) {
                    avatarPath = saved
                }
            }
            val cleanName = name.trim().ifBlank { "Guest" }
            settingsRepository.saveUserProfile(cleanName, avatarPath)
            _userProfile.value = UserProfile(name = cleanName, avatarPath = avatarPath)
            _updateToastMessage.value = "Profile updated"
        }
    }

    // --- Playlist Import via Link (Spotify / YouTube Music) ---
    fun importPlaylistFromUrl(url: String, onComplete: (Boolean, String) -> Unit) {
        val trimmed = url.trim()
        if (trimmed.isBlank()) {
            onComplete(false, "Please enter a valid playlist link")
            return
        }
        viewModelScope.launch {
            _isImportingPlaylist.value = true
            try {
                if (trimmed.contains("spotify.com") || trimmed.contains("spotify:playlist:")) {
                    val imported = spotifyRepository.fetchPlaylistFromEmbed(trimmed, ytRepository)
                    if (imported != null && imported.tracks.isNotEmpty()) {
                        val created = playlistRepository.createPlaylistWithTracks(
                            title = imported.title,
                            imagePath = imported.coverUrl,
                            tracks = imported.tracks
                        )
                        loadPlaylists()
                        onComplete(true, "Imported '${imported.title}' (${imported.tracks.size} tracks)")
                        resolveArtworkForPlaylistInBackground(created.id)
                    } else {
                        onComplete(false, "Could not extract tracks from this Spotify link")
                    }
                } else if (trimmed.contains("youtube.com") || trimmed.contains("youtu.be")) {
                    val ytPlaylist = ytRepository.fetchPlaylistFromYouTube(trimmed)
                    if (ytPlaylist != null && ytPlaylist.tracks.isNotEmpty()) {
                        playlistRepository.createPlaylistWithTracks(
                            title = ytPlaylist.title,
                            imagePath = ytPlaylist.thumbnailUrl,
                            tracks = ytPlaylist.tracks
                        )
                        loadPlaylists()
                        onComplete(true, "Imported '${ytPlaylist.title}' (${ytPlaylist.tracks.size} tracks)")
                    } else {
                        onComplete(false, "Could not extract tracks from this YouTube link")
                    }
                } else {
                    onComplete(false, "Unsupported link. Please paste a Spotify or YouTube Music link.")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                onComplete(false, "Failed to import playlist: ${e.message}")
            } finally {
                _isImportingPlaylist.value = false
            }
        }
    }

    private fun observePlaybackForRecentHistory() {
        viewModelScope.launch {
            playerManager.playbackState.collect { state ->
                val track = state.currentTrack
                if (track != null && _recentlyPlayed.value.firstOrNull()?.id != track.id) {
                    recordTrackPlayed(track)
                }
            }
        }
    }

    private fun observePlaybackForListeningTime() {
        viewModelScope.launch(coroutineExceptionHandler) {
            var lastTickAt = System.currentTimeMillis()
            while (true) {
                delay(5000L)
                val now = System.currentTimeMillis()
                val delta = (now - lastTickAt).coerceIn(0L, 12_000L)
                lastTickAt = now
                val state = playerManager.playbackState.value
                val track = state.currentTrack
                if (state.isPlaying && track != null && delta >= 1000L) {
                    playCountRepository.recordListeningTime(track, delta)
                }
            }
        }
    }

    private fun observePlaybackForLyrics() {
        viewModelScope.launch {
            playerManager.playbackState.collect { state ->
                val track = state.currentTrack
                if (track != null && track.id != lastLyricsTrackId) {
                    lastLyricsTrackId = track.id
                    loadLyricsForTrack(track)
                }
            }
        }
    }

    fun loadLyricsForTrack(track: Track, forceRefresh: Boolean = false) {
        val cached = lyricsCache[track.id]
        if (!forceRefresh && cached != null) {
            _lyricsState.value = cached
            return
        }

        viewModelScope.launch {
            _lyricsState.value = LyricsUiState.Loading
            val durationSec = track.durationMs / 1000L
            val result = lyricsRepository.fetchLyrics(
                trackName = track.title,
                artistName = track.artist,
                durationSeconds = durationSec,
                forceRefresh = forceRefresh
            )
            val uiState = when (result) {
                is LyricsResult.Success -> LyricsUiState.Success(
                    lyrics = result.lyrics,
                    plainLyrics = result.plainLyrics,
                    source = result.source
                )
                is LyricsResult.Instrumental -> LyricsUiState.Instrumental
                is LyricsResult.NotFound -> LyricsUiState.Empty(result.reason)
                is LyricsResult.Error -> LyricsUiState.Empty("Lyrics not available")
            }
            lyricsCache[track.id] = uiState
            if (playerManager.playbackState.value.currentTrack?.id == track.id) {
                _lyricsState.value = uiState
            }
        }
    }

    fun loadArtists() {
        viewModelScope.launch {
            _artists.value = artistRepository.getArtists()
            fetchMissingArtistThumbnails()
        }
    }

    private fun fetchMissingArtistThumbnails() {
        viewModelScope.launch {
            val currentList = _artists.value
            for (artist in currentList) {
                if (artist.thumbnailUrl.isNullOrEmpty()) {
                    val (thumb, browseId) = ytRepository.fetchArtistInfo(artist.name)
                    if (!thumb.isNullOrEmpty() || !browseId.isNullOrEmpty()) {
                        _artists.value = _artists.value.map {
                            if (it.id == artist.id) {
                                it.copy(
                                    thumbnailUrl = thumb ?: it.thumbnailUrl,
                                    browseId = browseId ?: it.browseId
                                )
                            } else it
                        }
                    }
                }
            }
        }
    }

    fun setTab(index: Int) {
        _selectedTab.value = index
        _currentScreen.value = ScreenState.HOME
        if (index == 1 && _localTracks.value.isEmpty()) {
            loadLocalTracks()
        } else if (index == 2) {
            loadPlaylists()
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        suggestionsJob?.cancel()
        if (query.isBlank()) {
            _searchResult.value = SearchResult()
            _searchSuggestions.value = emptyList()
            _isSearchLoading.value = false
            return
        }
        val activeFilter = _searchFilter.value
        suggestionsJob = viewModelScope.launch {
            delay(180)
            _searchSuggestions.value = ytRepository.getSearchSuggestions(query)
        }
        searchJob = viewModelScope.launch {
            delay(260)
            executeSearch(query, activeFilter)
        }
    }

    fun submitSearchQuery(query: String) {
        val trimmed = query.trim()
        _searchQuery.value = query
        searchJob?.cancel()
        if (trimmed.isEmpty()) return
        addRecentQuery(trimmed)
        val activeFilter = _searchFilter.value
        searchJob = viewModelScope.launch {
            executeSearch(trimmed, activeFilter)
        }
    }

    fun onSearchFilterSelected(filter: SearchFilter) {
        if (_searchFilter.value == filter) return
        _searchFilter.value = filter
        val q = _searchQuery.value.trim()
        if (q.isNotEmpty()) {
            searchJob?.cancel()
            searchJob = viewModelScope.launch {
                executeSearch(q, filter)
            }
        }
    }

    private suspend fun executeSearch(query: String, filter: SearchFilter) {
        _isSearchLoading.value = true
        val primary = ytRepository.searchFiltered(query, filter)
        val finalResult = if (
            filter != SearchFilter.ALL &&
            primary.songs.isEmpty() &&
            primary.artists.isEmpty() &&
            primary.albums.isEmpty() &&
            primary.playlists.isEmpty()
        ) {
            ytRepository.searchAll(query)
        } else {
            primary
        }
        _searchResult.value = finalResult
        _isSearchLoading.value = false
    }

    fun selectArtist(artist: Artist) {
        if (_currentScreen.value == ScreenState.SEARCH || _currentScreen.value == ScreenState.SETTINGS_STATS) {
            detailReturnScreen = _currentScreen.value
        }
        _selectedArtist.value = artist
        _artistAlbums.value = emptyList()
        _artistSongs.value = emptyList()
        _allArtistTracks.value = emptyList()
        currentArtistDetailData = null
        _currentScreen.value = ScreenState.ARTIST_DETAIL

        viewModelScope.launch {
            _isArtistLoading.value = true
            val data = ytRepository.getArtistDetails(artist)
            currentArtistDetailData = data
            _artistAlbums.value = data.albums
            _artistSongs.value = data.songs
            _isArtistLoading.value = false
        }
    }

    fun openArtistSongsList() {
        val artist = _selectedArtist.value ?: return
        _artistTrackListType.value = ArtistTrackListType.SONGS
        _currentScreen.value = ScreenState.ARTIST_TRACK_LIST
        _allArtistTracks.value = _artistSongs.value

        viewModelScope.launch {
            _isAllTracksLoading.value = true
            val browseId = currentArtistDetailData?.allSongsBrowseId
            val params = currentArtistDetailData?.allSongsParams
            val all = ytRepository.fetchArtistAllTracks(
                browseId = browseId,
                params = params,
                fallbackQuery = "${artist.name} songs",
                artistName = artist.name,
                isVideo = false
            )
            if (all.isNotEmpty()) {
                _allArtistTracks.value = all
            }
            _isAllTracksLoading.value = false
        }
    }

    fun playArtist(artist: Artist, shuffle: Boolean = false) {
        val currentSongs = if (_artistSongs.value.isNotEmpty()) {
            _artistSongs.value
        } else if (_allArtistTracks.value.isNotEmpty()) {
            _allArtistTracks.value
        } else emptyList()

        if (currentSongs.isNotEmpty()) {
            if (shuffle) shuffleAll(currentSongs) else playAll(currentSongs)
            return
        }

        viewModelScope.launch {
            _isArtistLoading.value = true
            val tracks = if (currentArtistDetailData?.songs?.isNotEmpty() == true) {
                currentArtistDetailData!!.songs
            } else {
                val details = ytRepository.getArtistDetails(artist)
                currentArtistDetailData = details
                _artistAlbums.value = details.albums
                _artistSongs.value = details.songs
                details.songs
            }
            _isArtistLoading.value = false
            if (tracks.isNotEmpty()) {
                if (shuffle) shuffleAll(tracks) else playAll(tracks)
            }
        }
    }

    fun startArtistRadio(artist: Artist) {
        if (_loadingArtistRadioId.value == artist.id) return
        artistRadioJob?.cancel()
        artistRadioJob = viewModelScope.launch {
            _loadingArtistRadioId.value = artist.id
            val startMs = System.currentTimeMillis()
            val tracks = try {
                ytRepository.fetchArtistRadioMusicOnly(artist)
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }

            if (tracks.isEmpty() || _loadingArtistRadioId.value != artist.id) {
                val remainingMs = 900L - (System.currentTimeMillis() - startMs)
                if (remainingMs > 0L) delay(remainingMs)
                if (_loadingArtistRadioId.value == artist.id) {
                    _loadingArtistRadioId.value = null
                }
                return@launch
            }

            // Start loading and buffering the shuffled track internally right away
            val shuffled = tracks.shuffled()
            val leadTrack = shuffled.first()
            _isQueueReorderable.value = shuffled.size > 1
            recordTrackPlayed(leadTrack)
            playerManager.playTrack(leadTrack, shuffled)

            // Wait until the song actually starts playing (or playback errors/times out)
            val resolvedState = withTimeoutOrNull(15_000L) {
                playbackState.first { state ->
                    state.status == PlaybackStatus.PLAYING || state.status == PlaybackStatus.ERROR
                }
            }

            // Guarantee the Instagram Stories loading animation runs at least 0.9 seconds
            val remainingMs = 900L - (System.currentTimeMillis() - startMs)
            if (remainingMs > 0L) {
                delay(remainingMs)
            }

            if (_loadingArtistRadioId.value == artist.id) {
                _loadingArtistRadioId.value = null
                val currentStatus = resolvedState?.status ?: playbackState.value.status
                if (currentStatus == PlaybackStatus.PLAYING || playbackState.value.status == PlaybackStatus.PLAYING) {
                    openFullPlayer()
                }
            }
        }
    }

    fun selectAlbum(album: Album) {
        if (_currentScreen.value == ScreenState.SEARCH || _currentScreen.value == ScreenState.SETTINGS_STATS) {
            detailReturnScreen = _currentScreen.value
        }
        _selectedAlbum.value = album
        _albumTracks.value = emptyList()
        _currentScreen.value = ScreenState.ALBUM_DETAIL

        viewModelScope.launch {
            _isAlbumLoading.value = true
            val tracks = ytRepository.getAlbumTracks(album)
            _albumTracks.value = tracks
            _isAlbumLoading.value = false
        }
    }

    fun navigateBack(): Boolean {
        return when (_currentScreen.value) {
            ScreenState.SEARCH -> {
                closeSearch()
                true
            }
            ScreenState.RECENTLY_PLAYED -> {
                _currentScreen.value = ScreenState.HOME
                true
            }
            ScreenState.ARTIST_TRACK_LIST -> {
                _currentScreen.value = ScreenState.ARTIST_DETAIL
                true
            }
            ScreenState.ALBUM_DETAIL -> {
                if (_selectedArtist.value != null) {
                    _currentScreen.value = ScreenState.ARTIST_DETAIL
                } else {
                    val ret = detailReturnScreen
                    detailReturnScreen = null
                    _currentScreen.value = ret ?: ScreenState.HOME
                }
                true
            }
            ScreenState.ARTIST_DETAIL -> {
                val ret = detailReturnScreen
                detailReturnScreen = null
                _currentScreen.value = ret ?: ScreenState.HOME
                _selectedArtist.value = null
                true
            }
            ScreenState.PLAYLIST_DETAIL -> {
                val ret = detailReturnScreen
                detailReturnScreen = null
                _currentScreen.value = ret ?: ScreenState.HOME
                _selectedPlaylist.value = null
                true
            }
            ScreenState.ARTIST_MANAGER -> {
                closeArtistManager()
                true
            }
            ScreenState.SETTINGS_APP_THEME -> {
                _currentScreen.value = ScreenState.SETTINGS
                true
            }
            ScreenState.SETTINGS_AUTO_SYNC -> {
                _currentScreen.value = ScreenState.SETTINGS
                true
            }
            ScreenState.SETTINGS_EDIT_PROFILE -> {
                _currentScreen.value = ScreenState.SETTINGS_PROFILE_MENU
                true
            }
            ScreenState.SETTINGS_STATS -> {
                _currentScreen.value = ScreenState.SETTINGS_PROFILE_MENU
                true
            }
            ScreenState.SETTINGS_PROFILE_MENU -> {
                _currentScreen.value = ScreenState.SETTINGS
                true
            }
            ScreenState.SETTINGS -> {
                _currentScreen.value = ScreenState.HOME
                true
            }
            ScreenState.HOME -> false
        }
    }

    // --- Recently Played Management ---
    fun loadRecentlyPlayed() {
        viewModelScope.launch {
            _recentlyPlayed.value = recentlyPlayedRepository.getRecentlyPlayed()
        }
    }

    fun clearRecentlyPlayed() {
        viewModelScope.launch {
            _recentlyPlayed.value = recentlyPlayedRepository.clearAll()
        }
    }

    fun openRecentlyPlayed() {
        _currentScreen.value = ScreenState.RECENTLY_PLAYED
    }

    // --- Favorite Artists Management & Suggested Playlists ---
    fun loadFavoriteArtists() {
        viewModelScope.launch {
            val favs = favoriteArtistsRepository.getFavorites()
            _favoriteArtists.value = favs
            if (favs.size >= 5) {
                settingsRepository.setArtistOnboardingCompleted(true)
                _hasCompletedArtistOnboarding.value = true
            }
            refreshSuggestedPlaylists()
        }
    }

    fun completeArtistOnboarding(artists: List<Artist>) {
        viewModelScope.launch {
            val updated = favoriteArtistsRepository.saveAllFavorites(artists)
            _favoriteArtists.value = updated
            settingsRepository.setArtistOnboardingCompleted(true)
            _hasCompletedArtistOnboarding.value = true
            refreshSuggestedPlaylists(force = true)
        }
    }

    fun openSettings() {
        _currentScreen.value = ScreenState.SETTINGS
        _isSettingsDialogOpen.value = false
    }

    fun closeSettings() {
        if (_currentScreen.value == ScreenState.SETTINGS ||
            _currentScreen.value == ScreenState.SETTINGS_APP_THEME ||
            _currentScreen.value == ScreenState.SETTINGS_AUTO_SYNC
        ) {
            _currentScreen.value = ScreenState.HOME
        }
        _isSettingsDialogOpen.value = false
    }

    fun openAppThemeSettings() {
        _currentScreen.value = ScreenState.SETTINGS_APP_THEME
    }

    fun openAutoSyncSettings() {
        _currentScreen.value = ScreenState.SETTINGS_AUTO_SYNC
    }

    fun setPlayerStyle(style: PlayerStyle) {
        settingsRepository.setPlayerStyle(style)
        _playerStyle.value = style
    }

    fun setAppTheme(theme: AppTheme, variant: String = theme.defaultVariant) {
        val finalVariant = if (variant.isBlank()) theme.defaultVariant else variant
        settingsRepository.setAppTheme(theme)
        settingsRepository.setAppThemeVariant(finalVariant)
        _appTheme.value = theme
        _appThemeVariant.value = finalVariant
    }

    fun setAppThemeVariant(variant: String) {
        settingsRepository.setAppThemeVariant(variant)
        _appThemeVariant.value = variant
    }

    fun setPlayerTheme(theme: AppTheme?, variant: String? = theme?.defaultVariant) {
        val finalVariant = variant ?: theme?.defaultVariant
        settingsRepository.setPlayerTheme(theme)
        settingsRepository.setPlayerThemeVariant(finalVariant)
        _playerTheme.value = theme
        _playerThemeVariant.value = finalVariant
    }

    fun setPlayerThemeVariant(variant: String?) {
        settingsRepository.setPlayerThemeVariant(variant)
        _playerThemeVariant.value = variant
    }

    fun setCustomAccentColor(color: Color) {
        val argb = ((color.alpha * 255).toInt() shl 24) or
                   ((color.red * 255).toInt() shl 16) or
                   ((color.green * 255).toInt() shl 8) or
                   (color.blue * 255).toInt()
        settingsRepository.setCustomAccentColor(argb)
        _customAccentColor.value = color
    }

    fun setCustomThemeImage(uri: Uri) {
        viewModelScope.launch {
            val savedPath = settingsRepository.saveCustomThemeImage(uri)
            if (savedPath != null) {
                settingsRepository.setCustomThemeImagePath(savedPath)
                _customThemeImagePath.value = savedPath
                setAppTheme(AppTheme.CUSTOM_IMAGE)
            }
        }
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        settingsRepository.setAnimationsEnabled(enabled)
        _animationsEnabled.value = enabled
    }

    fun setSuggestedSongsEnabled(enabled: Boolean) {
        settingsRepository.setSuggestedSongsEnabled(enabled)
        _suggestedSongsEnabled.value = enabled
    }

    fun refreshSuggestedPlaylists(force: Boolean = false) {
        viewModelScope.launch {
            val favs = _favoriteArtists.value
            if (favs.isEmpty()) return@launch

            // Return cached playlists immediately if available
            val cached = suggestedPlaylistsRepository.getCachedPlaylists()
            if (cached.isNotEmpty()) {
                _suggestedPlaylists.value = cached
            }
            val cachedExplore = suggestedPlaylistsRepository.getCachedExploreGenrePlaylists()
            if (cachedExplore.isNotEmpty()) {
                _exploreGenrePlaylists.value = cachedExplore
                prefetchBrowseImages(cachedExplore.take(6).mapNotNull { YouTubeRepository.toCompactThumbnailUrl(it.imageUri) })
            }
            if (_suggestedAlbums.value.isEmpty() || force) {
                loadInitialSuggestedAlbums(forceReset = force)
            }

            val needsSuggested = force || suggestedPlaylistsRepository.shouldRefresh(favs)
            val needsExplore = force || suggestedPlaylistsRepository.shouldRefreshExploreGenres(favs)

            if (needsSuggested || needsExplore) {
                _isSuggestedPlaylistsLoading.value = true
                try {
                    if (needsSuggested) {
                        launch(coroutineExceptionHandler) {
                            val updated = suggestedPlaylistsRepository.generateOrRefreshPlaylists(favs)
                            _suggestedPlaylists.value = updated
                        }
                    }
                    if (needsExplore) {
                        val updatedExplore = suggestedPlaylistsRepository.generateOrRefreshExploreGenrePlaylists(favs)
                        _exploreGenrePlaylists.value = updatedExplore
                        prefetchBrowseImages(updatedExplore.take(6).mapNotNull { YouTubeRepository.toCompactThumbnailUrl(it.imageUri) })
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    _isSuggestedPlaylistsLoading.value = false
                }
            }
        }
    }

    private fun loadInitialSuggestedAlbums(forceReset: Boolean = false) {
        if (_isLoadingMoreSuggestedAlbums.value) return
        val favs = _favoriteArtists.value
        if (favs.isEmpty()) return

        viewModelScope.launch(coroutineExceptionHandler) {
            if (forceReset) {
                suggestedAlbumsPage = 0
                _suggestedAlbums.value = emptyList()
            }
            _isLoadingMoreSuggestedAlbums.value = true
            try {
                val fetched = withContext(Dispatchers.IO) {
                    val genres = resolveUserGenreNames(favs)
                    ytRepository.fetchSuggestedAlbums(favs, genres, page = 0)
                }
                if (fetched.isNotEmpty()) {
                    _suggestedAlbums.value = fetched
                    suggestedAlbumsPage = 1
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoadingMoreSuggestedAlbums.value = false
            }
        }
    }

    fun loadMoreSuggestedAlbums() {
        if (_isLoadingMoreSuggestedAlbums.value || _isOffline.value) return
        val favs = _favoriteArtists.value
        if (favs.isEmpty() && _suggestedAlbums.value.isEmpty()) return

        viewModelScope.launch(coroutineExceptionHandler) {
            _isLoadingMoreSuggestedAlbums.value = true
            val page = suggestedAlbumsPage++
            try {
                val freshBatch = withContext(Dispatchers.IO) {
                    val genres = resolveUserGenreNames(favs)
                    ytRepository.fetchSuggestedAlbums(favs, genres, page = page)
                }
                val current = _suggestedAlbums.value
                val existingIds = current.map { it.browseId ?: it.id }.toMutableSet()
                val existingSigs = current.map { "${it.title.lowercase()}|${it.artist.lowercase()}" }.toMutableSet()
                val newUnique = mutableListOf<Album>()

                for (album in freshBatch) {
                    val key = album.browseId ?: album.id
                    val sig = "${album.title.lowercase()}|${album.artist.lowercase()}"
                    if (key !in existingIds && sig !in existingSigs) {
                        existingIds.add(key)
                        existingSigs.add(sig)
                        newUnique.add(album)
                    }
                }
                if (newUnique.isNotEmpty()) {
                    _suggestedAlbums.value = current + newUnique
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoadingMoreSuggestedAlbums.value = false
            }
        }
    }

    fun playAlbum(album: Album) {
        viewModelScope.launch(coroutineExceptionHandler) {
            val tracks = withContext(Dispatchers.IO) {
                ytRepository.getAlbumTracks(album)
            }
            if (tracks.isNotEmpty()) {
                playAll(tracks)
            } else {
                selectAlbum(album)
            }
        }
    }

    fun loadNewSongsIfNeeded(force: Boolean = false) {
        if (_isOffline.value) return
        if (_isNewSongsLoading.value) return
        if (!force && _newSongReels.value.isNotEmpty()) return

        viewModelScope.launch(coroutineExceptionHandler) {
            _isNewSongsLoading.value = true
            if (force) {
                newSongsPage = 0
            }
            try {
                val batch = fetchNewSongsBatch(page = 0)
                if (batch.isNotEmpty()) {
                    val items = batch.map { track ->
                        resolvedReelCache[track.id] ?: NewSongReelItem(track = track)
                    }
                    _newSongReels.value = items
                    newSongsPage = 1
                    ensureReelMediaResolved(0)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isNewSongsLoading.value = false
            }
        }
    }

    fun loadMoreNewSongs() {
        if (_isOffline.value || _isLoadingMoreNewSongs.value || _isNewSongsLoading.value) return

        viewModelScope.launch(coroutineExceptionHandler) {
            _isLoadingMoreNewSongs.value = true
            val page = newSongsPage++
            try {
                val existingIds = _newSongReels.value.map { it.track.id }.toSet()
                val existingKeys = _newSongReels.value.map {
                    "${it.track.title.lowercase()}|${it.track.artist.lowercase()}"
                }.toSet()
                val batch = fetchNewSongsBatch(page = page)
                    .filter { t ->
                        val sig = "${t.title.lowercase()}|${t.artist.lowercase()}"
                        t.id !in existingIds && sig !in existingKeys
                    }
                if (batch.isNotEmpty()) {
                    val additions = batch.map { track ->
                        resolvedReelCache[track.id] ?: NewSongReelItem(track = track)
                    }
                    _newSongReels.value = _newSongReels.value + additions
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoadingMoreNewSongs.value = false
            }
        }
    }

    private suspend fun resolveUserGenreNames(favs: List<Artist>): List<String> {
        val out = mutableListOf<String>()
        val seen = mutableSetOf<String>()

        fun addGenre(raw: String?) {
            val sanitized = ITunesGenreRepository.sanitizeGenreLabel(raw) ?: return
            for (part in sanitized.split("/", "&")) {
                val clean = part.trim()
                if (clean.length >= 3 && seen.add(clean.lowercase())) {
                    out.add(clean)
                }
            }
        }

        suggestedPlaylistsRepository.getCachedArtistGenres().values.forEach { addGenre(it) }
        favs.forEach { addGenre(it.subtitle) }
        _exploreGenrePlaylists.value.forEach { pl ->
            val stripped = pl.title
                .removeSuffix(" Top Songs")
                .removeSuffix(" Hits")
                .removeSuffix(" Mix")
                .trim()
            addGenre(stripped)
        }

        if (out.isEmpty() && favs.isNotEmpty()) {
            try {
                iTunesGenreRepository.resolveGenresForArtists(favs.take(6))
                    .forEach { addGenre(it.genreName) }
            } catch (_: Exception) {
            }
        }
        return out
    }

    private suspend fun fetchNewSongsBatch(page: Int): List<Track> = withContext(Dispatchers.IO) {
        val favs = _favoriteArtists.value
        val userGenres = resolveUserGenreNames(favs)
        val combined = mutableListOf<Track>()

        // Mix already-fetched Suggested "Recent Releases" (built from user's favorite artists) on page 0
        if (page == 0) {
            val cachedNewRel = _suggestedPlaylists.value
                .firstOrNull { it.id == SuggestedPlaylistsRepository.PLAYLIST_NEW_RELEASES }
                ?.tracks
                .orEmpty()
            combined.addAll(cachedNewRel.filter { !it.isVideo && it.id.isNotBlank() })
        }

        // Pull fresh new releases strictly within the user's favourite artists & genres
        combined.addAll(ytRepository.fetchNewSongsFeed(favs, userGenres, page))

        // Enrich with iTunes top songs chart strictly for user's resolved genres
        try {
            val genres = iTunesGenreRepository.resolveGenresForArtists(favs.take(6))
            if (genres.isNotEmpty()) {
                val chosen = genres[page % genres.size]
                val chartPlaylist = iTunesGenreRepository.fetchTopSongsPlaylistForGenre(
                    genreId = chosen.genreId,
                    genreName = chosen.genreName
                )
                combined.addAll(chartPlaylist?.tracks.orEmpty())
            }
        } catch (_: Exception) {
        }

        val seenIds = mutableSetOf<String>()
        val seenSig = mutableSetOf<String>()
        combined.filter { t ->
            val sig = "${t.title.lowercase()}|${t.artist.lowercase()}"
            t.id.isNotBlank() && t.title.isNotBlank() && seenIds.add(t.id) && seenSig.add(sig)
        }.shuffled()
    }

    fun ensureReelMediaResolved(index: Int) {
        if (_isOffline.value) return
        val currentList = _newSongReels.value
        if (index !in currentList.indices) return

        val indicesToResolve = listOfNotNull(
            index,
            (index + 1).takeIf { it < currentList.size }
        )

        for (targetIdx in indicesToResolve) {
            val item = currentList[targetIdx]
            val trackId = item.track.id
            val isExpired = item.streamResolvedAtMs > 0L &&
                (System.currentTimeMillis() - item.streamResolvedAtMs) > 4L * 3600_000L
            if ((item.streamUrl != null && !isExpired) || !resolvingReelKeys.add(trackId)) {
                continue
            }

            viewModelScope.launch(coroutineExceptionHandler) {
                updateReelItem(trackId) { it.copy(isResolving = true, resolveFailed = false) }
                try {
                    val resolved = withContext(Dispatchers.IO) {
                        val videoMatch = ytRepository.searchMusicVideo(item.track.title, item.track.artist)
                        val resolvedVideoId = videoMatch?.videoId
                            ?: item.track.id.takeIf { it.length == 11 && !it.startsWith("itunes_") }
                            ?: ytRepository.resolveVideoIdForTrack(item.track)

                        if (resolvedVideoId.isNullOrBlank()) {
                            return@withContext item.copy(isResolving = false, resolveFailed = true)
                        }

                        val (bestPart, videoStream) = coroutineScope {
                            val bpDeferred = async {
                                ytRepository.fetchVideoBestPart(resolvedVideoId, videoMatch?.durationMs ?: item.track.durationMs)
                            }
                            val streamDeferred = async {
                                ytRepository.extractVideoStreamUrl(resolvedVideoId)
                                    ?: ytRepository.extractAudioStreamUrl(resolvedVideoId)
                            }
                            bpDeferred.await() to streamDeferred.await()
                        }

                        val playableTrack = if (item.track.id.startsWith("itunes_") || item.track.id.startsWith("sp_")) {
                            item.track.copy(
                                id = resolvedVideoId,
                                thumbnailUrl = item.track.thumbnailUrl ?: videoMatch?.thumbnailUrl,
                                durationMs = videoStream?.durationMs?.takeIf { it > 0L } ?: videoMatch?.durationMs ?: item.track.durationMs
                            )
                        } else {
                            item.track.copy(
                                thumbnailUrl = item.track.thumbnailUrl ?: videoMatch?.thumbnailUrl
                            )
                        }

                        item.copy(
                            track = playableTrack,
                            videoId = resolvedVideoId,
                            videoTitle = videoMatch?.title ?: item.track.title,
                            streamUrl = videoStream?.url,
                            streamResolvedAtMs = System.currentTimeMillis(),
                            bestPartStartMs = bestPart.startMs,
                            bestPartEndMs = bestPart.endMs,
                            bestPartLabel = bestPart.label,
                            durationMs = videoStream?.durationMs?.takeIf { it > 0L }
                                ?: videoMatch?.durationMs
                                ?: item.track.durationMs,
                            isResolving = false,
                            resolveFailed = videoStream == null
                        )
                    }
                    resolvedReelCache[trackId] = resolved
                    if (resolved.track.id != trackId) {
                        resolvedReelCache[resolved.track.id] = resolved
                    }
                    updateReelItem(trackId) { resolved }
                } catch (_: Exception) {
                    updateReelItem(trackId) { it.copy(isResolving = false, resolveFailed = true) }
                } finally {
                    resolvingReelKeys.remove(trackId)
                }
            }
        }
    }

    private fun updateReelItem(originalTrackId: String, transform: (NewSongReelItem) -> NewSongReelItem) {
        val current = _newSongReels.value
        val idx = current.indexOfFirst { it.track.id == originalTrackId || it.videoId == originalTrackId }
        if (idx >= 0) {
            val updated = current.toMutableList()
            updated[idx] = transform(updated[idx])
            _newSongReels.value = updated
        }
    }

    fun pauseMainPlaybackForReels() {
        if (playerManager.playbackState.value.isPlaying) {
            playerManager.pause()
        }
    }

    fun addFavoriteArtist(artist: Artist) {
        viewModelScope.launch {
            val updated = favoriteArtistsRepository.addFavorite(artist)
            _favoriteArtists.value = updated
            _newSongReels.value = emptyList()
            newSongsPage = 0
            refreshSuggestedPlaylists(force = true)
        }
    }

    fun removeFavoriteArtist(artistId: String) {
        viewModelScope.launch {
            val updated = favoriteArtistsRepository.removeFavorite(artistId)
            _favoriteArtists.value = updated
            _newSongReels.value = emptyList()
            newSongsPage = 0
            refreshSuggestedPlaylists(force = true)
        }
    }

    fun toggleFavoriteArtist(artist: Artist) {
        viewModelScope.launch {
            val isFav = _favoriteArtists.value.any { it.id == artist.id }
            val updated = if (isFav) {
                favoriteArtistsRepository.removeFavorite(artist.id)
            } else {
                favoriteArtistsRepository.addFavorite(artist)
            }
            _favoriteArtists.value = updated
            _newSongReels.value = emptyList()
            newSongsPage = 0
            refreshSuggestedPlaylists(force = true)
        }
    }

    fun isFavoriteArtist(artistId: String): Boolean {
        return _favoriteArtists.value.any { it.id == artistId }
    }

    // --- Dedicated Search & Search History ---
    fun openSearch() {
        _searchQuery.value = ""
        _searchResult.value = SearchResult()
        _searchSuggestions.value = emptyList()
        _searchFilter.value = SearchFilter.ALL
        detailReturnScreen = null
        loadRecentSearches()
        _currentScreen.value = ScreenState.SEARCH
    }

    fun closeSearch() {
        detailReturnScreen = null
        _currentScreen.value = ScreenState.HOME
        _searchQuery.value = ""
        _searchResult.value = SearchResult()
        _searchSuggestions.value = emptyList()
        _searchFilter.value = SearchFilter.ALL
    }

    fun loadRecentSearches() {
        viewModelScope.launch {
            _recentSearches.value = searchHistoryRepository.getRecentSearches()
        }
    }

    private fun loadBrowseCategoryCovers() {
        val defaultPairs = listOf(
            "pop" to "Pop hits",
            "hip-hop" to "Hip Hop hits",
            "rock" to "Rock classics",
            "r&b" to "R&B hits",
            "electronic" to "Electronic dance",
            "indie" to "Indie rock",
            "chill" to "Chill vibes",
            "workout" to "Workout hits",
            "jazz" to "Jazz music",
            "focus" to "Focus instrumental",
            "acoustic" to "Acoustic hits",
            "lo-fi" to "Lo-fi beats"
        )
        viewModelScope.launch(coroutineExceptionHandler) {
            val cached = suggestedPlaylistsRepository.getCachedBrowseCategoryCovers()
            if (cached.isNotEmpty()) {
                _browseCategoryCovers.value = cached
                prefetchBrowseImages(cached.values)
            }
            if (!_isOffline.value) {
                val fresh = suggestedPlaylistsRepository.getOrFetchBrowseCategoryCovers(defaultPairs)
                if (fresh.isNotEmpty()) {
                    _browseCategoryCovers.value = fresh
                    prefetchBrowseImages(fresh.values)
                }
            }
        }
    }

    private fun prefetchBrowseImages(urls: Iterable<String>) {
        val appContext = getApplication<Application>()
        val imageLoader = Coil.imageLoader(appContext)
        for (rawUrl in urls) {
            val compactUrl = YouTubeRepository.toCompactThumbnailUrl(rawUrl) ?: continue
            val request = ImageRequest.Builder(appContext)
                .data(compactUrl)
                .size(192, 192)
                .allowHardware(true)
                .build()
            imageLoader.enqueue(request)
        }
    }

    fun addRecentQuery(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _recentSearches.value = searchHistoryRepository.addQuery(query)
        }
    }

    fun addRecentArtist(artist: Artist) {
        viewModelScope.launch {
            val item = RecentSearchItem(
                key = "ARTIST_${artist.id}",
                type = RecentSearchType.ARTIST,
                title = artist.name,
                subtitle = "Artist",
                thumbnailUrl = artist.thumbnailUrl,
                artist = artist
            )
            _recentSearches.value = searchHistoryRepository.addItem(item)
        }
    }

    fun addRecentAlbum(album: Album) {
        viewModelScope.launch {
            val item = RecentSearchItem(
                key = "ALBUM_${album.id}",
                type = RecentSearchType.ALBUM,
                title = album.title,
                subtitle = "Album · ${album.artist}",
                thumbnailUrl = album.thumbnailUrl,
                album = album
            )
            _recentSearches.value = searchHistoryRepository.addItem(item)
        }
    }

    fun addRecentTrack(track: Track) {
        viewModelScope.launch {
            val item = RecentSearchItem(
                key = "SONG_${track.id}",
                type = RecentSearchType.SONG,
                title = track.title,
                subtitle = "Song · ${track.artist}",
                thumbnailUrl = track.thumbnailUrl,
                track = track
            )
            _recentSearches.value = searchHistoryRepository.addItem(item)
        }
    }

    fun addRecentPlaylist(playlist: Playlist) {
        viewModelScope.launch {
            val item = RecentSearchItem(
                key = "PLAYLIST_${playlist.id}",
                type = RecentSearchType.PLAYLIST,
                title = playlist.title,
                subtitle = "Playlist",
                thumbnailUrl = playlist.imageUri,
                playlist = playlist
            )
            _recentSearches.value = searchHistoryRepository.addItem(item)
        }
    }

    fun removeRecentSearch(key: String) {
        viewModelScope.launch {
            _recentSearches.value = searchHistoryRepository.removeItem(key)
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch {
            _recentSearches.value = searchHistoryRepository.clearAll()
        }
    }

    // --- Artist Customization & Search ---
    fun onArtistSearchQueryChanged(query: String) {
        _artistSearchQuery.value = query
        artistSearchJob?.cancel()
        if (query.isBlank()) {
            _artistSearchResults.value = emptyList()
            _isArtistSearching.value = false
            return
        }
        artistSearchJob = viewModelScope.launch {
            delay(250)
            _isArtistSearching.value = true
            val results = ytRepository.searchArtists(query)
            _artistSearchResults.value = results
            _isArtistSearching.value = false
        }
    }

    fun addArtist(artist: Artist) {
        viewModelScope.launch {
            val updated = artistRepository.addArtist(artist)
            _artists.value = updated
        }
    }

    fun removeArtist(artist: Artist) {
        viewModelScope.launch {
            val updated = artistRepository.removeArtist(artist.id)
            _artists.value = updated
        }
    }

    fun toggleArtistVisibility(artist: Artist) {
        viewModelScope.launch {
            val updated = artistRepository.toggleArtistVisibility(artist.id)
            _artists.value = updated
        }
    }

    fun resetArtistsToDefault() {
        viewModelScope.launch {
            val updated = artistRepository.resetToDefault()
            _artists.value = updated
        }
    }

    fun openArtistManager() {
        _currentScreen.value = ScreenState.ARTIST_MANAGER
    }

    fun closeArtistManager() {
        _currentScreen.value = ScreenState.HOME
        _artistSearchQuery.value = ""
        _artistSearchResults.value = emptyList()
    }

    // --- Local & Downloaded Tracks ---
    fun loadLocalTracks() {
        viewModelScope.launch {
            _isLocalLoading.value = true
            val downloadedList = downloadRepository.getAllDownloadedTracks()
            val mediaStoreList = localRepository.getLocalAudioTracks()
            _localTracks.value = (downloadedList + mediaStoreList).distinctBy { it.id }
            _isLocalLoading.value = false
        }
    }

    fun onFilesPicked(uris: List<Uri>) {
        viewModelScope.launch {
            _isLocalLoading.value = true
            val newTracks = mutableListOf<Track>()
            for (uri in uris) {
                val track = localRepository.getTrackFromUri(uri)
                if (track != null) {
                    newTracks.add(track)
                }
            }
            if (newTracks.isNotEmpty()) {
                val combined = (_localTracks.value + newTracks).distinctBy { it.id }
                _localTracks.value = combined
                playTrack(newTracks.first(), combined)
            }
            _isLocalLoading.value = false
        }
    }

    fun setLocalFormatFilter(filter: String) {
        _localFormatFilter.value = filter
    }

    fun getFilteredLocalTracks(): List<Track> {
        return filteredLocalTracks.value
    }

    // --- Offline Download Actions ---
    fun downloadSong(track: Track) {
        viewModelScope.launch(coroutineExceptionHandler) {
            _updateToastMessage.value = "Starting download for '${track.title}'..."
            val result = downloadRepository.downloadTrack(track)
            if (result.isSuccess) {
                loadLocalTracks()
                _updateToastMessage.value = "Downloaded '${track.title}' for offline listening"
            } else {
                val err = result.exceptionOrNull()?.message ?: "Stream unavailable"
                _updateToastMessage.value = "Download failed: $err"
            }
        }
    }

    fun removeDownloadedSong(trackId: String) {
        val title = downloadRepository.getDownloadedTrack(trackId)?.title ?: "Track"
        downloadRepository.removeDownload(trackId)
        loadLocalTracks()
        _updateToastMessage.value = "Removed '$title' from offline downloads"
    }

    fun isSongDownloaded(trackId: String): Boolean {
        return downloadRepository.isDownloaded(trackId)
    }

    fun getSongDownloadProgress(trackId: String): Float? {
        return downloadRepository.activeDownloads.value[trackId]
    }

    // --- Playback Controls ---
    fun playTrack(track: Track, queue: List<Track>? = null) {
        if (queue != null) {
            _isQueueReorderable.value = queue.size > 1
        } else if (playerManager.queue.value.size <= 1) {
            _isQueueReorderable.value = false
        }
        recordTrackPlayed(track)
        playerManager.playTrack(track, queue)
    }

    fun playPlaylistTrack(playlist: Playlist, track: Track) {
        _isQueueReorderable.value = playlist.tracks.size > 1
        recordTrackPlayed(track)
        playerManager.playTrack(track, playlist.tracks)
    }

    fun playAllFromPlaylist(playlist: Playlist) {
        _isQueueReorderable.value = playlist.tracks.size > 1
        if (playlist.tracks.isNotEmpty()) {
            recordTrackPlayed(playlist.tracks.first())
            playerManager.playTrack(playlist.tracks.first(), playlist.tracks)
        }
    }

    fun shuffleAllFromPlaylist(playlist: Playlist) {
        _isQueueReorderable.value = playlist.tracks.size > 1
        if (playlist.tracks.isNotEmpty()) {
            val shuffled = playlist.tracks.shuffled()
            recordTrackPlayed(shuffled.first())
            playerManager.playTrack(shuffled.first(), shuffled)
        }
    }

    private fun recordTrackPlayed(track: Track) {
        viewModelScope.launch {
            val updated = recentlyPlayedRepository.addTrack(track)
            _recentlyPlayed.value = updated
            playCountRepository.recordPlay(track)
        }
    }

    fun playAll(tracks: List<Track>) {
        _isQueueReorderable.value = tracks.size > 1
        if (tracks.isNotEmpty()) {
            recordTrackPlayed(tracks.first())
            playerManager.playTrack(tracks.first(), tracks)
        }
    }

    fun shuffleAll(tracks: List<Track>) {
        _isQueueReorderable.value = tracks.size > 1
        if (tracks.isNotEmpty()) {
            val shuffled = tracks.shuffled()
            recordTrackPlayed(shuffled.first())
            playerManager.playTrack(shuffled.first(), shuffled)
        }
    }

    fun togglePlayPause() {
        playerManager.togglePlayPause()
    }

    fun stopSong() {
        _isFullPlayerOpen.value = false
        playerManager.stop()
    }

    fun nextTrack() {
        playerManager.nextTrack()
    }

    fun previousTrack() {
        playerManager.previousTrack()
    }

    fun seekToFraction(fraction: Float) {
        val dur = playbackState.value.durationMs
        if (dur > 0) {
            val targetMs = (dur * fraction).toLong()
            playerManager.seekTo(targetMs)
        }
    }

    fun seekToPosition(positionMs: Long) {
        playerManager.seekTo(positionMs)
    }

    fun toggleShuffle() {
        playerManager.toggleShuffle()
    }

    fun toggleRepeat() {
        playerManager.toggleRepeat()
    }

    fun openFullPlayer() {
        _isFullPlayerOpen.value = true
    }

    fun closeFullPlayer() {
        _isFullPlayerOpen.value = false
    }

    // --- Queue Management ---
    fun playNext(track: Track) {
        playerManager.playNext(track)
    }

    fun addToQueue(track: Track) {
        playerManager.addToQueue(track)
    }

    fun reorderQueue(fromIndex: Int, toIndex: Int) {
        playerManager.reorderQueue(fromIndex, toIndex)
    }

    fun updateQueue(newQueue: List<Track>) {
        playerManager.updateQueue(newQueue)
    }

    fun removeFromQueue(index: Int) {
        playerManager.removeFromQueue(index)
    }

    // --- Playlist Management ---
    fun loadPlaylists() {
        viewModelScope.launch {
            val list = playlistRepository.getPlaylists()
            _playlists.value = list
            _selectedPlaylist.value?.let { sel ->
                val fresh = list.find { it.id == sel.id }
                if (fresh != null) {
                    _selectedPlaylist.value = fresh
                    if (fresh.tracks.any { it.id.startsWith("spotify_") || it.id.startsWith("sp_") }) {
                        resolveArtworkForPlaylistInBackground(fresh.id)
                    }
                }
            }
        }
    }

    fun createPlaylist(title: String, imageUri: Uri?, initialTrack: Track? = null) {
        viewModelScope.launch {
            val trackToAdd = initialTrack ?: _targetTrackForPlaylist.value
            val savedImagePath = imageUri?.let { playlistRepository.copyImageToInternalStorage(it) }
            val created = playlistRepository.createPlaylist(title, savedImagePath, trackToAdd)
            val all = playlistRepository.getPlaylists()
            _playlists.value = all
            if (_selectedPlaylist.value?.id == created.id) {
                _selectedPlaylist.value = created
            }
            _isNewPlaylistSheetOpen.value = false
            _targetTrackForPlaylist.value = null

            // Mirror newly created playlist to YouTube Music if logged in
            if (!ytRepository.cookie.isNullOrBlank()) {
                pushLocalPlaylistToYouTube(created)
            }
        }
    }

    fun toggleLoveTrack(track: Track) {
        val existing = _playlists.value.find { it.title.equals("Loved Songs", ignoreCase = true) }
        if (existing == null) {
            createPlaylist(title = "Loved Songs", imageUri = null, initialTrack = track)
        } else if (existing.tracks.any { it.id == track.id }) {
            removeTrackFromPlaylist(existing.id, track.id)
        } else {
            addTrackToPlaylist(existing.id, track)
        }
    }

    fun addTrackToPlaylist(playlistId: String, track: Track) {
        viewModelScope.launch {
            val updated = playlistRepository.addTrackToPlaylist(playlistId, track)
            _playlists.value = updated
            if (_selectedPlaylist.value?.id == playlistId) {
                _selectedPlaylist.value = updated.find { it.id == playlistId }
            }
            _isExistingPlaylistSheetOpen.value = false
            _targetTrackForPlaylist.value = null

            // Mirror track addition to YouTube Music if logged in
            if (!ytRepository.cookie.isNullOrBlank()) {
                if (playlistId.startsWith("yt_sync_")) {
                    val ytPlaylistId = playlistId.removePrefix("yt_sync_")
                    val videoId = ytRepository.resolveVideoIdForTrack(track)
                    if (!videoId.isNullOrBlank()) {
                        ytRepository.addVideosToYouTubePlaylist(ytPlaylistId, listOf(videoId))
                    }
                } else {
                    val targetLocal = updated.find { it.id == playlistId }
                    if (targetLocal != null) {
                        pushLocalPlaylistToYouTube(targetLocal)
                    }
                }
            }
        }
    }

    fun removeTrackFromPlaylist(playlistId: String, trackId: String) {
        viewModelScope.launch {
            val existingPlaylist = _playlists.value.find { it.id == playlistId }
            val removedTrack = existingPlaylist?.tracks?.find { it.id == trackId }

            val updated = playlistRepository.removeTrackFromPlaylist(playlistId, trackId)
            _playlists.value = updated
            if (_selectedPlaylist.value?.id == playlistId) {
                _selectedPlaylist.value = updated.find { it.id == playlistId }
            }

            // Mirror track removal to YouTube Music if logged in
            if (!ytRepository.cookie.isNullOrBlank() && playlistId.startsWith("yt_sync_")) {
                val ytPlaylistId = playlistId.removePrefix("yt_sync_")
                val videoId = removedTrack?.let { ytRepository.resolveVideoIdForTrack(it) } ?: trackId
                if (videoId.isNotBlank()) {
                    ytRepository.removeVideoFromYouTubePlaylist(ytPlaylistId, videoId)
                }
            }
        }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch {
            val updated = playlistRepository.deletePlaylist(playlistId)
            _playlists.value = updated
            if (_selectedPlaylist.value?.id == playlistId) {
                _selectedPlaylist.value = null
                _currentScreen.value = ScreenState.HOME
            }

            // Mirror playlist deletion to YouTube Music if logged in
            if (!ytRepository.cookie.isNullOrBlank() && playlistId.startsWith("yt_sync_")) {
                val ytPlaylistId = playlistId.removePrefix("yt_sync_")
                ytRepository.deleteYouTubePlaylist(ytPlaylistId)
            }
        }
    }

    fun editPlaylist(playlistId: String, newTitle: String, newImageUri: Uri?, removeImage: Boolean) {
        viewModelScope.launch {
            val current = _playlists.value.find { it.id == playlistId } ?: return@launch
            val oldTitle = current.title
            val finalImagePath = when {
                removeImage -> null
                newImageUri != null -> playlistRepository.copyImageToInternalStorage(newImageUri)
                else -> current.imageUri
            }
            val updated = playlistRepository.updatePlaylist(playlistId, newTitle, finalImagePath)
            _playlists.value = updated
            if (_selectedPlaylist.value?.id == playlistId) {
                _selectedPlaylist.value = updated.find { it.id == playlistId }
            }

            // Mirror playlist rename / creation to YouTube Music if logged in
            if (!ytRepository.cookie.isNullOrBlank()) {
                if (playlistId.startsWith("yt_sync_")) {
                    if (oldTitle != newTitle && newTitle.isNotBlank()) {
                        val ytPlaylistId = playlistId.removePrefix("yt_sync_")
                        ytRepository.renameYouTubePlaylist(ytPlaylistId, newTitle)
                    }
                } else {
                    val updatedLocal = updated.find { it.id == playlistId }
                    if (updatedLocal != null) {
                        pushLocalPlaylistToYouTube(updatedLocal)
                    }
                }
            }
        }
    }

    fun selectPlaylist(playlist: Playlist) {
        if (_currentScreen.value == ScreenState.SEARCH || _currentScreen.value == ScreenState.SETTINGS_STATS) {
            detailReturnScreen = _currentScreen.value
        }
        _selectedPlaylist.value = playlist
        _currentScreen.value = ScreenState.PLAYLIST_DETAIL
        if (playlist.tracks.isEmpty() && (playlist.id.startsWith("VL") || playlist.id.startsWith("PL") || playlist.id.startsWith("RD"))) {
            viewModelScope.launch {
                val data = ytRepository.fetchPlaylistFromYouTube(playlist.id)
                if (data != null && data.tracks.isNotEmpty() && _selectedPlaylist.value?.id == playlist.id) {
                    _selectedPlaylist.value = playlist.copy(
                        title = data.title.ifBlank { playlist.title },
                        imageUri = playlist.imageUri ?: data.thumbnailUrl,
                        tracks = data.tracks
                    )
                }
            }
        } else if (playlist.tracks.any { it.id.startsWith("spotify_") || it.id.startsWith("sp_") }) {
            resolveArtworkForPlaylistInBackground(playlist.id)
        }
    }

    fun resolveArtworkForPlaylistInBackground(playlistId: String) {
        if (!_activeArtworkResolutions.add(playlistId)) return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val current = playlistRepository.getPlaylists().find { it.id == playlistId } ?: return@launch
                val tracks = current.tracks.toMutableList()
                val indicesToResolve = tracks.mapIndexedNotNull { index, track ->
                    if (track.id.startsWith("spotify_") || track.id.startsWith("sp_")) index else null
                }
                if (indicesToResolve.isEmpty()) return@launch

                val semaphore = Semaphore(2)
                var hasNewUpdates = false
                var resolvedBatchCount = 0

                for (idx in indicesToResolve) {
                    val freshPlaylist = playlistRepository.getPlaylists().find { it.id == playlistId } ?: break
                    val track = freshPlaylist.tracks.getOrNull(idx) ?: continue
                    if (!track.id.startsWith("spotify_") && !track.id.startsWith("sp_")) continue

                    val resolved = try {
                        semaphore.withPermit {
                            delay(80)
                            ytRepository.resolveTrackMetadata(track)
                        }
                    } catch (_: Exception) {
                        null
                    }

                    if (resolved != null && resolved.id.isNotBlank()) {
                        tracks[idx] = resolved
                        hasNewUpdates = true
                        resolvedBatchCount++

                        // Save every 4 tracks so UI updates album art smoothly in real-time
                        if (resolvedBatchCount % 4 == 0) {
                            val updatedList = playlistRepository.updatePlaylistTracks(playlistId, tracks.toList())
                            withContext(Dispatchers.Main) {
                                _playlists.value = updatedList
                                if (_selectedPlaylist.value?.id == playlistId) {
                                    _selectedPlaylist.value = updatedList.find { it.id == playlistId }
                                }
                            }
                        }
                    }
                }

                if (hasNewUpdates) {
                    val updatedList = playlistRepository.updatePlaylistTracks(playlistId, tracks.toList())
                    withContext(Dispatchers.Main) {
                        _playlists.value = updatedList
                        if (_selectedPlaylist.value?.id == playlistId) {
                            _selectedPlaylist.value = updatedList.find { it.id == playlistId }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _activeArtworkResolutions.remove(playlistId)
            }
        }
    }

    fun reorderTracksInPlaylist(playlistId: String, from: Int, to: Int) {
        viewModelScope.launch {
            val updated = playlistRepository.reorderTracksInPlaylist(playlistId, from, to)
            _playlists.value = updated
            if (_selectedPlaylist.value?.id == playlistId) {
                _selectedPlaylist.value = updated.find { it.id == playlistId }
            }
        }
    }

    fun updatePlaylistTracks(playlistId: String, newTracks: List<Track>) {
        viewModelScope.launch {
            val updated = playlistRepository.updatePlaylistTracks(playlistId, newTracks)
            _playlists.value = updated
            if (_selectedPlaylist.value?.id == playlistId) {
                _selectedPlaylist.value = updated.find { it.id == playlistId }
            }
        }
    }

    fun exportPlaylistAsJson(playlist: Playlist): String {
        return playlistRepository.exportPlaylistToJson(playlist)
    }

    fun importPlaylistFromJson(jsonString: String) {
        viewModelScope.launch {
            val playlist = playlistRepository.importPlaylistFromJson(jsonString) ?: return@launch
            val all = playlistRepository.saveImportedPlaylist(playlist)
            _playlists.value = all
            if (!ytRepository.cookie.isNullOrBlank() && !playlist.id.startsWith("yt_sync_")) {
                pushLocalPlaylistToYouTube(playlist)
            }
        }
    }

    // --- YouTube Playlist Import ---
    fun fetchYouTubePlaylistPreview(urlOrId: String) {
        val cleanId = YouTubeRepository.extractPlaylistId(urlOrId) ?: urlOrId.trim()
        if (cleanId.isEmpty()) {
            _ytPlaylistImportError.value = "Please enter a valid YouTube or YouTube Music playlist link"
            return
        }

        viewModelScope.launch {
            _isImportingYtPlaylist.value = true
            _ytPlaylistImportError.value = null
            _ytPlaylistPreview.value = null

            try {
                val data = ytRepository.fetchPlaylistFromYouTube(cleanId)
                if (data != null && data.tracks.isNotEmpty()) {
                    _ytPlaylistPreview.value = data
                } else if (data != null && data.tracks.isEmpty()) {
                    _ytPlaylistImportError.value = "Playlist is empty or private"
                } else {
                    _ytPlaylistImportError.value = "Could not load playlist. Please check the URL and try again"
                }
            } catch (e: Exception) {
                _ytPlaylistImportError.value = "Failed to fetch playlist: ${e.message}"
            } finally {
                _isImportingYtPlaylist.value = false
            }
        }
    }

    fun confirmImportYouTubePlaylist(customTitle: String? = null, onComplete: ((Playlist) -> Unit)? = null) {
        val preview = _ytPlaylistPreview.value ?: return
        viewModelScope.launch {
            _isImportingYtPlaylist.value = true
            try {
                val finalTitle = customTitle?.trim()?.ifEmpty { null } ?: preview.title
                val savedImagePath = preview.thumbnailUrl?.let { playlistRepository.downloadImageToInternalStorage(it) }
                val created = playlistRepository.createPlaylistWithTracks(finalTitle, savedImagePath, preview.tracks)
                val all = playlistRepository.getPlaylists()
                _playlists.value = all
                _ytPlaylistPreview.value = null
                _ytPlaylistImportError.value = null
                _isNewPlaylistSheetOpen.value = false
                if (!ytRepository.cookie.isNullOrBlank()) {
                    pushLocalPlaylistToYouTube(created)
                }
                val latestCreated = _playlists.value.find { it.title == finalTitle } ?: created
                onComplete?.invoke(latestCreated)
            } catch (e: Exception) {
                _ytPlaylistImportError.value = "Error saving playlist: ${e.message}"
            } finally {
                _isImportingYtPlaylist.value = false
            }
        }
    }

    fun clearYouTubePlaylistPreview() {
        _ytPlaylistPreview.value = null
        _ytPlaylistImportError.value = null
        _isImportingYtPlaylist.value = false
    }

    // --- Song Context Menu & Modal States ---
    fun openSongMenu(track: Track) {
        _contextMenuTrack.value = track
    }

    fun closeSongMenu() {
        _contextMenuTrack.value = null
    }

    fun openExistingPlaylistSheet(track: Track? = null) {
        val target = track ?: _contextMenuTrack.value ?: _targetTrackForPlaylist.value
        _targetTrackForPlaylist.value = target
        _contextMenuTrack.value = null
        _isExistingPlaylistSheetOpen.value = true
    }

    fun closeExistingPlaylistSheet() {
        _isExistingPlaylistSheetOpen.value = false
        _targetTrackForPlaylist.value = null
    }

    fun openNewPlaylistSheet(track: Track? = null) {
        val target = track ?: _contextMenuTrack.value ?: _targetTrackForPlaylist.value
        _targetTrackForPlaylist.value = target
        _contextMenuTrack.value = null
        _isNewPlaylistSheetOpen.value = true
    }

    fun closeNewPlaylistSheet() {
        _isNewPlaylistSheetOpen.value = false
        _targetTrackForPlaylist.value = null
        clearYouTubePlaylistPreview()
    }

    // --- In-App Updates ---
    fun checkForUpdates(manual: Boolean = true) {
        if (_isCheckingUpdate.value) return
        viewModelScope.launch {
            _isCheckingUpdate.value = true
            val info = updateManager.checkLatestRelease(currentAppVersion)
            _isCheckingUpdate.value = false
            if (info != null && info.isUpdateAvailable) {
                _updateInfo.value = info
            } else if (manual) {
                _updateToastMessage.value = if (info != null) {
                    "You're on the latest version (v${info.latestVersion})"
                } else {
                    "Unable to check for updates"
                }
            }
        }
    }

    fun clearUpdateToast() {
        _updateToastMessage.value = null
    }

    fun dismissUpdateDialog() {
        if (_downloadProgress.value == null) {
            _updateInfo.value = null
        }
    }

    fun startUpdateDownload(context: Context) {
        val info = _updateInfo.value ?: return
        viewModelScope.launch {
            _downloadProgress.value = 0.01f
            val file = updateManager.downloadApk(context, info.apkDownloadUrl) { progress ->
                _downloadProgress.value = progress
            }
            if (file != null && file.exists()) {
                _downloadProgress.value = 1.0f
                delay(400)
                updateManager.installApk(context, file)
                _downloadProgress.value = null
                _updateInfo.value = null
            } else {
                _downloadProgress.value = null
                _updateToastMessage.value = "Failed to download update"
            }
        }
    }
}
