package com.mytvonline.app.ui.screens.epg

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mytvonline.app.data.model.Channel
import com.mytvonline.app.data.model.EpgProgram
import com.mytvonline.app.data.repository.ChannelRepository
import com.mytvonline.app.data.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class ChannelWithEpg(
    val channel: Channel,
    val currentProgram: EpgProgram? = null
)

@HiltViewModel
class EpgViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val channelRepository: ChannelRepository
) : ViewModel() {

    private val activePlaylist = playlistRepository.getActivePlaylistFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val channels: Flow<List<ChannelWithEpg>> = activePlaylist
        .flatMapLatest { playlist ->
            if (playlist != null) {
                channelRepository.getChannelsByPlaylist(playlist.id)
                    .map { channelList ->
                        channelList.map { channel ->
                            val program = if (channel.epgChannelId.isNotEmpty()) {
                                channelRepository.getCurrentProgram(channel.epgChannelId)
                            } else null
                            ChannelWithEpg(channel = channel, currentProgram = program)
                        }
                    }
            } else {
                flowOf(emptyList())
            }
        }
}
