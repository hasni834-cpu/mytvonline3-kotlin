package com.mytvonline.app.ui.screens.splash

import androidx.lifecycle.ViewModel
import com.mytvonline.app.data.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository
) : ViewModel() {

    suspend fun hasActivePlaylist(): Boolean {
        return playlistRepository.getActivePlaylist() != null
    }
}
