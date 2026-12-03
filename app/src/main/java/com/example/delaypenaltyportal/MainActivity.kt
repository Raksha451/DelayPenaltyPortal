package com.example.delaypenaltyportal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.delaypenaltyportal.ui.AddDeliveryScreen
import com.example.delaypenaltyportal.ui.DeliveriesScreen
import com.example.delaypenaltyportal.ui.PortalViewModel
import com.example.delaypenaltyportal.ui.SummaryScreen
import com.example.delaypenaltyportal.ui.theme.DelayPenaltyPortalTheme
import com.example.delaypenaltyportal.ui.ImportScreen

class MainActivity : ComponentActivity() {
    private val vm: PortalViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DelayPenaltyPortalTheme {
                var tab by remember { mutableIntStateOf(0) }
                val titles = listOf("Add", "Import", "Deliveries", "Vendor Summary")

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(modifier = Modifier.padding(innerPadding)) {
                        TabRow(selectedTabIndex = tab) {
                            titles.forEachIndexed { i, title ->
                                Tab(selected = tab == i, onClick = { tab = i },
                                    text = { Text(title) })
                            }
                        }
                        when (tab) {
                            0 -> AddDeliveryScreen(vm)
                            1 -> ImportScreen(vm)
                            2 -> DeliveriesScreen(vm)
                            else -> SummaryScreen(vm)
                        }
                    }
                }
            }
        }
    }
}