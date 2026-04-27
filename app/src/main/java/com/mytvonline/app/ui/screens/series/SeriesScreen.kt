package com.mytvonline.app.ui.screens.series

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.mytvonline.app.data.model.Episode
import com.mytvonline.app.ui.components.AppTopBar
import com.mytvonline.app.ui.components.CategoryChip
import com.mytvonline.app.ui.components.EmptyStateScreen
import com.mytvonline.app.ui.components.MediaCard
import com.mytvonline.app.ui.components.SearchBar
import com.mytvonline.app.ui.screens.player.PlayerActivity
import com.mytvonline.app.ui.theme.AccentBlue
import com.mytvonline.app.ui.theme.DarkBackground
import com.mytvonline.app.ui.theme.DarkCard

@Composable
fun SeriesScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCategory: (String) -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    viewModel: SeriesViewModel = hiltViewModel()
) {
    val seriesList by viewModel.seriesList.collectAsState(initial = emptyList())
    val categories by viewModel.categories.collectAsState(initial = emptyList())
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            AppTopBar(title = "Series", onNavigateBack = onNavigateBack)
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
                placeholder = "Search series..."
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

            if (seriesList.isEmpty()) {
                EmptyStateScreen("No series found")
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 140.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(seriesList) { series ->
                        MediaCard(
                            name = series.name,
                            posterUrl = series.coverUrl,
                            rating = series.rating,
                            year = series.releaseDate,
                            isFavorite = series.isFavorite,
                            onClick = { onNavigateToDetail(series.id) },
                            onFavoriteClick = { viewModel.toggleFavorite(series) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SeriesCategoryScreen(
    category: String,
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    viewModel: SeriesViewModel = hiltViewModel()
) {
    val seriesList by viewModel.seriesList.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            AppTopBar(title = category, onNavigateBack = onNavigateBack)
        },
        containerColor = DarkBackground
    ) { padding ->
        if (seriesList.isEmpty()) {
            EmptyStateScreen("No series in this category")
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 140.dp),
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(seriesList) { series ->
                    MediaCard(
                        name = series.name,
                        posterUrl = series.coverUrl,
                        rating = series.rating,
                        year = series.releaseDate,
                        isFavorite = series.isFavorite,
                        onClick = { onNavigateToDetail(series.id) },
                        onFavoriteClick = { viewModel.toggleFavorite(series) }
                    )
                }
            }
        }
    }
}

@Composable
fun SeriesDetailScreen(
    seriesId: Long,
    onNavigateBack: () -> Unit,
    viewModel: SeriesDetailViewModel = hiltViewModel()
) {
    val series by viewModel.series.collectAsState()
    val seasons by viewModel.seasons.collectAsState(initial = emptyList())
    val episodes by viewModel.episodes.collectAsState(initial = emptyList())
    var selectedSeasonIndex by remember { mutableIntStateOf(0) }
    val context = LocalContext.current

    LaunchedEffect(seriesId) {
        viewModel.loadSeries(seriesId)
    }

    LaunchedEffect(seasons) {
        if (seasons.isNotEmpty()) {
            viewModel.loadEpisodes(
                series?.seriesId ?: 0,
                seasons[selectedSeasonIndex].seasonNumber
            )
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = series?.name ?: "Series",
                onNavigateBack = onNavigateBack
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Cover image
            series?.let { s ->
                AsyncImage(
                    model = s.coverUrl,
                    contentDescription = s.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)),
                    contentScale = ContentScale.Crop
                )

                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = s.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (s.genre.isNotEmpty()) {
                        Text(
                            text = s.genre,
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentBlue
                        )
                    }
                    if (s.plot.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = s.plot,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (s.cast.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Cast: ${s.cast}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            }

            // Season tabs
            if (seasons.isNotEmpty()) {
                ScrollableTabRow(
                    selectedTabIndex = selectedSeasonIndex,
                    containerColor = Color.Transparent,
                    contentColor = Color.White,
                    edgePadding = 16.dp
                ) {
                    seasons.forEachIndexed { index, season ->
                        Tab(
                            selected = selectedSeasonIndex == index,
                            onClick = {
                                selectedSeasonIndex = index
                                viewModel.loadEpisodes(
                                    series?.seriesId ?: 0,
                                    season.seasonNumber
                                )
                            },
                            text = {
                                Text(
                                    "Season ${season.seasonNumber}",
                                    color = if (selectedSeasonIndex == index) Color.White else Color.Gray
                                )
                            }
                        )
                    }
                }
            }

            // Episodes
            Spacer(modifier = Modifier.height(8.dp))
            episodes.forEach { episode ->
                EpisodeCard(
                    episode = episode,
                    onClick = {
                        val intent = Intent(context, PlayerActivity::class.java).apply {
                            putExtra(PlayerActivity.EXTRA_STREAM_URL, episode.streamUrl)
                            putExtra(PlayerActivity.EXTRA_STREAM_TITLE, "${series?.name} - ${episode.name}")
                            putExtra(PlayerActivity.EXTRA_STREAM_TYPE, "vod")
                        }
                        context.startActivity(intent)
                    }
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun EpisodeCard(
    episode: Episode,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (episode.coverUrl.isNotEmpty()) {
                AsyncImage(
                    model = episode.coverUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .width(100.dp)
                        .height(60.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "E${episode.episodeNumber}: ${episode.name}",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (episode.duration.isNotEmpty()) {
                    Text(
                        text = episode.duration,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
                if (episode.plot.isNotEmpty()) {
                    Text(
                        text = episode.plot,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
