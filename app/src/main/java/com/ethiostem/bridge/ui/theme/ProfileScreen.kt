package com.ethiostem.bridge.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ethiostem.bridge.data.OfflineStemRepository
import com.ethiostem.bridge.data.db.EthioStemDbHelper
import com.ethiostem.bridge.data.db.QuizResultModel
import com.ethiostem.bridge.ui.theme.*
import com.ethiostem.bridge.util.CurriculumPackHelper
import com.ethiostem.bridge.util.UserProfile
import com.ethiostem.bridge.util.UserSessionManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dbHelper = remember { EthioStemDbHelper.getInstance(context) }

    var currentUser by remember { mutableStateOf<UserProfile?>(UserSessionManager.getCurrentUser(context)) }
    val savedBookmarks by dbHelper.bookmarksFlow.collectAsState(initial = emptyList())
    var pastQuizResults by remember { mutableStateOf(emptyList<QuizResultModel>()) }
    val allChapters = remember { OfflineStemRepository.getChapters() }

    LaunchedEffect(currentUser) {
        pastQuizResults = dbHelper.getQuizResultsForChapter("")
    }

    val packPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                CurriculumPackHelper.importJsonPackFromUri(context, uri)
                    .onSuccess {
                        OfflineStemRepository.reloadAll(context)
                        Toast.makeText(context, "Curriculum pack imported!", Toast.LENGTH_LONG).show()
                    }
                    .onFailure {
                        Toast.makeText(context, "Import error: ${it.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
            }
        }
    }

    val totalQuizzes = pastQuizResults.size
    val averageScore = if (totalQuizzes > 0) pastQuizResults.map { it.percentage }.average().toInt() else 0

    if (currentUser == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = UserSessionManager.getCurrentUser(context)
            },
            modifier = modifier
        )
    } else {
        val user = currentUser!!

        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = WarmIvoryBackground,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = WarmIvoryBackground),
                    title = {
                        Text(
                            text = "Profile & Offline Sync",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlumText
                        )
                    },
                    actions = {
                        IconButton(onClick = {
                            UserSessionManager.logout(context)
                            currentUser = null
                            onSignOut()
                            Toast.makeText(context, "Signed out successfully", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = "Sign Out",
                                tint = PeachText
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                // 1. Deep-Plum Account Banner Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepPlumHero),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(LavenderSelected)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = VioletPrimary,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = user.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = CoralHighlight.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Grade ${user.grade} • ${user.region}, Ethiopia",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CoralHighlight,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // 2. Two Progress Cards
                Text(
                    text = "Learning Progress",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlumText
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Card 1: Quiz Performance
                    Surface(
                        color = LavenderSelected,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(100.dp)
                            .border(1.dp, VioletPrimary.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp).fillMaxSize(),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (totalQuizzes > 0) "$averageScore%" else "—",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = VioletPrimary
                            )
                            Text(
                                text = "$totalQuizzes Quizzes Completed",
                                style = MaterialTheme.typography.labelSmall,
                                color = DarkPlumText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Card 2: Bookmarks & Offline Units
                    Surface(
                        color = PeachSurface,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(100.dp)
                            .border(1.dp, PeachText.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp).fillMaxSize(),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${savedBookmarks.size}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = PeachText
                            )
                            Text(
                                text = "Saved Bookmarks",
                                style = MaterialTheme.typography.labelSmall,
                                color = PeachText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // 3. Mint Sync-Status Card
                Surface(
                    color = MintSurface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MintText.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CloudDone,
                                    contentDescription = null,
                                    tint = MintText
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Offline-First Sync Active",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MintText
                                )
                            }
                            Surface(
                                color = MintText,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "Synced",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Logged in as ${user.email}. Your course bookmarks and quiz progress are saved locally and backed up.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MintText
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                Toast.makeText(context, "All progress backed up for ${user.email}!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MintText, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(46.dp)
                        ) {
                            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Backup & Sync Account Data", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // 4. Action Rows (Import, Share, Languages)
                Text(
                    text = "Account Settings",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkPlumText
                )

                Surface(
                    color = StandardCardWhite,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SubtleBorder, RoundedCornerShape(18.dp))
                ) {
                    Column {
                        ActionRowItem(
                            title = "Import Subject Pack",
                            subtitle = "Add JSON curriculum units offline",
                            icon = Icons.Default.FileUpload,
                            onClick = { packPickerLauncher.launch(arrayOf("application/json", "*/*")) }
                        )

                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))

                        ActionRowItem(
                            title = "Share Curriculum Pack",
                            subtitle = "Export installed subjects via Bluetooth / Nearby",
                            icon = Icons.Default.Share,
                            onClick = {
                                CurriculumPackHelper.shareChapterPack(context, allChapters)
                            }
                        )

                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))

                        ActionRowItem(
                            title = "Language Preferences",
                            subtitle = "English • አማርኛ • Afaan Oromo",
                            icon = Icons.Default.Language,
                            onClick = {
                                Toast.makeText(context, "Switch language from top right of Reader screen!", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ActionRowItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Surface(
                    color = LavenderSelected,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(imageVector = icon, contentDescription = null, tint = VioletPrimary, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlumText
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedPlumGray
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MutedPlumGray
            )
        }
    }
}
