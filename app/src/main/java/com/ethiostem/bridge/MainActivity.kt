package com.ethiostem.bridge

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.ui.*
import com.ethiostem.bridge.ui.theme.*
import com.ethiostem.bridge.util.UserSessionManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            EthioSTEMBridgeTheme {
                EthioSTEMAppRoot()
            }
        }
    }
}

private data class NavTabItem(
    val index: Int,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun EthioSTEMAppRoot() {
    val context = LocalContext.current
    var isLoggedIn by remember { mutableStateOf(UserSessionManager.isLoggedIn(context)) }

    AnimatedContent(
        targetState = isLoggedIn,
        transitionSpec = { fadeIn(tween(320)) togetherWith fadeOut(tween(240)) },
        label = "auth_root_transition"
    ) { loggedIn ->
        if (!loggedIn) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WarmIvoryBackground),
                color = WarmIvoryBackground
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                    HorizontalDivider(color = NavBarBorder, thickness = 1.dp)
                    Box(modifier = Modifier.weight(1f)) {
                        AuthScreen(
                            onAuthSuccess = { isLoggedIn = true }
                        )
                    }
                    HorizontalDivider(color = NavBarBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                }
            }
        } else {
            MainAppScaffold(
                onSignOut = { isLoggedIn = false }
            )
        }
    }
}

@Composable
fun MainAppScaffold(onSignOut: () -> Unit) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var readerTargetSubject by remember { mutableStateOf<String?>(null) }
    val stateHolder = rememberSaveableStateHolder()

    val tabs = remember {
        listOf(
            NavTabItem(0, "Home", Icons.Filled.Home, Icons.Outlined.Home),
            NavTabItem(1, "Reader", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
            NavTabItem(2, "Labs", Icons.Filled.Science, Icons.Outlined.Science),
            NavTabItem(3, "Assist", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
            NavTabItem(4, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = WarmIvoryBackground,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WarmIvoryBackground)
            ) {
                Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                HorizontalDivider(
                    color = NavBarBorder,
                    thickness = 1.dp
                )
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                        ambientColor = DarkPlumText.copy(alpha = 0.08f),
                        spotColor = DarkPlumText.copy(alpha = 0.12f)
                    )
                    .background(
                        color = StandardCardWhite,
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                    )
            ) {
                HorizontalDivider(color = NavBarBorder, thickness = 1.dp)
                NavigationBar(
                    containerColor = StandardCardWhite,
                    tonalElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val itemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = VioletPrimary,
                        selectedTextColor = VioletPrimary,
                        indicatorColor = LavenderSelected,
                        unselectedIconColor = MutedPlumGray,
                        unselectedTextColor = MutedPlumGray
                    )

                    tabs.forEach { tab ->
                        val isSelected = selectedTab == tab.index
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (tab.index != 1) readerTargetSubject = null
                                selectedTab = tab.index
                            },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            colors = itemColors
                        )
                    }
                }
                HorizontalDivider(color = NavBarBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                fadeIn(tween(220)) togetherWith fadeOut(tween(150))
            },
            label = "main_tab_transition",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { tabIndex ->
            stateHolder.SaveableStateProvider(tabIndex) {
                when (tabIndex) {
                    0 -> DashboardScreen(
                        onNavigateToTab = { selectedTab = it },
                        onOpenSubject = { subject ->
                            readerTargetSubject = subject
                            selectedTab = 1
                        }
                    )
                    1 -> BilingualReaderScreen(
                        initialSubjectFilter = readerTargetSubject,
                        onConsumeSubjectFilter = { readerTargetSubject = null }
                    )
                    2 -> VirtualLabScreen()
                    3 -> AiAssistantScreen()
                    else -> ProfileScreen(onSignOut = onSignOut)
                }
            }
        }
    }
}
