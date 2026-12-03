package com.example.delaypenaltyportal.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DeliveriesScreen(vm: PortalViewModel) {
    val deliveries by vm.deliveries.collectAsState()

    if (deliveries.isEmpty()) {
        Text("No deliveries yet. Add one on the first tab.", modifier = Modifier.padding(16.dp))
        return
    }
    LazyColumn(modifier = Modifier.padding(horizontal = 16.dp)) {
        items(deliveries) { d ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${d.deliveryId}  |  ${d.vendorId}  |  ${d.status}")
                    Text("Payout ${rupees(d.payoutPaise)}  |  Penalty ${rupees(d.penaltyPaise)}  |  Net ${rupees(d.netPayoutPaise)}")
                }
            }
        }
    }
}