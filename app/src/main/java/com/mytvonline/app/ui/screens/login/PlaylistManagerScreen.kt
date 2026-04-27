package com.mytvonline.app.ui.screens.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mytvonline.app.data.model.Playlist
import com.mytvonline.app.data.model.PlaylistType
import com.mytvonline.app.ui.components.AppTopBar
import com.mytvonline.app.ui.components.EmptyStateScreen
import com.mytvonline.app.ui.theme.AccentBlue
import com.mytvonline.app.ui.theme.AccentRed
import com.mytvonline.app.ui.theme.DarkBackground
import com.mytvonline.app.ui.theme.DarkCard
import com.mytvonline.app.utils.DateUtils

@Composable
fun PlaylistManagerScreen(
    onNavigateBack: () -> Unit,
    onNavigateToAddPlaylist: () -> Unit,
    viewModel: PlaylistManagerViewModel = hiltViewModel()
) {
    val playlists by viewModel.playlists.collectAsState(initial = emptyList())
    var playlistToDelete by remember { mutableStateOf<Playlist?>(null) }

    Scaffold(
        topBar = {
            AppTopBar(title = "Manage Playlists", onNavigateBack = onNavigateBack)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddPlaylist,
                containerColor = AccentBlue
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
            }
        },
        containerColor = DarkBackground
    ) { padding ->
        if (playlists.isEmpty()) {
            EmptyStateScreen("No playlists added")
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(playlists) { playlist ->
                    PlaylistManagerCard(
                        playlist = playlist,
                        onDelete = { playlistToDelete = playlist }
                    )
                }
            }
        }

        playlistToDelete?.let { playlist ->
            AlertDialog(
                onDismissRequest = { playlistToDelete = null },
                title = { Text("Delete Playlist", color = Color.White) },
                text = {
                    Text(
                        "Are you sure you want to delete '${playlist.name}'? This will remove all associated data.",
                        color = Color.Gray
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.deletePlaylist(playlist)
                        playlistToDelete = null
                    }) {
                        Text("Delete", color = AccentRed)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { playlistToDelete = null }) {
                        Text("Cancel", color = Color.Gray)
                    }
                },
                containerColor = DarkCard
            )
        }
    }
}

@Composable
fun PlaylistManagerCard(
    playlist: Playlist,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = playlist.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (playlist.isActive) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ACTIVE",
                            color = Color.Green,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (playlist.type == PlaylistType.XTREAM_CODES) "Xtream Codes" else "M3U",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                if (playlist.expirationDate.isNotEmpty()) {
                    Text(
                        text = "Expires: ${DateUtils.formatExpirationDate(playlist.expirationDate)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (DateUtils.isExpired(playlist.expirationDate))
                            AccentRed else Color.Gray
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = AccentRed
                )
            }
        }
    }
}
