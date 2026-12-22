package com.example.data.repositories

import com.example.data.database.FavoriteMusicDao
import com.example.data.database.FavoriteMusicEntity
import com.example.data.database.WatchHistoryDao
import com.example.data.database.WatchHistoryEntity
import com.example.data.database.WatchlistDao
import com.example.data.database.WatchlistEntity
import com.example.data.models.ContentType
import com.example.data.models.MediaCardItem
import com.example.data.models.MusicTrack
import com.example.data.models.UserProfile
import com.example.data.network.SupabaseApiService
import com.example.data.settings.PreferencesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Manages strictly profile-scoped user data:
 *  - Profile creation & ownership-token synchronization with Supabase `profiles`
 *  - Watchlist (initially EMPTY for new profiles — never seeded with fake items)
 *  - Watch History (initially EMPTY — ONLY recorded once actual playback begins)
 *  - Music Favorites (persistent per profile)
 *
 * Local Room storage guarantees immediate reactive UI updates and restart survival.
 * Remote Supabase calls always transmit `x-tvmega-profile-id` and SHA-256 `x-tvmega-owner-token`
 * headers so backend RLS / Edge Functions can enforce secure profile ownership without login.
 */
class UserDataRepository(
    private val watchlistDao: WatchlistDao,
    private val watchHistoryDao: WatchHistoryDao,
    private val favoriteMusicDao: FavoriteMusicDao,
    private val preferencesManager: PreferencesManager,
    private val api: SupabaseApiService,
) {

    fun observeWatchlist(profileId: String): Flow<List<MediaCardItem>> =
        watchlistDao.observeWatchlist(profileId).map { rows ->
            rows.map {
                MediaCardItem(
                    id = it.contentId,
                    contentType = ContentType.fromWire(it.contentType),
                    titleEn = it.titleEn,
                    titleFr = it.titleFr,
                    titleAr = it.titleAr,
                    posterUrl = it.posterUrl,
                    backdropUrl = it.backdropUrl,
                    badge = it.badge,
                )
            }
        }

    fun isInWatchlist(profileId: String, contentId: String, contentType: ContentType): Flow<Boolean> =
        watchlistDao.isInWatchlist(profileId, contentId, contentType.wireValue)

    fun observeWatchHistory(profileId: String): Flow<List<MediaCardItem>> =
        watchHistoryDao.observeHistory(profileId).map { rows -> rows.map(::historyToCard) }

    fun observeContinueWatching(profileId: String): Flow<List<MediaCardItem>> =
        watchHistoryDao.observeContinueWatching(profileId).map { rows -> rows.map(::historyToCard) }

    fun observeFavoriteMusic(profileId: String): Flow<List<FavoriteMusicEntity>> =
        favoriteMusicDao.observeFavorites(profileId)

    fun isFavoriteMusic(profileId: String, trackId: String): Flow<Boolean> =
        favoriteMusicDao.isFavorite(profileId, trackId)

    suspend fun saveProfile(
        name: String,
        username: String,
        avatarIndex: Int,
        avatarUrl: String? = null,
    ): UserProfile = withContext(Dispatchers.IO) {
        val profile = preferencesManager.createOrUpdateProfile(name, username, avatarIndex, avatarUrl)
        syncProfileToSupabase(profile)
        profile
    }

    suspend fun syncProfileToSupabase(profile: UserProfile): Boolean = withContext(Dispatchers.IO) {
        try {
            val tokenHash = PreferencesManager.sha256Hex(profile.ownerToken)
            val body = mapOf<String, Any?>(
                "id" to profile.profileId,
                "name" to profile.name,
                "username" to profile.username,
                "avatar_url" to (profile.avatarUrl ?: "preset:${profile.avatarIndex}"),
            )
            val response = api.upsertRow(
                table = "profiles",
                profileId = profile.profileId,
                ownerTokenHash = tokenHash,
                body = body,
            )
            response.isSuccessful
        } catch (_: Exception) {
            false
        }
    }

    suspend fun addToWatchlist(profile: UserProfile, item: MediaCardItem) =
        withContext(Dispatchers.IO) {
            val entity = WatchlistEntity(
                profileId = profile.profileId,
                contentId = item.id,
                contentType = item.contentType.wireValue,
                titleEn = item.titleEn,
                titleFr = item.titleFr,
                titleAr = item.titleAr,
                posterUrl = item.posterUrl,
                backdropUrl = item.backdropUrl,
                badge = item.badge,
                addedAt = System.currentTimeMillis(),
            )
            watchlistDao.insert(entity)
            try {
                val tokenHash = PreferencesManager.sha256Hex(profile.ownerToken)
                api.upsertRow(
                    table = "watchlist",
                    profileId = profile.profileId,
                    ownerTokenHash = tokenHash,
                    body = mapOf(
                        "profile_id" to profile.profileId,
                        "content_id" to item.id,
                        "content_type" to item.contentType.wireValue,
                    ),
                )
            } catch (_: Exception) {
                // Local persistence succeeds regardless of remote table/RLS availability
            }
        }

    suspend fun removeFromWatchlist(
        profile: UserProfile,
        contentId: String,
        contentType: ContentType,
    ) = withContext(Dispatchers.IO) {
        watchlistDao.delete(profile.profileId, contentId, contentType.wireValue)
        try {
            val tokenHash = PreferencesManager.sha256Hex(profile.ownerToken)
            api.deleteRows(
                table = "watchlist",
                profileId = profile.profileId,
                ownerTokenHash = tokenHash,
                filters = mapOf(
                    "profile_id" to "eq.${profile.profileId}",
                    "content_id" to "eq.$contentId",
                    "content_type" to "eq.${contentType.wireValue}",
                ),
            )
        } catch (_: Exception) {
            // Local delete already applied immediately
        }
    }

    suspend fun getSavedPosition(
        profileId: String,
        contentId: String,
        contentType: ContentType,
    ): Long = withContext(Dispatchers.IO) {
        watchHistoryDao.getEntry(profileId, contentId, contentType.wireValue)?.positionMs ?: 0L
    }

    /**
     * MUST ONLY be invoked after actual playback begins (player reports playing with real media progress).
     */
    suspend fun recordPlaybackProgress(
        profile: UserProfile,
        item: MediaCardItem,
        positionMs: Long,
        durationMs: Long,
        episodeId: String? = null,
        episodeNumber: Int? = null,
        seasonNumber: Int? = null,
    ) = withContext(Dispatchers.IO) {
        if (durationMs <= 0L || positionMs <= 0L) return@withContext
        val now = System.currentTimeMillis()
        watchHistoryDao.upsert(
            WatchHistoryEntity(
                profileId = profile.profileId,
                contentId = item.id,
                contentType = item.contentType.wireValue,
                titleEn = item.titleEn,
                titleFr = item.titleFr,
                titleAr = item.titleAr,
                posterUrl = item.posterUrl,
                backdropUrl = item.backdropUrl,
                positionMs = positionMs.coerceAtMost(durationMs),
                durationMs = durationMs,
                episodeId = episodeId,
                episodeNumber = episodeNumber,
                seasonNumber = seasonNumber,
                lastWatchedAt = now,
            ),
        )
        try {
            val tokenHash = PreferencesManager.sha256Hex(profile.ownerToken)
            api.upsertRow(
                table = "watch_history",
                profileId = profile.profileId,
                ownerTokenHash = tokenHash,
                body = mapOf(
                    "profile_id" to profile.profileId,
                    "content_id" to item.id,
                    "content_type" to item.contentType.wireValue,
                    "playback_position" to positionMs,
                    "total_duration" to durationMs,
                    "last_watched_at" to now,
                ),
            )
        } catch (_: Exception) {
            // Kept locally with full accuracy
        }
    }

    suspend fun removeFromHistory(
        profile: UserProfile,
        contentId: String,
        contentType: ContentType,
    ) = withContext(Dispatchers.IO) {
        watchHistoryDao.delete(profile.profileId, contentId, contentType.wireValue)
        try {
            val tokenHash = PreferencesManager.sha256Hex(profile.ownerToken)
            api.deleteRows(
                table = "watch_history",
                profileId = profile.profileId,
                ownerTokenHash = tokenHash,
                filters = mapOf(
                    "profile_id" to "eq.${profile.profileId}",
                    "content_id" to "eq.$contentId",
                    "content_type" to "eq.${contentType.wireValue}",
                ),
            )
        } catch (_: Exception) {
            // Local delete already applied immediately
        }
    }

    suspend fun clearHistory(profile: UserProfile) = withContext(Dispatchers.IO) {
        watchHistoryDao.clearProfileHistory(profile.profileId)
    }

    suspend fun toggleFavoriteMusic(profile: UserProfile, track: MusicTrack, currentlyFavorite: Boolean) =
        withContext(Dispatchers.IO) {
            if (currentlyFavorite) {
                favoriteMusicDao.delete(profile.profileId, track.id)
            } else {
                favoriteMusicDao.insert(
                    FavoriteMusicEntity(
                        profileId = profile.profileId,
                        trackId = track.id,
                        titleEn = track.titleEn,
                        titleFr = track.titleFr,
                        titleAr = track.titleAr,
                        artist = track.artist,
                        album = track.album,
                        coverUrl = track.coverUrl,
                        audioUrl = track.audioUrl,
                        durationSeconds = track.durationSeconds,
                    ),
                )
            }
        }

    private fun historyToCard(entity: WatchHistoryEntity): MediaCardItem = MediaCardItem(
        id = entity.contentId,
        contentType = ContentType.fromWire(entity.contentType),
        titleEn = entity.titleEn,
        titleFr = entity.titleFr,
        titleAr = entity.titleAr,
        posterUrl = entity.posterUrl,
        backdropUrl = entity.backdropUrl,
        progressPositionMs = entity.positionMs,
        progressDurationMs = entity.durationMs,
        lastWatchedAt = entity.lastWatchedAt,
        episodeId = entity.episodeId,
        episodeNumber = entity.episodeNumber,
        seasonNumber = entity.seasonNumber,
    )
}
