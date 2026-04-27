package com.mytvonline.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mytvonline.app.data.model.EpgProgram
import kotlinx.coroutines.flow.Flow

@Dao
interface EpgDao {

    @Query("SELECT * FROM epg_programs WHERE channelId = :channelId AND endTime > :currentTime ORDER BY startTime ASC")
    fun getUpcomingPrograms(channelId: String, currentTime: Long = System.currentTimeMillis()): Flow<List<EpgProgram>>

    @Query("SELECT * FROM epg_programs WHERE channelId = :channelId AND startTime <= :currentTime AND endTime > :currentTime LIMIT 1")
    suspend fun getCurrentProgram(channelId: String, currentTime: Long = System.currentTimeMillis()): EpgProgram?

    @Query("SELECT * FROM epg_programs WHERE channelId = :channelId AND startTime >= :startTime AND endTime <= :endTime ORDER BY startTime ASC")
    fun getProgramsInRange(channelId: String, startTime: Long, endTime: Long): Flow<List<EpgProgram>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrograms(programs: List<EpgProgram>)

    @Query("DELETE FROM epg_programs WHERE endTime < :currentTime")
    suspend fun deleteOldPrograms(currentTime: Long = System.currentTimeMillis())

    @Query("DELETE FROM epg_programs WHERE channelId = :channelId")
    suspend fun deleteProgramsByChannel(channelId: String)
}
