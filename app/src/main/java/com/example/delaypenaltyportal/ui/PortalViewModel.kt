package com.example.delaypenaltyportal.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.delaypenaltyportal.data.AppDatabase
import com.example.delaypenaltyportal.data.Delivery
import com.example.delaypenaltyportal.logic.PenaltyCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Locale

class PortalViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = Room.databaseBuilder(app, AppDatabase::class.java, "portal.db")
        .build().deliveryDao()

    val deliveries = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val summaries = dao.vendorSummary()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var message by mutableStateOf("")
        private set

    fun addDelivery(
        id: String, vendor: String, contract: String,
        scheduled: String, actual: String, sla: String, payout: String,
        onSaved: () -> Unit
    ) {
        val deliveryId = id.trim()
        val vendorId = vendor.trim()
        val contractId = contract.trim()
        if (deliveryId.isEmpty() || vendorId.isEmpty() || contractId.isEmpty()) {
            message = "Delivery ID, vendor and contract are required."
            return
        }
        val slaMinutes = sla.trim().toIntOrNull()?.takeIf { it >= 0 } ?: run {
            message = "SLA window must be a whole number of minutes."
            return
        }
        val payoutPaise = rupeesToPaise(payout) ?: run {
            message = "Payout must be a number, for example 1500 or 1500.50."
            return
        }
        // A blank time means "missing" (saved as Needs Review). A wrong format is an error.
        val scheduledTime = if (scheduled.isBlank()) null
        else parseTime(scheduled) ?: run {
            message = "Scheduled time must look like 2026-12-03 14:30 (or be left blank)."
            return
        }
        val actualTime = if (actual.isBlank()) null
        else parseTime(actual) ?: run {
            message = "Actual time must look like 2026-12-03 14:30 (or be left blank)."
            return
        }

        val result = PenaltyCalculator.calculate(scheduledTime, actualTime, slaMinutes, payoutPaise)

        viewModelScope.launch {
            val rowId = dao.insert(
                Delivery(
                    deliveryId = deliveryId, vendorId = vendorId, contractId = contractId,
                    scheduledTime = scheduledTime, actualTime = actualTime,
                    slaWindowMinutes = slaMinutes, payoutPaise = payoutPaise,
                    penaltyPaise = result.penaltyPaise,
                    netPayoutPaise = result.netPayoutPaise,
                    status = result.status.name
                )
            )
            if (rowId == -1L) {
                message = "Delivery $deliveryId already exists. Not saved."
            } else {
                message = "Saved $deliveryId: ${result.status.name}, penalty ${rupees(result.penaltyPaise)}"
                onSaved()
            }
        }
    }

    private fun parseTime(text: String): Long? = try {
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        format.isLenient = false
        format.parse(text.trim())?.time
    } catch (e: Exception) {
        null
    }

    private fun rupeesToPaise(text: String): Long? = try {
        BigDecimal(text.trim()).movePointRight(2).toLong()
    } catch (e: Exception) {
        null
    }
}

fun rupees(paise: Long): String = "₹" + "%.2f".format(paise / 100.0)