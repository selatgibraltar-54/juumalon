package com.poortube.data.model

import java.util.UUID

data class ChildProfile(
    val id: String,
    val name: String,
    val avatarEmoji: String,
    val ageGroup: String, // "Balita (2-4 thn)", "TK / PAUD (5-7 thn)", "SD (8-12 thn)"
    val dailyLimitMinutes: Int = 45,
    val createdAt: Long = System.currentTimeMillis()
)

data class VideoItem(
    val id: String,
    val title: String,
    val description: String,
    val channel: String,
    val durationFormatted: String,
    val durationSeconds: Int,
    val category: String,
    val emoji: String,
    val primaryColor: Long,
    val secondaryColor: Long,
    val views: String,
    val likesCount: Int,
    val moralLesson: String,
    val quizQuestion: String = "",
    val quizOptions: List<String> = emptyList(),
    val quizCorrectIndex: Int = 0
)

data class ParentConfig(
    val parentPin: String = "1234",
    val parentEmail: String = "aleshazahirasiregar@gmail.com",
    val bedtimeHour: Int = 21, // 9:00 PM Bedtime Curfew
    val bedtimeMinute: Int = 0,
    val isCurfewEnabled: Boolean = true,
    val dailyLimitMinutes: Int = 45,
    val allowedCategories: Set<String> = setOf(
        "Semua",
        "Edukasi & Belajar",
        "Dongeng & Teladan",
        "Sains & Alam",
        "Lagu & Doa Anak",
        "Kreativitas & Seni",
        "Animasi Halal"
    )
)

data class WatchHistoryRecord(
    val id: Long = 0,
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

enum class RequestStatus {
    PENDING,
    APPROVED,
    REJECTED
}

data class TimeExtensionRequest(
    val id: String = UUID.randomUUID().toString(),
    val profileId: String,
    val profileName: String,
    val profileAvatar: String,
    val requestedAt: Long = System.currentTimeMillis(),
    val reason: String = "Mau lanjut nonton video edukasi sebentar ya Bun 🙏",
    val status: RequestStatus = RequestStatus.PENDING,
    val grantedMinutes: Int = 0,
    val resolvedAt: Long? = null
)
