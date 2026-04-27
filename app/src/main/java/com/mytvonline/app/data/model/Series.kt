package com.mytvonline.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "series")
data class Series(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val playlistId: Long,
    val seriesId: Int = 0,
    val name: String,
    val coverUrl: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val plot: String = "",
    val cast: String = "",
    val director: String = "",
    val genre: String = "",
    val releaseDate: String = "",
    val rating: String = "",
    val lastModified: String = "",
    val isFavorite: Boolean = false,
    val lastWatched: Long = 0
)

@Entity(tableName = "series_seasons")
data class Season(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val seriesId: Int,
    val seasonNumber: Int,
    val name: String = "",
    val coverUrl: String = "",
    val airDate: String = "",
    val episodeCount: Int = 0
)

@Entity(tableName = "series_episodes")
data class Episode(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val seriesId: Int,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val name: String,
    val streamUrl: String = "",
    val containerExtension: String = "",
    val plot: String = "",
    val duration: String = "",
    val coverUrl: String = "",
    val rating: String = "",
    val releaseDate: String = "",
    val watchPosition: Long = 0
)
