package com.mytvonline.app.ui.screens.vod

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mytvonline.app.ui.components.AppTopBar
import com.mytvonline.app.ui.components.CategoryChip
import com.mytvonline.app.ui.components.EmptyStateScreen
import com.mytvonline.app.ui.components.MediaCard
import com.mytvonline.app.ui.components.SearchBar
import com.mytvonline.app.ui.screens.player.PlayerActivity
import com.mytvonline.app.ui.theme.DarkBackground

@Composable
fun VodScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCategory: (String) -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    viewModel: VodViewModel = hiltViewModel()
) {
    val vodItems by viewModel.vodItems.collectAsState(initial = emptyList())
    val categories by viewModel.categories.collectAsState(initial = emptyList())
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            AppTopBar(title = "Movies", onNavigateBack = onNavigateBack)
        },
        containerColor = DarkBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            SearchBar(
                query = searchQuery,
                onQueryChange = {
                    searchQuery = it
                    viewModel.search(it)
                },
                placeholder = "Search movies..."
            )

            if (categories.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        CategoryChip(
                            name = "All",
                            isSelected = selectedCategory == null,
                            onClick = {
                                selectedCategory = null
                                viewModel.loadAll()
                            }
                        )
                    }
                    items(categories) { category ->
                        CategoryChip(
                            name = category,
                            isSelected = selectedCategory == category,
                            onClick = {
                                selectedCategory = category
                                viewModel.loadByCategory(category)
                            }
                        )
                    }
                }
            }

            if (vodItems.isEmpty()) {
                EmptyStateScreen("No movies found")
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 140.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(vodItems) { vod ->
                        MediaCard(
                            name = vod.name,
                            posterUrl = vod.logoUrl,
                            rating = vod.rating,
                            year = vod.releaseDate,
                            isFavorite = vod.isFavorite,
                            onClick = {
                                val intent = Intent(context, PlayerActivity::class.java).apply {
                                    putExtra(PlayerActivity.EXTRA_STREAM_URL, vod.streamUrl)
                                    putExtra(PlayerActivity.EXTRA_STREAM_TITLE, vod.name)
                                    putExtra(PlayerActivity.EXTRA_STREAM_TYPE, "vod")
                                }
                                context.startActivity(intent)
                            },
                            onFavoriteClick = {
                                viewModel.toggleFavorite(vod)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VodCategoryScreen(
    category: String,
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    viewModel: VodViewModel = hiltViewModel()
) {
    val vodItems by viewModel.vodItems.collectAsState(initial = emptyList())
    val context = LocalContext.current

    Scaffold(
        topBar = {
            AppTopBar(title = category, onNavigateBack = onNavigateBack)
        },
        containerColor = DarkBackground
    ) { padding ->
        if (vodItems.isEmpty()) {
            EmptyStateScreen("No movies in this category")
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 140.dp),
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(vodItems) { vod ->
                    MediaCard(
                        name = vod.name,
                        posterUrl = vod.logoUrl,
                        rating = vod.rating,
                        year = vod.releaseDate,
                        isFavorite = vod.isFavorite,
                        onClick = {
                            val intent = Intent(context, PlayerActivity::class.java).apply {
                                putExtra(PlayerActivity.EXTRA_STREAM_URL, vod.streamUrl)
                                putExtra(PlayerActivity.EXTRA_STREAM_TITLE, vod.name)
                                putExtra(PlayerActivity.EXTRA_STREAM_TYPE, "vod")
                            }
                            context.startActivity(intent)
                        },
                        onFavoriteClick = {
                            viewModel.toggleFavorite(vod)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun VodDetailScreen(
    vodId: Long,
    onNavigateBack: () -> Unit
) {
    // Placeholder for VOD detail
    Scaffold(
        topBar = {
            AppTopBar(title = "Movie Details", onNavigateBack = onNavigateBack)
        },
        containerColor = DarkBackground
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            EmptyStateScreen("Movie details coming soon")
        }
    }
}
