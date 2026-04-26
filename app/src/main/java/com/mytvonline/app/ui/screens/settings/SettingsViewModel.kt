package com.mytvonline.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import com.mytvonline.app.data.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository
) : ViewModel() {
    val activePlaylist = playlistRepository.getActivePlaylistFlow()
}
