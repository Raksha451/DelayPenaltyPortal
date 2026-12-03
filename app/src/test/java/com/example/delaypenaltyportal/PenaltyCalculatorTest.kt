package com.example.delaypenaltyportal

import com.example.delaypenaltyportal.logic.DeliveryStatus
import com.example.delaypenaltyportal.logic.PenaltyCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class PenaltyCalculatorTest {

    private val minute = 60_000L

    @Test
    fun onTime_noPenalty() {
        val r = PenaltyCalculator.calculate(0L, 20 * minute, 30, 100_000L)
        assertEquals(DeliveryStatus.ON_TIME, r.status)
        assertEquals(0L, r.penaltyPaise)
        assertEquals(100_000L, r.netPayoutPaise)
    }

    @Test
    fun late_fivePercentPenalty() {
        val r = PenaltyCalculator.calculate(0L, 40 * minute, 30, 100_000L)
        assertEquals(DeliveryStatus.LATE, r.status)
        assertEquals(5_000L, r.penaltyPaise)
        assertEquals(95_000L, r.netPayoutPaise)
    }

    @Test
    fun exactlyAtDeadline_isNotLate() {
        val r = PenaltyCalculator.calculate(0L, 30 * minute, 30, 100_000L)
        assertEquals(DeliveryStatus.ON_TIME, r.status)
    }

    @Test
    fun missingTimestamp_needsReview() {
        val r = PenaltyCalculator.calculate(0L, null, 30, 100_000L)
        assertEquals(DeliveryStatus.NEEDS_REVIEW, r.status)
        assertEquals(0L, r.penaltyPaise)
    }

    @Test
    fun negativePayout_rejected() {
        val r = PenaltyCalculator.calculate(0L, 10 * minute, 30, -500L)
        assertEquals(DeliveryStatus.REJECTED, r.status)
    }
}