package com.mytvonline.app.ui.screens.series

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mytvonline.app.data.model.Episode
import com.mytvonline.app.data.model.Season
import com.mytvonline.app.data.model.Series
import com.mytvonline.app.data.repository.PlaylistRepository
import com.mytvonline.app.data.repository.SeriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SeriesDetailViewModel @Inject constructor(
    private val seriesRepository: SeriesRepository,
    private val playlistRepository: PlaylistRepository
) : ViewModel() {

    private val _series = MutableStateFlow<Series?>(null)
    val series: StateFlow<Series?> = _series.asStateFlow()

    private val _selectedSeriesId = MutableStateFlow(0)
    private val _selectedSeasonNumber = MutableStateFlow(1)

    val seasons: Flow<List<Season>> = _selectedSeriesId
        .flatMapLatest { seriesId ->
            if (seriesId > 0) {
                seriesRepository.getSeasons(seriesId)
            } else {
                flowOf(emptyList())
            }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    val episodes: Flow<List<Episode>> = _selectedSeriesId
        .flatMapLatest { seriesId ->
            _selectedSeasonNumber.flatMapLatest { seasonNumber ->
                if (seriesId > 0) {
                    seriesRepository.getEpisodes(seriesId, seasonNumber)
                } else {
                    flowOf(emptyList())
                }
            }
        }

    fun loadSeries(seriesId: Long) {
        viewModelScope.launch {
            val s = seriesRepository.getSeriesById(seriesId)
            _series.value = s
            if (s != null) {
                _selectedSeriesId.value = s.seriesId
                val playlist = playlistRepository.getActivePlaylist()
                if (playlist != null) {
                    seriesRepository.loadSeriesDetails(s, playlist)
                }
            }
        }
    }

    fun loadEpisodes(seriesId: Int, seasonNumber: Int) {
        _selectedSeriesId.value = seriesId
        _selectedSeasonNumber.value = seasonNumber
    }
}
