package com.ethiostem.bridge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.ui.*
import com.ethiostem.bridge.ui.theme.*
import com.ethiostem.bridge.util.UserSessionManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EthioSTEMBridgeTheme {
                EthioSTEMAppRoot()
            }
        }
    }
}

@Composable
fun EthioSTEMAppRoot() {
    val context = LocalContext.current
    var isLoggedIn by remember { mutableStateOf(UserSessionManager.isLoggedIn(context)) }

    if (!isLoggedIn) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            color = WarmIvoryBackground
        ) {
            AuthScreen(
                onAuthSuccess = { isLoggedIn = true }
            )
        }
    } else {
        MainAppScaffold(
            onSignOut = { isLoggedIn = false }
        )
    }
}

@Composable
fun MainAppScaffold(onSignOut: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvoryBackground),
        containerColor = WarmIvoryBackground,
        bottomBar = {
            NavigationBar(
                containerColor = StandardCardWhite,
                tonalElevation = 8.dp
            ) {
                val itemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = VioletPrimary,
                    selectedTextColor = VioletPrimary,
                    indicatorColor = LavenderSelected,
                    unselectedIconColor = MutedPlumGray,
                    unselectedTextColor = MutedPlumGray
                )

                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Reader") },
                    label = { Text("Reader") },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Science, contentDescription = "Labs") },
                    label = { Text("Labs") },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "Assist") },
                    label = { Text("Assist") },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    colors = itemColors
                )
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (selectedTab) {
            0 -> DashboardScreen(onNavigateToTab = { selectedTab = it }, modifier = contentModifier)
            1 -> BilingualReaderScreen(modifier = contentModifier)
            2 -> VirtualLabScreen(modifier = contentModifier)
            3 -> AiAssistantScreen(modifier = contentModifier)
            else -> ProfileScreen(onSignOut = onSignOut, modifier = contentModifier)
        }
    }
}
