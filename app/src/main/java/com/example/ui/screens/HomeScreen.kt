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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.models.MediaCardItem
import com.example.data.models.UserProfile
import com.example.data.models.toCardItem
import com.example.data.repositories.CatalogSnapshot
import com.example.localization.LocalStrings
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HeroFeaturedSlider
import com.example.ui.components.SectionRow
import com.example.ui.components.TVMegaLogoMark
import com.example.ui.components.UserAvatarBadge
import com.example.ui.components.tvFocusBorder
import com.example.ui.theme.LocalIsTvDevice
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TVMegaAmber
import com.example.ui.theme.TVMegaCrimson
import com.example.ui.theme.TVMegaGold
import com.example.ui.theme.TextPrimary

@Composable
fun HomeScreen(
    catalog: CatalogSnapshot,
    isLoading: Boolean,
    errorMessage: String?,
    profile: UserProfile?,
    languageCode: String,
    watchlist: List<MediaCardItem>,
    continueWatching: List<MediaCardItem>,
    onItemClick: (MediaCardItem) -> Unit,
    onHeroPlayClick: (MediaCardItem) -> Unit,
    onToggleWatchlist: (MediaCardItem, Boolean) -> Unit,
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    onRefresh: () -> Unit,
    onDiscoverMovies: () -> Unit,
    onDiscoverSeries: () -> Unit,
) {
    val strings = LocalStrings.current
    val isTv = LocalIsTvDevice.current

    val featuredMovies = remember(catalog.movies) { catalog.movies.filter { it.isFeatured }.map { it.toCardItem() } }
    val featuredSeries = remember(catalog.series) { catalog.series.filter { it.isFeatured }.map { it.toCardItem() } }
    val trendingSeries = remember(catalog.series) { catalog.series.filter { it.isTrending }.map { it.toCardItem() } }
    val trendingMovies = remember(catalog.movies) { catalog.movies.filter { it.isTrending }.map { it.toCardItem() } }
    val newSeries = remember(catalog.series) { catalog.series.filter { it.isNew }.map { it.toCardItem() } }
    val newMovies = remember(catalog.movies) { catalog.movies.filter { it.isNew }.map { it.toCardItem() } }
    val comingSoonSeries = remember(catalog.series) { catalog.series.filter { it.isComingSoon }.map { it.toCardItem() } }
    val comingSoonMovies = remember(catalog.movies) { catalog.movies.filter { it.isComingSoon }.map { it.toCardItem() } }
    val popularSeries = remember(catalog.series) { catalog.series.filter { it.isPopular }.map { it.toCardItem() } }
    val popularMovies = remember(catalog.movies) { catalog.movies.filter { it.isPopular }.map { it.toCardItem() } }
    val ramadanSeries = remember(catalog.series) { catalog.series.filter { it.isRamadan }.map { it.toCardItem() } }
    val eidMovies = remember(catalog.movies) { catalog.movies.filter { it.isEid }.map { it.toCardItem() } }
    val recommended = remember(catalog.movies, catalog.series) {
        (catalog.movies.sortedByDescending { it.rating ?: 0.0 }.take(6).map { it.toCardItem() } +
            catalog.series.sortedByDescending { it.rating ?: 0.0 }.take(6).map { it.toCardItem() })
    }
    val heroItems = remember(featuredMovies, featuredSeries, catalog.movies, catalog.series) {
        (featuredMovies + featuredSeries).ifEmpty {
            (catalog.movies.take(3).map { it.toCardItem() } + catalog.series.take(3).map { it.toCardItem() })
        }.take(6)
    }
    val watchlistKeys = remember(watchlist) {
        watchlist.map { "${it.contentType.wireValue}:${it.id}" }.toSet()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            if (heroItems.isNotEmpty()) {
                item(key = "hero") {
                    HeroFeaturedSlider(
                        items = heroItems,
                        languageCode = languageCode,
                        watchlistIds = watchlistKeys,
                        onPlayClick = onHeroPlayClick,
                        onToggleWatchlist = onToggleWatchlist,
                        height = if (isTv) 380.dp else 430.dp,
                    )
                }
            } else {
                item(key = "spacer_top") {
                    Spacer(modifier = Modifier.statusBarsPadding().height(64.dp))
                }
            }

            if (isLoading && catalog.isCompletelyEmpty) {
                item(key = "loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = TVMegaCrimson)
                    }
                }
            }

            // Continue Watching — strictly only shown when REAL playback progress exists
            if (continueWatching.isNotEmpty()) {
                item(key = "continue_watching") {
                    SectionRow(
                        title = strings.continueWatching,
                        items = continueWatching,
                        languageCode = languageCode,
                        onItemClick = onItemClick,
                        accentColor = TVMegaAmber,
                        cardWidth = 168.dp,
                        aspectRatio = 16f / 10f,
                        showProgress = true,
                    )
                }
            }

            // My Watchlist — strictly only shown when user saved real items
            if (watchlist.isNotEmpty()) {
                item(key = "my_watchlist") {
                    SectionRow(
                        title = strings.myWatchlist,
                        items = watchlist,
                        languageCode = languageCode,
                        onItemClick = onItemClick,
                        accentColor = TVMegaGold,
                    )
                }
            }

            if (featuredMovies.isNotEmpty()) {
                item(key = "featured_movies") {
                    SectionRow(strings.featuredMovies, featuredMovies, languageCode, onItemClick, accentColor = TVMegaCrimson)
                }
            }
            if (featuredSeries.isNotEmpty()) {
                item(key = "featured_series") {
                    SectionRow(strings.featuredSeries, featuredSeries, languageCode, onItemClick, accentColor = TVMegaAmber)
                }
            }
            if (trendingSeries.isNotEmpty()) {
                item(key = "trending_series") {
                    SectionRow(strings.trendingSeries, trendingSeries, languageCode, onItemClick, accentColor = TVMegaCrimson)
                }
            }
            if (trendingMovies.isNotEmpty()) {
                item(key = "trending_movies") {
                    SectionRow(strings.trendingMovies, trendingMovies, languageCode, onItemClick, accentColor = TVMegaAmber)
                }
            }
            if (ramadanSeries.isNotEmpty()) {
                item(key = "ramadan_series") {
                    SectionRow(strings.ramadanSeries, ramadanSeries, languageCode, onItemClick, accentColor = TVMegaGold)
                }
            }
            if (eidMovies.isNotEmpty()) {
                item(key = "eid_movies") {
                    SectionRow(strings.eidMovies, eidMovies, languageCode, onItemClick, accentColor = TVMegaGold)
                }
            }
            if (newSeries.isNotEmpty()) {
                item(key = "new_series") {
                    SectionRow(strings.newToYouSeries, newSeries, languageCode, onItemClick, accentColor = TVMegaCrimson)
                }
            }
            if (newMovies.isNotEmpty()) {
                item(key = "new_movies") {
                    SectionRow(strings.newToYouMovies, newMovies, languageCode, onItemClick, accentColor = TVMegaAmber)
                }
            }
            if (popularSeries.isNotEmpty()) {
                item(key = "popular_series") {
                    SectionRow(strings.popularSeries, popularSeries, languageCode, onItemClick, accentColor = TVMegaCrimson)
                }
            }
            if (popularMovies.isNotEmpty()) {
                item(key = "popular_movies") {
                    SectionRow(strings.popularMovies, popularMovies, languageCode, onItemClick, accentColor = TVMegaAmber)
                }
            }
            if (comingSoonSeries.isNotEmpty()) {
                item(key = "coming_series") {
                    SectionRow(strings.comingSoonSeries, comingSoonSeries, languageCode, onItemClick, accentColor = Color(0xFF38BDF8))
                }
            }
            if (comingSoonMovies.isNotEmpty()) {
                item(key = "coming_movies") {
                    SectionRow(strings.comingSoonMovies, comingSoonMovies, languageCode, onItemClick, accentColor = Color(0xFF38BDF8))
                }
            }
            if (recommended.isNotEmpty()) {
                item(key = "recommended") {
                    SectionRow(strings.recommendedForYou, recommended, languageCode, onItemClick, accentColor = TVMegaCrimson)
                }
            }

            if (!isLoading && catalog.isCompletelyEmpty) {
                item(key = "empty_catalog") {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        EmptyStateView(
                            title = strings.catalogEmptyTitle,
                            subtitle = errorMessage ?: strings.catalogEmptyBody,
                            icon = Icons.Default.CloudQueue,
                            onDiscoverMovies = onDiscoverMovies,
                            onDiscoverSeries = onDiscoverSeries,
                        )
                        Button(
                            onClick = onRefresh,
                            colors = ButtonDefaults.buttonColors(containerColor = TVMegaCrimson),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .tvFocusBorder(RoundedCornerShape(12.dp))
                                .testTag("home_retry_button"),
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.retry)
                        }
                    }
                }
            }
        }

        // Translucent overlaid top bar with TVMega logo, Search, and Profile Avatar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(ObsidianBg.copy(alpha = 0.88f), Color.Transparent),
                    ),
                )
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TVMegaLogoMark(iconSize = 26.dp, showWordmark = true)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = ObsidianBg.copy(alpha = 0.6f),
                    shape = CircleShape,
                ) {
                    IconButton(
                        onClick = onSearchClick,
                        modifier = Modifier
                            .tvFocusBorder(CircleShape)
                            .testTag("home_search_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = strings.navSearch,
                            tint = TextPrimary,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .tvFocusBorder(CircleShape)
                        .clickable(onClick = onProfileClick)
                        .testTag("home_profile_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    UserAvatarBadge(
                        avatarIndex = profile?.avatarIndex ?: 0,
                        size = 38.dp,
                        avatarUrl = profile?.avatarUrl,
                    )
                }
            }
        }
    }
}
