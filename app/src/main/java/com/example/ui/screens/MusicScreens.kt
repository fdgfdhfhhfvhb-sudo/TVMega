package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import coil.compose.AsyncImage
import com.example.data.database.FavoriteMusicEntity
import com.example.data.models.Genre
import com.example.data.models.MusicPlaylist
import com.example.data.models.MusicTrack
import com.example.localization.LocalStrings
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SectionHeader
import com.example.ui.components.tvFocusBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TVMegaAmber
import com.example.ui.theme.TVMegaCrimson
import com.example.ui.theme.TVMegaGold
import com.example.ui.theme.TVMegaLiveRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.viewmodels.MusicPlayerState
import kotlinx.coroutines.delay

@Composable
fun MusicHomeScreen(
    tracks: List<MusicTrack>,
    playlists: List<MusicPlaylist>,
    genres: List<Genre>,
    favoriteIds: Set<String>,
    languageCode: String,
    onPlayTrack: (List<MusicTrack>, Int, Boolean) -> Unit,
    onToggleFavorite: (MusicTrack) -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenFavorites: () -> Unit,
) {
    val strings = LocalStrings.current
    var query by remember { mutableStateOf("") }
    var selectedGenreId by remember { mutableStateOf<String?>(null) }

    val availableGenres = remember(genres, tracks) {
        val used = tracks.flatMap { it.genreIds }.toSet()
        genres.filter { it.id in used }
    }
    val filtered = remember(tracks, query, selectedGenreId) {
        val q = query.trim().lowercase()
        tracks.filter { tr ->
            val gOk = selectedGenreId == null || selectedGenreId in tr.genreIds
            val qOk = q.isEmpty() || listOf(
                tr.titleEn, tr.titleFr, tr.titleAr, tr.artist, tr.album,
            ).any { it.lowercase().contains(q) }
            gOk && qOk
        }
    }
    val featured = remember(filtered) { filtered.filter { it.isFeatured } }
    val popular = remember(filtered) { filtered.filter { it.isPopular } }
    val albums = remember(filtered) {
        filtered.filter { it.album.isNotBlank() }.groupBy { it.album }.entries.toList()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item(key = "header") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text(strings.navMusic, style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = ObsidianSurfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier
                            .weight(1f)
                            .tvFocusBorder(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenPlaylists)
                            .testTag("music_playlists_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Default.QueueMusic, contentDescription = null, tint = TVMegaAmber)
                            Text(strings.musicPlaylists, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        }
                    }
                    Surface(
                        color = ObsidianSurfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier
                            .weight(1f)
                            .tvFocusBorder(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenFavorites)
                            .testTag("music_favorites_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = null, tint = TVMegaCrimson)
                            Text(strings.favoriteMusic, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.searchPlaceholder, color = TextTertiary, maxLines = 1) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Close, contentDescription = strings.clear, tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TVMegaAmber,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianSurfaceVariant,
                        unfocusedContainerColor = ObsidianSurfaceVariant,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (availableGenres.isNotEmpty()) {
            item(key = "genres") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        FilterChip(
                            selected = selectedGenreId == null,
                            onClick = { selectedGenreId = null },
                            label = { Text(strings.allCategories) },
                            modifier = Modifier.height(48.dp),
                        )
                    }
                    items(availableGenres, key = { it.id }) { g ->
                        FilterChip(
                            selected = selectedGenreId == g.id,
                            onClick = { selectedGenreId = if (selectedGenreId == g.id) null else g.id },
                            label = { Text(g.localizedName(languageCode)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TVMegaAmber,
                                selectedLabelColor = ObsidianBg,
                            ),
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty() && playlists.isEmpty()) {
            item(key = "empty") {
                EmptyStateView(
                    title = strings.catalogEmptyTitle,
                    subtitle = strings.catalogEmptyBody,
                    icon = Icons.Default.MusicNote,
                )
            }
        }

        if (featured.isNotEmpty()) {
            item(key = "featured_music") {
                Column {
                    SectionHeader(strings.featuredMusic, accentColor = TVMegaCrimson)
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        itemsIndexed(featured, key = { _, t -> t.id }) { idx, track ->
                            AlbumSquareCard(
                                title = track.localizedTitle(languageCode),
                                subtitle = track.artist,
                                imageUrl = track.coverUrl,
                                onClick = { onPlayTrack(featured, idx, false) },
                            )
                        }
                    }
                }
            }
        }

        if (playlists.isNotEmpty()) {
            item(key = "playlists") {
                Column {
                    SectionHeader(
                        title = strings.musicPlaylists,
                        accentColor = TVMegaAmber,
                        actionLabel = strings.seeAll,
                        onActionClick = onOpenPlaylists,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(playlists, key = { it.id }) { pl ->
                            AlbumSquareCard(
                                title = pl.localizedTitle(languageCode),
                                subtitle = "${pl.trackIds.size} ${strings.tracksCount}",
                                imageUrl = pl.coverUrl,
                                onClick = onOpenPlaylists,
                            )
                        }
                    }
                }
            }
        }

        if (albums.isNotEmpty()) {
            item(key = "albums") {
                Column {
                    SectionHeader(strings.musicAlbums, accentColor = TVMegaGold)
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(albums, key = { it.key }) { (albumName, albumTracks) ->
                            AlbumSquareCard(
                                title = albumName,
                                subtitle = albumTracks.firstOrNull()?.artist.orEmpty(),
                                imageUrl = albumTracks.firstOrNull()?.coverUrl,
                                onClick = { onPlayTrack(albumTracks, 0, false) },
                            )
                        }
                    }
                }
            }
        }

        val listTracks = popular.ifEmpty { filtered }
        if (listTracks.isNotEmpty()) {
            item(key = "tracks_header") {
                SectionHeader(
                    title = if (popular.isNotEmpty()) strings.popularMusic else strings.allCategories,
                    accentColor = TVMegaCrimson,
                )
            }
            itemsIndexed(listTracks, key = { _, t -> "row_${t.id}" }) { idx, track ->
                TrackListRow(
                    track = track,
                    languageCode = languageCode,
                    isFavorite = track.id in favoriteIds,
                    onClick = { onPlayTrack(listTracks, idx, false) },
                    onToggleFavorite = { onToggleFavorite(track) },
                )
            }
        }
    }
}

@Composable
fun MusicPlaylistsScreen(
    playlists: List<MusicPlaylist>,
    allTracks: List<MusicTrack>,
    languageCode: String,
    onBack: () -> Unit,
    onPlayPlaylist: (List<MusicTrack>, Boolean) -> Unit,
) {
    val strings = LocalStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = TextPrimary)
            }
            Text(strings.musicPlaylists, style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
        }

        if (playlists.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyStateView(
                    title = strings.noPlaylistsTitle,
                    subtitle = strings.catalogEmptyBody,
                    icon = Icons.Default.QueueMusic,
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(playlists, key = { it.id }) { pl ->
                    val plTracks = remember(pl, allTracks) {
                        if (pl.trackIds.isEmpty()) allTracks
                        else allTracks.filter { it.id in pl.trackIds }
                    }
                    Surface(
                        color = ObsidianSurfaceVariant,
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(0.8.dp, ObsidianBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ObsidianSurface),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (!pl.coverUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = pl.coverUrl,
                                            contentDescription = pl.localizedTitle(languageCode),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        Icon(Icons.Default.LibraryMusic, contentDescription = null, tint = TVMegaAmber, modifier = Modifier.size(32.dp))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pl.localizedTitle(languageCode), style = MaterialTheme.typography.titleLarge, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    val desc = pl.localizedDescription(languageCode)
                                    if (desc.isNotBlank()) {
                                        Text(desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text("${plTracks.size} ${strings.tracksCount}", style = MaterialTheme.typography.labelSmall, color = TVMegaAmber)
                                }
                            }
                            if (plTracks.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { onPlayPlaylist(plTracks, false) },
                                        colors = ButtonDefaults.buttonColors(containerColor = TVMegaCrimson),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.playPlaylist, maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { onPlayPlaylist(plTracks, true) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
                                        modifier = Modifier.height(48.dp),
                                    ) {
                                        Icon(Icons.Default.Shuffle, contentDescription = null, tint = TVMegaAmber, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.shufflePlaylist, color = TextPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MusicFavoritesScreen(
    favorites: List<FavoriteMusicEntity>,
    languageCode: String,
    onBack: () -> Unit,
    onPlayTrack: (List<MusicTrack>, Int) -> Unit,
    onRemoveFavorite: (MusicTrack) -> Unit,
) {
    val strings = LocalStrings.current
    val tracks = remember(favorites) {
        favorites.map {
            MusicTrack(
                id = it.trackId,
                titleEn = it.titleEn,
                titleFr = it.titleFr,
                titleAr = it.titleAr,
                artist = it.artist,
                album = it.album,
                coverUrl = it.coverUrl,
                audioUrl = it.audioUrl,
                durationSeconds = it.durationSeconds,
                isFeatured = false,
                isPopular = false,
            )
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = TextPrimary)
            }
            Text(strings.favoriteMusic, style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
        }
        if (tracks.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyStateView(
                    title = strings.noFavoritesTitle,
                    subtitle = strings.noFavoritesBody,
                    icon = Icons.Default.FavoriteBorder,
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(tracks, key = { _, t -> t.id }) { idx, track ->
                    TrackListRow(
                        track = track,
                        languageCode = languageCode,
                        isFavorite = true,
                        onClick = { onPlayTrack(tracks, idx) },
                        onToggleFavorite = { onRemoveFavorite(track) },
                    )
                }
            }
        }
    }
}

@Composable
fun MusicPlayerScreen(
    state: MusicPlayerState,
    favoriteIds: Set<String>,
    languageCode: String,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleFavorite: (MusicTrack) -> Unit,
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val track = state.currentTrack

    if (track == null) {
        Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
            IconButton(onClick = onBack, modifier = Modifier.statusBarsPadding().padding(12.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = TextPrimary)
            }
            EmptyStateView(
                title = strings.noFavoritesTitle,
                subtitle = strings.streamUnavailable,
                icon = Icons.Default.MusicNote,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        return
    }

    val exoPlayer = remember(context) { ExoPlayer.Builder(context).build() }
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var currentPos by remember { mutableLongStateOf(0L) }
    var totalDuration by remember { mutableLongStateOf(0L) }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    totalDuration = exoPlayer.duration.coerceAtLeast(0L)
                    errorText = null
                }
                if (playbackState == Player.STATE_ENDED) {
                    if (state.repeatEnabled) {
                        exoPlayer.seekTo(0L)
                        exoPlayer.play()
                    } else {
                        onNext()
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                errorText = strings.streamError
                isBuffering = false
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(track.id, track.audioUrl) {
        errorText = null
        currentPos = 0L
        val url = track.audioUrl
        if (url.isNullOrBlank()) {
            errorText = strings.streamUnavailable
            isBuffering = false
        } else {
            isBuffering = true
            exoPlayer.setMediaItem(MediaItem.fromUri(url))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            currentPos = exoPlayer.currentPosition.coerceAtLeast(0L)
            totalDuration = exoPlayer.duration.coerceAtLeast(totalDuration)
            delay(500)
        }
    }

    val isFav = track.id in favoriteIds

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(TVMegaCrimson.copy(alpha = 0.25f), ObsidianBg, ObsidianBg),
                ),
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.tvFocusBorder(CircleShape)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = TextPrimary)
                }
                Text(strings.nowPlaying, style = MaterialTheme.typography.titleMedium, color = TextSecondary)
                IconButton(onClick = { onToggleFavorite(track) }, modifier = Modifier.tvFocusBorder(CircleShape)) {
                    Icon(
                        imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = strings.favoriteMusic,
                        tint = if (isFav) TVMegaCrimson else TextPrimary,
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .size(280.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(ObsidianSurfaceVariant)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (!track.coverUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = track.coverUrl,
                        contentDescription = track.localizedTitle(languageCode),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = TVMegaAmber, modifier = Modifier.size(96.dp))
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = track.localizedTitle(languageCode),
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = listOfNotNull(
                    track.artist.takeIf(String::isNotBlank),
                    track.album.takeIf(String::isNotBlank),
                ).joinToString(" • "),
                style = MaterialTheme.typography.bodyLarge,
                color = TVMegaAmber,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            errorText?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, color = TVMegaLiveRed, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            }

            Spacer(modifier = Modifier.height(26.dp))
            Slider(
                value = if (totalDuration > 0L) (currentPos.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f) else 0f,
                onValueChange = { frac ->
                    if (totalDuration > 0L) {
                        val pos = (frac * totalDuration).toLong()
                        currentPos = pos
                        exoPlayer.seekTo(pos)
                    }
                },
                colors = SliderDefaults.colors(
                    thumbColor = TVMegaCrimson,
                    activeTrackColor = TVMegaCrimson,
                    inactiveTrackColor = ObsidianSurfaceVariant,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(formatDurationMs(currentPos), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(
                    formatDurationMs(totalDuration.takeIf { it > 0L } ?: ((track.durationSeconds ?: 0) * 1000L)),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onToggleShuffle, modifier = Modifier.tvFocusBorder(CircleShape)) {
                    Icon(
                        Icons.Default.Shuffle,
                        contentDescription = strings.shuffle,
                        tint = if (state.shuffleEnabled) TVMegaAmber else TextSecondary,
                    )
                }
                IconButton(onClick = onPrevious, modifier = Modifier.tvFocusBorder(CircleShape)) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = strings.previousEpisode, tint = TextPrimary, modifier = Modifier.size(34.dp))
                }
                Surface(
                    color = TVMegaCrimson,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(72.dp)
                        .tvFocusBorder(CircleShape)
                        .clickable {
                            if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                        }
                        .testTag("music_play_pause_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isBuffering) {
                            CircularProgressIndicator(color = TextPrimary, strokeWidth = 3.dp, modifier = Modifier.size(30.dp))
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) strings.pause else strings.play,
                                tint = TextPrimary,
                                modifier = Modifier.size(38.dp),
                            )
                        }
                    }
                }
                IconButton(onClick = onNext, modifier = Modifier.tvFocusBorder(CircleShape)) {
                    Icon(Icons.Default.SkipNext, contentDescription = strings.nextEpisode, tint = TextPrimary, modifier = Modifier.size(34.dp))
                }
                IconButton(onClick = onToggleRepeat, modifier = Modifier.tvFocusBorder(CircleShape)) {
                    Icon(
                        Icons.Default.Repeat,
                        contentDescription = strings.repeat,
                        tint = if (state.repeatEnabled) TVMegaAmber else TextSecondary,
                    )
                }
            }
            Spacer(modifier = Modifier.weight(0.8f))
        }
    }
}

@Composable
private fun AlbumSquareCard(
    title: String,
    subtitle: String,
    imageUrl: String?,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(142.dp)
            .tvFocusBorder(RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(ObsidianSurfaceVariant)
                .border(0.75.dp, ObsidianBorder, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (!imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(Icons.Default.MusicNote, contentDescription = null, tint = TVMegaAmber, modifier = Modifier.size(40.dp))
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (subtitle.isNotBlank()) {
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun TrackListRow(
    track: MusicTrack,
    languageCode: String,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val strings = LocalStrings.current
    Surface(
        color = ObsidianSurfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .tvFocusBorder(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianSurface),
                contentAlignment = Alignment.Center,
            ) {
                if (!track.coverUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = track.coverUrl,
                        contentDescription = track.localizedTitle(languageCode),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = TVMegaAmber)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(track.localizedTitle(languageCode), style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    listOfNotNull(track.artist.takeIf(String::isNotBlank), track.album.takeIf(String::isNotBlank)).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = strings.favoriteMusic,
                    tint = if (isFavorite) TVMegaCrimson else TextSecondary,
                )
            }
        }
    }
}
