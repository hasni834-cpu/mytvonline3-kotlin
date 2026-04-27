package com.mytvonline.app.ui.screens.vod

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mytvonline.app.data.model.VodItem
import com.mytvonline.app.data.repository.PlaylistRepository
import com.mytvonline.app.data.repository.VodRepository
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
class VodViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val vodRepository: VodRepository
) : ViewModel() {

    private val activePlaylist = playlistRepository.getActivePlaylistFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _vodSource = MutableStateFlow<VodSource>(VodSource.All)

    @OptIn(ExperimentalCoroutinesApi::class)
    val vodItems: Flow<List<VodItem>> = activePlaylist
        .flatMapLatest { playlist ->
            if (playlist != null) {
                _vodSource.flatMapLatest { source ->
                    when (source) {
                        is VodSource.All ->
                            vodRepository.getVodByPlaylist(playlist.id)
                        is VodSource.Category ->
                            vodRepository.getVodByCategory(playlist.id, source.name)
                        is VodSource.Search ->
                            vodRepository.searchVod(playlist.id, source.query)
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
                vodRepository.getCategories(playlist.id)
            } else {
                flowOf(emptyList())
            }
        }

    fun loadAll() {
        _vodSource.value = VodSource.All
    }

    fun loadByCategory(category: String) {
        _vodSource.value = VodSource.Category(category)
    }

    fun search(query: String) {
        if (query.isNotEmpty()) {
            _vodSource.value = VodSource.Search(query)
        } else {
            _vodSource.value = VodSource.All
        }
    }

    fun toggleFavorite(vodItem: VodItem) {
        viewModelScope.launch {
            vodRepository.toggleFavorite(vodItem)
        }
    }

    private sealed class VodSource {
        data object All : VodSource()
        data class Category(val name: String) : VodSource()
        data class Search(val query: String) : VodSource()
    }
}
