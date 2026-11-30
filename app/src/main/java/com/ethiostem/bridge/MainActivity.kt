package com.ethiostem.bridge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.ethiostem.bridge.ui.AiAssistantScreen
import com.ethiostem.bridge.ui.BilingualReaderScreen
import com.ethiostem.bridge.ui.VirtualLabScreen
import com.ethiostem.bridge.ui.theme.EthioSTEMBridgeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EthioSTEMBridgeTheme {
                MainAppScaffold()
            }
        }
    }
}

@Composable
fun MainAppScaffold() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = "STEM Reader") },
                    label = { Text("STEM Bridge") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Science, contentDescription = "Virtual Lab") },
                    label = { Text("Virtual Lab") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Helper") },
                    label = { Text("AI Helper") }
                )
            }
        }
    ) { innerPadding ->
        val bottomModifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        when (selectedTab) {
            0 -> BilingualReaderScreen(modifier = bottomModifier)
            1 -> VirtualLabScreen(modifier = bottomModifier)
            2 -> AiAssistantScreen(modifier = bottomModifier)
        }
    }
}
