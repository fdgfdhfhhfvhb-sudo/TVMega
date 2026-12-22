package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.data.models.ContentType
import com.example.data.models.MediaCardItem
import com.example.data.models.UserProfile
import com.example.localization.LocalStrings
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SectionRow
import com.example.ui.components.UserAvatarBadge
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
fun WatchlistScreen(
    items: List<MediaCardItem>,
    languageCode: String,
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    onItemClick: (MediaCardItem) -> Unit,
    onRemove: (String, ContentType) -> Unit,
    onDiscoverMovies: () -> Unit,
    onDiscoverSeries: () -> Unit,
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
            if (showBack) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = TextPrimary)
                }
            }
            Text(
                text = strings.myWatchlist,
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }

        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyStateView(
                    title = strings.watchlistEmptyTitle,
                    subtitle = strings.watchlistEmptyBody,
                    icon = Icons.Default.Bookmark,
                    onDiscoverMovies = onDiscoverMovies,
                    onDiscoverSeries = onDiscoverSeries,
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(items, key = { "${it.contentType.wireValue}_${it.id}" }) { item ->
                    Column(
                        modifier = Modifier
                            .tvFocusBorder(RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onItemClick(item) },
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.68f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianSurfaceVariant),
                        ) {
                            if (!item.posterUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = item.posterUrl,
                                    contentDescription = item.localizedTitle(languageCode),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Surface(
                                color = ObsidianBg.copy(alpha = 0.72f),
                                shape = CircleShape,
                                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
                            ) {
                                IconButton(
                                    onClick = { onRemove(item.id, item.contentType) },
                                    modifier = Modifier.testTag("remove_watchlist_${item.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = strings.removeItem,
                                        tint = TVMegaLiveRed,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.localizedTitle(languageCode),
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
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
fun WatchHistoryScreen(
    items: List<MediaCardItem>,
    languageCode: String,
    onBack: () -> Unit,
    onItemClick: (MediaCardItem) -> Unit,
    onRemove: (String, ContentType) -> Unit,
    onClearAll: () -> Unit,
    onDiscoverMovies: () -> Unit,
    onDiscoverSeries: () -> Unit,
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
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back, tint = TextPrimary)
                }
                Text(strings.historyTitle, style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
            }
            if (items.isNotEmpty()) {
                TextButton(onClick = onClearAll, modifier = Modifier.height(48.dp)) {
                    Text(strings.clearAll, color = TVMegaCrimson)
                }
            }
        }

        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyStateView(
                    title = strings.historyEmptyTitle,
                    subtitle = strings.historyEmptyBody,
                    icon = Icons.Default.History,
                    onDiscoverMovies = onDiscoverMovies,
                    onDiscoverSeries = onDiscoverSeries,
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items, key = { "${it.contentType.wireValue}_${it.id}" }) { item ->
                    Surface(
                        color = ObsidianSurfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .tvFocusBorder(RoundedCornerShape(14.dp))
                            .clickable { onItemClick(item) },
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(108.dp)
                                    .aspectRatio(16f / 10f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ObsidianSurface),
                            ) {
                                val thumb = item.backdropUrl ?: item.posterUrl
                                if (!thumb.isNullOrBlank()) {
                                    AsyncImage(
                                        model = thumb,
                                        contentDescription = item.localizedTitle(languageCode),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.localizedTitle(languageCode),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val pct = (item.progressFraction * 100).toInt()
                                Text(
                                    text = "${formatDurationMs(item.progressPositionMs)} / ${formatDurationMs(item.progressDurationMs)} ($pct%)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TVMegaAmber,
                                )
                            }
                            IconButton(
                                onClick = { onRemove(item.id, item.contentType) },
                                modifier = Modifier.testTag("remove_history_${item.id}"),
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = strings.removeItem, tint = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    languageCode: String,
    watchlist: List<MediaCardItem>,
    watchHistory: List<MediaCardItem>,
    continueWatching: List<MediaCardItem>,
    onUpdateProfile: (String, String, Int) -> Unit,
    onLanguageChange: (String) -> Unit,
    onOpenWatchlist: () -> Unit,
    onOpenHistory: () -> Unit,
    onItemClick: (MediaCardItem) -> Unit,
) {
    val strings = LocalStrings.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                UserAvatarBadge(
                    avatarIndex = profile?.avatarIndex ?: 0,
                    size = 92.dp,
                    avatarUrl = profile?.avatarUrl,
                    selected = true,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = profile?.name?.ifBlank { strings.navProfile } ?: strings.navProfile,
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                )
                Text(
                    text = "@${profile?.username?.ifBlank { "tvmega" } ?: "tvmega"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TVMegaAmber,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { showEditDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianSurfaceVariant),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .tvFocusBorder(RoundedCornerShape(12.dp))
                        .testTag("profile_edit_button"),
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = TVMegaAmber, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${strings.editProfile} / ${strings.changeAvatar}", color = TextPrimary)
                }
            }
        }

        if (continueWatching.isNotEmpty()) {
            item(key = "continue") {
                SectionRow(
                    title = strings.continueWatching,
                    items = continueWatching,
                    languageCode = languageCode,
                    onItemClick = onItemClick,
                    accentColor = TVMegaAmber,
                    cardWidth = 156.dp,
                    aspectRatio = 16f / 10f,
                    showProgress = true,
                )
            }
        }

        item(key = "menu") {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ProfileMenuRow(
                    icon = Icons.Default.Bookmark,
                    iconTint = TVMegaGold,
                    title = strings.myWatchlist,
                    value = "${watchlist.size}",
                    onClick = onOpenWatchlist,
                    testTag = "profile_watchlist_row",
                )
                ProfileMenuRow(
                    icon = Icons.Default.History,
                    iconTint = TVMegaAmber,
                    title = strings.historyTitle,
                    value = "${watchHistory.size}",
                    onClick = onOpenHistory,
                    testTag = "profile_history_row",
                )
                ProfileMenuRow(
                    icon = Icons.Default.Language,
                    iconTint = Color(0xFF38BDF8),
                    title = strings.languageSettings,
                    value = when (languageCode) {
                        "fr" -> "Français"
                        "ar" -> "العربية"
                        else -> "English"
                    },
                    onClick = { showLanguageDialog = true },
                    testTag = "profile_language_row",
                )
                ProfileMenuRow(
                    icon = Icons.Default.Info,
                    iconTint = TVMegaCrimson,
                    title = strings.aboutTitle,
                    value = "v${BuildConfig.VERSION_NAME}",
                    onClick = { showAboutDialog = true },
                    testTag = "profile_about_row",
                )
                ProfileMenuRow(
                    icon = Icons.Default.Security,
                    iconTint = Color(0xFF22C55E),
                    title = strings.privacyTitle,
                    value = "",
                    onClick = { showPrivacyDialog = true },
                    testTag = "profile_privacy_row",
                )
            }
        }

        item(key = "version_footer") {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "${strings.appVersionLabel}: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextTertiary,
                )
                profile?.profileId?.let { id ->
                    Text(
                        text = "${strings.profileIdLabel}: ${id.take(8)}…",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary,
                    )
                }
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            initialName = profile?.name.orEmpty(),
            initialUsername = profile?.username.orEmpty(),
            initialAvatar = profile?.avatarIndex ?: 0,
            onDismiss = { showEditDialog = false },
            onSave = { n, u, a ->
                onUpdateProfile(n, u, a)
                showEditDialog = false
            },
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = ObsidianSurfaceVariant,
            title = { Text(strings.languageSettings, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "en" to strings.englishLabel,
                        "fr" to strings.frenchLabel,
                        "ar" to strings.arabicLabel,
                    ).forEach { (code, label) ->
                        val selected = languageCode == code
                        Surface(
                            color = if (selected) TVMegaCrimson.copy(alpha = 0.2f) else ObsidianSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (selected) TVMegaCrimson else ObsidianBorder,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onLanguageChange(code)
                                    showLanguageDialog = false
                                }
                                .testTag("lang_option_$code"),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) TextPrimary else TextSecondary,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(strings.close, color = TextSecondary)
                }
            },
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = ObsidianSurfaceVariant,
            title = { Text(strings.aboutTitle, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.aboutBody, color = TextSecondary)
                    Text("${strings.appVersionLabel}: ${BuildConfig.VERSION_NAME}", color = TVMegaAmber)
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text(strings.close, color = TVMegaCrimson) }
            },
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = ObsidianSurfaceVariant,
            title = { Text(strings.privacyTitle, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.privacyBody, color = TextSecondary)
                    profile?.profileId?.let {
                        Text("${strings.profileIdLabel}: $it", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text(strings.close, color = TVMegaCrimson) }
            },
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    value: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        color = ObsidianSurfaceVariant,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(0.75.dp, ObsidianBorder),
        modifier = Modifier
            .fillMaxWidth()
            .tvFocusBorder(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.weight(1f))
            if (value.isNotBlank()) {
                Text(value, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextTertiary)
        }
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialUsername: String,
    initialAvatar: Int,
    onDismiss: () -> Unit,
    onSave: (String, String, Int) -> Unit,
) {
    val strings = LocalStrings.current
    var name by remember { mutableStateOf(initialName) }
    var username by remember { mutableStateOf(initialUsername) }
    var avatar by remember { mutableIntStateOf(initialAvatar) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurfaceVariant,
        title = { Text(strings.editProfile, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.fullNameLabel) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TVMegaCrimson,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(strings.usernameLabel) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TVMegaAmber,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                )
                Text(strings.changeAvatar, color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    (0 until 4).forEach { idx ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { avatar = idx },
                            contentAlignment = Alignment.Center,
                        ) {
                            UserAvatarBadge(avatarIndex = idx, size = 42.dp, selected = avatar == idx)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    (4 until 8).forEach { idx ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { avatar = idx },
                            contentAlignment = Alignment.Center,
                        ) {
                            UserAvatarBadge(avatarIndex = idx, size = 42.dp, selected = avatar == idx)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name.trim(), username.trim(), avatar) },
                colors = ButtonDefaults.buttonColors(containerColor = TVMegaCrimson),
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel, color = TextSecondary) }
        },
    )
}

fun formatDurationMs(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSec = ms / 1000L
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s)
    else String.format("%d:%02d", m, s)
}
