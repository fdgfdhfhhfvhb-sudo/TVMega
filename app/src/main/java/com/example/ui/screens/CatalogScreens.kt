package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.models.Genre
import com.example.data.models.LiveChannel
import com.example.data.models.MediaCardItem
import com.example.data.models.Movie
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
import com.example.ui.theme.TVMegaLiveRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun MoviesScreen(
    movies: List<Movie>,
    genres: List<Genre>,
    languageCode: String,
    onItemClick: (MediaCardItem) -> Unit,
) {
    val strings = LocalStrings.current
    var selectedGenreId by remember { mutableStateOf<String?>(null) }

    val availableGenres = remember(genres, movies) {
        val used = movies.flatMap { it.genreIds }.toSet()
        genres.filter { it.id in used }
    }
    val filtered = remember(movies, selectedGenreId) {
        if (selectedGenreId == null) movies else movies.filter { selectedGenreId in it.genreIds }
    }

    val featured = remember(filtered) { filtered.filter { it.isFeatured }.map { it.toCardItem() } }
    val trending = remember(filtered) { filtered.filter { it.isTrending }.map { it.toCardItem() } }
    val popular = remember(filtered) { filtered.filter { it.isPopular }.map { it.toCardItem() } }
    val newToYou = remember(filtered) { filtered.filter { it.isNew }.map { it.toCardItem() } }
    val comingSoon = remember(filtered) { filtered.filter { it.isComingSoon }.map { it.toCardItem() } }
    val eid = remember(filtered) { filtered.filter { it.isEid }.map { it.toCardItem() } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding(),
    ) {
        Text(
            text = strings.navMovies,
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        if (availableGenres.isNotEmpty()) {
            GenreChipBar(
                genres = availableGenres,
                selectedGenreId = selectedGenreId,
                languageCode = languageCode,
                onSelect = { selectedGenreId = it },
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
        if (filtered.isEmpty()) {
            EmptyStateView(
                title = strings.catalogEmptyTitle,
                subtitle = strings.catalogEmptyBody,
                icon = Icons.Default.Movie,
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 28.dp, top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                if (featured.isNotEmpty()) {
                    item { SectionRow(strings.featuredMovies, featured, languageCode, onItemClick, accentColor = TVMegaCrimson) }
                }
                if (trending.isNotEmpty()) {
                    item { SectionRow(strings.trendingMovies, trending, languageCode, onItemClick, accentColor = TVMegaAmber) }
                }
                if (popular.isNotEmpty()) {
                    item { SectionRow(strings.popularMovies, popular, languageCode, onItemClick, accentColor = TVMegaCrimson) }
                }
                if (eid.isNotEmpty()) {
                    item { SectionRow(strings.eidMovies, eid, languageCode, onItemClick, accentColor = TVMegaGold) }
                }
                if (newToYou.isNotEmpty()) {
                    item { SectionRow(strings.newToYouMovies, newToYou, languageCode, onItemClick, accentColor = TVMegaAmber) }
                }
                if (comingSoon.isNotEmpty()) {
                    item { SectionRow(strings.comingSoonMovies, comingSoon, languageCode, onItemClick) }
                }
                item {
                    SectionRow(
                        title = strings.allCategories,
                        items = filtered.map { it.toCardItem() },
                        languageCode = languageCode,
                        onItemClick = onItemClick,
                        accentColor = TVMegaCrimson,
                    )
                }
            }
        }
    }
}

@Composable
fun SeriesScreen(
    series: List<Series>,
    genres: List<Genre>,
    languageCode: String,
    onItemClick: (MediaCardItem) -> Unit,
) {
    val strings = LocalStrings.current
    var selectedGenreId by remember { mutableStateOf<String?>(null) }

    val availableGenres = remember(genres, series) {
        val used = series.flatMap { it.genreIds }.toSet()
        genres.filter { it.id in used }
    }
    val filtered = remember(series, selectedGenreId) {
        if (selectedGenreId == null) series else series.filter { selectedGenreId in it.genreIds }
    }

    val featured = remember(filtered) { filtered.filter { it.isFeatured }.map { it.toCardItem() } }
    val trending = remember(filtered) { filtered.filter { it.isTrending }.map { it.toCardItem() } }
    val popular = remember(filtered) { filtered.filter { it.isPopular }.map { it.toCardItem() } }
    val newToYou = remember(filtered) { filtered.filter { it.isNew }.map { it.toCardItem() } }
    val comingSoon = remember(filtered) { filtered.filter { it.isComingSoon }.map { it.toCardItem() } }
    val ramadan = remember(filtered) { filtered.filter { it.isRamadan }.map { it.toCardItem() } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding(),
    ) {
        Text(
            text = strings.navSeries,
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        if (availableGenres.isNotEmpty()) {
            GenreChipBar(
                genres = availableGenres,
                selectedGenreId = selectedGenreId,
                languageCode = languageCode,
                onSelect = { selectedGenreId = it },
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
        if (filtered.isEmpty()) {
            EmptyStateView(
                title = strings.catalogEmptyTitle,
                subtitle = strings.catalogEmptyBody,
                icon = Icons.Default.Tv,
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 28.dp, top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                if (featured.isNotEmpty()) {
                    item { SectionRow(strings.featuredSeries, featured, languageCode, onItemClick, accentColor = TVMegaAmber) }
                }
                if (trending.isNotEmpty()) {
                    item { SectionRow(strings.trendingSeries, trending, languageCode, onItemClick, accentColor = TVMegaCrimson) }
                }
                if (popular.isNotEmpty()) {
                    item { SectionRow(strings.popularSeries, popular, languageCode, onItemClick, accentColor = TVMegaAmber) }
                }
                if (ramadan.isNotEmpty()) {
                    item { SectionRow(strings.ramadanSeries, ramadan, languageCode, onItemClick, accentColor = TVMegaGold) }
                }
                if (newToYou.isNotEmpty()) {
                    item { SectionRow(strings.newToYouSeries, newToYou, languageCode, onItemClick, accentColor = TVMegaCrimson) }
                }
                if (comingSoon.isNotEmpty()) {
                    item { SectionRow(strings.comingSoonSeries, comingSoon, languageCode, onItemClick) }
                }
                item {
                    SectionRow(
                        title = strings.allCategories,
                        items = filtered.map { it.toCardItem() },
                        languageCode = languageCode,
                        onItemClick = onItemClick,
                        accentColor = TVMegaAmber,
                    )
                }
            }
        }
    }
}

@Composable
fun LiveTvScreen(
    channels: List<LiveChannel>,
    genres: List<Genre>,
    languageCode: String,
    onChannelClick: (LiveChannel) -> Unit,
) {
    val strings = LocalStrings.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val categories = remember(channels, genres, languageCode) {
        val catSet = channels.mapNotNull { it.category?.takeIf(String::isNotBlank) }.distinct()
        catSet.sorted()
    }
    val filtered = remember(channels, query, selectedCategory) {
        val q = query.trim().lowercase()
        channels.filter { ch ->
            val catOk = selectedCategory == null || ch.category.equals(selectedCategory, ignoreCase = true)
            val qOk = q.isEmpty() || listOf(
                ch.titleEn, ch.titleFr, ch.titleAr, ch.descriptionEn, ch.category.orEmpty(),
            ).any { it.lowercase().contains(q) }
            catOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = strings.navLiveTv,
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
            )
            Surface(color = TVMegaLiveRed, shape = RoundedCornerShape(6.dp)) {
                Text(
                    text = strings.liveBadge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }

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
                focusedBorderColor = TVMegaLiveRed,
                unfocusedBorderColor = ObsidianBorder,
                focusedContainerColor = ObsidianSurfaceVariant,
                unfocusedContainerColor = ObsidianSurfaceVariant,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("live_search_input"),
        )

        if (categories.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(strings.allCategories) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TVMegaLiveRed,
                            selectedLabelColor = TextPrimary,
                            containerColor = ObsidianSurfaceVariant,
                            labelColor = TextSecondary,
                        ),
                        modifier = Modifier.height(48.dp),
                    )
                }
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TVMegaLiveRed,
                            selectedLabelColor = TextPrimary,
                            containerColor = ObsidianSurfaceVariant,
                            labelColor = TextSecondary,
                        ),
                        modifier = Modifier.height(48.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        if (filtered.isEmpty()) {
            EmptyStateView(
                title = if (channels.isEmpty()) strings.catalogEmptyTitle else strings.searchEmptyTitle,
                subtitle = if (channels.isEmpty()) strings.catalogEmptyBody else strings.searchEmptyBody,
                icon = Icons.Default.LiveTv,
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 164.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filtered, key = { it.id }) { channel ->
                    LiveChannelCard(
                        channel = channel,
                        languageCode = languageCode,
                        onClick = { onChannelClick(channel) },
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveChannelCard(
    channel: LiveChannel,
    languageCode: String,
    onClick: () -> Unit,
) {
    val strings = LocalStrings.current
    val shape = RoundedCornerShape(14.dp)
    Surface(
        color = ObsidianSurfaceVariant,
        shape = shape,
        border = androidx.compose.foundation.BorderStroke(0.8.dp, ObsidianBorder),
        modifier = Modifier
            .fillMaxWidth()
            .tvFocusBorder(shape)
            .clip(shape)
            .clickable(onClick = onClick)
            .focusable()
            .testTag("live_channel_card_${channel.id}"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .background(ObsidianSurface),
                contentAlignment = Alignment.Center,
            ) {
                val img = channel.backdropUrl ?: channel.posterUrl ?: channel.logoUrl
                if (!img.isNullOrBlank()) {
                    AsyncImage(
                        model = img,
                        contentDescription = channel.localizedTitle(languageCode),
                        contentScale = if (channel.logoUrl == img) ContentScale.Fit else ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (channel.logoUrl == img) 14.dp else 0.dp),
                    )
                } else {
                    Icon(Icons.Default.LiveTv, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(36.dp))
                }
                Surface(
                    color = TVMegaLiveRed,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                ) {
                    Text(
                        text = strings.liveBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = channel.localizedTitle(languageCode),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    channel.category?.takeIf(String::isNotBlank)?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
                    }
                    channel.ageRating?.takeIf(String::isNotBlank)?.let {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = TVMegaAmber)
                    }
                }
                val desc = channel.localizedDescription(languageCode)
                if (desc.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(desc, style = MaterialTheme.typography.bodySmall, color = TextTertiary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun GenreChipBar(
    genres: List<Genre>,
    selectedGenreId: String?,
    languageCode: String,
    onSelect: (String?) -> Unit,
) {
    val strings = LocalStrings.current
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            FilterChip(
                selected = selectedGenreId == null,
                onClick = { onSelect(null) },
                label = { Text(strings.allCategories) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = TVMegaCrimson,
                    selectedLabelColor = TextPrimary,
                    containerColor = ObsidianSurfaceVariant,
                    labelColor = TextSecondary,
                ),
                modifier = Modifier.height(48.dp),
            )
        }
        items(genres, key = { it.id }) { genre ->
            FilterChip(
                selected = selectedGenreId == genre.id,
                onClick = { onSelect(if (selectedGenreId == genre.id) null else genre.id) },
                label = { Text(genre.localizedName(languageCode)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = TVMegaCrimson,
                    selectedLabelColor = TextPrimary,
                    containerColor = ObsidianSurfaceVariant,
                    labelColor = TextSecondary,
                ),
                modifier = Modifier.height(48.dp),
            )
        }
    }
}
