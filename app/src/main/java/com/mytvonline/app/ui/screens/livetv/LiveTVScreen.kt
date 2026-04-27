package com.mytvonline.app.ui.screens.livetv

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.mytvonline.app.ui.components.ChannelCard
import com.mytvonline.app.ui.components.EmptyStateScreen
import com.mytvonline.app.ui.components.LoadingScreen
import com.mytvonline.app.ui.components.SearchBar
import com.mytvonline.app.ui.screens.player.PlayerActivity
import com.mytvonline.app.ui.theme.DarkBackground

@Composable
fun LiveTVScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCategory: (String) -> Unit,
    viewModel: LiveTVViewModel = hiltViewModel()
) {
    val channels by viewModel.channels.collectAsState(initial = emptyList())
    val categories by viewModel.categories.collectAsState(initial = emptyList())
    val isLoading by viewModel.isLoading.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            AppTopBar(title = "Live TV", onNavigateBack = onNavigateBack)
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
                placeholder = "Search channels..."
            )

            // Categories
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
                                viewModel.loadAllChannels()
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

            when {
                isLoading -> LoadingScreen()
                channels.isEmpty() -> EmptyStateScreen("No channels found")
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(channels) { channel ->
                            ChannelCard(
                                name = channel.name,
                                logoUrl = channel.logoUrl,
                                categoryName = channel.categoryName,
                                isFavorite = channel.isFavorite,
                                onClick = {
                                    viewModel.onChannelClicked(channel)
                                    val intent = Intent(context, PlayerActivity::class.java).apply {
                                        putExtra(PlayerActivity.EXTRA_STREAM_URL, channel.streamUrl)
                                        putExtra(PlayerActivity.EXTRA_STREAM_TITLE, channel.name)
                                        putExtra(PlayerActivity.EXTRA_STREAM_TYPE, "live")
                                    }
                                    context.startActivity(intent)
                                },
                                onFavoriteClick = {
                                    viewModel.toggleFavorite(channel)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveTVCategoryScreen(
    category: String,
    onNavigateBack: () -> Unit,
    viewModel: LiveTVViewModel = hiltViewModel()
) {
    val channels by viewModel.channels.collectAsState(initial = emptyList())
    val context = LocalContext.current

    Scaffold(
        topBar = {
            AppTopBar(title = category, onNavigateBack = onNavigateBack)
        },
        containerColor = DarkBackground
    ) { padding ->
        if (channels.isEmpty()) {
            EmptyStateScreen("No channels in this category")
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(channels) { channel ->
                    ChannelCard(
                        name = channel.name,
                        logoUrl = channel.logoUrl,
                        categoryName = channel.categoryName,
                        isFavorite = channel.isFavorite,
                        onClick = {
                            viewModel.onChannelClicked(channel)
                            val intent = Intent(context, PlayerActivity::class.java).apply {
                                putExtra(PlayerActivity.EXTRA_STREAM_URL, channel.streamUrl)
                                putExtra(PlayerActivity.EXTRA_STREAM_TITLE, channel.name)
                                putExtra(PlayerActivity.EXTRA_STREAM_TYPE, "live")
                            }
                            context.startActivity(intent)
                        },
                        onFavoriteClick = {
                            viewModel.toggleFavorite(channel)
                        }
                    )
                }
            }
        }
    }
}
