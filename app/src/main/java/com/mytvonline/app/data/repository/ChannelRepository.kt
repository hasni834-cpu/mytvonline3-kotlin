package com.mytvonline.app.data.repository

import com.mytvonline.app.data.local.dao.ChannelDao
import com.mytvonline.app.data.local.dao.EpgDao
import com.mytvonline.app.data.model.Channel
import com.mytvonline.app.data.model.EpgProgram
import com.mytvonline.app.data.model.Playlist
import com.mytvonline.app.data.model.PlaylistType
import com.mytvonline.app.data.remote.XtreamApi
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChannelRepository @Inject constructor(
    private val channelDao: ChannelDao,
    private val epgDao: EpgDao,
    private val xtreamApi: XtreamApi
) {
    fun getChannelsByPlaylist(playlistId: Long): Flow<List<Channel>> =
        channelDao.getChannelsByPlaylist(playlistId)

    fun getChannelsByCategory(playlistId: Long, category: String): Flow<List<Channel>> =
        channelDao.getChannelsByCategory(playlistId, category)

    fun getCategories(playlistId: Long): Flow<List<String>> =
        channelDao.getCategoriesByPlaylist(playlistId)

    fun getFavoriteChannels(playlistId: Long): Flow<List<Channel>> =
        channelDao.getFavoriteChannels(playlistId)

    fun searchChannels(playlistId: Long, query: String): Flow<List<Channel>> =
        channelDao.searchChannels(playlistId, query)

    fun getRecentlyWatched(playlistId: Long): Flow<List<Channel>> =
        channelDao.getRecentlyWatchedChannels(playlistId)

    suspend fun getChannelById(id: Long): Channel? = channelDao.getChannelById(id)

    suspend fun toggleFavorite(channel: Channel) {
        channelDao.setFavorite(channel.id, !channel.isFavorite)
    }

    suspend fun updateLastWatched(channelId: Long) {
        channelDao.updateLastWatched(channelId)
    }

    suspend fun loadEpg(channel: Channel, playlist: Playlist) {
        if (playlist.type == PlaylistType.XTREAM_CODES && channel.streamId > 0) {
            try {
                val baseUrl = "${playlist.serverUrl}/player_api.php"
                val epgResponse = xtreamApi.getShortEpg(
                    url = baseUrl,
                    username = playlist.username,
                    password = playlist.password,
                    streamId = channel.streamId
                )
                val programs = epgResponse.epgListings?.map { listing ->
                    EpgProgram(
                        channelId = channel.epgChannelId,
                        title = listing.title ?: "",
                        description = listing.description ?: "",
                        startTime = (listing.startTimestamp ?: 0) * 1000,
                        endTime = (listing.stopTimestamp ?: 0) * 1000,
                        language = listing.lang ?: "",
                        hasArchive = (listing.hasArchive ?: 0) == 1
                    )
                } ?: emptyList()

                epgDao.deleteProgramsByChannel(channel.epgChannelId)
                epgDao.insertPrograms(programs)
            } catch (_: Exception) {
                // EPG loading failure is non-critical
            }
        }
    }

    fun getUpcomingPrograms(channelId: String): Flow<List<EpgProgram>> =
        epgDao.getUpcomingPrograms(channelId)

    suspend fun getCurrentProgram(channelId: String): EpgProgram? =
        epgDao.getCurrentProgram(channelId)
}
