package com.example.data.repositories

import com.example.data.models.AppVersionInfo
import com.example.data.models.Episode
import com.example.data.models.Genre
import com.example.data.models.LiveChannel
import com.example.data.models.Movie
import com.example.data.models.MusicPlaylist
import com.example.data.models.MusicTrack
import com.example.data.models.Season
import com.example.data.models.Series
import com.example.data.network.RowMapper.bool
import com.example.data.network.RowMapper.doubleVal
import com.example.data.network.RowMapper.intVal
import com.example.data.network.RowMapper.str
import com.example.data.network.SupabaseApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.io.IOException

data class CatalogSnapshot(
    val genres: List<Genre> = emptyList(),
    val movies: List<Movie> = emptyList(),
    val series: List<Series> = emptyList(),
    val liveChannels: List<LiveChannel> = emptyList(),
    val musicTracks: List<MusicTrack> = emptyList(),
    val playlists: List<MusicPlaylist> = emptyList(),
    val latestVersion: AppVersionInfo? = null,
    val loadedFromNetwork: Boolean = false,
) {
    val isCompletelyEmpty: Boolean
        get() = movies.isEmpty() && series.isEmpty() && liveChannels.isEmpty() && musicTracks.isEmpty()
}

data class CatalogResult(
    val snapshot: CatalogSnapshot,
    val isOfflineError: Boolean = false,
    val errorMessage: String? = null,
)

/**
 * Loads all OTT catalog data exclusively from the configured Supabase Data API.
 * Uses the existing Supabase tables:
 *   genres, series, seasons, episodes, movies, live_channels, music,
 *   playlists, playlist_music, series_genres, movie_genres,
 *   live_channel_genres, music_genres, app_versions.
 *
 * Never fabricates fake/mock movies, series, channels, or tracks.
 */
class CatalogRepository(private val api: SupabaseApiService) {

    @Volatile
    private var cachedCatalog: CatalogSnapshot? = null

    fun getCached(): CatalogSnapshot? = cachedCatalog

    suspend fun loadFullCatalog(forceRefresh: Boolean = false): CatalogResult =
        withContext(Dispatchers.IO) {
            if (!forceRefresh) {
                cachedCatalog?.let { if (it.loadedFromNetwork) return@withContext CatalogResult(it) }
            }
            try {
                coroutineScope {
                    val genresDef = async { safeFetch("genres") }
                    val moviesDef = async { safeFetch("movies") }
                    val seriesDef = async { safeFetch("series") }
                    val liveDef = async { safeFetch("live_channels") }
                    val musicDef = async { safeFetch("music") }
                    val playlistsDef = async { safeFetch("playlists") }
                    val playlistMusicDef = async { safeFetch("playlist_music") }
                    val movieGenresDef = async { safeFetch("movie_genres") }
                    val seriesGenresDef = async { safeFetch("series_genres") }
                    val liveGenresDef = async { safeFetch("live_channel_genres") }
                    val musicGenresDef = async { safeFetch("music_genres") }
                    val versionsDef = async { safeFetch("app_versions") }

                    val genresRows = genresDef.await()
                    val moviesRows = moviesDef.await()
                    val seriesRows = seriesDef.await()
                    val liveRows = liveDef.await()
                    val musicRows = musicDef.await()
                    val playlistRows = playlistsDef.await()
                    val playlistMusicRows = playlistMusicDef.await()
                    val movieGenreRows = movieGenresDef.await()
                    val seriesGenreRows = seriesGenresDef.await()
                    val liveGenreRows = liveGenresDef.await()
                    val musicGenreRows = musicGenresDef.await()
                    val versionRows = versionsDef.await()

                    val allFailed = listOf(
                        genresRows, moviesRows, seriesRows, liveRows, musicRows,
                    ).all { it == null }
                    if (allFailed) {
                        val fallback = cachedCatalog ?: CatalogSnapshot()
                        return@coroutineScope CatalogResult(
                            snapshot = fallback,
                            isOfflineError = true,
                            errorMessage = "Unable to reach TVMega servers",
                        )
                    }

                    val movieGenreMap = groupJoin(movieGenreRows.orEmpty(), "movie_id", "genre_id")
                    val seriesGenreMap = groupJoin(seriesGenreRows.orEmpty(), "series_id", "genre_id")
                    val liveGenreMap = groupJoin(
                        liveGenreRows.orEmpty(),
                        "live_channel_id",
                        "genre_id",
                        altParentKey = "channel_id",
                    )
                    val musicGenreMap = groupJoin(musicGenreRows.orEmpty(), "music_id", "genre_id")
                    val playlistTrackMap = groupJoin(playlistMusicRows.orEmpty(), "playlist_id", "music_id")

                    val genres = genresRows.orEmpty().mapNotNull(::mapGenre)
                    val movies = moviesRows.orEmpty().mapNotNull { row ->
                        mapMovie(row)?.let { m ->
                            m.copy(genreIds = movieGenreMap[m.id].orEmpty())
                        }
                    }
                    val series = seriesRows.orEmpty().mapNotNull { row ->
                        mapSeries(row)?.let { s ->
                            s.copy(genreIds = seriesGenreMap[s.id].orEmpty())
                        }
                    }
                    val liveChannels = liveRows.orEmpty().mapNotNull { row ->
                        mapLiveChannel(row)?.let { c ->
                            c.copy(genreIds = liveGenreMap[c.id].orEmpty())
                        }
                    }
                    val musicTracks = musicRows.orEmpty().mapNotNull { row ->
                        mapMusicTrack(row)?.let { t ->
                            t.copy(genreIds = musicGenreMap[t.id].orEmpty())
                        }
                    }
                    val playlists = playlistRows.orEmpty().mapNotNull { row ->
                        mapPlaylist(row)?.let { p ->
                            p.copy(trackIds = playlistTrackMap[p.id].orEmpty())
                        }
                    }
                    val latestVersion = versionRows.orEmpty()
                        .mapNotNull(::mapVersion)
                        .maxByOrNull { it.versionCode }

                    val snapshot = CatalogSnapshot(
                        genres = genres,
                        movies = movies,
                        series = series,
                        liveChannels = liveChannels,
                        musicTracks = musicTracks,
                        playlists = playlists,
                        latestVersion = latestVersion,
                        loadedFromNetwork = true,
                    )
                    cachedCatalog = snapshot
                    CatalogResult(snapshot = snapshot)
                }
            } catch (io: IOException) {
                CatalogResult(
                    snapshot = cachedCatalog ?: CatalogSnapshot(),
                    isOfflineError = true,
                    errorMessage = io.message ?: "No internet connection",
                )
            } catch (e: Exception) {
                CatalogResult(
                    snapshot = cachedCatalog ?: CatalogSnapshot(),
                    isOfflineError = false,
                    errorMessage = e.message ?: "Failed to load catalog",
                )
            }
        }

    suspend fun loadSeasonsAndEpisodes(seriesId: String): Pair<List<Season>, List<Episode>> =
        withContext(Dispatchers.IO) {
            try {
                coroutineScope {
                    val seasonsDef = async {
                        safeFetch("seasons", mapOf("select" to "*", "series_id" to "eq.$seriesId"))
                    }
                    val episodesDef = async {
                        safeFetch("episodes", mapOf("select" to "*", "series_id" to "eq.$seriesId"))
                    }
                    val seasons = seasonsDef.await().orEmpty()
                        .mapNotNull(::mapSeason)
                        .sortedBy { it.seasonNumber }

                    var episodes = episodesDef.await().orEmpty()
                        .mapNotNull(::mapEpisode)
                        .sortedBy { it.episodeNumber }

                    // If episodes table links solely by season_id without series_id column
                    if (episodes.isEmpty() && seasons.isNotEmpty()) {
                        val seasonIds = seasons.map { it.id }.joinToString(",")
                        val bySeasonRows = safeFetch(
                            "episodes",
                            mapOf("select" to "*", "season_id" to "in.($seasonIds)"),
                        )
                        episodes = bySeasonRows.orEmpty()
                            .mapNotNull(::mapEpisode)
                            .sortedBy { it.episodeNumber }
                    }
                    seasons to episodes
                }
            } catch (_: Exception) {
                emptyList<Season>() to emptyList()
            }
        }

    suspend fun checkLatestVersion(): AppVersionInfo? = withContext(Dispatchers.IO) {
        val rows = safeFetch("app_versions") ?: return@withContext null
        rows.mapNotNull(::mapVersion).maxByOrNull { it.versionCode }
    }

    private suspend fun safeFetch(
        table: String,
        params: Map<String, String> = mapOf("select" to "*"),
    ): List<Map<String, Any?>>? {
        return try {
            val response = api.getRows(table, params)
            if (response.isSuccessful) response.body().orEmpty()
            else null
        } catch (_: Exception) {
            null
        }
    }

    private fun groupJoin(
        rows: List<Map<String, Any?>>,
        parentKey: String,
        childKey: String,
        altParentKey: String? = null,
    ): Map<String, List<String>> {
        val result = mutableMapOf<String, MutableList<String>>()
        for (row in rows) {
            val parent = if (altParentKey != null) row.str(parentKey, altParentKey) else row.str(parentKey)
            val child = row.str(childKey)
            if (parent != null && child != null) {
                result.getOrPut(parent) { mutableListOf() }.add(child)
            }
        }
        return result
    }

    private fun mapGenre(row: Map<String, Any?>): Genre? {
        val id = row.str("id") ?: return null
        val fallback = row.str("name", "title").orEmpty()
        return Genre(
            id = id,
            nameEn = row.str("name_en", "title_en") ?: fallback,
            nameFr = row.str("name_fr", "title_fr") ?: fallback,
            nameAr = row.str("name_ar", "title_ar") ?: fallback,
            slug = row.str("slug").orEmpty(),
        )
    }

    private fun mapMovie(row: Map<String, Any?>): Movie? {
        val id = row.str("id") ?: return null
        val fallbackTitle = row.str("title", "name").orEmpty()
        val fallbackDesc = row.str("description", "overview", "synopsis").orEmpty()
        return Movie(
            id = id,
            titleEn = row.str("title_en") ?: fallbackTitle,
            titleFr = row.str("title_fr") ?: fallbackTitle,
            titleAr = row.str("title_ar") ?: fallbackTitle,
            descriptionEn = row.str("description_en") ?: fallbackDesc,
            descriptionFr = row.str("description_fr") ?: fallbackDesc,
            descriptionAr = row.str("description_ar") ?: fallbackDesc,
            posterUrl = row.str("poster_url", "poster", "thumbnail_url", "thumbnail", "image_url"),
            backdropUrl = row.str("backdrop_url", "backdrop", "banner_url", "cover_url"),
            logoUrl = row.str("logo_url", "logo"),
            videoUrl = row.str("video_url", "stream_url", "mp4_url", "url", "playback_url"),
            trailerUrl = row.str("trailer_url", "trailer"),
            releaseDate = row.str("release_date", "year", "released_at"),
            ageRating = row.str("age_rating", "rating_age", "content_rating", "maturity_rating"),
            durationMinutes = row.intVal("duration_minutes", "duration"),
            rating = row.doubleVal("rating", "imdb_rating", "vote_average"),
            isFeatured = row.bool("is_featured", "featured"),
            isTrending = row.bool("is_trending", "trending"),
            isPopular = row.bool("is_popular", "popular"),
            isNew = row.bool("is_new", "is_new_to_you", "new_to_you"),
            isComingSoon = row.bool("is_coming_soon", "coming_soon"),
            isEid = row.bool("is_eid", "eid", "is_eid_movie"),
        )
    }

    private fun mapSeries(row: Map<String, Any?>): Series? {
        val id = row.str("id") ?: return null
        val fallbackTitle = row.str("title", "name").orEmpty()
        val fallbackDesc = row.str("description", "overview", "synopsis").orEmpty()
        return Series(
            id = id,
            titleEn = row.str("title_en") ?: fallbackTitle,
            titleFr = row.str("title_fr") ?: fallbackTitle,
            titleAr = row.str("title_ar") ?: fallbackTitle,
            descriptionEn = row.str("description_en") ?: fallbackDesc,
            descriptionFr = row.str("description_fr") ?: fallbackDesc,
            descriptionAr = row.str("description_ar") ?: fallbackDesc,
            posterUrl = row.str("poster_url", "poster", "thumbnail_url", "thumbnail", "image_url"),
            backdropUrl = row.str("backdrop_url", "backdrop", "banner_url", "cover_url"),
            logoUrl = row.str("logo_url", "logo"),
            trailerUrl = row.str("trailer_url", "trailer"),
            releaseDate = row.str("release_date", "year", "first_air_date"),
            ageRating = row.str("age_rating", "rating_age", "content_rating", "maturity_rating"),
            rating = row.doubleVal("rating", "imdb_rating", "vote_average"),
            isFeatured = row.bool("is_featured", "featured"),
            isTrending = row.bool("is_trending", "trending"),
            isPopular = row.bool("is_popular", "popular"),
            isNew = row.bool("is_new", "is_new_to_you", "new_to_you"),
            isComingSoon = row.bool("is_coming_soon", "coming_soon"),
            isRamadan = row.bool("is_ramadan", "ramadan", "is_ramadan_series"),
        )
    }

    private fun mapSeason(row: Map<String, Any?>): Season? {
        val id = row.str("id") ?: return null
        val seriesId = row.str("series_id") ?: return null
        val fallbackTitle = row.str("title", "name").orEmpty()
        return Season(
            id = id,
            seriesId = seriesId,
            seasonNumber = row.intVal("season_number", "number") ?: 1,
            titleEn = row.str("title_en") ?: fallbackTitle,
            titleFr = row.str("title_fr") ?: fallbackTitle,
            titleAr = row.str("title_ar") ?: fallbackTitle,
            posterUrl = row.str("poster_url", "poster", "thumbnail_url"),
        )
    }

    private fun mapEpisode(row: Map<String, Any?>): Episode? {
        val id = row.str("id") ?: return null
        val seasonId = row.str("season_id").orEmpty()
        val seriesId = row.str("series_id").orEmpty()
        val fallbackTitle = row.str("title", "name").orEmpty()
        val fallbackDesc = row.str("description", "overview").orEmpty()
        return Episode(
            id = id,
            seasonId = seasonId,
            seriesId = seriesId,
            episodeNumber = row.intVal("episode_number", "number") ?: 1,
            titleEn = row.str("title_en") ?: fallbackTitle,
            titleFr = row.str("title_fr") ?: fallbackTitle,
            titleAr = row.str("title_ar") ?: fallbackTitle,
            descriptionEn = row.str("description_en") ?: fallbackDesc,
            descriptionFr = row.str("description_fr") ?: fallbackDesc,
            descriptionAr = row.str("description_ar") ?: fallbackDesc,
            thumbnailUrl = row.str("thumbnail_url", "thumbnail", "still_url", "poster_url", "image_url"),
            videoUrl = row.str("video_url", "stream_url", "mp4_url", "url", "playback_url"),
            durationMinutes = row.intVal("duration_minutes", "duration"),
        )
    }

    private fun mapLiveChannel(row: Map<String, Any?>): LiveChannel? {
        val id = row.str("id") ?: return null
        val fallbackTitle = row.str("title", "name").orEmpty()
        val fallbackDesc = row.str("description", "overview").orEmpty()
        return LiveChannel(
            id = id,
            titleEn = row.str("title_en", "name_en") ?: fallbackTitle,
            titleFr = row.str("title_fr", "name_fr") ?: fallbackTitle,
            titleAr = row.str("title_ar", "name_ar") ?: fallbackTitle,
            descriptionEn = row.str("description_en") ?: fallbackDesc,
            descriptionFr = row.str("description_fr") ?: fallbackDesc,
            descriptionAr = row.str("description_ar") ?: fallbackDesc,
            logoUrl = row.str("logo_url", "logo", "icon_url"),
            posterUrl = row.str("poster_url", "poster", "thumbnail_url", "thumbnail"),
            backdropUrl = row.str("backdrop_url", "backdrop", "banner_url"),
            streamUrl = row.str("stream_url", "m3u_url", "m3u8_url", "hls_url", "url"),
            ageRating = row.str("age_rating", "content_rating"),
            category = row.str("category", "group_title"),
            isFeatured = row.bool("is_featured", "featured"),
        )
    }

    private fun mapMusicTrack(row: Map<String, Any?>): MusicTrack? {
        val id = row.str("id") ?: return null
        val fallbackTitle = row.str("title", "name").orEmpty()
        return MusicTrack(
            id = id,
            titleEn = row.str("title_en") ?: fallbackTitle,
            titleFr = row.str("title_fr") ?: fallbackTitle,
            titleAr = row.str("title_ar") ?: fallbackTitle,
            artist = row.str("artist", "artist_name").orEmpty(),
            album = row.str("album", "album_name").orEmpty(),
            coverUrl = row.str("cover_url", "poster_url", "artwork_url", "thumbnail_url", "image_url"),
            audioUrl = row.str("audio_url", "mp3_url", "stream_url", "url"),
            durationSeconds = row.intVal("duration_seconds", "duration"),
            isFeatured = row.bool("is_featured", "featured"),
            isPopular = row.bool("is_popular", "popular"),
        )
    }

    private fun mapPlaylist(row: Map<String, Any?>): MusicPlaylist? {
        val id = row.str("id") ?: return null
        val fallbackTitle = row.str("title", "name").orEmpty()
        val fallbackDesc = row.str("description", "overview").orEmpty()
        return MusicPlaylist(
            id = id,
            titleEn = row.str("title_en", "name_en") ?: fallbackTitle,
            titleFr = row.str("title_fr", "name_fr") ?: fallbackTitle,
            titleAr = row.str("title_ar", "name_ar") ?: fallbackTitle,
            descriptionEn = row.str("description_en") ?: fallbackDesc,
            descriptionFr = row.str("description_fr") ?: fallbackDesc,
            descriptionAr = row.str("description_ar") ?: fallbackDesc,
            coverUrl = row.str("cover_url", "poster_url", "image_url", "thumbnail_url"),
        )
    }

    private fun mapVersion(row: Map<String, Any?>): AppVersionInfo? {
        val versionCode = row.intVal("version_code", "build_number") ?: return null
        val versionName = row.str("version_name", "version") ?: versionCode.toString()
        val fallbackNotes = row.str("release_notes", "whats_new", "notes").orEmpty()
        return AppVersionInfo(
            versionCode = versionCode,
            versionName = versionName,
            apkUrl = row.str("apk_url", "download_url", "update_url"),
            releaseDate = row.str("release_date", "created_at"),
            notesEn = row.str("release_notes_en", "notes_en", "whats_new_en") ?: fallbackNotes,
            notesFr = row.str("release_notes_fr", "notes_fr", "whats_new_fr") ?: fallbackNotes,
            notesAr = row.str("release_notes_ar", "notes_ar", "whats_new_ar") ?: fallbackNotes,
        )
    }
}
