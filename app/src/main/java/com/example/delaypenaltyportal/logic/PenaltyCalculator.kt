package com.example.delaypenaltyportal.logic

enum class DeliveryStatus { ON_TIME, LATE, NEEDS_REVIEW, REJECTED }

data class PenaltyResult(
    val status: DeliveryStatus,
    val penaltyPaise: Long,
    val netPayoutPaise: Long
)

object PenaltyCalculator {
    private const val PENALTY_PERCENT = 5L

    fun calculate(
        scheduledTime: Long?,      // epoch millis, null if missing
        actualTime: Long?,
        slaWindowMinutes: Int,
        payoutPaise: Long
    ): PenaltyResult {
        // Negative payout: reject, don't crash
        if (payoutPaise < 0) {
            return PenaltyResult(DeliveryStatus.REJECTED, 0L, 0L)
        }
        // Missing timestamp: can't judge lateness, so no penalty, flag for review
        if (scheduledTime == null || actualTime == null) {
            return PenaltyResult(DeliveryStatus.NEEDS_REVIEW, 0L, payoutPaise)
        }

        val deadline = scheduledTime + slaWindowMinutes * 60_000L
        return if (actualTime > deadline) {
            val penalty = payoutPaise * PENALTY_PERCENT / 100
            PenaltyResult(DeliveryStatus.LATE, penalty, payoutPaise - penalty)
        } else {
            PenaltyResult(DeliveryStatus.ON_TIME, 0L, payoutPaise)
        }
    }
}