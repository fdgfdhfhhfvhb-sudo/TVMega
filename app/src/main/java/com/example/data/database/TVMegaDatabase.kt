package com.example.data.database

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

/**
 * Strictly profile-scoped Watchlist entry.
 * Initial state for every new profile is EMPTY — no fake/default items are ever inserted.
 */
@Entity(
    tableName = "watchlist",
    primaryKeys = ["profileId", "contentType", "contentId"],
)
data class WatchlistEntity(
    val profileId: String,
    val contentId: String,
    val contentType: String,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val badge: String?,
    val addedAt: Long = System.currentTimeMillis(),
)

/**
 * Strictly profile-scoped Watch History entry.
 * Initial state for every new profile is EMPTY.
 * Only written once media playback ACTUALLY starts (never when merely opening a details screen).
 */
@Entity(
    tableName = "watch_history",
    primaryKeys = ["profileId", "contentType", "contentId"],
)
data class WatchHistoryEntity(
    val profileId: String,
    val contentId: String,
    val contentType: String,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val positionMs: Long,
    val durationMs: Long,
    val episodeId: String? = null,
    val episodeNumber: Int? = null,
    val seasonNumber: Int? = null,
    val lastWatchedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "favorite_music",
    primaryKeys = ["profileId", "trackId"],
)
data class FavoriteMusicEntity(
    val profileId: String,
    val trackId: String,
    val titleEn: String,
    val titleFr: String,
    val titleAr: String,
    val artist: String,
    val album: String,
    val coverUrl: String?,
    val audioUrl: String?,
    val durationSeconds: Int?,
    val addedAt: Long = System.currentTimeMillis(),
)

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlist WHERE profileId = :profileId ORDER BY addedAt DESC")
    fun observeWatchlist(profileId: String): Flow<List<WatchlistEntity>>

    @Query(
        "SELECT EXISTS(SELECT 1 FROM watchlist WHERE profileId = :profileId AND contentId = :contentId AND contentType = :contentType)",
    )
    fun isInWatchlist(profileId: String, contentId: String, contentType: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: WatchlistEntity)

    @Query(
        "DELETE FROM watchlist WHERE profileId = :profileId AND contentId = :contentId AND contentType = :contentType",
    )
    suspend fun delete(profileId: String, contentId: String, contentType: String)
}

@Dao
interface WatchHistoryDao {
    @Query("SELECT * FROM watch_history WHERE profileId = :profileId ORDER BY lastWatchedAt DESC")
    fun observeHistory(profileId: String): Flow<List<WatchHistoryEntity>>

    @Query(
        "SELECT * FROM watch_history WHERE profileId = :profileId AND positionMs > 0 AND durationMs > 0 ORDER BY lastWatchedAt DESC",
    )
    fun observeContinueWatching(profileId: String): Flow<List<WatchHistoryEntity>>

    @Query(
        "SELECT * FROM watch_history WHERE profileId = :profileId AND contentId = :contentId AND contentType = :contentType LIMIT 1",
    )
    suspend fun getEntry(profileId: String, contentId: String, contentType: String): WatchHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: WatchHistoryEntity)

    @Query(
        "DELETE FROM watch_history WHERE profileId = :profileId AND contentId = :contentId AND contentType = :contentType",
    )
    suspend fun delete(profileId: String, contentId: String, contentType: String)

    @Query("DELETE FROM watch_history WHERE profileId = :profileId")
    suspend fun clearProfileHistory(profileId: String)
}

@Dao
interface FavoriteMusicDao {
    @Query("SELECT * FROM favorite_music WHERE profileId = :profileId ORDER BY addedAt DESC")
    fun observeFavorites(profileId: String): Flow<List<FavoriteMusicEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_music WHERE profileId = :profileId AND trackId = :trackId)")
    fun isFavorite(profileId: String, trackId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: FavoriteMusicEntity)

    @Query("DELETE FROM favorite_music WHERE profileId = :profileId AND trackId = :trackId")
    suspend fun delete(profileId: String, trackId: String)
}

@Database(
    entities = [
        WatchlistEntity::class,
        WatchHistoryEntity::class,
        FavoriteMusicEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class TVMegaDatabase : RoomDatabase() {
    abstract fun watchlistDao(): WatchlistDao
    abstract fun watchHistoryDao(): WatchHistoryDao
    abstract fun favoriteMusicDao(): FavoriteMusicDao

    companion object {
        @Volatile
        private var INSTANCE: TVMegaDatabase? = null

        fun getInstance(context: Context): TVMegaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TVMegaDatabase::class.java,
                    "tvmega_local.db",
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
