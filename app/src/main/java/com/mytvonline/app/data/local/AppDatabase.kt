package com.mytvonline.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mytvonline.app.data.local.dao.ChannelDao
import com.mytvonline.app.data.local.dao.EpgDao
import com.mytvonline.app.data.local.dao.PlaylistDao
import com.mytvonline.app.data.local.dao.SeriesDao
import com.mytvonline.app.data.local.dao.VodDao
import com.mytvonline.app.data.model.Channel
import com.mytvonline.app.data.model.EpgProgram
import com.mytvonline.app.data.model.Episode
import com.mytvonline.app.data.model.Playlist
import com.mytvonline.app.data.model.Season
import com.mytvonline.app.data.model.Series
import com.mytvonline.app.data.model.VodItem

@Database(
    entities = [
        Playlist::class,
        Channel::class,
        VodItem::class,
        Series::class,
        Season::class,
        Episode::class,
        EpgProgram::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao
    abstract fun channelDao(): ChannelDao
    abstract fun vodDao(): VodDao
    abstract fun seriesDao(): SeriesDao
    abstract fun epgDao(): EpgDao

    companion object {
        const val DATABASE_NAME = "mytvonline3_db"
    }
}
