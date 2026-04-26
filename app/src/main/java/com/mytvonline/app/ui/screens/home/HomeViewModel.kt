package com.mytvonline.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mytvonline.app.data.model.Channel
import com.mytvonline.app.data.model.Playlist
import com.mytvonline.app.data.repository.ChannelRepository
import com.mytvonline.app.data.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val channelRepository: ChannelRepository
) : ViewModel() {

    val activePlaylist = playlistRepository.getActivePlaylistFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val recentChannels: Flow<List<Channel>> = activePlaylist
        .flatMapLatest { playlist ->
            if (playlist != null) {
                channelRepository.getRecentlyWatched(playlist.id)
            } else {
                flowOf(emptyList())
            }
        }
}
