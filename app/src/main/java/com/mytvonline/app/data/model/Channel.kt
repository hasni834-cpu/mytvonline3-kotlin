package com.mytvonline.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "channels")
data class Channel(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val playlistId: Long,
    val streamId: Int = 0,
    val name: String,
    val streamUrl: String,
    val logoUrl: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val epgChannelId: String = "",
    val isFavorite: Boolean = false,
    val isLocked: Boolean = false,
    val lastWatched: Long = 0,
    val streamType: String = "live",
    val containerExtension: String = ""
)
