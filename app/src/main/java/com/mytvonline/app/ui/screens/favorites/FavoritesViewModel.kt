package com.mytvonline.app.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mytvonline.app.data.model.Channel
import com.mytvonline.app.data.model.Series
import com.mytvonline.app.data.model.VodItem
import com.mytvonline.app.data.repository.ChannelRepository
import com.mytvonline.app.data.repository.PlaylistRepository
import com.mytvonline.app.data.repository.SeriesRepository
import com.mytvonline.app.data.repository.VodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val channelRepository: ChannelRepository,
    private val vodRepository: VodRepository,
    private val seriesRepository: SeriesRepository
) : ViewModel() {

    private val activePlaylist = playlistRepository.getActivePlaylistFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val favoriteChannels: Flow<List<Channel>> = activePlaylist
        .flatMapLatest { playlist ->
            if (playlist != null) channelRepository.getFavoriteChannels(playlist.id)
            else flowOf(emptyList())
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    val favoriteVod: Flow<List<VodItem>> = activePlaylist
        .flatMapLatest { playlist ->
            if (playlist != null) vodRepository.getFavoriteVod(playlist.id)
            else flowOf(emptyList())
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    val favoriteSeries: Flow<List<Series>> = activePlaylist
        .flatMapLatest { playlist ->
            if (playlist != null) seriesRepository.getFavoriteSeries(playlist.id)
            else flowOf(emptyList())
        }

    fun toggleChannelFavorite(channel: Channel) {
        viewModelScope.launch { channelRepository.toggleFavorite(channel) }
    }

    fun toggleVodFavorite(vodItem: VodItem) {
        viewModelScope.launch { vodRepository.toggleFavorite(vodItem) }
    }

    fun toggleSeriesFavorite(series: Series) {
        viewModelScope.launch { seriesRepository.toggleFavorite(series) }
    }
}
