package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.models.ContentType
import com.example.data.models.Episode
import com.example.data.models.Genre
import com.example.data.models.MediaCardItem
import com.example.data.models.Movie
import com.example.data.models.Season
import com.example.data.models.Series
import com.example.data.models.toCardItem
import com.example.localization.LocalStrings
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SectionRow
import com.example.ui.components.tvFocusBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TVMegaAmber
import com.example.ui.theme.TVMegaCrimson
import com.example.ui.theme.TVMegaGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

/**
 * Cinematic Details screen for Movies and Series.
 * IMPORTANT: Opening this screen NEVER inserts a Watch History entry — history is strictly
 * recorded only when ExoPlayer actually begins playback.
 */
@Composable
fun DetailsScreen(
    contentType: ContentType,
    movie: Movie?,
    series: Series?,
    allGenres: List<Genre>,
    similarItems: List<MediaCardItem>,
    isInWatchlist: Boolean,
    languageCode: String,
    loadSeasonsAndEpisodes: suspend (String) -> Pair<List<Season>, List<Episode>>,
    onBack: () -> Unit,
    onPlayMovie: (Movie, Boolean) -> Unit,
    onPlayEpisode: (Series, List<Episode>, Int, Int?) -> Unit,
    onToggleWatchlist: (MediaCardItem, Boolean) -> Unit,
    onSimilarClick: (MediaCardItem) -> Unit,
) {
    val strings = LocalStrings.current
    val context = LocalContext.current

    val cardItem = when (contentType) {
        ContentType.MOVIE -> movie?.toCardItem()
        ContentType.SERIES -> series?.toCardItem()
        else -> null
    }
    if (cardItem == null) {
        Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.statusBarsPadding().padding(12.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = TextPrimary)
            }
            EmptyStateView(
                title = strings.catalogEmptyTitle,
                subtitle = strings.catalogEmptyBody,
                icon = Icons.Default.Movie,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        return
    }

    var seasons by remember(series?.id) { mutableStateOf<List<Season>>(emptyList()) }
    var episodes by remember(series?.id) { mutableStateOf<List<Episode>>(emptyList()) }
    var loadingEpisodes by remember(series?.id) { mutableStateOf(contentType == ContentType.SERIES) }
    var selectedSeasonIndex by remember(series?.id) { mutableIntStateOf(0) }

    LaunchedEffect(series?.id) {
        if (series != null) {
            loadingEpisodes = true
            val (s, e) = loadSeasonsAndEpisodes(series.id)
            seasons = s
            episodes = e
            loadingEpisodes = false
        }
    }

    val title = when (contentType) {
        ContentType.MOVIE -> movie?.localizedTitle(languageCode).orEmpty()
        else -> series?.localizedTitle(languageCode).orEmpty()
    }
    val description = when (contentType) {
        ContentType.MOVIE -> movie?.localizedDescription(languageCode).orEmpty()
        else -> series?.localizedDescription(languageCode).orEmpty()
    }
    val backdropUrl = movie?.backdropUrl ?: series?.backdropUrl ?: cardItem.posterUrl
    val logoUrl = movie?.logoUrl ?: series?.logoUrl
    val releaseDate = movie?.releaseDate ?: series?.releaseDate
    val ageRating = movie?.ageRating ?: series?.ageRating
    val rating = movie?.rating ?: series?.rating
    val durationMin = movie?.durationMinutes
    val trailerUrl = movie?.trailerUrl ?: series?.trailerUrl
    val genreIds = movie?.genreIds ?: series?.genreIds ?: emptyList()
    val genreNames = remember(allGenres, genreIds, languageCode) {
        allGenres.filter { it.id in genreIds }.map { it.localizedName(languageCode) }
    }

    val seasonEpisodes = remember(seasons, episodes, selectedSeasonIndex) {
        val currentSeason = seasons.getOrNull(selectedSeasonIndex)
        if (currentSeason == null) episodes
        else episodes.filter { it.seasonId == currentSeason.id }.ifEmpty { episodes }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp),
        ) {
            item(key = "backdrop") {
                Box(modifier = Modifier.fillMaxWidth().height(340.dp)) {
                    if (!backdropUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = backdropUrl,
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize().background(ObsidianSurfaceVariant))
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to ObsidianBg.copy(alpha = 0.6f),
                                    0.5f to ObsidianBg.copy(alpha = 0.25f),
                                    1f to ObsidianBg,
                                ),
                            ),
                    )
                    // Back button
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.65f),
                        shape = CircleShape,
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(14.dp),
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .tvFocusBorder(CircleShape)
                                .testTag("details_back_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = TextPrimary)
                        }
                    }

                    // Poster + Title overlay at bottom
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        if (!cardItem.posterUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = cardItem.posterUrl,
                                contentDescription = title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(104.dp)
                                    .aspectRatio(0.68f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp)),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            if (!logoUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = logoUrl,
                                    contentDescription = title,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .padding(bottom = 6.dp),
                                )
                            }
                            Text(
                                text = title,
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                rating?.takeIf { it > 0 }?.let {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = TVMegaGold, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(String.format("%.1f", it), color = TVMegaGold, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                releaseDate?.take(4)?.let {
                                    Text(it, color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                                }
                                ageRating?.takeIf(String::isNotBlank)?.let {
                                    Surface(color = ObsidianSurfaceVariant, shape = RoundedCornerShape(4.dp)) {
                                        Text(it, color = TVMegaAmber, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                                durationMin?.takeIf { it > 0 }?.let {
                                    Text("$it ${strings.durationMin}", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            item(key = "actions") {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    // Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                if (movie != null) onPlayMovie(movie, false)
                                else if (series != null && seasonEpisodes.isNotEmpty()) {
                                    onPlayEpisode(
                                        series,
                                        seasonEpisodes,
                                        0,
                                        seasons.getOrNull(selectedSeasonIndex)?.seasonNumber,
                                    )
                                }
                            },
                            enabled = (movie?.videoUrl?.isNotBlank() == true) || seasonEpisodes.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = TVMegaCrimson),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .tvFocusBorder(RoundedCornerShape(12.dp))
                                .testTag("details_play_button"),
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.play, style = MaterialTheme.typography.labelLarge)
                        }
                        if (!trailerUrl.isNullOrBlank() && movie != null) {
                            OutlinedButton(
                                onClick = { onPlayMovie(movie, true) },
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
                                modifier = Modifier
                                    .height(50.dp)
                                    .tvFocusBorder(RoundedCornerShape(12.dp)),
                            ) {
                                Text(strings.trailer, color = TextPrimary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onToggleWatchlist(cardItem, isInWatchlist) },
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.2.dp,
                                if (isInWatchlist) TVMegaAmber else ObsidianBorder,
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ObsidianSurfaceVariant,
                                contentColor = if (isInWatchlist) TVMegaAmber else TextPrimary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .tvFocusBorder(RoundedCornerShape(12.dp))
                                .testTag("details_watchlist_button"),
                        ) {
                            Icon(
                                imageVector = if (isInWatchlist) Icons.Default.Check else Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isInWatchlist) strings.removeFromWatchlist else strings.addToWatchlist,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, title)
                                    putExtra(Intent.EXTRA_TEXT, "$title — TVMega\n$description")
                                }
                                context.startActivity(Intent.createChooser(sendIntent, strings.share))
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .tvFocusBorder(RoundedCornerShape(12.dp))
                                .testTag("details_share_button"),
                        ) {
                            Icon(Icons.Default.Share, contentDescription = strings.share, tint = TextPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.share, color = TextPrimary)
                        }
                    }

                    if (genreNames.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(genreNames) { gName ->
                                Surface(
                                    color = ObsidianSurfaceVariant,
                                    shape = RoundedCornerShape(999.dp),
                                    border = androidx.compose.foundation.BorderStroke(0.75.dp, ObsidianBorder),
                                ) {
                                    Text(
                                        text = gName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }

                    if (description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                        )
                    }
                }
            }

            // Seasons & Episodes section for Series
            if (contentType == ContentType.SERIES && series != null) {
                item(key = "seasons_header") {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(strings.episodes, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        if (seasons.size > 1) {
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(seasons) { idx, season ->
                                    FilterChip(
                                        selected = selectedSeasonIndex == idx,
                                        onClick = { selectedSeasonIndex = idx },
                                        label = { Text(season.localizedTitle(languageCode)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = TVMegaAmber,
                                            selectedLabelColor = ObsidianBg,
                                            containerColor = ObsidianSurfaceVariant,
                                            labelColor = TextSecondary,
                                        ),
                                        modifier = Modifier.height(48.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                if (loadingEpisodes) {
                    item(key = "ep_loading") {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = TVMegaCrimson)
                        }
                    }
                } else if (seasonEpisodes.isEmpty()) {
                    item(key = "ep_empty") {
                        Text(
                            text = strings.noEpisodesYet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextTertiary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    }
                } else {
                    itemsIndexed(seasonEpisodes, key = { _, ep -> ep.id }) { idx, ep ->
                        EpisodeRowItem(
                            episode = ep,
                            languageCode = languageCode,
                            fallbackBackdrop = backdropUrl,
                            onClick = {
                                onPlayEpisode(
                                    series,
                                    seasonEpisodes,
                                    idx,
                                    seasons.getOrNull(selectedSeasonIndex)?.seasonNumber,
                                )
                            },
                        )
                    }
                }
            }

            if (similarItems.isNotEmpty()) {
                item(key = "similar") {
                    Spacer(modifier = Modifier.height(18.dp))
                    SectionRow(
                        title = strings.similarContent,
                        items = similarItems,
                        languageCode = languageCode,
                        onItemClick = onSimilarClick,
                        accentColor = TVMegaAmber,
                    )
                }
            }
        }
    }
}

@Composable
private fun EpisodeRowItem(
    episode: Episode,
    languageCode: String,
    fallbackBackdrop: String?,
    onClick: () -> Unit,
) {
    val strings = LocalStrings.current
    Surface(
        color = ObsidianSurfaceVariant,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(0.75.dp, ObsidianBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .tvFocusBorder(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("episode_item_${episode.id}"),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianSurface),
                contentAlignment = Alignment.Center,
            ) {
                val thumb = episode.thumbnailUrl ?: fallbackBackdrop
                if (!thumb.isNullOrBlank()) {
                    AsyncImage(
                        model = thumb,
                        contentDescription = episode.localizedTitle(languageCode),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xAA090B10)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = strings.play, tint = TextPrimary)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${episode.episodeNumber}. ${episode.localizedTitle(languageCode)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                episode.durationMinutes?.takeIf { it > 0 }?.let {
                    Text("$it ${strings.durationMin}", style = MaterialTheme.typography.labelSmall, color = TVMegaAmber)
                }
                val desc = episode.localizedDescription(languageCode)
                if (desc.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
