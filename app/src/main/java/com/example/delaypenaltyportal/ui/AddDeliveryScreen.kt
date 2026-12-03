package com.example.delaypenaltyportal.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AddDeliveryScreen(vm: PortalViewModel) {
    var id by remember { mutableStateOf("") }
    var vendor by remember { mutableStateOf("") }
    var contract by remember { mutableStateOf("") }
    var scheduled by remember { mutableStateOf("") }
    var actual by remember { mutableStateOf("") }
    var sla by remember { mutableStateOf("30") }
    var payout by remember { mutableStateOf("") }

    val field = Modifier.fillMaxWidth()

    Column(
        modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())
    ) {
        Text("Add Delivery")
        OutlinedTextField(id, { id = it }, field, label = { Text("Delivery ID") }, singleLine = true)
        OutlinedTextField(vendor, { vendor = it }, field, label = { Text("Vendor") }, singleLine = true)
        OutlinedTextField(contract, { contract = it }, field, label = { Text("Contract") }, singleLine = true)
        OutlinedTextField(scheduled, { scheduled = it }, field,
            label = { Text("Scheduled (yyyy-MM-dd HH:mm)") }, singleLine = true)
        OutlinedTextField(actual, { actual = it }, field,
            label = { Text("Actual (yyyy-MM-dd HH:mm)") }, singleLine = true)
        OutlinedTextField(sla, { sla = it }, field,
            label = { Text("SLA window (minutes)") }, singleLine = true)
        OutlinedTextField(payout, { payout = it }, field,
            label = { Text("Payout (₹)") }, singleLine = true)

        Button(
            modifier = Modifier.padding(top = 12.dp),
            onClick = {
                vm.addDelivery(id, vendor, contract, scheduled, actual, sla, payout) {
                    id = ""; scheduled = ""; actual = ""; payout = ""
                }
            }
        ) { Text("Save") }

        if (vm.message.isNotEmpty()) {
            Text(vm.message, modifier = Modifier.padding(top = 12.dp))
        }
    }
}