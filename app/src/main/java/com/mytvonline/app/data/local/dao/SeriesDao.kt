package com.mytvonline.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mytvonline.app.data.model.Episode
import com.mytvonline.app.data.model.Season
import com.mytvonline.app.data.model.Series
import kotlinx.coroutines.flow.Flow

@Dao
interface SeriesDao {

    @Query("SELECT * FROM series WHERE playlistId = :playlistId ORDER BY name ASC")
    fun getSeriesByPlaylist(playlistId: Long): Flow<List<Series>>

    @Query("SELECT * FROM series WHERE playlistId = :playlistId AND categoryName = :category ORDER BY name ASC")
    fun getSeriesByCategory(playlistId: Long, category: String): Flow<List<Series>>

    @Query("SELECT DISTINCT categoryName FROM series WHERE playlistId = :playlistId ORDER BY categoryName ASC")
    fun getCategoriesByPlaylist(playlistId: Long): Flow<List<String>>

    @Query("SELECT * FROM series WHERE playlistId = :playlistId AND isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteSeries(playlistId: Long): Flow<List<Series>>

    @Query("SELECT * FROM series WHERE playlistId = :playlistId AND name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchSeries(playlistId: Long, query: String): Flow<List<Series>>

    @Query("SELECT * FROM series WHERE id = :id")
    suspend fun getSeriesById(id: Long): Series?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeries(series: List<Series>)

    @Update
    suspend fun updateSeries(series: Series)

    @Query("UPDATE series SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean)

    @Query("DELETE FROM series WHERE playlistId = :playlistId")
    suspend fun deleteSeriesByPlaylist(playlistId: Long)

    // Seasons
    @Query("SELECT * FROM series_seasons WHERE seriesId = :seriesId ORDER BY seasonNumber ASC")
    fun getSeasonsBySeriesId(seriesId: Int): Flow<List<Season>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeasons(seasons: List<Season>)

    @Query("DELETE FROM series_seasons WHERE seriesId = :seriesId")
    suspend fun deleteSeasonsBySeriesId(seriesId: Int)

    // Episodes
    @Query("SELECT * FROM series_episodes WHERE seriesId = :seriesId AND seasonNumber = :seasonNumber ORDER BY episodeNumber ASC")
    fun getEpisodesBySeason(seriesId: Int, seasonNumber: Int): Flow<List<Episode>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisodes(episodes: List<Episode>)

    @Query("UPDATE series_episodes SET watchPosition = :position WHERE id = :id")
    suspend fun updateEpisodeWatchPosition(id: Long, position: Long)

    @Query("DELETE FROM series_episodes WHERE seriesId = :seriesId")
    suspend fun deleteEpisodesBySeriesId(seriesId: Int)
}
