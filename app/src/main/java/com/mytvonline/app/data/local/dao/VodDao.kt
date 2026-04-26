package com.mytvonline.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mytvonline.app.data.model.VodItem
import kotlinx.coroutines.flow.Flow

@Dao
interface VodDao {

    @Query("SELECT * FROM vod_items WHERE playlistId = :playlistId ORDER BY name ASC")
    fun getVodByPlaylist(playlistId: Long): Flow<List<VodItem>>

    @Query("SELECT * FROM vod_items WHERE playlistId = :playlistId AND categoryName = :category ORDER BY name ASC")
    fun getVodByCategory(playlistId: Long, category: String): Flow<List<VodItem>>

    @Query("SELECT DISTINCT categoryName FROM vod_items WHERE playlistId = :playlistId ORDER BY categoryName ASC")
    fun getCategoriesByPlaylist(playlistId: Long): Flow<List<String>>

    @Query("SELECT * FROM vod_items WHERE playlistId = :playlistId AND isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteVod(playlistId: Long): Flow<List<VodItem>>

    @Query("SELECT * FROM vod_items WHERE playlistId = :playlistId AND name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchVod(playlistId: Long, query: String): Flow<List<VodItem>>

    @Query("SELECT * FROM vod_items WHERE playlistId = :playlistId AND lastWatched > 0 ORDER BY lastWatched DESC LIMIT :limit")
    fun getRecentlyWatchedVod(playlistId: Long, limit: Int = 20): Flow<List<VodItem>>

    @Query("SELECT * FROM vod_items WHERE id = :id")
    suspend fun getVodById(id: Long): VodItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVodItems(items: List<VodItem>)

    @Update
    suspend fun updateVodItem(item: VodItem)

    @Query("UPDATE vod_items SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE vod_items SET lastWatched = :timestamp, watchPosition = :position WHERE id = :id")
    suspend fun updateWatchProgress(id: Long, timestamp: Long = System.currentTimeMillis(), position: Long = 0)

    @Query("DELETE FROM vod_items WHERE playlistId = :playlistId")
    suspend fun deleteVodByPlaylist(playlistId: Long)
}
