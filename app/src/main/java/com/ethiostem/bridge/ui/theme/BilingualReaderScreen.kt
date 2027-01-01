package com.ethiostem.bridge.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ethiostem.bridge.data.OfflineStemRepository
import com.ethiostem.bridge.data.StemChapter
import com.ethiostem.bridge.data.db.BookmarkModel
import com.ethiostem.bridge.data.db.EthioStemDbHelper
import com.ethiostem.bridge.ui.theme.*
import com.ethiostem.bridge.util.UserSessionManager
import kotlinx.coroutines.launch

enum class MotherTongue(val label: String) {
    ENGLISH("English"),
    AMHARIC("አማርኛ"),
    AFAAN_OROMO("Oromo")
}

sealed class ReaderNavState(val depth: Int) {
    object GradeHub : ReaderNavState(0)
    data class SubjectHub(val grade: Int) : ReaderNavState(1)
    data class ChapterList(val grade: Int, val subject: String) : ReaderNavState(2)
    data class ReaderDetail(val grade: Int, val subject: String, val chapterId: String) : ReaderNavState(3)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BilingualReaderScreen(
    initialSubjectFilter: String? = null,
    onConsumeSubjectFilter: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dbHelper = remember { EthioStemDbHelper.getInstance(context) }
    val userGrade = remember { UserSessionManager.getCurrentUser(context)?.grade ?: 9 }

    val allChapters = remember { OfflineStemRepository.loadFromAssets(context) }
    var navState by remember { mutableStateOf<ReaderNavState>(ReaderNavState.GradeHub) }
    var selectedLang by remember { mutableStateOf(MotherTongue.AMHARIC) }

    var showQuizDialog by remember { mutableStateOf(false) }
    var showBookmarksDialog by remember { mutableStateOf(false) }

    val savedBookmarks by dbHelper.bookmarksFlow.collectAsState(initial = emptyList())

    // Honor shortcut taps from Dashboard (e.g., tapping Physics or Bookmarked Unit)
    LaunchedEffect(initialSubjectFilter) {
        if (!initialSubjectFilter.isNullOrBlank()) {
            navState = ReaderNavState.ChapterList(userGrade, initialSubjectFilter)
            onConsumeSubjectFilter()
        }
    }

    BackHandler(enabled = navState !is ReaderNavState.GradeHub) {
        navState = when (val state = navState) {
            is ReaderNavState.ReaderDetail -> ReaderNavState.ChapterList(state.grade, state.subject)
            is ReaderNavState.ChapterList -> ReaderNavState.SubjectHub(state.grade)
            is ReaderNavState.SubjectHub -> ReaderNavState.GradeHub
            else -> ReaderNavState.GradeHub
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = WarmIvoryBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WarmIvoryBackground),
                navigationIcon = {
                    if (navState !is ReaderNavState.GradeHub) {
                        IconButton(
                            onClick = {
                                navState = when (val state = navState) {
                                    is ReaderNavState.ReaderDetail -> ReaderNavState.ChapterList(state.grade, state.subject)
                                    is ReaderNavState.ChapterList -> ReaderNavState.SubjectHub(state.grade)
                                    is ReaderNavState.SubjectHub -> ReaderNavState.GradeHub
                                    else -> ReaderNavState.GradeHub
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = DarkPlumText
                            )
                        }
                    }
                },
                title = {
                    val titleText = when (val state = navState) {
                        is ReaderNavState.GradeHub -> "STEM Reader"
                        is ReaderNavState.SubjectHub -> "Grade ${state.grade} Subjects"
                        is ReaderNavState.ChapterList -> "G${state.grade} ${state.subject}"
                        is ReaderNavState.ReaderDetail -> state.subject
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (navState is ReaderNavState.GradeHub) {
                            IconBadge(
                                icon = Icons.AutoMirrored.Rounded.MenuBook,
                                tint = VioletPrimary,
                                backgroundColor = LavenderSelected,
                                size = 34.dp,
                                iconSize = 18.dp,
                                cornerRadius = 10.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkPlumText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    BadgedBox(
                        badge = {
                            if (savedBookmarks.isNotEmpty()) {
                                Badge(
                                    containerColor = VioletPrimary,
                                    contentColor = Color.White
                                ) {
                                    Text("${savedBookmarks.size}")
                                }
                            }
                        },
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        IconButton(onClick = { showBookmarksDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = "Saved Bookmarks",
                                tint = if (savedBookmarks.isNotEmpty()) VioletPrimary else MutedPlumGray
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = navState,
                transitionSpec = {
                    val forward = targetState.depth >= initialState.depth
                    val enter = slideInHorizontally(tween(260)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(220))
                    val exit = slideOutHorizontally(tween(220)) { if (forward) -it / 5 else it / 5 } + fadeOut(tween(160))
                    enter togetherWith exit
                },
                label = "reader_page_transition"
            ) { state ->
                when (state) {
                    is ReaderNavState.GradeHub -> GradeHubPage(
                        userGrade = userGrade,
                        allChapters = allChapters,
                        onSelectGrade = { grade -> navState = ReaderNavState.SubjectHub(grade) }
                    )

                    is ReaderNavState.SubjectHub -> SubjectHubPage(
                        grade = state.grade,
                        allChapters = allChapters,
                        onSelectSubject = { subject -> navState = ReaderNavState.ChapterList(state.grade, subject) }
                    )

                    is ReaderNavState.ChapterList -> {
                        val chaptersForSubject = allChapters.filter {
                            it.grade == state.grade && it.subject.equals(state.subject, ignoreCase = true)
                        }
                        ChapterListPage(
                            grade = state.grade,
                            subject = state.subject,
                            chapters = chaptersForSubject,
                            bookmarkedIds = savedBookmarks.map { it.chapterId }.toSet(),
                            onSelectChapter = { chapterId ->
                                navState = ReaderNavState.ReaderDetail(state.grade, state.subject, chapterId)
                            }
                        )
                    }

                    is ReaderNavState.ReaderDetail -> {
                        val chapter = allChapters.find { it.id == state.chapterId }
                        if (chapter != null) {
                            val isBookmarked = savedBookmarks.any { it.chapterId == chapter.id }
                            ReaderDetailPage(
                                chapter = chapter,
                                selectedLang = selectedLang,
                                onLangSelected = { selectedLang = it },
                                isBookmarked = isBookmarked,
                                onToggleBookmark = {
                                    scope.launch {
                                        if (isBookmarked) {
                                            dbHelper.deleteBookmark(chapter.id)
                                            Toast.makeText(context, "Removed from bookmarks", Toast.LENGTH_SHORT).show()
                                        } else {
                                            dbHelper.insertBookmark(
                                                BookmarkModel(
                                                    chapterId = chapter.id,
                                                    subject = chapter.subject,
                                                    grade = chapter.grade,
                                                    titleEn = chapter.titleEn
                                                )
                                            )
                                            Toast.makeText(context, "Saved to bookmarks", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                onStartQuiz = { showQuizDialog = true }
                            )

                            if (showQuizDialog) {
                                ChapterQuizDialog(
                                    chapter = chapter,
                                    lang = selectedLang,
                                    onDismiss = { showQuizDialog = false }
                                )
                            }
                        } else {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Chapter not found.", color = MutedPlumGray)
                            }
                        }
                    }
                }
            }
        }
    }

    // Saved Bookmarks Manager Dialog
    if (showBookmarksDialog) {
        Dialog(
            onDismissRequest = { showBookmarksDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = WarmIvoryBackground,
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .heightIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(
                                icon = Icons.Rounded.Bookmark,
                                tint = VioletPrimary,
                                backgroundColor = LavenderSelected,
                                size = 36.dp,
                                iconSize = 18.dp,
                                cornerRadius = 10.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Saved Bookmarks",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = DarkPlumText
                            )
                        }
                        IconButton(onClick = { showBookmarksDialog = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = DarkPlumText)
                        }
                    }

                    HorizontalDivider(color = SubtleBorder)

                    if (savedBookmarks.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconBadge(
                                icon = Icons.Rounded.Bookmark,
                                tint = MutedPlumGray,
                                backgroundColor = WarmIvoryElevated,
                                size = 54.dp,
                                iconSize = 26.dp,
                                cornerRadius = 16.dp
                            )
                            Text(
                                text = "No bookmarks yet",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = DarkPlumText
                            )
                            Text(
                                text = "Tap the bookmark icon inside any lesson to save it for quick review.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedPlumGray
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            items(savedBookmarks, key = { it.chapterId }) { bmk ->
                                val style = subjectStyleFor(bmk.subject)
                                InteractiveCard(
                                    onClick = {
                                        val targetChapter = allChapters.find { it.id == bmk.chapterId }
                                        if (targetChapter != null) {
                                            navState = ReaderNavState.ReaderDetail(
                                                targetChapter.grade,
                                                targetChapter.subject,
                                                targetChapter.id
                                            )
                                        }
                                        showBookmarksDialog = false
                                    },
                                    cornerRadius = 14.dp,
                                    contentPadding = PaddingValues(14.dp),
                                    elevation = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            IconBadge(
                                                icon = style.icon,
                                                tint = style.accent,
                                                backgroundColor = style.surface,
                                                size = 38.dp,
                                                iconSize = 19.dp,
                                                cornerRadius = 10.dp
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = "Grade ${bmk.grade} • ${bmk.subject}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = style.accent,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = bmk.titleEn,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DarkPlumText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                scope.launch { dbHelper.deleteBookmark(bmk.chapterId) }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Remove bookmark",
                                                tint = MutedPlumGray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ================= LEVEL 1: GRADE HUB PAGE =================
@Composable
private fun GradeHubPage(
    userGrade: Int,
    allChapters: List<StemChapter>,
    onSelectGrade: (Int) -> Unit
) {
    val grades = listOf(
        9 to "Secondary • Core STEM Foundations",
        10 to "Secondary • Applied STEM & Labs",
        11 to "Preparatory • Advanced Concepts",
        12 to "National Exam Prep • Mastery"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
    ) {
        item {
            Text(
                text = "Choose your grade level",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkPlumText
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "All units include English textbook excerpts with Amharic & Afaan Oromo guides.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedPlumGray
            )
        }

        items(grades) { (gradeNum, description) ->
            val isMyGrade = gradeNum == userGrade
            val unitCount = allChapters.count { it.grade == gradeNum }

            InteractiveCard(
                onClick = { onSelectGrade(gradeNum) },
                containerColor = if (isMyGrade) LavenderSelected else StandardCardWhite,
                borderColor = if (isMyGrade) VioletPrimary else SubtleBorder,
                borderWidth = if (isMyGrade) 1.5.dp else 1.dp,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = if (isMyGrade) VioletPrimary else WarmIvoryElevated,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$gradeNum",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isMyGrade) Color.White else VioletPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Grade $gradeNum",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkPlumText
                                )
                                if (isMyGrade) {
                                    StatusPill(
                                        text = "Your Grade",
                                        containerColor = VioletPrimary,
                                        contentColor = Color.White
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedPlumGray
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "$unitCount ${if (unitCount == 1) "unit" else "units"} available offline",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isMyGrade) VioletPrimary else MutedPlumGray
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Open Grade $gradeNum",
                        tint = if (isMyGrade) VioletPrimary else MutedPlumGray
                    )
                }
            }
        }
    }
}

// ================= LEVEL 2: SUBJECT HUB PAGE =================
@Composable
private fun SubjectHubPage(
    grade: Int,
    allChapters: List<StemChapter>,
    onSelectSubject: (String) -> Unit
) {
    val subjects = listOf("Physics", "Chemistry", "Biology", "Mathematics")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
    ) {
        item {
            Text(
                text = "Grade $grade Curriculum",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkPlumText
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Pick a subject to open chapters, bilingual glossary terms, and self-checks.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedPlumGray
            )
        }

        items(subjects) { subjectName ->
            val style = subjectStyleFor(subjectName)
            val count = allChapters.count {
                it.grade == grade && it.subject.equals(subjectName, ignoreCase = true)
            }

            InteractiveCard(
                onClick = { onSelectSubject(subjectName) },
                containerColor = style.surface.copy(alpha = 0.65f),
                borderColor = style.border,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconBadge(
                            icon = style.icon,
                            tint = style.accent,
                            backgroundColor = Color.White,
                            size = 50.dp,
                            iconSize = 25.dp,
                            cornerRadius = 14.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = subjectName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = DarkPlumText
                            )
                            Text(
                                text = style.tagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedPlumGray
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "$count ${if (count == 1) "chapter" else "chapters"} ready",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = style.accent
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Open $subjectName",
                        tint = style.accent
                    )
                }
            }
        }
    }
}

// ================= LEVEL 3: CHAPTER LIST PAGE =================
@Composable
private fun ChapterListPage(
    grade: Int,
    subject: String,
    chapters: List<StemChapter>,
    bookmarkedIds: Set<String>,
    onSelectChapter: (String) -> Unit
) {
    val style = subjectStyleFor(subject)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconBadge(
                    icon = style.icon,
                    tint = style.accent,
                    backgroundColor = style.surface,
                    size = 38.dp,
                    iconSize = 20.dp,
                    cornerRadius = 11.dp
                )
                Column {
                    Text(
                        text = "Grade $grade $subject",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DarkPlumText
                    )
                    Text(
                        text = "${chapters.size} offline ${if (chapters.size == 1) "unit" else "units"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedPlumGray
                    )
                }
            }
        }

        if (chapters.isEmpty()) {
            item {
                ElevatedPlumCard(cornerRadius = 18.dp) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconBadge(
                            icon = style.icon,
                            tint = style.accent,
                            backgroundColor = style.surface,
                            size = 52.dp,
                            iconSize = 26.dp,
                            cornerRadius = 15.dp
                        )
                        Text(
                            text = "No units installed yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = DarkPlumText
                        )
                        Text(
                            text = "Official units for Grade $grade $subject will be added in an upcoming update.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedPlumGray
                        )
                    }
                }
            }
        } else {
            items(chapters, key = { it.id }) { chapter ->
                val isBookmarked = chapter.id in bookmarkedIds
                InteractiveCard(
                    onClick = { onSelectChapter(chapter.id) },
                    containerColor = StandardCardWhite,
                    borderColor = if (isBookmarked) style.accent else SubtleBorder,
                    borderWidth = if (isBookmarked) 1.5.dp else 1.dp,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = chapter.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = DarkPlumText,
                                modifier = Modifier.weight(1f)
                            )
                            if (isBookmarked) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Bookmark,
                                    contentDescription = "Bookmarked",
                                    tint = style.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${chapter.titleAm} • ${chapter.titleOm}",
                            style = MaterialTheme.typography.bodySmall,
                            color = style.accent,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = SubtleBorder.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${chapter.sections.size} sections • ${chapter.glossary.size} terms",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedPlumGray
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Read lesson",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = VioletPrimary
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = VioletPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ================= LEVEL 4: READER DETAIL PAGE =================
@Composable
private fun ReaderDetailPage(
    chapter: StemChapter,
    selectedLang: MotherTongue,
    onLangSelected: (MotherTongue) -> Unit,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onStartQuiz: () -> Unit
) {
    val isOhmChapter = remember(chapter) {
        chapter.titleEn.contains("Ohm", ignoreCase = true) ||
            chapter.titleEn.contains("Electric", ignoreCase = true) ||
            chapter.id.contains("electricity", ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp)
    ) {
        item {
            ChapterHeaderCard(
                chapter = chapter,
                isBookmarked = isBookmarked,
                onToggleBookmark = onToggleBookmark
            )
        }

        item {
            SegmentedLanguageSelector(
                selectedLang = selectedLang,
                onLangSelected = onLangSelected
            )
        }

        // Only show the Ohm's Law formula band when relevant, otherwise highlight chapter focus
        item {
            if (isOhmChapter) {
                PlumFormulaBand()
            } else {
                val firstTakeaway = chapter.sections.firstOrNull()?.keyTakeawayEn
                if (!firstTakeaway.isNullOrBlank()) {
                    PlumFormulaBand(
                        formulaTitle = "Unit Core Concept",
                        formulaEquation = chapter.titleEn.substringAfter(": ").ifBlank { chapter.titleEn },
                        formulaDetails = firstTakeaway
                    )
                }
            }
        }

        items(chapter.sections, key = { it.sectionId }) { section ->
            BilingualSectionCard(
                section = section,
                selectedLang = selectedLang
            )
        }

        if (isOhmChapter) {
            item {
                PeachWorkedExampleCard()
            }
        }

        if (chapter.glossary.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Key Scientific Terms (${chapter.glossary.size})",
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(chapter.glossary) { term ->
                GlossaryCard(term = term, selectedLang = selectedLang)
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onStartQuiz,
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Start self-check quiz",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
