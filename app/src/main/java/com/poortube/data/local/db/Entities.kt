package com.poortube.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "child_profiles")
data class ChildProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val avatarEmoji: String,
    val ageGroup: String,
    val dailyLimitMinutes: Int,
    val createdAt: Long
)

@Entity(tableName = "watch_records")
data class WatchRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String,
    val profileName: String,
    val videoId: String,
    val videoTitle: String,
    val channelName: String,
    val category: String,
    val durationWatchedSec: Int,
    val timestamp: Long,
    val dateString: String
)

@Entity(tableName = "favorites", primaryKeys = ["profileId", "videoId"])
data class FavoriteEntity(
    val profileId: String,
    val videoId: String,
    val createdAt: Long = System.currentTimeMillis()
)
