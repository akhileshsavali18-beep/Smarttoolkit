package com.aistudio.smarttoolkit.tyvz

import com.aistudio.smarttoolkit.tyvz.billing.*
import org.junit.Assert.*
import org.junit.Test

class ReviewerAccessTest {
    @Test fun onlyConfirmedActiveReviewRecordGrantsPro() {
        val now = 1000L
        assertTrue(confirmedReviewMembership(REVIEW_SOURCE, "active", 2000L, true, now).active)
        assertFalse(confirmedReviewMembership("google_play", "active", 2000L, true, now).active)
        assertFalse(confirmedReviewMembership(null, "active", 2000L, true, now).active)
        assertFalse(confirmedReviewMembership(REVIEW_SOURCE, "active", 2000L, false, now).active)
        assertFalse(confirmedReviewMembership(REVIEW_SOURCE, "revoked", 2000L, true, now).active)
        assertFalse(confirmedReviewMembership(REVIEW_SOURCE, "active", 1000L, true, now).active)
        assertFalse(confirmedReviewMembership(REVIEW_SOURCE, "active", null, true, now).active)
        val member = confirmedReviewMembership(REVIEW_SOURCE, "active", 2000L, true, now)
        assertEquals(REVIEW_PROVIDER, member.provider)
        assertNull(member.plan)
        assertNull(member.price)
        assertNull(member.renews)
    }
}
