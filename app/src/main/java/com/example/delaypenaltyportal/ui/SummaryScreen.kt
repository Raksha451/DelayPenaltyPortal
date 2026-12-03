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
fun SummaryScreen(vm: PortalViewModel) {
    val summaries by vm.summaries.collectAsState()

    if (summaries.isEmpty()) {
        Text("No vendor data yet.", modifier = Modifier.padding(16.dp))
        return
    }
    LazyColumn(modifier = Modifier.padding(horizontal = 16.dp)) {
        items(summaries) { s ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Vendor ${s.vendorId}")
                    Text("Total payout: ${rupees(s.totalPayout)}")
                    Text("Total penalties: ${rupees(s.totalPenalty)}")
                    Text("Net payable: ${rupees(s.netPayable)}")
                }
            }
        }
    }
}