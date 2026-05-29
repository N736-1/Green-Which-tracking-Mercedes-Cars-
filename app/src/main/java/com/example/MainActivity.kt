package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AffiliateViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: AffiliateViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainLayout(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainLayout(viewModel: AffiliateViewModel) {
    // Determine bottom navigation tab state
    var currentTab by remember { mutableStateOf("home") } // "home", "catalog", "payment", "account", "drives"

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        bottomBar = {
            // High fidelity bottom navigation exactly matching Geometric Balance design html:
            // "h-20 bg-white border-t border-gray-200 flex items-center justify-around px-2"
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .testTag("app_bottom_nav"),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                // Border top structure
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // High fidelity bottom navigation exactly matching Geometric Balance layout
                        listOf(
                            Triple("home", "Home", Icons.Default.Home),
                            Triple("catalog", "Catalog", Icons.Default.Search),
                            Triple("leads", "Leads", Icons.Default.Group),
                            Triple("payment", "Cart", Icons.Default.ShoppingCart),
                            Triple("account", "Wallet", Icons.Default.AccountBalanceWallet),
                            Triple("drives", "Drives", Icons.Default.DirectionsCar)
                        ).forEach { (code, name, icon) ->
                            val isSelected = currentTab == code
                            val activeColor = MaterialTheme.colorScheme.primary // Solid black in Light Scheme
                            val inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable { currentTab = code }
                                    .testTag("nav_tab_$code"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = name,
                                    tint = if (isSelected) activeColor else inactiveColor,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = name,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) activeColor else inactiveColor,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Beautiful crossfade screen switching animation
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "ScreenTransition"
            ) { tab ->
                when (tab) {
                    "home" -> DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToCatalog = { currentTab = "catalog" },
                        onNavigateToWallet = { currentTab = "account" },
                        onNavigateToTrace = { currentTab = "account" },
                        onNavigateToTestDrive = { currentTab = "drives" }
                    )
                    "catalog" -> CarCatalogScreen(
                        viewModel = viewModel
                    )
                    "leads" -> LeadManagementScreen(
                        viewModel = viewModel,
                        onNavigateToCatalog = { currentTab = "catalog" }
                    )
                    "payment" -> CartScreen(
                        viewModel = viewModel,
                        onNavigateToTrace = { currentTab = "account" }
                    )
                    "account" -> TraceScreen(
                        viewModel = viewModel
                    )
                    "drives" -> TestDriveScreen(
                        viewModel = viewModel,
                        onNavigateToCatalog = { currentTab = "catalog" }
                    )
                }
            }
        }
    }
}
