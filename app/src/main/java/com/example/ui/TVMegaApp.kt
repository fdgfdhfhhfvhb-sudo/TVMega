package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.models.ContentType
import com.example.data.models.MediaCardItem
import com.example.data.models.toCardItem
import com.example.localization.LocalStrings
import com.example.localization.stringsFor
import com.example.ui.components.NoInternetScreen
import com.example.ui.components.TVMegaLogoMark
import com.example.ui.components.UpdateAvailableDialog
import com.example.ui.components.tvFocusBorder
import com.example.ui.navigation.TVMegaRoutes
import com.example.ui.navigation.isAndroidTvDevice
import com.example.ui.player.LivePlayerScreen
import com.example.ui.player.VideoPlayerScreen
import com.example.ui.screens.DetailsScreen
import com.example.ui.screens.EnterNameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveTvScreen
import com.example.ui.screens.MoviesScreen
import com.example.ui.screens.MusicFavoritesScreen
import com.example.ui.screens.MusicHomeScreen
import com.example.ui.screens.MusicPlayerScreen
import com.example.ui.screens.MusicPlaylistsScreen
import com.example.ui.screens.OnboardingPart1Screen
import com.example.ui.screens.OnboardingPart2Screen
import com.example.ui.screens.OnboardingPart3Screen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SeriesScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WatchHistoryScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TVMegaAmber
import com.example.ui.theme.TVMegaCrimson
import com.example.ui.theme.TVMegaTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.viewmodels.TVMegaViewModel

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
fun TVMegaApp(viewModel: TVMegaViewModel) {
    val context = LocalContext.current
    val isTv = remember(context) { isAndroidTvDevice(context) }

    val prefs by viewModel.prefsState.collectAsStateWithLifecycle()
    val prefsLoaded by viewModel.prefsLoaded.collectAsStateWithLifecycle()
    val catalog by viewModel.catalog.collectAsStateWithLifecycle()
    val isLoading by viewModel.isCatalogLoading.collectAsStateWithLifecycle()
    val catalogError by viewModel.catalogError.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val showOfflineScreen by viewModel.showOfflineScreen.collectAsStateWithLifecycle()
    val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle()
    val watchHistory by viewModel.watchHistory.collectAsStateWithLifecycle()
    val continueWatching by viewModel.continueWatching.collectAsStateWithLifecycle()
    val favoriteMusic by viewModel.favoriteMusic.collectAsStateWithLifecycle()
    val selectedLiveChannel by viewModel.selectedLiveChannel.collectAsStateWithLifecycle()
    val activeVideoRequest by viewModel.activeVideoRequest.collectAsStateWithLifecycle()
    val musicPlayerState by viewModel.musicPlayerState.collectAsStateWithLifecycle()

    val languageCode = prefs.languageCode
    val localizedStrings = remember(languageCode) { stringsFor(languageCode) }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val favoriteIds = remember(favoriteMusic) { favoriteMusic.map { it.trackId }.toSet() }
    val watchlistKeySet = remember(watchlist) {
        watchlist.map { "${it.contentType.wireValue}:${it.id}" }.toSet()
    }

    val topLevelRoutes = setOf(
        TVMegaRoutes.HOME,
        TVMegaRoutes.SEARCH,
        TVMegaRoutes.LIVE_TV,
        TVMegaRoutes.SERIES,
        TVMegaRoutes.MOVIES,
        TVMegaRoutes.MUSIC_HOME,
        TVMegaRoutes.WATCHLIST,
        TVMegaRoutes.PROFILE,
    )
    val showAppChrome = currentRoute in topLevelRoutes

    val phoneTabletDestinations = remember(localizedStrings) {
        listOf(
            NavDestination(TVMegaRoutes.HOME, localizedStrings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            NavDestination(TVMegaRoutes.SEARCH, localizedStrings.navSearch, Icons.Filled.Search, Icons.Outlined.Search, "nav_search"),
            NavDestination(TVMegaRoutes.LIVE_TV, localizedStrings.navLiveTv, Icons.Filled.LiveTv, Icons.Outlined.LiveTv, "nav_live"),
            NavDestination(TVMegaRoutes.SERIES, localizedStrings.navSeries, Icons.Filled.Tv, Icons.Outlined.Tv, "nav_series"),
            NavDestination(TVMegaRoutes.MOVIES, localizedStrings.navMovies, Icons.Filled.Movie, Icons.Outlined.Movie, "nav_movies"),
            NavDestination(TVMegaRoutes.MUSIC_HOME, localizedStrings.navMusic, Icons.Filled.MusicNote, Icons.Outlined.MusicNote, "nav_music"),
            NavDestination(TVMegaRoutes.PROFILE, localizedStrings.navProfile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
        )
    }
    val tvDestinations = remember(localizedStrings) {
        listOf(
            NavDestination(TVMegaRoutes.HOME, localizedStrings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "tv_nav_home"),
            NavDestination(TVMegaRoutes.SEARCH, localizedStrings.navSearch, Icons.Filled.Search, Icons.Outlined.Search, "tv_nav_search"),
            NavDestination(TVMegaRoutes.LIVE_TV, localizedStrings.navLiveTv, Icons.Filled.LiveTv, Icons.Outlined.LiveTv, "tv_nav_live"),
            NavDestination(TVMegaRoutes.SERIES, localizedStrings.navSeries, Icons.Filled.Tv, Icons.Outlined.Tv, "tv_nav_series"),
            NavDestination(TVMegaRoutes.MOVIES, localizedStrings.navMovies, Icons.Filled.Movie, Icons.Outlined.Movie, "tv_nav_movies"),
            NavDestination(TVMegaRoutes.MUSIC_HOME, localizedStrings.navMusic, Icons.Filled.MusicNote, Icons.Outlined.MusicNote, "tv_nav_music"),
            NavDestination(TVMegaRoutes.WATCHLIST, localizedStrings.navWatchlist, Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "tv_nav_watchlist"),
            NavDestination(TVMegaRoutes.PROFILE, localizedStrings.navProfile, Icons.Filled.Person, Icons.Outlined.Person, "tv_nav_profile"),
        )
    }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(TVMegaRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openMediaItem(item: MediaCardItem) {
        when (item.contentType) {
            ContentType.LIVE_CHANNEL -> {
                val ch = catalog.liveChannels.find { it.id == item.id }
                if (ch != null) {
                    viewModel.selectLiveChannel(ch)
                    navController.navigate(TVMegaRoutes.LIVE_PLAYER)
                }
            }
            ContentType.MUSIC -> navController.navigate(TVMegaRoutes.MUSIC_HOME)
            ContentType.MOVIE, ContentType.SERIES -> {
                navController.navigate(TVMegaRoutes.detailsRoute(item.contentType.wireValue, item.id))
            }
        }
    }

    TVMegaTheme(languageCode = languageCode, isTv = isTv) {
        CompositionLocalProvider(LocalStrings provides localizedStrings) {
            val content: @Composable () -> Unit = {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBg),
                ) {
                    val isTabletWidth = !isTv && maxWidth >= 600.dp

                    val navHostContent: @Composable (Modifier) -> Unit = { modifier ->
                        NavHost(
                            navController = navController,
                            startDestination = TVMegaRoutes.SPLASH,
                            modifier = modifier,
                        ) {
                            composable(TVMegaRoutes.SPLASH) {
                                SplashScreen(
                                    prefsLoaded = prefsLoaded,
                                    onboardingCompleted = prefs.onboardingCompleted,
                                    profileCreated = prefs.profileCreated,
                                    onNavigateNext = { toOnboarding, toEnterName ->
                                        val dest = when {
                                            toOnboarding -> TVMegaRoutes.ONBOARDING_1
                                            toEnterName -> TVMegaRoutes.ENTER_NAME
                                            else -> TVMegaRoutes.HOME
                                        }
                                        navController.navigate(dest) {
                                            popUpTo(TVMegaRoutes.SPLASH) { inclusive = true }
                                        }
                                    },
                                )
                            }
                            composable(TVMegaRoutes.ONBOARDING_1) {
                                OnboardingPart1Screen(
                                    onContinue = { navController.navigate(TVMegaRoutes.ONBOARDING_2) },
                                    onSkip = {
                                        viewModel.completeOnboarding()
                                        navController.navigate(TVMegaRoutes.ENTER_NAME) {
                                            popUpTo(TVMegaRoutes.ONBOARDING_1) { inclusive = true }
                                        }
                                    },
                                )
                            }
                            composable(TVMegaRoutes.ONBOARDING_2) {
                                OnboardingPart2Screen(
                                    onContinue = { navController.navigate(TVMegaRoutes.ONBOARDING_3) },
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable(TVMegaRoutes.ONBOARDING_3) {
                                OnboardingPart3Screen(
                                    onGetStarted = {
                                        viewModel.completeOnboarding()
                                        navController.navigate(TVMegaRoutes.ENTER_NAME) {
                                            popUpTo(TVMegaRoutes.ONBOARDING_1) { inclusive = true }
                                        }
                                    },
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable(TVMegaRoutes.ENTER_NAME) {
                                EnterNameScreen(
                                    initialName = prefs.profile?.name.orEmpty(),
                                    initialUsername = prefs.profile?.username.orEmpty(),
                                    initialAvatarIndex = prefs.profile?.avatarIndex ?: 0,
                                    onContinue = { name, username, avatar ->
                                        viewModel.saveProfile(name, username, avatar) {
                                            navController.navigate(TVMegaRoutes.HOME) {
                                                popUpTo(TVMegaRoutes.ENTER_NAME) { inclusive = true }
                                            }
                                        }
                                    },
                                )
                            }
                            composable(TVMegaRoutes.HOME) {
                                if (showOfflineScreen) {
                                    NoInternetScreen(
                                        isOnline = isOnline,
                                        onRetry = { viewModel.dismissOfflineScreenIfConnected() },
                                    )
                                } else {
                                    HomeScreen(
                                        catalog = catalog,
                                        isLoading = isLoading,
                                        errorMessage = catalogError,
                                        profile = prefs.profile,
                                        languageCode = languageCode,
                                        watchlist = watchlist,
                                        continueWatching = continueWatching,
                                        onItemClick = ::openMediaItem,
                                        onHeroPlayClick = { item ->
                                            if (item.contentType == ContentType.MOVIE) {
                                                val m = catalog.movies.find { it.id == item.id }
                                                if (m != null && !m.videoUrl.isNullOrBlank()) {
                                                    viewModel.prepareMoviePlayback(m, false)
                                                    navController.navigate(TVMegaRoutes.VIDEO_PLAYER)
                                                } else {
                                                    openMediaItem(item)
                                                }
                                            } else {
                                                openMediaItem(item)
                                            }
                                        },
                                        onToggleWatchlist = { item, saved ->
                                            viewModel.toggleWatchlist(item, saved)
                                        },
                                        onSearchClick = { navigateTab(TVMegaRoutes.SEARCH) },
                                        onProfileClick = { navigateTab(TVMegaRoutes.PROFILE) },
                                        onRefresh = { viewModel.refreshCatalog(true) },
                                        onDiscoverMovies = { navigateTab(TVMegaRoutes.MOVIES) },
                                        onDiscoverSeries = { navigateTab(TVMegaRoutes.SERIES) },
                                    )
                                }
                            }
                            composable(TVMegaRoutes.SEARCH) {
                                SearchScreen(
                                    query = searchQuery,
                                    results = searchResults,
                                    languageCode = languageCode,
                                    onQueryChange = viewModel::updateSearchQuery,
                                    onSearchSubmit = viewModel::performSearch,
                                    onItemClick = ::openMediaItem,
                                    onLiveChannelClick = { ch ->
                                        viewModel.selectLiveChannel(ch)
                                        navController.navigate(TVMegaRoutes.LIVE_PLAYER)
                                    },
                                    onTrackClick = { tr ->
                                        val all = searchResults.tracks.ifEmpty { listOf(tr) }
                                        val idx = all.indexOfFirst { it.id == tr.id }.coerceAtLeast(0)
                                        viewModel.startMusicQueue(all, idx)
                                        navController.navigate(TVMegaRoutes.MUSIC_PLAYER)
                                    },
                                )
                            }
                            composable(TVMegaRoutes.LIVE_TV) {
                                if (showOfflineScreen) {
                                    NoInternetScreen(isOnline = isOnline, onRetry = { viewModel.dismissOfflineScreenIfConnected() })
                                } else {
                                    LiveTvScreen(
                                        channels = catalog.liveChannels,
                                        genres = catalog.genres,
                                        languageCode = languageCode,
                                        onChannelClick = { ch ->
                                            viewModel.selectLiveChannel(ch)
                                            navController.navigate(TVMegaRoutes.LIVE_PLAYER)
                                        },
                                    )
                                }
                            }
                            composable(TVMegaRoutes.LIVE_PLAYER) {
                                LivePlayerScreen(
                                    channel = selectedLiveChannel,
                                    languageCode = languageCode,
                                    onBack = { navController.popBackStack() },
                                )
                            }
                            composable(TVMegaRoutes.SERIES) {
                                if (showOfflineScreen) {
                                    NoInternetScreen(isOnline = isOnline, onRetry = { viewModel.dismissOfflineScreenIfConnected() })
                                } else {
                                    SeriesScreen(
                                        series = catalog.series,
                                        genres = catalog.genres,
                                        languageCode = languageCode,
                                        onItemClick = ::openMediaItem,
                                    )
                                }
                            }
                            composable(TVMegaRoutes.MOVIES) {
                                if (showOfflineScreen) {
                                    NoInternetScreen(isOnline = isOnline, onRetry = { viewModel.dismissOfflineScreenIfConnected() })
                                } else {
                                    MoviesScreen(
                                        movies = catalog.movies,
                                        genres = catalog.genres,
                                        languageCode = languageCode,
                                        onItemClick = ::openMediaItem,
                                    )
                                }
                            }
                            composable(
                                route = TVMegaRoutes.DETAILS,
                                arguments = listOf(
                                    navArgument("contentType") { type = NavType.StringType },
                                    navArgument("contentId") { type = NavType.StringType },
                                ),
                            ) { entry ->
                                val typeArg = ContentType.fromWire(entry.arguments?.getString("contentType"))
                                val idArg = entry.arguments?.getString("contentId").orEmpty()
                                val movie = if (typeArg == ContentType.MOVIE) catalog.movies.find { it.id == idArg } else null
                                val series = if (typeArg == ContentType.SERIES) catalog.series.find { it.id == idArg } else null
                                val similar = remember(catalog, typeArg, idArg) {
                                    if (typeArg == ContentType.MOVIE) {
                                        catalog.movies.filter { it.id != idArg }.take(10).map { it.toCardItem() }
                                    } else {
                                        catalog.series.filter { it.id != idArg }.take(10).map { it.toCardItem() }
                                    }
                                }
                                val isSaved = "${typeArg.wireValue}:$idArg" in watchlistKeySet

                                DetailsScreen(
                                    contentType = typeArg,
                                    movie = movie,
                                    series = series,
                                    allGenres = catalog.genres,
                                    similarItems = similar,
                                    isInWatchlist = isSaved,
                                    languageCode = languageCode,
                                    loadSeasonsAndEpisodes = viewModel::loadSeasonsAndEpisodes,
                                    onBack = { navController.popBackStack() },
                                    onPlayMovie = { m, isTrailer ->
                                        viewModel.prepareMoviePlayback(m, isTrailer)
                                        navController.navigate(TVMegaRoutes.VIDEO_PLAYER)
                                    },
                                    onPlayEpisode = { s, eps, idx, seasonNum ->
                                        viewModel.prepareEpisodePlayback(s, eps, idx, seasonNum)
                                        navController.navigate(TVMegaRoutes.VIDEO_PLAYER)
                                    },
                                    onToggleWatchlist = { item, saved ->
                                        viewModel.toggleWatchlist(item, saved)
                                    },
                                    onSimilarClick = ::openMediaItem,
                                )
                            }
                            composable(TVMegaRoutes.VIDEO_PLAYER) {
                                VideoPlayerScreen(
                                    request = activeVideoRequest,
                                    languageCode = languageCode,
                                    isOnline = isOnline,
                                    onBack = { navController.popBackStack() },
                                    onRecordProgress = viewModel::recordPlaybackProgress,
                                    onSelectEpisodeIndex = viewModel::playEpisodeAtIndex,
                                )
                            }
                            composable(TVMegaRoutes.WATCHLIST) {
                                WatchlistScreen(
                                    items = watchlist,
                                    languageCode = languageCode,
                                    showBack = !isTv,
                                    onBack = { navController.popBackStack() },
                                    onItemClick = ::openMediaItem,
                                    onRemove = viewModel::removeFromWatchlist,
                                    onDiscoverMovies = { navigateTab(TVMegaRoutes.MOVIES) },
                                    onDiscoverSeries = { navigateTab(TVMegaRoutes.SERIES) },
                                )
                            }
                            composable(TVMegaRoutes.WATCH_HISTORY) {
                                WatchHistoryScreen(
                                    items = watchHistory,
                                    languageCode = languageCode,
                                    onBack = { navController.popBackStack() },
                                    onItemClick = ::openMediaItem,
                                    onRemove = viewModel::removeFromHistory,
                                    onClearAll = viewModel::clearHistory,
                                    onDiscoverMovies = { navigateTab(TVMegaRoutes.MOVIES) },
                                    onDiscoverSeries = { navigateTab(TVMegaRoutes.SERIES) },
                                )
                            }
                            composable(TVMegaRoutes.PROFILE) {
                                ProfileScreen(
                                    profile = prefs.profile,
                                    languageCode = languageCode,
                                    watchlist = watchlist,
                                    watchHistory = watchHistory,
                                    continueWatching = continueWatching,
                                    onUpdateProfile = { n, u, a -> viewModel.saveProfile(n, u, a) },
                                    onLanguageChange = viewModel::setLanguage,
                                    onOpenWatchlist = { navController.navigate(TVMegaRoutes.WATCHLIST) },
                                    onOpenHistory = { navController.navigate(TVMegaRoutes.WATCH_HISTORY) },
                                    onItemClick = ::openMediaItem,
                                )
                            }
                            composable(TVMegaRoutes.MUSIC_HOME) {
                                if (showOfflineScreen) {
                                    NoInternetScreen(isOnline = isOnline, onRetry = { viewModel.dismissOfflineScreenIfConnected() })
                                } else {
                                    MusicHomeScreen(
                                        tracks = catalog.musicTracks,
                                        playlists = catalog.playlists,
                                        genres = catalog.genres,
                                        favoriteIds = favoriteIds,
                                        languageCode = languageCode,
                                        onPlayTrack = { queue, idx, shuffle ->
                                            viewModel.startMusicQueue(queue, idx, shuffle)
                                            navController.navigate(TVMegaRoutes.MUSIC_PLAYER)
                                        },
                                        onToggleFavorite = viewModel::toggleFavoriteMusic,
                                        onOpenPlaylists = { navController.navigate(TVMegaRoutes.MUSIC_PLAYLISTS) },
                                        onOpenFavorites = { navController.navigate(TVMegaRoutes.MUSIC_FAVORITES) },
                                    )
                                }
                            }
                            composable(TVMegaRoutes.MUSIC_PLAYLISTS) {
                                MusicPlaylistsScreen(
                                    playlists = catalog.playlists,
                                    allTracks = catalog.musicTracks,
                                    languageCode = languageCode,
                                    onBack = { navController.popBackStack() },
                                    onPlayPlaylist = { tracks, shuffle ->
                                        viewModel.startMusicQueue(tracks, 0, shuffle)
                                        navController.navigate(TVMegaRoutes.MUSIC_PLAYER)
                                    },
                                )
                            }
                            composable(TVMegaRoutes.MUSIC_FAVORITES) {
                                MusicFavoritesScreen(
                                    favorites = favoriteMusic,
                                    languageCode = languageCode,
                                    onBack = { navController.popBackStack() },
                                    onPlayTrack = { tracks, idx ->
                                        viewModel.startMusicQueue(tracks, idx)
                                        navController.navigate(TVMegaRoutes.MUSIC_PLAYER)
                                    },
                                    onRemoveFavorite = viewModel::toggleFavoriteMusic,
                                )
                            }
                            composable(TVMegaRoutes.MUSIC_PLAYER) {
                                MusicPlayerScreen(
                                    state = musicPlayerState,
                                    favoriteIds = favoriteIds,
                                    languageCode = languageCode,
                                    onBack = { navController.popBackStack() },
                                    onNext = viewModel::nextTrack,
                                    onPrevious = viewModel::previousTrack,
                                    onToggleShuffle = viewModel::toggleShuffle,
                                    onToggleRepeat = viewModel::toggleRepeat,
                                    onToggleFavorite = viewModel::toggleFavoriteMusic,
                                )
                            }
                        }
                    }

                    when {
                        // TV ONLY Navigation Drawer (never displayed on smartphones or tablets)
                        isTv && showAppChrome -> {
                            PermanentNavigationDrawer(
                                drawerContent = {
                                    TvDrawerContent(
                                        destinations = tvDestinations,
                                        currentRoute = currentRoute,
                                        onNavigate = ::navigateTab,
                                    )
                                },
                            ) {
                                navHostContent(Modifier.fillMaxSize())
                            }
                        }

                        // Tablet Adaptive Navigation Rail (no TV drawer!)
                        isTabletWidth && showAppChrome -> {
                            Row(modifier = Modifier.fillMaxSize()) {
                                NavigationRail(
                                    containerColor = ObsidianSurface,
                                    contentColor = TextPrimary,
                                    header = {
                                        Spacer(modifier = Modifier.statusBarsPadding().height(8.dp))
                                        TVMegaLogoMark(iconSize = 26.dp, showWordmark = false)
                                    },
                                    modifier = Modifier.fillMaxHeight(),
                                ) {
                                    Column(
                                        modifier = Modifier.verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        phoneTabletDestinations.forEach { dest ->
                                            val selected = currentRoute == dest.route
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { navigateTab(dest.route) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                        contentDescription = dest.label,
                                                    )
                                                },
                                                label = {
                                                    Text(dest.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                },
                                                colors = NavigationRailItemDefaults.colors(
                                                    selectedIconColor = TextPrimary,
                                                    selectedTextColor = TVMegaAmber,
                                                    indicatorColor = TVMegaCrimson.copy(alpha = 0.25f),
                                                    unselectedIconColor = TextSecondary,
                                                    unselectedTextColor = TextTertiary,
                                                ),
                                                modifier = Modifier.testTag(dest.testTag),
                                            )
                                        }
                                    }
                                }
                                navHostContent(Modifier.weight(1f).fillMaxHeight())
                            }
                        }

                        // Smartphone Bottom Navigation Bar (no TV drawer!)
                        else -> {
                            Scaffold(
                                containerColor = ObsidianBg,
                                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                                bottomBar = {
                                    if (showAppChrome) {
                                        SmartphoneBottomBar(
                                            destinations = phoneTabletDestinations,
                                            currentRoute = currentRoute,
                                            onNavigate = ::navigateTab,
                                        )
                                    }
                                },
                            ) { innerPadding ->
                                navHostContent(
                                    Modifier
                                        .fillMaxSize()
                                        .padding(bottom = innerPadding.calculateBottomPadding()),
                                )
                            }
                        }
                    }
                }
            }

            content()

            availableUpdate?.let { info ->
                UpdateAvailableDialog(
                    versionInfo = info,
                    languageCode = languageCode,
                    onDismiss = viewModel::dismissUpdateDialog,
                    onOpenUpdateUrl = { url ->
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                        viewModel.dismissUpdateDialog()
                    },
                )
            }
        }
    }
}

@Composable
private fun SmartphoneBottomBar(
    destinations: List<NavDestination>,
    currentRoute: String?,
    onNavigate: (String) -> Unit,
) {
    Surface(
        color = ObsidianSurface,
        tonalElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.75.dp)
                    .background(ObsidianBorder),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                destinations.forEach { dest ->
                    val selected = currentRoute == dest.route
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onNavigate(dest.route) }
                            .testTag(dest.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) TVMegaCrimson.copy(alpha = 0.22f) else Color.Transparent)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label,
                                tint = if (selected) TVMegaCrimson else TextTertiary,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) TextPrimary else TextTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TvDrawerContent(
    destinations: List<NavDestination>,
    currentRoute: String?,
    onNavigate: (String) -> Unit,
) {
    PermanentDrawerSheet(
        drawerContainerColor = ObsidianSurface,
        drawerContentColor = TextPrimary,
        modifier = Modifier.width(240.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TVMegaLogoMark(
                iconSize = 32.dp,
                showWordmark = true,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            destinations.forEach { dest ->
                val selected = currentRoute == dest.route
                Surface(
                    color = if (selected) TVMegaCrimson.copy(alpha = 0.22f) else Color.Transparent,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .tvFocusBorder(RoundedCornerShape(14.dp), focusedScale = 1.03f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onNavigate(dest.route) }
                        .testTag(dest.testTag),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = dest.label,
                            tint = if (selected) TVMegaAmber else TextSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) TextPrimary else TextSecondary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
