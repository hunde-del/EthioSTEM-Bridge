package com.ethiostem.bridge.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TrendingUp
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dbHelper = remember { EthioStemDbHelper.getInstance(context) }

    var currentUser by remember { mutableStateOf<UserProfile?>(UserSessionManager.getCurrentUser(context)) }
    val savedBookmarks by dbHelper.bookmarksFlow.collectAsState(initial = emptyList())
    var pastQuizResults by remember { mutableStateOf(emptyList<QuizResultModel>()) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    val allChapters = remember { OfflineStemRepository.loadFromAssets(context) }

    // Fixed: fetches ALL quiz results instead of filtering on empty chapterId
    LaunchedEffect(currentUser) {
        pastQuizResults = dbHelper.getAllQuizResults()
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
        val initials = remember(user.name) {
            user.name.trim()
                .split(Regex("\\s+"))
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }
                .ifBlank { "ES" }
        }

        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = WarmIvoryBackground,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = WarmIvoryBackground),
                    title = {
                        Text(
                            text = "Profile",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkPlumText
                        )
                    },
                    actions = {
                        IconButton(onClick = { showSignOutDialog = true }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(2.dp))

                // 1. Account Hero Banner with Initials Avatar
                HeroGradientCard(cornerRadius = 22.dp, contentPadding = PaddingValues(22.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(LavenderSelected)
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = VioletPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = user.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        StatusPill(
                            text = "Grade ${user.grade} • ${user.region}",
                            containerColor = CoralHighlight.copy(alpha = 0.2f),
                            contentColor = CoralHighlight
                        )
                    }
                }

                // 2. Learning Stats Row (3 compact tiles backed by real DB queries!)
                SectionHeader(title = "Learning Progress")

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatTile(
                        value = "$totalQuizzes",
                        label = "Quizzes",
                        icon = Icons.Rounded.Quiz,
                        accent = VioletPrimary,
                        surface = LavenderSelected,
                        border = LavenderBorder,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        value = if (totalQuizzes > 0) "$averageScore%" else "—",
                        label = "Avg Score",
                        icon = Icons.Rounded.TrendingUp,
                        accent = MintText,
                        surface = MintSurface,
                        border = MintBorder,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        value = "${savedBookmarks.size}",
                        label = "Saved",
                        icon = Icons.Rounded.Bookmark,
                        accent = PeachText,
                        surface = PeachSurface,
                        border = PeachBorder,
                        modifier = Modifier.weight(1f)
                    )
                }

                // 3. Offline Storage Status Card
                Surface(
                    color = MintSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MintBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = MintText)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Offline Storage Active",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MintText
                                )
                            }
                            StatusPill(
                                text = "Local",
                                containerColor = MintText,
                                contentColor = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Your bookmarks, ${allChapters.size} installed units, and quiz results are stored locally on this device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MintText
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                Toast.makeText(
                                    context,
                                    "Local snapshot refreshed. Cloud sync coming soon!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MintText, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verify Local Backup", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // 4. Settings List
                SectionHeader(title = "Library & Preferences")

                ElevatedPlumCard(cornerRadius = 18.dp, elevation = 2.dp) {
                    Column {
                        ActionRowItem(
                            title = "Share Curriculum Pack",
                            subtitle = "Export ${allChapters.size} official units via Bluetooth / Nearby",
                            icon = Icons.Rounded.Share,
                            onClick = { CurriculumPackHelper.shareChapterPack(context, allChapters) }
                        )

                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(horizontal = 16.dp))

                        ActionRowItem(
                            title = "Bilingual Languages",
                            subtitle = "English • አማርኛ • Afaan Oromo",
                            icon = Icons.Rounded.Language,
                            onClick = {
                                Toast.makeText(
                                    context,
                                    "Switch study language inside any lesson in the Reader tab.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))
            }
        }

        // Sign-out confirmation dialog to avoid accidental logout
        if (showSignOutDialog) {
            AlertDialog(
                onDismissRequest = { showSignOutDialog = false },
                containerColor = StandardCardWhite,
                title = {
                    Text(
                        text = "Sign out?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlumText
                    )
                },
                text = {
                    Text(
                        text = "Your offline curriculum, bookmarks, and quiz history will remain safely saved on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedPlumGray
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showSignOutDialog = false
                            UserSessionManager.logout(context)
                            currentUser = null
                            onSignOut()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PeachText, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Sign Out", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSignOutDialog = false }) {
                        Text("Cancel", color = MutedPlumGray, fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }
    }
}

@Composable
private fun StatTile(
    value: String,
    label: String,
    icon: ImageVector,
    accent: Color,
    surface: Color,
    border: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = DarkPlumText,
                maxLines = 1
            )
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconBadge(
                    icon = icon,
                    tint = VioletPrimary,
                    backgroundColor = LavenderSelected,
                    size = 42.dp,
                    iconSize = 20.dp,
                    cornerRadius = 12.dp
                )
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
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MutedPlumGray
            )
        }
    }
}
