package com.mytvonline.app.data.repository

import com.mytvonline.app.data.local.dao.VodDao
import com.mytvonline.app.data.model.VodItem
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VodRepository @Inject constructor(
    private val vodDao: VodDao
) {
    fun getVodByPlaylist(playlistId: Long): Flow<List<VodItem>> =
        vodDao.getVodByPlaylist(playlistId)

    fun getVodByCategory(playlistId: Long, category: String): Flow<List<VodItem>> =
        vodDao.getVodByCategory(playlistId, category)

    fun getCategories(playlistId: Long): Flow<List<String>> =
        vodDao.getCategoriesByPlaylist(playlistId)

    fun getFavoriteVod(playlistId: Long): Flow<List<VodItem>> =
        vodDao.getFavoriteVod(playlistId)

    fun searchVod(playlistId: Long, query: String): Flow<List<VodItem>> =
        vodDao.searchVod(playlistId, query)

    fun getRecentlyWatched(playlistId: Long): Flow<List<VodItem>> =
        vodDao.getRecentlyWatchedVod(playlistId)

    suspend fun getVodById(id: Long): VodItem? = vodDao.getVodById(id)

    suspend fun toggleFavorite(vodItem: VodItem) {
        vodDao.setFavorite(vodItem.id, !vodItem.isFavorite)
    }

    suspend fun updateWatchProgress(vodId: Long, position: Long) {
        vodDao.updateWatchProgress(vodId, position = position)
    }
}
