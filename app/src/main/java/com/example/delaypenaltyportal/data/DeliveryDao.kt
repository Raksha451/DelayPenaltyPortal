package com.example.delaypenaltyportal.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class VendorSummary(
    val vendorId: String,
    val totalPayout: Long,
    val totalPenalty: Long,
    val netPayable: Long
)

@Dao
interface DeliveryDao {

    // Returns -1 if the delivery ID already exists (duplicate)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(delivery: Delivery): Long

    @Query("SELECT * FROM deliveries ORDER BY deliveryId")
    fun getAll(): Flow<List<Delivery>>

    @Query(
        """
        SELECT vendorId,
               SUM(payoutPaise) AS totalPayout,
               SUM(penaltyPaise) AS totalPenalty,
               SUM(netPayoutPaise) AS netPayable
        FROM deliveries
        WHERE status != 'REJECTED'
        GROUP BY vendorId
        """
    )
    fun vendorSummary(): Flow<List<VendorSummary>>
}