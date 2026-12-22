package com.example.data.models

enum class ContentType(val wireValue: String) {
    MOVIE("movie"),
    SERIES("series"),
    LIVE_CHANNEL("live_channel"),
    MUSIC("music");

    companion object {
        fun fromWire(value: String?): ContentType = when (value?.lowercase()) {
            "series", "show", "tv" -> SERIES
            "live_channel", "live", "channel" -> LIVE_CHANNEL
            "music", "song", "track", "audio" -> MUSIC
            else -> MOVIE
        }
    }
}

data class Genre(
    val id: String,
    val nameEn: String,
    val nameFr: String,
    val nameAr: String,
    val slug: String = "",
) {
    fun localizedName(lang: String): String = pickLocalized(lang, nameEn, nameFr, nameAr)
}

data class Movie(
    val id: String,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val descriptionEn: String,
    val descriptionFr: String,
    val descriptionAr: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val logoUrl: String?,
    val videoUrl: String?,
    val trailerUrl: String?,
    val releaseDate: String?,
    val ageRating: String?,
    val durationMinutes: Int?,
    val rating: Double?,
    val isFeatured: Boolean,
    val isTrending: Boolean,
    val isPopular: Boolean,
    val isNew: Boolean,
    val isComingSoon: Boolean,
    val isEid: Boolean,
    val genreIds: List<String> = emptyList(),
) {
    fun localizedTitle(lang: String): String = pickLocalized(lang, titleEn, titleFr, titleAr)
    fun localizedDescription(lang: String): String =
        pickLocalized(lang, descriptionEn, descriptionFr, descriptionAr)
}

data class Series(
    val id: String,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val descriptionEn: String,
    val descriptionFr: String,
    val descriptionAr: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val logoUrl: String?,
    val trailerUrl: String?,
    val releaseDate: String?,
    val ageRating: String?,
    val rating: Double?,
    val isFeatured: Boolean,
    val isTrending: Boolean,
    val isPopular: Boolean,
    val isNew: Boolean,
    val isComingSoon: Boolean,
    val isRamadan: Boolean,
    val genreIds: List<String> = emptyList(),
) {
    fun localizedTitle(lang: String): String = pickLocalized(lang, titleEn, titleFr, titleAr)
    fun localizedDescription(lang: String): String =
        pickLocalized(lang, descriptionEn, descriptionFr, descriptionAr)
}

data class Season(
    val id: String,
    val seriesId: String,
    val seasonNumber: Int,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val posterUrl: String?,
) {
    fun localizedTitle(lang: String): String {
        val picked = pickLocalized(lang, titleEn, titleFr, titleAr)
        return picked.ifBlank {
            when (lang) {
                "fr" -> "Saison $seasonNumber"
                "ar" -> "الموسم $seasonNumber"
                else -> "Season $seasonNumber"
            }
        }
    }
}

data class Episode(
    val id: String,
    val seasonId: String,
    val seriesId: String,
    val episodeNumber: Int,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val descriptionEn: String,
    val descriptionFr: String,
    val descriptionAr: String,
    val thumbnailUrl: String?,
    val videoUrl: String?,
    val durationMinutes: Int?,
) {
    fun localizedTitle(lang: String): String {
        val picked = pickLocalized(lang, titleEn, titleFr, titleAr)
        return picked.ifBlank {
            when (lang) {
                "fr" -> "Épisode $episodeNumber"
                "ar" -> "الحلقة $episodeNumber"
                else -> "Episode $episodeNumber"
            }
        }
    }

    fun localizedDescription(lang: String): String =
        pickLocalized(lang, descriptionEn, descriptionFr, descriptionAr)
}

data class LiveChannel(
    val id: String,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val descriptionEn: String,
    val descriptionFr: String,
    val descriptionAr: String,
    val logoUrl: String?,
    val posterUrl: String?,
    val backdropUrl: String?,
    val streamUrl: String?,
    val ageRating: String?,
    val category: String?,
    val isFeatured: Boolean,
    val genreIds: List<String> = emptyList(),
) {
    fun localizedTitle(lang: String): String = pickLocalized(lang, titleEn, titleFr, titleAr)
    fun localizedDescription(lang: String): String =
        pickLocalized(lang, descriptionEn, descriptionFr, descriptionAr)
}

data class MusicTrack(
    val id: String,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val artist: String,
    val album: String,
    val coverUrl: String?,
    val audioUrl: String?,
    val durationSeconds: Int?,
    val isFeatured: Boolean,
    val isPopular: Boolean,
    val genreIds: List<String> = emptyList(),
) {
    fun localizedTitle(lang: String): String = pickLocalized(lang, titleEn, titleFr, titleAr)
}

data class MusicPlaylist(
    val id: String,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val descriptionEn: String,
    val descriptionFr: String,
    val descriptionAr: String,
    val coverUrl: String?,
    val trackIds: List<String> = emptyList(),
) {
    fun localizedTitle(lang: String): String = pickLocalized(lang, titleEn, titleFr, titleAr)
    fun localizedDescription(lang: String): String =
        pickLocalized(lang, descriptionEn, descriptionFr, descriptionAr)
}

data class AppVersionInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String?,
    val releaseDate: String?,
    val notesEn: String,
    val notesFr: String,
    val notesAr: String,
) {
    fun localizedNotes(lang: String): String = pickLocalized(lang, notesEn, notesFr, notesAr)
}

data class UserProfile(
    val profileId: String,
    val ownerToken: String,
    val name: String,
    val username: String,
    val avatarIndex: Int,
    val avatarUrl: String? = null,
)

/**
 * Lightweight display card model used across Home, Search, Watchlist, and Watch History.
 */
data class MediaCardItem(
    val id: String,
    val contentType: ContentType,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val subtitle: String? = null,
    val badge: String? = null,
    val progressPositionMs: Long = 0L,
    val progressDurationMs: Long = 0L,
    val lastWatchedAt: Long = 0L,
    val episodeId: String? = null,
    val episodeNumber: Int? = null,
    val seasonNumber: Int? = null,
) {
    fun localizedTitle(lang: String): String = pickLocalized(lang, titleEn, titleFr, titleAr)
    val progressFraction: Float
        get() = if (progressDurationMs > 0L) {
            (progressPositionMs.toFloat() / progressDurationMs.toFloat()).coerceIn(0f, 1f)
        } else 0f
}

fun Movie.toCardItem(): MediaCardItem = MediaCardItem(
    id = id,
    contentType = ContentType.MOVIE,
    titleEn = titleEn,
    titleFr = titleFr,
    titleAr = titleAr,
    posterUrl = posterUrl ?: backdropUrl,
    backdropUrl = backdropUrl ?: posterUrl,
    subtitle = releaseDate?.take(4),
    badge = ageRating?.takeIf { it.isNotBlank() },
)

fun Series.toCardItem(): MediaCardItem = MediaCardItem(
    id = id,
    contentType = ContentType.SERIES,
    titleEn = titleEn,
    titleFr = titleFr,
    titleAr = titleAr,
    posterUrl = posterUrl ?: backdropUrl,
    backdropUrl = backdropUrl ?: posterUrl,
    subtitle = releaseDate?.take(4),
    badge = if (isRamadan) "Ramadan" else ageRating?.takeIf { it.isNotBlank() },
)

fun LiveChannel.toCardItem(): MediaCardItem = MediaCardItem(
    id = id,
    contentType = ContentType.LIVE_CHANNEL,
    titleEn = titleEn,
    titleFr = titleFr,
    titleAr = titleAr,
    posterUrl = logoUrl ?: posterUrl ?: backdropUrl,
    backdropUrl = backdropUrl ?: posterUrl ?: logoUrl,
    subtitle = category,
    badge = "LIVE",
)

fun pickLocalized(lang: String, en: String, fr: String, ar: String): String {
    return when (lang) {
        "fr" -> fr.ifBlank { en.ifBlank { ar } }
        "ar" -> ar.ifBlank { en.ifBlank { fr } }
        else -> en.ifBlank { fr.ifBlank { ar } }
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val isOffline: Boolean = false) : UiState<Nothing>
}
