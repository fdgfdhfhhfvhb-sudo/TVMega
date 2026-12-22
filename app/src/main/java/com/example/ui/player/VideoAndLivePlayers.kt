package com.example.ui.player

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.models.LiveChannel
import com.example.data.models.MediaCardItem
import com.example.localization.LocalStrings
import com.example.ui.components.EmptyStateView
import com.example.ui.components.tvFocusBorder
import com.example.ui.screens.formatDurationMs
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TVMegaAmber
import com.example.ui.theme.TVMegaCrimson
import com.example.ui.theme.TVMegaLiveRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodels.VideoPlayerRequest
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun LivePlayerScreen(
    channel: LiveChannel?,
    languageCode: String,
    onBack: () -> Unit,
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val activity = context as? Activity

    if (channel == null || channel.streamUrl.isNullOrBlank()) {
        Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
            IconButton(onClick = onBack, modifier = Modifier.statusBarsPadding().padding(12.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = TextPrimary)
            }
            EmptyStateView(
                title = strings.liveStreamInfo,
                subtitle = strings.streamUnavailable,
                icon = Icons.Default.LiveTv,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        return
    }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = true
        }
    }

    var isBuffering by remember { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) errorMsg = null
            }

            override fun onPlayerError(error: PlaybackException) {
                errorMsg = strings.streamError
                isBuffering = false
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    LaunchedEffect(channel.streamUrl) {
        errorMsg = null
        isBuffering = true
        exoPlayer.setMediaItem(MediaItem.fromUri(channel.streamUrl))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { showControls = !showControls },
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        if (isBuffering && errorMsg == null) {
            CircularProgressIndicator(
                color = TVMegaLiveRed,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        errorMsg?.let { err ->
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(ObsidianBg.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(err, color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                Button(
                    onClick = {
                        errorMsg = null
                        isBuffering = true
                        exoPlayer.prepare()
                        exoPlayer.play()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TVMegaLiveRed),
                    modifier = Modifier.testTag("live_retry_button"),
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.retry)
                }
            }
        }

        AnimatedVisibility(visible = showControls, enter = fadeIn(), exit = fadeOut()) {
            Box(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color(0xCC000000), Color.Transparent)))
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.tvFocusBorder(CircleShape)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = TextPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = TVMegaLiveRed, shape = RoundedCornerShape(4.dp)) {
                                Text(
                                    text = strings.liveBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                            Text(
                                text = channel.localizedTitle(languageCode),
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        channel.category?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000))))
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play() },
                        modifier = Modifier.tvFocusBorder(CircleShape).testTag("live_play_pause_button"),
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) strings.pause else strings.play,
                            tint = TextPrimary,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = {
                                isMuted = !isMuted
                                exoPlayer.volume = if (isMuted) 0f else 1f
                            },
                            modifier = Modifier.tvFocusBorder(CircleShape),
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = strings.volume,
                                tint = TextPrimary,
                            )
                        }
                        IconButton(
                            onClick = {
                                isFullscreen = !isFullscreen
                                activity?.requestedOrientation = if (isFullscreen) {
                                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                } else {
                                    ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                }
                            },
                            modifier = Modifier.tvFocusBorder(CircleShape),
                        ) {
                            Icon(
                                imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                contentDescription = strings.fullscreen,
                                tint = TextPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    request: VideoPlayerRequest?,
    languageCode: String,
    isOnline: Boolean,
    onBack: () -> Unit,
    onRecordProgress: (MediaCardItem, Long, Long, String?, Int?, Int?) -> Unit,
    onSelectEpisodeIndex: (Int) -> Unit,
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val activity = context as? Activity

    if (request == null || request.videoUrl.isBlank()) {
        Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
            IconButton(onClick = onBack, modifier = Modifier.statusBarsPadding().padding(12.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = TextPrimary)
            }
            EmptyStateView(
                title = strings.navMovies,
                subtitle = strings.streamUnavailable,
                icon = Icons.Default.PlayArrow,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        return
    }

    val exoPlayer = remember(context) { ExoPlayer.Builder(context).build() }
    var isPlaying by remember { mutableStateOf(false) }
    var hasActuallyStarted by remember(request.videoUrl) { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(true) }
    var showControls by remember { mutableStateOf(true) }
    var currentPos by remember { mutableLongStateOf(0L) }
    var totalDuration by remember { mutableLongStateOf(0L) }
    var volume by remember { mutableFloatStateOf(1f) }
    var playbackSpeed by remember { mutableFloatStateOf(1f) }
    var isFullscreen by remember { mutableStateOf(false) }
    var autoPlayNext by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showSpeedDialog by remember { mutableStateOf(false) }
    var showSubtitleDialog by remember { mutableStateOf(false) }
    var showAudioDialog by remember { mutableStateOf(false) }
    var availableTracks by remember { mutableStateOf<Tracks>(Tracks.EMPTY) }

    val hasNextEpisode = request.episodeList.isNotEmpty() && request.currentEpisodeIndex < request.episodeList.lastIndex
    val hasPrevEpisode = request.episodeList.isNotEmpty() && request.currentEpisodeIndex > 0

    DisposableEffect(Unit) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) {
                    hasActuallyStarted = true
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                availableTracks = tracks
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    totalDuration = exoPlayer.duration.coerceAtLeast(0L)
                    errorMsg = null
                }
                if (playbackState == Player.STATE_ENDED && autoPlayNext && hasNextEpisode) {
                    onSelectEpisodeIndex(request.currentEpisodeIndex + 1)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                errorMsg = strings.streamError
                isBuffering = false
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            // Save final progress ONLY if playback actually began
            if (hasActuallyStarted && exoPlayer.duration > 0L && exoPlayer.currentPosition > 0L) {
                val ep = request.episodeList.getOrNull(request.currentEpisodeIndex)
                onRecordProgress(
                    request.toMediaCardItem(),
                    exoPlayer.currentPosition,
                    exoPlayer.duration,
                    ep?.id,
                    ep?.episodeNumber,
                    request.seasonNumber,
                )
            }
            exoPlayer.removeListener(listener)
            exoPlayer.release()
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    LaunchedEffect(request.videoUrl) {
        errorMsg = null
        hasActuallyStarted = false
        isBuffering = true
        exoPlayer.setMediaItem(MediaItem.fromUri(request.videoUrl))
        exoPlayer.prepare()
        if (request.startPositionMs > 0L) {
            exoPlayer.seekTo(request.startPositionMs)
        }
        exoPlayer.playWhenReady = true
    }

    // Network recovery: retry automatically when internet returns after a playback error
    LaunchedEffect(isOnline) {
        if (isOnline && errorMsg != null) {
            errorMsg = null
            isBuffering = true
            exoPlayer.prepare()
            exoPlayer.play()
        }
    }

    // Periodically persist playback progress ONLY after playback actually started
    LaunchedEffect(isPlaying, hasActuallyStarted, request.videoUrl) {
        var tick = 0
        while (isPlaying) {
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration.coerceAtLeast(0L)
            currentPos = pos
            totalDuration = dur
            if (hasActuallyStarted && dur > 0L && pos > 0L && tick % 10 == 0) {
                val ep = request.episodeList.getOrNull(request.currentEpisodeIndex)
                onRecordProgress(
                    request.toMediaCardItem(),
                    pos,
                    dur,
                    ep?.id,
                    ep?.episodeNumber,
                    request.seasonNumber,
                )
            }
            tick++
            delay(500)
        }
    }

    val title = when (languageCode) {
        "fr" -> request.titleFr.ifBlank { request.titleEn }
        "ar" -> request.titleAr.ifBlank { request.titleEn }
        else -> request.titleEn.ifBlank { request.titleFr }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { showControls = !showControls },
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        if (isBuffering && errorMsg == null) {
            CircularProgressIndicator(color = TVMegaCrimson, modifier = Modifier.align(Alignment.Center))
        }

        errorMsg?.let { err ->
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(ObsidianBg.copy(alpha = 0.88f), RoundedCornerShape(16.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(err, color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                Button(
                    onClick = {
                        errorMsg = null
                        isBuffering = true
                        exoPlayer.prepare()
                        exoPlayer.play()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TVMegaCrimson),
                    modifier = Modifier.testTag("video_retry_button"),
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.retry)
                }
            }
        }

        AnimatedVisibility(visible = showControls, enter = fadeIn(), exit = fadeOut()) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color(0xD9000000), Color.Transparent)))
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.tvFocusBorder(CircleShape)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = TextPrimary)
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { showSubtitleDialog = true }) {
                        Icon(Icons.Default.ClosedCaption, contentDescription = strings.subtitles, tint = TextPrimary)
                    }
                    IconButton(onClick = { showAudioDialog = true }) {
                        Icon(Icons.Default.Audiotrack, contentDescription = strings.audioTrack, tint = TextPrimary)
                    }
                    IconButton(onClick = { showSpeedDialog = true }) {
                        Icon(Icons.Default.Speed, contentDescription = strings.playbackSpeed, tint = TVMegaAmber)
                    }
                }

                // Center playback controls
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (hasPrevEpisode) {
                        IconButton(onClick = { onSelectEpisodeIndex(request.currentEpisodeIndex - 1) }) {
                            Icon(Icons.Default.SkipPrevious, contentDescription = strings.previousEpisode, tint = TextPrimary, modifier = Modifier.size(34.dp))
                        }
                    }
                    IconButton(
                        onClick = {
                            val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                            exoPlayer.seekTo(target)
                            currentPos = target
                        },
                    ) {
                        Icon(Icons.Default.Replay10, contentDescription = "-10s", tint = TextPrimary, modifier = Modifier.size(38.dp))
                    }
                    Surface(
                        color = TVMegaCrimson.copy(alpha = 0.9f),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(68.dp)
                            .clickable { if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play() }
                            .testTag("video_play_pause_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) strings.pause else strings.play,
                                tint = TextPrimary,
                                modifier = Modifier.size(40.dp),
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            val target = (exoPlayer.currentPosition + 10_000L).coerceAtMost(totalDuration.takeIf { it > 0 } ?: Long.MAX_VALUE)
                            exoPlayer.seekTo(target)
                            currentPos = target
                        },
                    ) {
                        Icon(Icons.Default.Forward10, contentDescription = "+10s", tint = TextPrimary, modifier = Modifier.size(38.dp))
                    }
                    if (hasNextEpisode) {
                        IconButton(onClick = { onSelectEpisodeIndex(request.currentEpisodeIndex + 1) }) {
                            Icon(Icons.Default.SkipNext, contentDescription = strings.nextEpisode, tint = TextPrimary, modifier = Modifier.size(34.dp))
                        }
                    }
                }

                // Bottom seek & settings bar
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xD9000000))))
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Slider(
                        value = if (totalDuration > 0L) (currentPos.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f) else 0f,
                        onValueChange = { frac ->
                            if (totalDuration > 0L) {
                                val target = (frac * totalDuration).toLong()
                                currentPos = target
                                exoPlayer.seekTo(target)
                            }
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = TVMegaCrimson,
                            activeTrackColor = TVMegaCrimson,
                            inactiveTrackColor = Color(0x66FFFFFF),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${formatDurationMs(currentPos)} / ${formatDurationMs(totalDuration)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (request.episodeList.isNotEmpty()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(strings.autoPlayNext, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Switch(
                                        checked = autoPlayNext,
                                        onCheckedChange = { autoPlayNext = it },
                                        colors = SwitchDefaults.colors(checkedThumbColor = TVMegaAmber),
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    volume = if (volume > 0f) 0f else 1f
                                    exoPlayer.volume = volume
                                },
                            ) {
                                Icon(
                                    imageVector = if (volume == 0f) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = strings.volume,
                                    tint = TextPrimary,
                                )
                            }
                            IconButton(
                                onClick = {
                                    isFullscreen = !isFullscreen
                                    activity?.requestedOrientation = if (isFullscreen) {
                                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                    } else {
                                        ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                    contentDescription = strings.fullscreen,
                                    tint = TextPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSpeedDialog) {
        AlertDialog(
            onDismissRequest = { showSpeedDialog = false },
            containerColor = ObsidianSurfaceVariant,
            title = { Text(strings.playbackSpeed, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
                        TextButton(
                            onClick = {
                                playbackSpeed = speed
                                exoPlayer.setPlaybackSpeed(speed)
                                showSpeedDialog = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "${speed}x",
                                color = if (playbackSpeed == speed) TVMegaAmber else TextPrimary,
                                fontWeight = if (playbackSpeed == speed) FontWeight.Bold else FontWeight.Normal,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSpeedDialog = false }) { Text(strings.close, color = TextSecondary) }
            },
        )
    }

    if (showSubtitleDialog) {
        TrackPickerDialog(
            title = strings.subtitles,
            tracks = availableTracks,
            trackType = C.TRACK_TYPE_TEXT,
            offLabel = strings.offOption,
            defaultLabel = strings.defaultTrack,
            onDisable = {
                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                    .build()
                showSubtitleDialog = false
            },
            onSelectGroup = { group, idx ->
                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                    .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, idx))
                    .build()
                showSubtitleDialog = false
            },
            onDismiss = { showSubtitleDialog = false },
        )
    }

    if (showAudioDialog) {
        TrackPickerDialog(
            title = strings.audioTrack,
            tracks = availableTracks,
            trackType = C.TRACK_TYPE_AUDIO,
            offLabel = strings.offOption,
            defaultLabel = strings.defaultTrack,
            onDisable = null,
            onSelectGroup = { group, idx ->
                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                    .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, idx))
                    .build()
                showAudioDialog = false
            },
            onDismiss = { showAudioDialog = false },
        )
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun TrackPickerDialog(
    title: String,
    tracks: Tracks,
    trackType: Int,
    offLabel: String,
    defaultLabel: String,
    onDisable: (() -> Unit)?,
    onSelectGroup: (Tracks.Group, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalStrings.current
    val groups = tracks.groups.filter { it.type == trackType }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurfaceVariant,
        title = { Text(title, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                onDisable?.let {
                    TextButton(onClick = it, modifier = Modifier.fillMaxWidth()) {
                        Text(offLabel, color = TextPrimary)
                    }
                }
                if (groups.isEmpty()) {
                    Text(defaultLabel, color = TextSecondary, modifier = Modifier.padding(12.dp))
                } else {
                    groups.forEach { group ->
                        for (i in 0 until group.length) {
                            val format = group.getTrackFormat(i)
                            val label = format.label ?: format.language ?: "$defaultLabel ${i + 1}"
                            TextButton(
                                onClick = { onSelectGroup(group, i) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(label, color = if (group.isTrackSelected(i)) TVMegaAmber else TextPrimary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.close, color = TextSecondary) }
        },
    )
}
