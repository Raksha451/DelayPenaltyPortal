package com.example.delaypenaltyportal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.example.delaypenaltyportal.ui.*
import com.example.delaypenaltyportal.ui.theme.DelayPenaltyPortalTheme

class MainActivity : ComponentActivity() {
    private val vm: PortalViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DelayPenaltyPortalTheme {
                var selectedTab by remember { mutableIntStateOf(0) }
                
                val navigationItems = listOf(
                    NavigationItem("Add", Icons.Default.Add),
                    NavigationItem("Import", Icons.Default.CloudUpload),
                    NavigationItem("Audit", Icons.AutoMirrored.Filled.List),
                    NavigationItem("Summary", Icons.Default.Assessment)
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { 
                                Text(
                                    "Vanguard MedLogix",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                ) 
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                titleContentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar {
                            navigationItems.forEachIndexed { index, item ->
                                NavigationBarItem(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    label = { Text(item.title) },
                                    icon = { Icon(item.icon, contentDescription = item.title) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (selectedTab) {
                            0 -> AddDeliveryScreen(vm)
                            1 -> ImportScreen(vm)
                            2 -> DeliveriesScreen(vm)
                            3 -> SummaryScreen(vm)
                        }
                    }
                }
            }
        }
    }
}

data class NavigationItem(val title: String, val icon: ImageVector)
