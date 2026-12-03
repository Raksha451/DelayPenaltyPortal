package com.example.delaypenaltyportal.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ImportScreen(vm: PortalViewModel) {
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) vm.importFromUri(uri)
    }

    Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Import delivery log (CSV)")
        Text(
            "Columns: deliveryId, vendorId, contractId, scheduledTime, actualTime, slaWindowMinutes, payout",
            modifier = Modifier.padding(top = 8.dp)
        )
        Button(
            modifier = Modifier.padding(top = 12.dp),
            onClick = { picker.launch(arrayOf("text/*", "application/csv", "application/vnd.ms-excel")) }
        ) { Text("Choose CSV file") }

        Button(
            modifier = Modifier.padding(top = 8.dp),
            onClick = { vm.importSampleData() }
        ) { Text("Load sample data") }

        if (vm.importMessage.isNotEmpty()) {
            Text(vm.importMessage, modifier = Modifier.padding(top = 16.dp))
        }
    }
}