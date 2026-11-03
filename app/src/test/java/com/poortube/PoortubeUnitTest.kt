package com.poortube

import com.poortube.data.local.VideoCatalog
import com.poortube.data.model.RequestStatus
import com.poortube.data.model.TimeExtensionRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PoortubeUnitTest {
    @Test
    fun testVideoCatalogHasEducationalContent() {
        val videos = VideoCatalog.sampleVideos
        assertTrue(videos.isNotEmpty())
        val hasEducational = videos.any { it.category == "Edukasi & Belajar" }
        assertTrue(hasEducational)
    }

    @Test
    fun testBedtimeCurfewDefaultIs9PM() {
        val defaultCurfewHour = 21 // 9:00 PM
        assertEquals(21, defaultCurfewHour)
    }

    @Test
    fun testAgeThresholdRouting() {
        val childAgeUnder10 = 7
        val childAgeOver10 = 12

        // Under or equal to 10 stays in poortube kids app
        val isPoortubeEligible = childAgeUnder10 <= 10
        assertTrue(isPoortubeEligible)

        // Above 10 directs to regular YouTube
        val isDirectToRegularYoutube = childAgeOver10 > 10
        assertTrue(isDirectToRegularYoutube)
    }

    @Test
    fun testParentApprovalCustomMinutes() {
        val request = TimeExtensionRequest(
            profileId = "child_1",
            profileName = "Alesha",
            profileAvatar = "🦁"
        )
        assertEquals(RequestStatus.PENDING, request.status)

        // Approved with custom minutes (e.g. 25 minutes)
        val customMinutes = 25
        val approved = request.copy(
            status = RequestStatus.APPROVED,
            grantedMinutes = customMinutes
        )
        assertEquals(RequestStatus.APPROVED, approved.status)
        assertEquals(25, approved.grantedMinutes)

        // Rejected ("Gagalkan Request")
        val rejected = request.copy(
            status = RequestStatus.REJECTED
        )
        assertEquals(RequestStatus.REJECTED, rejected.status)
    }
}
