package com.example.delaypenaltyportal.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "deliveries", indices = [Index("vendorId")])
data class Delivery(
    @PrimaryKey val deliveryId: String,   // unique, so duplicates are blocked
    val vendorId: String,
    val contractId: String,
    val scheduledTime: Long?,             // epoch millis, null if missing
    val actualTime: Long?,                // null if missing
    val slaWindowMinutes: Int,
    val payoutPaise: Long,                // money in whole paise, not Double
    val penaltyPaise: Long = 0,
    val netPayoutPaise: Long,
    val status: String                    // ON_TIME, LATE, NEEDS_REVIEW, REJECTED
)