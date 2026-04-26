package com.mytvonline.app.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mytvonline.app.data.model.Playlist
import com.mytvonline.app.data.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository
) : ViewModel() {

    val playlists = playlistRepository.getAllPlaylists()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun connectPlaylist(playlist: Playlist, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            playlistRepository.activatePlaylist(playlist.id)
            val result = playlistRepository.connectAndLoadPlaylist(playlist)

            result.fold(
                onSuccess = {
                    _isLoading.value = false
                    onSuccess()
                },
                onFailure = { e ->
                    _isLoading.value = false
                    _error.value = "Connection failed: ${e.message}"
                }
            )
        }
    }
}
