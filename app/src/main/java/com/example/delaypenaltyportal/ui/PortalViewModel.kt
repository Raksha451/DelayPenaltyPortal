package com.example.delaypenaltyportal.ui

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.delaypenaltyportal.data.AppDatabase
import com.example.delaypenaltyportal.data.Delivery
import com.example.delaypenaltyportal.logic.PenaltyCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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

    var importMessage by mutableStateOf("")
        private set

    // Either a ready-to-save delivery, or an error text
    private class Built(val delivery: Delivery? = null, val error: String? = null)

    private fun build(
        id: String, vendor: String, contract: String,
        scheduled: String, actual: String, sla: String, payout: String
    ): Built {
        val deliveryId = id.trim()
        val vendorId = vendor.trim()
        val contractId = contract.trim()
        if (deliveryId.isEmpty() || vendorId.isEmpty() || contractId.isEmpty()) {
            return Built(error = "Delivery ID, vendor and contract are required.")
        }
        val slaMinutes = sla.trim().toIntOrNull()?.takeIf { it >= 0 }
            ?: return Built(error = "SLA window must be a whole number of minutes.")
        val payoutPaise = rupeesToPaise(payout)
            ?: return Built(error = "Payout must be a number, for example 1500 or 1500.50.")
        // A blank time means "missing" (saved as Needs Review). A wrong format is an error.
        val scheduledTime = if (scheduled.isBlank()) null
        else parseTime(scheduled)
            ?: return Built(error = "Scheduled time must look like 2026-12-03 14:30 (or be blank).")
        val actualTime = if (actual.isBlank()) null
        else parseTime(actual)
            ?: return Built(error = "Actual time must look like 2026-12-03 14:30 (or be blank).")

        val result = PenaltyCalculator.calculate(scheduledTime, actualTime, slaMinutes, payoutPaise)
        return Built(
            delivery = Delivery(
                deliveryId = deliveryId, vendorId = vendorId, contractId = contractId,
                scheduledTime = scheduledTime, actualTime = actualTime,
                slaWindowMinutes = slaMinutes, payoutPaise = payoutPaise,
                penaltyPaise = result.penaltyPaise,
                netPayoutPaise = result.netPayoutPaise,
                status = result.status.name
            )
        )
    }

    // ---------- Manual entry ----------
    fun addDelivery(
        id: String, vendor: String, contract: String,
        scheduled: String, actual: String, sla: String, payout: String,
        onSaved: () -> Unit
    ) {
        val built = build(id, vendor, contract, scheduled, actual, sla, payout)
        val delivery = built.delivery
        if (delivery == null) {
            message = built.error ?: "Invalid input."
            return
        }
        viewModelScope.launch {
            if (dao.insert(delivery) == -1L) {
                message = "Delivery ${delivery.deliveryId} already exists. Not saved."
            } else {
                message = "Saved ${delivery.deliveryId}: ${delivery.status}, penalty ${rupees(delivery.penaltyPaise)}"
                onSaved()
            }
        }
    }

    // ---------- CSV import ----------
    fun importFromUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val lines = withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver.openInputStream(uri)
                        ?.bufferedReader()?.use { it.readLines() }
                }
                if (lines == null) importMessage = "Could not open the file."
                else importLines(lines)
            } catch (e: Exception) {
                importMessage = "Could not read the file."
            }
        }
    }

    fun importSampleData() {
        viewModelScope.launch {
            try {
                val lines = withContext(Dispatchers.IO) {
                    getApplication<Application>().assets.open("sample_deliveries.csv")
                        .bufferedReader().use { it.readLines() }
                }
                importLines(lines)
            } catch (e: Exception) {
                importMessage = "Could not read the sample data."
            }
        }
    }

    private suspend fun importLines(lines: List<String>) {
        var saved = 0
        var duplicates = 0
        var invalid = 0
        var late = 0
        var review = 0
        var rejected = 0
        val errors = mutableListOf<String>()

        lines.forEachIndexed { index, raw ->
            val line = raw.removePrefix("\uFEFF").trim()
            if (line.isEmpty()) return@forEachIndexed
            if (index == 0 && line.startsWith("deliveryId", ignoreCase = true)) return@forEachIndexed

            val parts = line.split(",").map { it.trim() }
            if (parts.size != 7) {
                invalid++
                errors.add("Row ${index + 1}: expected 7 columns")
                return@forEachIndexed
            }
            val built = build(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6])
            val delivery = built.delivery
            if (delivery == null) {
                invalid++
                errors.add("Row ${index + 1}: ${built.error}")
                return@forEachIndexed
            }
            if (dao.insert(delivery) == -1L) {
                duplicates++
            } else {
                saved++
                when (delivery.status) {
                    "LATE" -> late++
                    "NEEDS_REVIEW" -> review++
                    "REJECTED" -> rejected++
                }
            }
        }

        importMessage = buildString {
            append("Saved $saved (Late $late, Needs Review $review, Rejected $rejected).\n")
            append("Duplicates skipped: $duplicates.\n")
            append("Invalid rows skipped: $invalid.")
            errors.take(5).forEach { append("\n$it") }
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