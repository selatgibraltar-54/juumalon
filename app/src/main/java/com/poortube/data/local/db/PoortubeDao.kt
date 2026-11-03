package com.poortube.data.local.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PoortubeDao {
    // Profiles
    @Query("SELECT * FROM child_profiles ORDER BY createdAt ASC")
    fun getAllProfilesFlow(): Flow<List<ChildProfileEntity>>

    @Query("SELECT * FROM child_profiles ORDER BY createdAt ASC")
    suspend fun getAllProfiles(): List<ChildProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ChildProfileEntity)

    @Delete
    suspend fun deleteProfile(profile: ChildProfileEntity)

    // Watch History
    @Query("SELECT * FROM watch_records ORDER BY timestamp DESC")
    fun getAllWatchRecordsFlow(): Flow<List<WatchRecordEntity>>

    @Query("SELECT * FROM watch_records WHERE profileId = :profileId ORDER BY timestamp DESC")
    fun getWatchRecordsForProfileFlow(profileId: String): Flow<List<WatchRecordEntity>>

    @Query("SELECT * FROM watch_records WHERE profileId = :profileId AND dateString = :dateString")
    suspend fun getWatchRecordsForDate(profileId: String, dateString: String): List<WatchRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchRecord(record: WatchRecordEntity)

    @Query("DELETE FROM watch_records WHERE profileId = :profileId")
    suspend fun clearWatchRecordsForProfile(profileId: String)

    @Query("DELETE FROM watch_records")
    suspend fun clearAllWatchRecords()

    // Favorites
    @Query("SELECT videoId FROM favorites WHERE profileId = :profileId")
    fun getFavoriteVideoIdsFlow(profileId: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE profileId = :profileId AND videoId = :videoId")
    suspend fun removeFavorite(profileId: String, videoId: String)
}
