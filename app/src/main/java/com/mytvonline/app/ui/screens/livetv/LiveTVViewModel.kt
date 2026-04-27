package com.mytvonline.app.ui.screens.livetv

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mytvonline.app.data.model.Channel
import com.mytvonline.app.data.repository.ChannelRepository
import com.mytvonline.app.data.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LiveTVViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val channelRepository: ChannelRepository
) : ViewModel() {

    private val activePlaylist = playlistRepository.getActivePlaylistFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _channelSource = MutableStateFlow<ChannelSource>(ChannelSource.All)

    @OptIn(ExperimentalCoroutinesApi::class)
    val channels: Flow<List<Channel>> = activePlaylist
        .flatMapLatest { playlist ->
            if (playlist != null) {
                _channelSource.flatMapLatest { source ->
                    when (source) {
                        is ChannelSource.All ->
                            channelRepository.getChannelsByPlaylist(playlist.id)
                        is ChannelSource.Category ->
                            channelRepository.getChannelsByCategory(playlist.id, source.name)
                        is ChannelSource.Search ->
                            channelRepository.searchChannels(playlist.id, source.query)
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
                channelRepository.getCategories(playlist.id)
            } else {
                flowOf(emptyList())
            }
        }

    fun loadAllChannels() {
        _channelSource.value = ChannelSource.All
    }

    fun loadByCategory(category: String) {
        _channelSource.value = ChannelSource.Category(category)
    }

    fun search(query: String) {
        if (query.isNotEmpty()) {
            _channelSource.value = ChannelSource.Search(query)
        } else {
            _channelSource.value = ChannelSource.All
        }
    }

    fun toggleFavorite(channel: Channel) {
        viewModelScope.launch {
            channelRepository.toggleFavorite(channel)
        }
    }

    fun onChannelClicked(channel: Channel) {
        viewModelScope.launch {
            channelRepository.updateLastWatched(channel.id)
        }
    }

    private sealed class ChannelSource {
        data object All : ChannelSource()
        data class Category(val name: String) : ChannelSource()
        data class Search(val query: String) : ChannelSource()
    }
}
