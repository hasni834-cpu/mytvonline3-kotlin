package com.mytvonline.app.data.model

import com.google.gson.annotations.SerializedName

data class XtreamAuthResponse(
    @SerializedName("user_info")
    val userInfo: UserInfo?,
    @SerializedName("server_info")
    val serverInfo: ServerInfo?
)

data class UserInfo(
    val username: String?,
    val password: String?,
    val message: String?,
    val auth: Int?,
    val status: String?,
    @SerializedName("exp_date")
    val expDate: String?,
    @SerializedName("is_trial")
    val isTrial: String?,
    @SerializedName("active_cons")
    val activeCons: String?,
    @SerializedName("created_at")
    val createdAt: String?,
    @SerializedName("max_connections")
    val maxConnections: String?,
    @SerializedName("allowed_output_formats")
    val allowedOutputFormats: List<String>?
)

data class ServerInfo(
    val url: String?,
    val port: String?,
    @SerializedName("https_port")
    val httpsPort: String?,
    @SerializedName("server_protocol")
    val serverProtocol: String?,
    @SerializedName("rtmp_port")
    val rtmpPort: String?,
    val timezone: String?,
    @SerializedName("timestamp_now")
    val timestampNow: Long?,
    @SerializedName("time_now")
    val timeNow: String?
)

data class XtreamCategory(
    @SerializedName("category_id")
    val categoryId: String,
    @SerializedName("category_name")
    val categoryName: String,
    @SerializedName("parent_id")
    val parentId: Int = 0
)

data class XtreamLiveStream(
    @SerializedName("num")
    val num: Int?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("stream_type")
    val streamType: String?,
    @SerializedName("stream_id")
    val streamId: Int?,
    @SerializedName("stream_icon")
    val streamIcon: String?,
    @SerializedName("epg_channel_id")
    val epgChannelId: String?,
    @SerializedName("added")
    val added: String?,
    @SerializedName("category_id")
    val categoryId: String?,
    @SerializedName("custom_sid")
    val customSid: String?,
    @SerializedName("tv_archive")
    val tvArchive: Int?,
    @SerializedName("direct_source")
    val directSource: String?,
    @SerializedName("tv_archive_duration")
    val tvArchiveDuration: Int?
)

data class XtreamVodStream(
    @SerializedName("num")
    val num: Int?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("stream_type")
    val streamType: String?,
    @SerializedName("stream_id")
    val streamId: Int?,
    @SerializedName("stream_icon")
    val streamIcon: String?,
    @SerializedName("rating")
    val rating: String?,
    @SerializedName("added")
    val added: String?,
    @SerializedName("category_id")
    val categoryId: String?,
    @SerializedName("container_extension")
    val containerExtension: String?,
    @SerializedName("direct_source")
    val directSource: String?
)

data class XtreamSeries(
    @SerializedName("num")
    val num: Int?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("series_id")
    val seriesId: Int?,
    @SerializedName("cover")
    val cover: String?,
    @SerializedName("plot")
    val plot: String?,
    @SerializedName("cast")
    val cast: String?,
    @SerializedName("director")
    val director: String?,
    @SerializedName("genre")
    val genre: String?,
    @SerializedName("releaseDate")
    val releaseDate: String?,
    @SerializedName("last_modified")
    val lastModified: String?,
    @SerializedName("rating")
    val rating: String?,
    @SerializedName("category_id")
    val categoryId: String?
)

data class XtreamSeriesInfo(
    @SerializedName("info")
    val info: XtreamSeriesDetail?,
    @SerializedName("episodes")
    val episodes: Map<String, List<XtreamEpisode>>?
)

data class XtreamSeriesDetail(
    @SerializedName("name")
    val name: String?,
    @SerializedName("cover")
    val cover: String?,
    @SerializedName("plot")
    val plot: String?,
    @SerializedName("cast")
    val cast: String?,
    @SerializedName("director")
    val director: String?,
    @SerializedName("genre")
    val genre: String?,
    @SerializedName("releaseDate")
    val releaseDate: String?,
    @SerializedName("rating")
    val rating: String?,
    @SerializedName("backdrop_path")
    val backdropPath: List<String>?
)

data class XtreamEpisode(
    @SerializedName("id")
    val id: String?,
    @SerializedName("episode_num")
    val episodeNum: Int?,
    @SerializedName("title")
    val title: String?,
    @SerializedName("container_extension")
    val containerExtension: String?,
    @SerializedName("info")
    val info: XtreamEpisodeInfo?,
    @SerializedName("season")
    val season: Int?
)

data class XtreamEpisodeInfo(
    @SerializedName("movie_image")
    val movieImage: String?,
    @SerializedName("plot")
    val plot: String?,
    @SerializedName("releasedate")
    val releaseDate: String?,
    @SerializedName("rating")
    val rating: Double?,
    @SerializedName("duration_secs")
    val durationSecs: Int?,
    @SerializedName("duration")
    val duration: String?
)

data class XtreamEpg(
    @SerializedName("epg_listings")
    val epgListings: List<XtreamEpgListing>?
)

data class XtreamEpgListing(
    @SerializedName("id")
    val id: String?,
    @SerializedName("epg_id")
    val epgId: String?,
    @SerializedName("title")
    val title: String?,
    @SerializedName("lang")
    val lang: String?,
    @SerializedName("start")
    val start: String?,
    @SerializedName("end")
    val end: String?,
    @SerializedName("description")
    val description: String?,
    @SerializedName("channel_id")
    val channelId: String?,
    @SerializedName("start_timestamp")
    val startTimestamp: Long?,
    @SerializedName("stop_timestamp")
    val stopTimestamp: Long?,
    @SerializedName("has_archive")
    val hasArchive: Int?
)

data class XtreamVodInfo(
    @SerializedName("info")
    val info: XtreamVodDetail?,
    @SerializedName("movie_data")
    val movieData: XtreamMovieData?
)

data class XtreamVodDetail(
    @SerializedName("movie_image")
    val movieImage: String?,
    @SerializedName("plot")
    val plot: String?,
    @SerializedName("cast")
    val cast: String?,
    @SerializedName("director")
    val director: String?,
    @SerializedName("genre")
    val genre: String?,
    @SerializedName("releasedate")
    val releaseDate: String?,
    @SerializedName("rating")
    val rating: String?,
    @SerializedName("duration_secs")
    val durationSecs: Int?,
    @SerializedName("duration")
    val duration: String?
)

data class XtreamMovieData(
    @SerializedName("stream_id")
    val streamId: Int?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("container_extension")
    val containerExtension: String?,
    @SerializedName("direct_source")
    val directSource: String?
)
