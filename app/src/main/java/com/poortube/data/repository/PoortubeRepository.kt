package com.poortube.data.repository

import com.poortube.data.local.PreferencesHelper
import com.poortube.data.local.VideoCatalog
import com.poortube.data.local.db.AppDatabase
import com.poortube.data.local.db.ChildProfileEntity
import com.poortube.data.local.db.FavoriteEntity
import com.poortube.data.local.db.WatchRecordEntity
import com.poortube.data.model.ChildProfile
import com.poortube.data.model.ParentConfig
import com.poortube.data.model.VideoItem
import com.poortube.data.model.WatchHistoryRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class PoortubeRepository(
    private val database: AppDatabase,
    private val preferencesHelper: PreferencesHelper
) {
    private val dao = database.poortubeDao()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    val profilesFlow: Flow<List<ChildProfile>> = dao.getAllProfilesFlow().map { list ->
        list.map { entity ->
            ChildProfile(
                id = entity.id,
                name = entity.name,
                avatarEmoji = entity.avatarEmoji,
                ageGroup = entity.ageGroup,
                dailyLimitMinutes = entity.dailyLimitMinutes,
                createdAt = entity.createdAt
            )
        }
    }

    val allWatchRecordsFlow: Flow<List<WatchHistoryRecord>> = dao.getAllWatchRecordsFlow().map { list ->
        list.map { it.toModel() }
    }

    fun getWatchRecordsForProfile(profileId: String): Flow<List<WatchHistoryRecord>> {
        return dao.getWatchRecordsForProfileFlow(profileId).map { list ->
            list.map { it.toModel() }
        }
    }

    fun getFavoritesFlow(profileId: String): Flow<List<String>> {
        return dao.getFavoriteVideoIdsFlow(profileId)
    }

    suspend fun ensureDefaultProfile(): ChildProfile {
        val existing = dao.getAllProfiles()
        if (existing.isNotEmpty()) {
            val activeId = preferencesHelper.activeProfileId
            val found = existing.find { it.id == activeId } ?: existing.first()
            preferencesHelper.activeProfileId = found.id
            return ChildProfile(
                id = found.id,
                name = found.name,
                avatarEmoji = found.avatarEmoji,
                ageGroup = found.ageGroup,
                dailyLimitMinutes = found.dailyLimitMinutes,
                createdAt = found.createdAt
            )
        }

        val defaultProfile = ChildProfile(
            id = UUID.randomUUID().toString(),
            name = "Adik Alesha",
            avatarEmoji = "🦁",
            ageGroup = "TK / PAUD (5-7 thn)",
            dailyLimitMinutes = 45,
            createdAt = System.currentTimeMillis()
        )
        dao.insertProfile(
            ChildProfileEntity(
                id = defaultProfile.id,
                name = defaultProfile.name,
                avatarEmoji = defaultProfile.avatarEmoji,
                ageGroup = defaultProfile.ageGroup,
                dailyLimitMinutes = defaultProfile.dailyLimitMinutes,
                createdAt = defaultProfile.createdAt
            )
        )
        preferencesHelper.activeProfileId = defaultProfile.id
        return defaultProfile
    }

    suspend fun createProfile(name: String, avatar: String, ageGroup: String, limitMinutes: Int): ChildProfile {
        val profile = ChildProfile(
            id = UUID.randomUUID().toString(),
            name = name,
            avatarEmoji = avatar,
            ageGroup = ageGroup,
            dailyLimitMinutes = limitMinutes,
            createdAt = System.currentTimeMillis()
        )
        dao.insertProfile(
            ChildProfileEntity(
                id = profile.id,
                name = profile.name,
                avatarEmoji = profile.avatarEmoji,
                ageGroup = profile.ageGroup,
                dailyLimitMinutes = profile.dailyLimitMinutes,
                createdAt = profile.createdAt
            )
        )
        preferencesHelper.activeProfileId = profile.id
        return profile
    }

    suspend fun deleteProfile(profileId: String) {
        val all = dao.getAllProfiles()
        val toDelete = all.find { it.id == profileId }
        if (toDelete != null) {
            dao.deleteProfile(toDelete)
            dao.clearWatchRecordsForProfile(profileId)
            val remaining = dao.getAllProfiles()
            if (remaining.isNotEmpty()) {
                preferencesHelper.activeProfileId = remaining.first().id
            } else {
                ensureDefaultProfile()
            }
        }
    }

    fun setActiveProfileId(id: String) {
        preferencesHelper.activeProfileId = id
    }

    fun getActiveProfileId(): String? = preferencesHelper.activeProfileId

    suspend fun recordWatchActivity(
        profile: ChildProfile,
        video: VideoItem,
        watchedSeconds: Int
    ) {
        if (watchedSeconds <= 0) return
        val todayStr = dateFormat.format(Date())
        dao.insertWatchRecord(
            WatchRecordEntity(
                profileId = profile.id,
                profileName = profile.name,
                videoId = video.id,
                videoTitle = video.title,
                channelName = video.channel,
                category = video.category,
                durationWatchedSec = watchedSeconds,
                timestamp = System.currentTimeMillis(),
                dateString = todayStr
            )
        )
    }

    suspend fun getTodayWatchedMinutes(profileId: String): Int {
        val todayStr = dateFormat.format(Date())
        val records = dao.getWatchRecordsForDate(profileId, todayStr)
        val totalSec = records.sumOf { it.durationWatchedSec }
        return (totalSec / 60)
    }

    suspend fun getCategoryBreakdownToday(profileId: String): Map<String, Int> {
        val todayStr = dateFormat.format(Date())
        val records = dao.getWatchRecordsForDate(profileId, todayStr)
        val map = mutableMapOf<String, Int>()
        for (rec in records) {
            val current = map.getOrDefault(rec.category, 0)
            map[rec.category] = current + (rec.durationWatchedSec / 60)
        }
        return map
    }

    suspend fun getWeeklyWatchStats(profileId: String): List<Pair<String, Int>> {
        val dayFormat = SimpleDateFormat("EEE", Locale("id", "ID"))
        val result = mutableListOf<Pair<String, Int>>()

        for (i in 6 downTo 0) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -i)
            val dateKey = dateFormat.format(cal.time)
            val dayLabel = dayFormat.format(cal.time)
            val records = dao.getWatchRecordsForDate(profileId, dateKey)
            val mins = records.sumOf { it.durationWatchedSec } / 60
            result.add(Pair(dayLabel, mins))
        }
        return result
    }

    suspend fun toggleFavorite(profileId: String, videoId: String, isCurrentlyFavorite: Boolean) {
        if (isCurrentlyFavorite) {
            dao.removeFavorite(profileId, videoId)
        } else {
            dao.insertFavorite(FavoriteEntity(profileId, videoId))
        }
    }

    suspend fun clearAllHistory() {
        dao.clearAllWatchRecords()
    }

    // Parental Settings
    fun getParentConfig(): ParentConfig = preferencesHelper.getParentConfig()

    fun updateParentConfig(config: ParentConfig) {
        preferencesHelper.saveParentConfig(config)
    }

    fun grantTemporaryOverride(minutes: Int) {
        preferencesHelper.grantCurfewOverrideMinutes(minutes)
    }

    fun isCurfewOverridden(): Boolean = preferencesHelper.isCurfewOverridden()

    fun getAllVideos(): List<VideoItem> = VideoCatalog.sampleVideos

    private fun WatchRecordEntity.toModel(): WatchHistoryRecord {
        return WatchHistoryRecord(
            id = id,
            profileId = profileId,
            profileName = profileName,
            videoId = videoId,
            videoTitle = videoTitle,
            channelName = channelName,
            category = category,
            durationWatchedSec = durationWatchedSec,
            timestamp = timestamp,
            dateString = dateString
        )
    }
}
