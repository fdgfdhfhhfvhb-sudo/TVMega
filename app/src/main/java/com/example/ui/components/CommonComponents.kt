package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.data.models.AppVersionInfo
import com.example.data.models.ContentType
import com.example.data.models.MediaCardItem
import com.example.localization.LocalStrings
import com.example.ui.theme.AvatarPalette
import com.example.ui.theme.LocalIsTvDevice
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TVMegaAmber
import com.example.ui.theme.TVMegaCrimson
import com.example.ui.theme.TVMegaEmerald
import com.example.ui.theme.TVMegaLiveRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.TvFocusRing
import kotlinx.coroutines.delay

/**
 * Adds a crisp amber focus ring and gentle scale animation when focused via D-pad on Android TV
 * (or keyboard navigation on tablets). Safe and unobtrusive on touch smartphones.
 */
@Composable
fun Modifier.tvFocusBorder(
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(14.dp),
    focusedScale: Float = 1.05f,
): Modifier {
    val isTv = LocalIsTvDevice.current
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused && isTv) focusedScale else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 380f),
        label = "tv_scale",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) TvFocusRing else Color.Transparent,
        animationSpec = tween(150),
        label = "tv_border",
    )
    return this
        .scale(scale)
        .onFocusChanged { isFocused = it.isFocused }
        .border(
            width = if (isFocused) 2.5.dp else 0.dp,
            color = borderColor,
            shape = shape,
        )
}

@Composable
fun TVMegaLogoMark(
    modifier: Modifier = Modifier,
    iconSize: Dp = 32.dp,
    showWordmark: Boolean = true,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Canvas(modifier = Modifier.size(iconSize)) {
            val w = size.width
            val h = size.height
            val stroke = w * 0.14f
            val leftPath = Path().apply {
                moveTo(w * 0.14f, h * 0.82f)
                lineTo(w * 0.28f, h * 0.22f)
                lineTo(w * 0.56f, h * 0.74f)
            }
            val rightPath = Path().apply {
                moveTo(w * 0.44f, h * 0.74f)
                lineTo(w * 0.72f, h * 0.22f)
                lineTo(w * 0.86f, h * 0.82f)
            }
            drawPath(
                path = leftPath,
                brush = Brush.linearGradient(
                    colors = listOf(TVMegaCrimson, Color(0xFFFF3A44)),
                    start = Offset(0f, h),
                    end = Offset(w * 0.6f, 0f),
                ),
                style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            drawPath(
                path = rightPath,
                brush = Brush.linearGradient(
                    colors = listOf(TVMegaAmber, Color(0xFFFFC145)),
                    start = Offset(w * 0.4f, h),
                    end = Offset(w, 0f),
                ),
                style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
        if (showWordmark) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "TV",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = TVMegaCrimson,
                )
                Text(
                    text = "Mega",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                )
            }
        }
    }
}

private val AvatarIcons: List<ImageVector> = listOf(
    Icons.Default.Person,
    Icons.Default.Movie,
    Icons.Default.Tv,
    Icons.Default.MusicNote,
    Icons.Default.Star,
    Icons.Default.Face,
    Icons.Default.SentimentSatisfiedAlt,
    Icons.Default.VideogameAsset,
)

@Composable
fun UserAvatarBadge(
    avatarIndex: Int,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    avatarUrl: String? = null,
    selected: Boolean = false,
) {
    val safeIdx = (avatarIndex % AvatarPalette.size).coerceAtLeast(0)
    val accent = AvatarPalette[safeIdx]
    val icon = AvatarIcons[safeIdx % AvatarIcons.size]
    val borderColor = if (selected) TVMegaAmber else ObsidianBorder

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(accent, accent.copy(alpha = 0.55f)),
                ),
            )
            .border(if (selected) 2.5.dp else 1.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (!avatarUrl.isNullOrBlank() && avatarUrl.startsWith("http")) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(size * 0.54f),
            )
        }
    }
}

@Composable
fun ShimmerBox(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "shimmer")
    val x by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_x",
    )
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(
                    ObsidianSurfaceVariant,
                    ObsidianElevated,
                    ObsidianSurfaceVariant,
                ),
                start = Offset(x * 400f - 200f, 0f),
                end = Offset(x * 400f + 200f, 200f),
            ),
        ),
    )
}

@Composable
fun PosterCard(
    item: MediaCardItem,
    languageCode: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp = 136.dp,
    aspectRatio: Float = 0.68f,
    showProgress: Boolean = false,
) {
    val strings = LocalStrings.current
    val shape = RoundedCornerShape(14.dp)
    val isLive = item.contentType == ContentType.LIVE_CHANNEL

    Column(
        modifier = modifier
            .width(cardWidth)
            .tvFocusBorder(shape = shape)
            .clip(shape)
            .clickable(onClick = onClick)
            .focusable()
            .testTag("poster_card_${item.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatio)
                .clip(shape)
                .background(ObsidianSurfaceVariant)
                .border(0.75.dp, ObsidianBorder, shape),
        ) {
            if (!item.posterUrl.isNullOrBlank()) {
                AsyncImage(
                    model = item.posterUrl,
                    contentDescription = item.localizedTitle(languageCode),
                    contentScale = if (isLive) ContentScale.Fit else ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (isLive) 12.dp else 0.dp),
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianSurfaceHigh, ObsidianSurface),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = when (item.contentType) {
                            ContentType.LIVE_CHANNEL -> Icons.Default.LiveTv
                            ContentType.MUSIC -> Icons.Default.MusicNote
                            else -> Icons.Default.Movie
                        },
                        contentDescription = null,
                        tint = TextTertiary,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }

            // Top-start subtle gradient badge
            val badgeText = if (isLive) strings.liveBadge else item.badge
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    color = if (isLive) TVMegaLiveRed else Color(0xCC090B10),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            // Continue Watching progress bar
            if (showProgress && item.progressFraction > 0f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(Color(0x99000000)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(item.progressFraction)
                            .background(TVMegaCrimson),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = item.localizedTitle(languageCode),
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        item.subtitle?.takeIf { it.isNotBlank() }?.let { sub ->
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    accentColor: Color = TVMegaCrimson,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accentColor),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.height(48.dp),
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = TVMegaAmber,
                )
            }
        }
    }
}

@Composable
fun SectionRow(
    title: String,
    items: List<MediaCardItem>,
    languageCode: String,
    onItemClick: (MediaCardItem) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = TVMegaCrimson,
    cardWidth: Dp = 132.dp,
    aspectRatio: Float = 0.68f,
    showProgress: Boolean = false,
) {
    // Strictly hide empty content sections instead of showing fake data
    if (items.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(title = title, accentColor = accentColor)
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items, key = { "${it.contentType.wireValue}_${it.id}" }) { item ->
                PosterCard(
                    item = item,
                    languageCode = languageCode,
                    onClick = { onItemClick(item) },
                    cardWidth = cardWidth,
                    aspectRatio = aspectRatio,
                    showProgress = showProgress,
                )
            }
        }
    }
}

@Composable
fun HeroFeaturedSlider(
    items: List<MediaCardItem>,
    languageCode: String,
    watchlistIds: Set<String>,
    onPlayClick: (MediaCardItem) -> Unit,
    onToggleWatchlist: (MediaCardItem, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 430.dp,
) {
    if (items.isEmpty()) return
    val strings = LocalStrings.current
    val pagerState = rememberPagerState(pageCount = { items.size })

    LaunchedEffect(items.size) {
        if (items.size > 1) {
            while (true) {
                delay(6500)
                val next = (pagerState.currentPage + 1) % items.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val item = items[page]
            val key = "${item.contentType.wireValue}:${item.id}"
            val saved = watchlistIds.contains(key)
            Box(modifier = Modifier.fillMaxSize()) {
                val heroUrl = item.backdropUrl ?: item.posterUrl
                if (!heroUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = heroUrl,
                        contentDescription = item.localizedTitle(languageCode),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Image(
                        painter = painterResource(R.drawable.img_onboarding_cinema_1797894860481),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                // Cinematic top and bottom dark scrim gradients
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to ObsidianBg.copy(alpha = 0.65f),
                                0.35f to Color.Transparent,
                                0.72f to ObsidianBg.copy(alpha = 0.85f),
                                1.0f to ObsidianBg,
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 26.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = TVMegaCrimson,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = when (item.contentType) {
                                    ContentType.SERIES -> strings.navSeries.uppercase()
                                    ContentType.LIVE_CHANNEL -> strings.liveBadge
                                    else -> strings.navMovies.uppercase()
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        item.badge?.takeIf { it.isNotBlank() && it != "LIVE" }?.let { badge ->
                            Surface(
                                color = ObsidianElevated.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TVMegaAmber,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                        item.subtitle?.takeIf { it.isNotBlank() }?.let { sub ->
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.localizedTitle(languageCode),
                        style = MaterialTheme.typography.displayMedium,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = { onPlayClick(item) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TVMegaCrimson,
                                contentColor = TextPrimary,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .tvFocusBorder(RoundedCornerShape(12.dp))
                                .testTag("hero_play_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.play, style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { onToggleWatchlist(item, saved) },
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.2.dp,
                                if (saved) TVMegaAmber else ObsidianBorder,
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ObsidianSurface.copy(alpha = 0.72f),
                                contentColor = if (saved) TVMegaAmber else TextPrimary,
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .tvFocusBorder(RoundedCornerShape(12.dp))
                                .testTag("hero_watchlist_button"),
                        ) {
                            Icon(
                                imageVector = if (saved) Icons.Default.Check else Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (saved) strings.removeFromWatchlist else strings.addToWatchlist,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Pager indicator dots
        if (items.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                repeat(items.size) { index ->
                    val active = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .height(5.dp)
                            .width(if (active) 22.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (active) TVMegaCrimson else TextTertiary.copy(alpha = 0.6f)),
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Bookmark,
    onDiscoverMovies: (() -> Unit)? = null,
    onDiscoverSeries: (() -> Unit)? = null,
) {
    val strings = LocalStrings.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 260.dp)
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.img_empty_state_1797894862484),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Surface(
                color = ObsidianBg.copy(alpha = 0.72f),
                shape = CircleShape,
                modifier = Modifier.size(54.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = TVMegaAmber,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 380.dp),
        )
        if (onDiscoverMovies != null || onDiscoverSeries != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                onDiscoverMovies?.let {
                    Button(
                        onClick = it,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TVMegaCrimson,
                            contentColor = TextPrimary,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .tvFocusBorder(RoundedCornerShape(12.dp))
                            .testTag("discover_movies_button"),
                    ) {
                        Text(strings.discoverMovies, maxLines = 1)
                    }
                }
                onDiscoverSeries?.let {
                    OutlinedButton(
                        onClick = it,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier
                            .height(48.dp)
                            .tvFocusBorder(RoundedCornerShape(12.dp))
                            .testTag("discover_series_button"),
                    ) {
                        Text(strings.discoverSeries, color = TextPrimary, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun NoInternetScreen(
    isOnline: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 420.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                if (isOnline) TVMegaEmerald.copy(alpha = 0.25f) else TVMegaCrimson.copy(alpha = 0.25f),
                                ObsidianSurface,
                            ),
                        ),
                    )
                    .border(
                        1.5.dp,
                        if (isOnline) TVMegaEmerald.copy(alpha = 0.5f) else TVMegaCrimson.copy(alpha = 0.45f),
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isOnline) Icons.Default.Wifi else Icons.Default.CloudOff,
                    contentDescription = strings.offlineTitle,
                    tint = if (isOnline) TVMegaEmerald else TVMegaCrimson,
                    modifier = Modifier.size(64.dp),
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Surface(
                color = if (isOnline) TVMegaEmerald.copy(alpha = 0.16f) else ObsidianSurfaceHigh,
                shape = RoundedCornerShape(999.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isOnline) TVMegaEmerald.copy(alpha = 0.45f) else ObsidianBorder,
                ),
            ) {
                Text(
                    text = if (isOnline) strings.offlineStatusConnected else strings.offlineStatusDisconnected,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isOnline) TVMegaEmerald else TVMegaAmber,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = strings.offlineTitle,
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = strings.offlineBody,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TVMegaCrimson,
                    contentColor = TextPrimary,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(50.dp)
                    .widthIn(min = 180.dp)
                    .tvFocusBorder(RoundedCornerShape(14.dp))
                    .testTag("offline_retry_button"),
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.retry, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun UpdateAvailableDialog(
    versionInfo: AppVersionInfo,
    languageCode: String,
    onDismiss: () -> Unit,
    onOpenUpdateUrl: (String) -> Unit,
) {
    val strings = LocalStrings.current
    val validUrl = versionInfo.apkUrl?.takeIf {
        it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurfaceVariant,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        icon = {
            Icon(
                imageVector = Icons.Default.SystemUpdate,
                contentDescription = null,
                tint = TVMegaAmber,
            )
        },
        title = {
            Text(strings.updateAvailableTitle, style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${strings.updateCurrentVersion}: ${BuildConfig.VERSION_NAME}")
                Text(
                    "${strings.updateNewVersion}: ${versionInfo.versionName}",
                    color = TVMegaAmber,
                    fontWeight = FontWeight.SemiBold,
                )
                versionInfo.releaseDate?.let {
                    Text("${strings.updateReleaseDate}: ${it.take(10)}", color = TextTertiary)
                }
                val notes = versionInfo.localizedNotes(languageCode)
                if (notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(strings.updateWhatsNew, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text(notes, style = MaterialTheme.typography.bodyMedium)
                }
                if (validUrl == null) {
                    Text(strings.invalidUpdateUrl, color = TVMegaLiveRed)
                }
            }
        },
        confirmButton = {
            if (validUrl != null) {
                Button(
                    onClick = { onOpenUpdateUrl(validUrl) },
                    colors = ButtonDefaults.buttonColors(containerColor = TVMegaCrimson),
                ) {
                    Text(strings.updateNow)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.updateLater, color = TextSecondary)
            }
        },
    )
}
