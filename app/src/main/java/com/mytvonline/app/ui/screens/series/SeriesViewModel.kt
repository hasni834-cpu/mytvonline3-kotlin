package com.mytvonline.app.ui.screens.series

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mytvonline.app.data.model.Series
import com.mytvonline.app.data.repository.PlaylistRepository
import com.mytvonline.app.data.repository.SeriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SeriesViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val seriesRepository: SeriesRepository
) : ViewModel() {

    private val activePlaylist = playlistRepository.getActivePlaylistFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _seriesSource = MutableStateFlow<SeriesSource>(SeriesSource.All)

    @OptIn(ExperimentalCoroutinesApi::class)
    val seriesList: Flow<List<Series>> = activePlaylist
        .flatMapLatest { playlist ->
            if (playlist != null) {
                _seriesSource.flatMapLatest { source ->
                    when (source) {
                        is SeriesSource.All ->
                            seriesRepository.getSeriesByPlaylist(playlist.id)
                        is SeriesSource.Category ->
                            seriesRepository.getSeriesByCategory(playlist.id, source.name)
                        is SeriesSource.Search ->
                            seriesRepository.searchSeries(playlist.id, source.query)
                    }
                }
            } else {
                flowOf(emptyList())
            }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    val categories: Flow<List<String>> = activePlaylist
        .flatMapLatest { playlist ->
            if (playlist != null) {
                seriesRepository.getCategories(playlist.id)
            } else {
                flowOf(emptyList())
            }
        }

    fun loadAll() {
        _seriesSource.value = SeriesSource.All
    }

    fun loadByCategory(category: String) {
        _seriesSource.value = SeriesSource.Category(category)
    }

    fun search(query: String) {
        if (query.isNotEmpty()) {
            _seriesSource.value = SeriesSource.Search(query)
        } else {
            _seriesSource.value = SeriesSource.All
        }
    }

    fun toggleFavorite(series: Series) {
        viewModelScope.launch {
            seriesRepository.toggleFavorite(series)
        }
    }

    private sealed class SeriesSource {
        data object All : SeriesSource()
        data class Category(val name: String) : SeriesSource()
        data class Search(val query: String) : SeriesSource()
    }
}
