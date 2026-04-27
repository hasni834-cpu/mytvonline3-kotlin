package com.mytvonline.app.ui.screens.favorites

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mytvonline.app.ui.components.AppTopBar
import com.mytvonline.app.ui.components.ChannelCard
import com.mytvonline.app.ui.components.EmptyStateScreen
import com.mytvonline.app.ui.components.MediaCard
import com.mytvonline.app.ui.screens.player.PlayerActivity
import com.mytvonline.app.ui.theme.DarkBackground

@Composable
fun FavoritesScreen(
    onNavigateBack: () -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel()
) {
    val favoriteChannels by viewModel.favoriteChannels.collectAsState(initial = emptyList())
    val favoriteVod by viewModel.favoriteVod.collectAsState(initial = emptyList())
    val favoriteSeries by viewModel.favoriteSeries.collectAsState(initial = emptyList())
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Channels", "Movies", "Series")
    val context = LocalContext.current

    Scaffold(
        topBar = {
            AppTopBar(title = "Favorites", onNavigateBack = onNavigateBack)
        },
        containerColor = DarkBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = Color.White,
                edgePadding = 16.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                title,
                                color = if (selectedTab == index) Color.White else Color.Gray
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    if (favoriteChannels.isEmpty()) {
                        EmptyStateScreen("No favorite channels")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(favoriteChannels) { channel ->
                                ChannelCard(
                                    name = channel.name,
                                    logoUrl = channel.logoUrl,
                                    categoryName = channel.categoryName,
                                    isFavorite = true,
                                    onClick = {
                                        val intent = Intent(context, PlayerActivity::class.java).apply {
                                            putExtra(PlayerActivity.EXTRA_STREAM_URL, channel.streamUrl)
                                            putExtra(PlayerActivity.EXTRA_STREAM_TITLE, channel.name)
                                            putExtra(PlayerActivity.EXTRA_STREAM_TYPE, "live")
                                        }
                                        context.startActivity(intent)
                                    },
                                    onFavoriteClick = {
                                        viewModel.toggleChannelFavorite(channel)
                                    }
                                )
                            }
                        }
                    }
                }
                1 -> {
                    if (favoriteVod.isEmpty()) {
                        EmptyStateScreen("No favorite movies")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(favoriteVod) { vod ->
                                MediaCard(
                                    name = vod.name,
                                    posterUrl = vod.logoUrl,
                                    rating = vod.rating,
                                    isFavorite = true,
                                    onClick = {
                                        val intent = Intent(context, PlayerActivity::class.java).apply {
                                            putExtra(PlayerActivity.EXTRA_STREAM_URL, vod.streamUrl)
                                            putExtra(PlayerActivity.EXTRA_STREAM_TITLE, vod.name)
                                            putExtra(PlayerActivity.EXTRA_STREAM_TYPE, "vod")
                                        }
                                        context.startActivity(intent)
                                    },
                                    onFavoriteClick = {
                                        viewModel.toggleVodFavorite(vod)
                                    }
                                )
                            }
                        }
                    }
                }
                2 -> {
                    if (favoriteSeries.isEmpty()) {
                        EmptyStateScreen("No favorite series")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(favoriteSeries) { series ->
                                MediaCard(
                                    name = series.name,
                                    posterUrl = series.coverUrl,
                                    rating = series.rating,
                                    isFavorite = true,
                                    onClick = { /* Navigate to series detail */ },
                                    onFavoriteClick = {
                                        viewModel.toggleSeriesFavorite(series)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
