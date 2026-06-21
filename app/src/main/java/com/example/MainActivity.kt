package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var selectedTab by remember { mutableStateOf("home") }
                var isAdminMode by remember { mutableStateOf(false) }

                Scaffold(
                    bottomBar = {
                        NavigationBar(
                            modifier = Modifier.testTag("app_navigation_bar")
                        ) {
                            NavigationBarItem(
                                selected = selectedTab == "home",
                                onClick = { selectedTab = "home" },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                label = { Text("Home", fontSize = 10.sp) },
                                modifier = Modifier.testTag("nav_home")
                            )
                            NavigationBarItem(
                                selected = selectedTab == "products",
                                onClick = { selectedTab = "products" },
                                icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Shop") },
                                label = { Text("Spares", fontSize = 10.sp) },
                                modifier = Modifier.testTag("nav_spares")
                            )
                            NavigationBarItem(
                                selected = selectedTab == "services",
                                onClick = { selectedTab = "services" },
                                icon = { Icon(Icons.Default.Build, contentDescription = "Repairs") },
                                label = { Text("Book Desk", fontSize = 10.sp) },
                                modifier = Modifier.testTag("nav_book_desk")
                            )
                            NavigationBarItem(
                                selected = selectedTab == "ai",
                                onClick = { selectedTab = "ai" },
                                icon = { Icon(Icons.Default.Psychology, contentDescription = "AI Specialist") },
                                label = { Text("AI Support", fontSize = 10.sp) },
                                modifier = Modifier.testTag("nav_ai")
                            )
                            NavigationBarItem(
                                selected = selectedTab == "portal",
                                onClick = { selectedTab = "portal" },
                                icon = { Icon(if (isAdminMode) Icons.Default.AdminPanelSettings else Icons.Default.AccountBox, contentDescription = "Portal") },
                                label = { Text(if (isAdminMode) "Admin" else "My Desk", fontSize = 10.sp) },
                                modifier = Modifier.testTag("nav_portal")
                            )
                        }
                    },
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(
                                    text = if (selectedTab == "portal" && isAdminMode) "SKB CONTROL PANEL" else "SKB COMPUTER",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                            },
                            actions = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    Text(
                                        text = if (isAdminMode) "ADMIN PANEL" else "CLIENT VIEWS", 
                                        fontSize = 9.sp, 
                                        fontWeight = FontWeight.Bold, 
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Switch(
                                        checked = isAdminMode,
                                        onCheckedChange = { 
                                            isAdminMode = it 
                                            selectedTab = "portal"
                                        },
                                        modifier = Modifier
                                            .scale(0.75f)
                                            .testTag("admin_role_toggle")
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (selectedTab) {
                            "home" -> HomeScreen(
                                viewModel = viewModel,
                                onNavigateToProducts = { selectedTab = "products" },
                                onNavigateToServices = { selectedTab = "services" },
                                onNavigateToAi = { selectedTab = "ai" }
                            )
                            "products" -> ProductCatalogScreen(viewModel = viewModel)
                            "services" -> ServicesScreen(
                                viewModel = viewModel,
                                onSuccessTransition = {
                                    selectedTab = "portal"
                                    isAdminMode = false
                                }
                            )
                            "ai" -> AiChatScreen(viewModel = viewModel)
                            "portal" -> {
                                if (isAdminMode) {
                                    AdminConsoleScreen(viewModel = viewModel)
                                } else {
                                    ClientPortalScreen(viewModel = viewModel)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
