package com.mytvonline.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vod_items")
data class VodItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val playlistId: Long,
    val streamId: Int = 0,
    val name: String,
    val streamUrl: String,
    val logoUrl: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val containerExtension: String = "",
    val rating: String = "",
    val releaseDate: String = "",
    val duration: String = "",
    val plot: String = "",
    val cast: String = "",
    val director: String = "",
    val genre: String = "",
    val isFavorite: Boolean = false,
    val lastWatched: Long = 0,
    val watchPosition: Long = 0
)
