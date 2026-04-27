package com.mytvonline.app.data.repository

import com.mytvonline.app.data.local.dao.ChannelDao
import com.mytvonline.app.data.local.dao.PlaylistDao
import com.mytvonline.app.data.local.dao.SeriesDao
import com.mytvonline.app.data.local.dao.VodDao
import com.mytvonline.app.data.model.Channel
import com.mytvonline.app.data.model.Playlist
import com.mytvonline.app.data.model.PlaylistType
import com.mytvonline.app.data.model.Series
import com.mytvonline.app.data.model.VodItem
import com.mytvonline.app.data.remote.M3UParser
import com.mytvonline.app.data.remote.XtreamApi
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaylistRepository @Inject constructor(
    private val playlistDao: PlaylistDao,
    private val channelDao: ChannelDao,
    private val vodDao: VodDao,
    private val seriesDao: SeriesDao,
    private val xtreamApi: XtreamApi,
    private val m3uParser: M3UParser
) {
    fun getAllPlaylists(): Flow<List<Playlist>> = playlistDao.getAllPlaylists()

    fun getActivePlaylistFlow(): Flow<Playlist?> = playlistDao.getActivePlaylistFlow()

    suspend fun getActivePlaylist(): Playlist? = playlistDao.getActivePlaylist()

    suspend fun getPlaylistById(id: Long): Playlist? = playlistDao.getPlaylistById(id)

    suspend fun addPlaylist(playlist: Playlist): Long {
        val id = playlistDao.insertPlaylist(playlist)
        playlistDao.deactivateAllPlaylists()
        playlistDao.activatePlaylist(id)
        return id
    }

    suspend fun updatePlaylist(playlist: Playlist) = playlistDao.updatePlaylist(playlist)

    suspend fun deletePlaylist(playlist: Playlist) {
        channelDao.deleteChannelsByPlaylist(playlist.id)
        vodDao.deleteVodByPlaylist(playlist.id)
        seriesDao.deleteSeriesByPlaylist(playlist.id)
        playlistDao.deletePlaylist(playlist)
    }

    suspend fun activatePlaylist(id: Long) {
        playlistDao.deactivateAllPlaylists()
        playlistDao.activatePlaylist(id)
    }

    suspend fun connectAndLoadPlaylist(playlist: Playlist): Result<Unit> {
        return try {
            when (playlist.type) {
                PlaylistType.XTREAM_CODES -> loadXtreamPlaylist(playlist)
                PlaylistType.M3U -> loadM3UPlaylist(playlist)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun loadXtreamPlaylist(playlist: Playlist) {
        val baseUrl = "${playlist.serverUrl}/player_api.php"

        val authResponse = xtreamApi.authenticate(
            url = baseUrl,
            username = playlist.username,
            password = playlist.password
        )

        val updatedPlaylist = playlist.copy(
            expirationDate = authResponse.userInfo?.expDate ?: "",
            maxConnections = authResponse.userInfo?.maxConnections ?: "",
            serverInfo = "${authResponse.serverInfo?.url}:${authResponse.serverInfo?.port}"
        )
        playlistDao.updatePlaylist(updatedPlaylist)

        // Load live streams
        val liveStreams = xtreamApi.getLiveStreams(
            url = baseUrl,
            username = playlist.username,
            password = playlist.password
        )
        val liveCategories = xtreamApi.getLiveCategories(
            url = baseUrl,
            username = playlist.username,
            password = playlist.password
        )
        val categoryMap = liveCategories.associate { it.categoryId to it.categoryName }

        val channels = liveStreams.map { stream ->
            Channel(
                playlistId = playlist.id,
                streamId = stream.streamId ?: 0,
                name = stream.name ?: "Unknown",
                streamUrl = "${playlist.serverUrl}/live/${playlist.username}/${playlist.password}/${stream.streamId}.m3u8",
                logoUrl = stream.streamIcon ?: "",
                categoryId = stream.categoryId ?: "",
                categoryName = categoryMap[stream.categoryId] ?: "",
                epgChannelId = stream.epgChannelId ?: "",
                streamType = stream.streamType ?: "live"
            )
        }
        channelDao.deleteChannelsByPlaylist(playlist.id)
        channelDao.insertChannels(channels)

        // Load VOD
        val vodStreams = xtreamApi.getVodStreams(
            url = baseUrl,
            username = playlist.username,
            password = playlist.password
        )
        val vodCategories = xtreamApi.getVodCategories(
            url = baseUrl,
            username = playlist.username,
            password = playlist.password
        )
        val vodCategoryMap = vodCategories.associate { it.categoryId to it.categoryName }

        val vodItems = vodStreams.map { stream ->
            VodItem(
                playlistId = playlist.id,
                streamId = stream.streamId ?: 0,
                name = stream.name ?: "Unknown",
                streamUrl = "${playlist.serverUrl}/movie/${playlist.username}/${playlist.password}/${stream.streamId}.${stream.containerExtension ?: "mp4"}",
                logoUrl = stream.streamIcon ?: "",
                categoryId = stream.categoryId ?: "",
                categoryName = vodCategoryMap[stream.categoryId] ?: "",
                containerExtension = stream.containerExtension ?: "",
                rating = stream.rating ?: ""
            )
        }
        vodDao.deleteVodByPlaylist(playlist.id)
        vodDao.insertVodItems(vodItems)

        // Load Series
        val seriesList = xtreamApi.getSeriesList(
            url = baseUrl,
            username = playlist.username,
            password = playlist.password
        )
        val seriesCategories = xtreamApi.getSeriesCategories(
            url = baseUrl,
            username = playlist.username,
            password = playlist.password
        )
        val seriesCategoryMap = seriesCategories.associate { it.categoryId to it.categoryName }

        val seriesItems = seriesList.map { s ->
            Series(
                playlistId = playlist.id,
                seriesId = s.seriesId ?: 0,
                name = s.name ?: "Unknown",
                coverUrl = s.cover ?: "",
                categoryId = s.categoryId ?: "",
                categoryName = seriesCategoryMap[s.categoryId] ?: "",
                plot = s.plot ?: "",
                cast = s.cast ?: "",
                director = s.director ?: "",
                genre = s.genre ?: "",
                releaseDate = s.releaseDate ?: "",
                rating = s.rating ?: ""
            )
        }
        seriesDao.deleteSeriesByPlaylist(playlist.id)
        seriesDao.insertSeries(seriesItems)
    }

    private suspend fun loadM3UPlaylist(playlist: Playlist) {
        val result = m3uParser.parseM3UFromUrl(playlist.m3uUrl, playlist.id)
        channelDao.deleteChannelsByPlaylist(playlist.id)
        channelDao.insertChannels(result.channels)
        vodDao.deleteVodByPlaylist(playlist.id)
        vodDao.insertVodItems(result.vodItems)
    }
}
