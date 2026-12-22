package com.example.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.models.LiveChannel
import com.example.data.models.MediaCardItem
import com.example.data.models.MusicTrack
import com.example.data.models.toCardItem
import com.example.localization.LocalStrings
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SectionRow
import com.example.ui.components.tvFocusBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TVMegaAmber
import com.example.ui.theme.TVMegaCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.viewmodels.SearchResults

@Composable
fun SearchScreen(
    query: String,
    results: SearchResults,
    languageCode: String,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onItemClick: (MediaCardItem) -> Unit,
    onLiveChannelClick: (LiveChannel) -> Unit,
    onTrackClick: (MusicTrack) -> Unit,
) {
    val strings = LocalStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val suggestions = remember(languageCode) {
        when (languageCode) {
            "fr" -> listOf("Action", "Ramadan", "Aïd", "Musique", "Direct", "Drame")
            "ar" -> listOf("رمضان", "العيد", "أكشن", "دراما", "مباشر", "موسيقى")
            else -> listOf("Action", "Ramadan", "Eid", "Drama", "Live", "Music")
        }
    }
    val filterTabs = listOf(
        strings.allCategories,
        strings.navMovies,
        strings.navSeries,
        strings.navLiveTv,
        strings.navMusic,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding(),
    ) {
        Text(
            text = strings.navSearch,
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(strings.searchPlaceholder, color = TextTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.testTag("search_clear_button"),
                        ) {
                            Icon(Icons.Default.Close, contentDescription = strings.clear, tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchSubmit(query) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TVMegaCrimson,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedContainerColor = ObsidianSurfaceVariant,
                    unfocusedContainerColor = ObsidianSurfaceVariant,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("search_input"),
            )
            Button(
                onClick = { onSearchSubmit(query) },
                colors = ButtonDefaults.buttonColors(containerColor = TVMegaCrimson),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(56.dp)
                    .tvFocusBorder(RoundedCornerShape(14.dp))
                    .testTag("search_submit_button"),
            ) {
                Text(strings.searchAction, maxLines = 1)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (query.isBlank()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = strings.searchSuggestions,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextSecondary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(suggestions) { term ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                onQueryChange(term)
                                onSearchSubmit(term)
                            },
                            label = { Text(term) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ObsidianSurfaceVariant,
                                labelColor = TextPrimary,
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .tvFocusBorder(RoundedCornerShape(10.dp)),
                        )
                    }
                }
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filterTabs.size) { index ->
                    FilterChip(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(filterTabs[index]) },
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
            Spacer(modifier = Modifier.height(10.dp))

            val showMovies = (selectedTab == 0 || selectedTab == 1) && results.movies.isNotEmpty()
            val showSeries = (selectedTab == 0 || selectedTab == 2) && results.series.isNotEmpty()
            val showLive = (selectedTab == 0 || selectedTab == 3) && results.channels.isNotEmpty()
            val showMusic = (selectedTab == 0 || selectedTab == 4) && results.tracks.isNotEmpty()
            val nothingVisible = !showMovies && !showSeries && !showLive && !showMusic

            if (nothingVisible) {
                EmptyStateView(
                    title = strings.searchEmptyTitle,
                    subtitle = strings.searchEmptyBody,
                    icon = Icons.Default.Search,
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    if (showMovies) {
                        item {
                            SectionRow(
                                title = strings.navMovies,
                                items = results.movies.map { it.toCardItem() },
                                languageCode = languageCode,
                                onItemClick = onItemClick,
                                accentColor = TVMegaCrimson,
                            )
                        }
                    }
                    if (showSeries) {
                        item {
                            SectionRow(
                                title = strings.navSeries,
                                items = results.series.map { it.toCardItem() },
                                languageCode = languageCode,
                                onItemClick = onItemClick,
                                accentColor = TVMegaAmber,
                            )
                        }
                    }
                    if (showLive) {
                        item {
                            Text(
                                text = strings.navLiveTv,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                        items(results.channels, key = { "ch_${it.id}" }) { ch ->
                            SearchResultRow(
                                title = ch.localizedTitle(languageCode),
                                subtitle = ch.category ?: strings.liveBadge,
                                imageUrl = ch.logoUrl ?: ch.posterUrl,
                                fallbackIcon = Icons.Default.LiveTv,
                                onClick = { onLiveChannelClick(ch) },
                            )
                        }
                    }
                    if (showMusic) {
                        item {
                            Text(
                                text = strings.navMusic,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                        items(results.tracks, key = { "tr_${it.id}" }) { tr ->
                            SearchResultRow(
                                title = tr.localizedTitle(languageCode),
                                subtitle = tr.artist.ifBlank { tr.album },
                                imageUrl = tr.coverUrl,
                                fallbackIcon = Icons.Default.MusicNote,
                                onClick = { onTrackClick(tr) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    title: String,
    subtitle: String,
    imageUrl: String?,
    fallbackIcon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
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
                    .size(54.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianBg),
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
                    Icon(fallbackIcon, contentDescription = null, tint = TVMegaAmber)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle.isNotBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
