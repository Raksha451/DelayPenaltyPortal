package com.example.delaypenaltyportal.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.delaypenaltyportal.data.Delivery
import com.example.delaypenaltyportal.ui.theme.LateRed
import com.example.delaypenaltyportal.ui.theme.OnTimeGreen
import com.example.delaypenaltyportal.ui.theme.RejectedGrey
import com.example.delaypenaltyportal.ui.theme.ReviewOrange
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DeliveriesScreen(vm: PortalViewModel) {
    val deliveries by vm.deliveries.collectAsState()

    if (deliveries.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No deliveries recorded yet.", style = MaterialTheme.typography.bodyLarge)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                "Audit Trail",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        items(deliveries) { delivery ->
            DeliveryItem(delivery)
        }
    }
}

@Composable
fun DeliveryItem(d: Delivery) {
    val statusColor = when (d.status) {
        "ON_TIME" -> OnTimeGreen
        "LATE" -> LateRed
        "NEEDS_REVIEW" -> ReviewOrange
        else -> RejectedGrey
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = d.deliveryId,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(d.status, statusColor)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text("Vendor: ${d.vendorId} | Contract: ${d.contractId}", style = MaterialTheme.typography.bodySmall)
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    LabelText("Scheduled")
                    ValueText(formatDate(d.scheduledTime))
                }
                Column(horizontalAlignment = Alignment.End) {
                    LabelText("Actual")
                    ValueText(formatDate(d.actualTime))
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    LabelText("Base Payout")
                    Text(rupees(d.payoutPaise), fontWeight = FontWeight.Medium)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LabelText("Penalty (5%)")
                    Text(rupees(d.penaltyPaise), color = if (d.penaltyPaise > 0) LateRed else Color.Unspecified)
                }
                Column(horizontalAlignment = Alignment.End) {
                    LabelText("Net Payable")
                    Text(rupees(d.netPayoutPaise), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(4.dp),
        border = AssistChipDefaults.assistChipBorder(enabled = true, borderColor = color, borderWidth = 1.dp)
    ) {
        Text(
            text = status.replace("_", " "),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun LabelText(text: String) {
    Text(text = text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
}

@Composable
fun ValueText(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodySmall)
}

fun formatDate(timestamp: Long?): String {
    if (timestamp == null) return "Missing"
    val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
