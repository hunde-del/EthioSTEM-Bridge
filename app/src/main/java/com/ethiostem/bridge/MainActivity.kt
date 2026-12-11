package com.ethiostem.bridge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import com.ethiostem.bridge.ui.AiAssistantScreen
import com.ethiostem.bridge.ui.AuthScreen
import com.ethiostem.bridge.ui.BilingualReaderScreen
import com.ethiostem.bridge.ui.DashboardScreen
import com.ethiostem.bridge.ui.ProfileScreen
import com.ethiostem.bridge.ui.VirtualLabScreen
import com.ethiostem.bridge.ui.theme.EthioSTEMBridgeTheme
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
        // MANDATORY APP LAUNCH AUTHENTICATION GATE
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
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
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "STEM Reader") },
                    label = { Text("Reader") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Science, contentDescription = "Virtual Lab") },
                    label = { Text("Labs") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Helper") },
                    label = { Text("AI") }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    ) { innerPadding ->
        val bottomModifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        when (selectedTab) {
            0 -> DashboardScreen(onNavigateToTab = { selectedTab = it }, modifier = bottomModifier)
            1 -> BilingualReaderScreen(modifier = bottomModifier)
            2 -> VirtualLabScreen(modifier = bottomModifier)
            3 -> AiAssistantScreen(modifier = bottomModifier)
            else -> ProfileScreen(onSignOut = onSignOut, modifier = bottomModifier)
        }
    }
}
