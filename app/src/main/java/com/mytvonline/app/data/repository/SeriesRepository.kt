package com.mytvonline.app.data.repository

import com.mytvonline.app.data.local.dao.SeriesDao
import com.mytvonline.app.data.model.Episode
import com.mytvonline.app.data.model.Playlist
import com.mytvonline.app.data.model.PlaylistType
import com.mytvonline.app.data.model.Season
import com.mytvonline.app.data.model.Series
import com.mytvonline.app.data.remote.XtreamApi
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SeriesRepository @Inject constructor(
    private val seriesDao: SeriesDao,
    private val xtreamApi: XtreamApi
) {
    fun getSeriesByPlaylist(playlistId: Long): Flow<List<Series>> =
        seriesDao.getSeriesByPlaylist(playlistId)

    fun getSeriesByCategory(playlistId: Long, category: String): Flow<List<Series>> =
        seriesDao.getSeriesByCategory(playlistId, category)

    fun getCategories(playlistId: Long): Flow<List<String>> =
        seriesDao.getCategoriesByPlaylist(playlistId)

    fun getFavoriteSeries(playlistId: Long): Flow<List<Series>> =
        seriesDao.getFavoriteSeries(playlistId)

    fun searchSeries(playlistId: Long, query: String): Flow<List<Series>> =
        seriesDao.searchSeries(playlistId, query)

    suspend fun getSeriesById(id: Long): Series? = seriesDao.getSeriesById(id)

    suspend fun toggleFavorite(series: Series) {
        seriesDao.setFavorite(series.id, !series.isFavorite)
    }

    fun getSeasons(seriesId: Int): Flow<List<Season>> =
        seriesDao.getSeasonsBySeriesId(seriesId)

    fun getEpisodes(seriesId: Int, seasonNumber: Int): Flow<List<Episode>> =
        seriesDao.getEpisodesBySeason(seriesId, seasonNumber)

    suspend fun loadSeriesDetails(series: Series, playlist: Playlist) {
        if (playlist.type == PlaylistType.XTREAM_CODES && series.seriesId > 0) {
            try {
                val baseUrl = "${playlist.serverUrl}/player_api.php"
                val seriesInfo = xtreamApi.getSeriesInfo(
                    url = baseUrl,
                    username = playlist.username,
                    password = playlist.password,
                    seriesId = series.seriesId
                )

                // Update series details
                val updatedSeries = series.copy(
                    plot = seriesInfo.info?.plot ?: series.plot,
                    cast = seriesInfo.info?.cast ?: series.cast,
                    director = seriesInfo.info?.director ?: series.director,
                    genre = seriesInfo.info?.genre ?: series.genre,
                    rating = seriesInfo.info?.rating ?: series.rating
                )
                seriesDao.updateSeries(updatedSeries)

                // Process episodes by season
                seriesDao.deleteSeasonsBySeriesId(series.seriesId)
                seriesDao.deleteEpisodesBySeriesId(series.seriesId)

                val seasons = mutableListOf<Season>()
                val episodes = mutableListOf<Episode>()

                seriesInfo.episodes?.forEach { (seasonNum, episodeList) ->
                    val seasonNumber = seasonNum.toIntOrNull() ?: return@forEach

                    seasons.add(
                        Season(
                            seriesId = series.seriesId,
                            seasonNumber = seasonNumber,
                            name = "Season $seasonNumber",
                            episodeCount = episodeList.size
                        )
                    )

                    episodeList.forEach { ep ->
                        episodes.add(
                            Episode(
                                seriesId = series.seriesId,
                                seasonNumber = seasonNumber,
                                episodeNumber = ep.episodeNum ?: 0,
                                name = ep.title ?: "Episode ${ep.episodeNum}",
                                streamUrl = "${playlist.serverUrl}/series/${playlist.username}/${playlist.password}/${ep.id}.${ep.containerExtension ?: "mp4"}",
                                containerExtension = ep.containerExtension ?: "",
                                plot = ep.info?.plot ?: "",
                                duration = ep.info?.duration ?: "",
                                coverUrl = ep.info?.movieImage ?: "",
                                rating = ep.info?.rating?.toString() ?: "",
                                releaseDate = ep.info?.releaseDate ?: ""
                            )
                        )
                    }
                }

                seriesDao.insertSeasons(seasons)
                seriesDao.insertEpisodes(episodes)
            } catch (_: Exception) {
                // Series detail loading failure is non-critical
            }
        }
    }

    suspend fun updateEpisodeWatchPosition(episodeId: Long, position: Long) {
        seriesDao.updateEpisodeWatchPosition(episodeId, position)
    }
}
