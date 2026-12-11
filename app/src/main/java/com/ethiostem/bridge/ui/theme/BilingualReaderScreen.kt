package com.ethiostem.bridge.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ethiostem.bridge.data.OfflineStemRepository
import com.ethiostem.bridge.data.StemChapter
import com.ethiostem.bridge.data.db.BookmarkModel
import com.ethiostem.bridge.data.db.EthioStemDbHelper
import com.ethiostem.bridge.util.CurriculumPackHelper
import kotlinx.coroutines.launch

enum class MotherTongue(val label: String) {
    AMHARIC("አማርኛ"),
    AFAAN_OROMO("Afaan Oromo")
}

sealed class ReaderNavState {
    object GradeHub : ReaderNavState()
    data class SubjectHub(val grade: Int) : ReaderNavState()
    data class ChapterList(val grade: Int, val subject: String) : ReaderNavState()
    data class ReaderDetail(val grade: Int, val subject: String, val chapterId: String) : ReaderNavState()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BilingualReaderScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dbHelper = remember { EthioStemDbHelper.getInstance(context) }

    var allChapters by remember { mutableStateOf(OfflineStemRepository.loadFromAssets(context)) }
    var navState by remember { mutableStateOf<ReaderNavState>(ReaderNavState.GradeHub) }
    var selectedLang by remember { mutableStateOf(MotherTongue.AMHARIC) }

    var showQuizDialog by remember { mutableStateOf(false) }
    var showBookmarksDialog by remember { mutableStateOf(false) }

    val savedBookmarks by dbHelper.bookmarksFlow.collectAsState(initial = emptyList())

    // Back button handling inside the nested reader pages
    BackHandler(enabled = navState !is ReaderNavState.GradeHub) {
        navState = when (val state = navState) {
            is ReaderNavState.ReaderDetail -> ReaderNavState.ChapterList(state.grade, state.subject)
            is ReaderNavState.ChapterList -> ReaderNavState.SubjectHub(state.grade)
            is ReaderNavState.SubjectHub -> ReaderNavState.GradeHub
            else -> ReaderNavState.GradeHub
        }
    }

    val packPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                CurriculumPackHelper.importJsonPackFromUri(context, uri)
                    .onSuccess {
                        val updated = OfflineStemRepository.reloadAll(context)
                        allChapters = updated
                        Toast.makeText(context, "Subject pack imported (${updated.size} total chapters)!", Toast.LENGTH_LONG).show()
                    }
                    .onFailure {
                        Toast.makeText(context, "Invalid JSON pack: ${it.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (navState !is ReaderNavState.GradeHub) {
                            IconButton(onClick = {
                                navState = when (val state = navState) {
                                    is ReaderNavState.ReaderDetail -> ReaderNavState.ChapterList(state.grade, state.subject)
                                    is ReaderNavState.ChapterList -> ReaderNavState.SubjectHub(state.grade)
                                    is ReaderNavState.SubjectHub -> ReaderNavState.GradeHub
                                    else -> ReaderNavState.GradeHub
                                }
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        } else {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                        }

                        val titleText = when (val state = navState) {
                            is ReaderNavState.GradeHub -> "STEM Curriculum Grades"
                            is ReaderNavState.SubjectHub -> "Grade ${state.grade} Courses"
                            is ReaderNavState.ChapterList -> "Grade ${state.grade} ${state.subject}"
                            is ReaderNavState.ReaderDetail -> "Unit Lesson View"
                        }
                        Text(titleText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    IconButton(onClick = { showBookmarksDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = "Saved Bookmarks",
                            tint = if (savedBookmarks.isNotEmpty()) MaterialTheme.colorScheme.primary else LocalContentColor.current
                        )
                    }
                    IconButton(onClick = { packPickerLauncher.launch(arrayOf("application/json", "*/*")) }) {
                        Icon(Icons.Default.FileUpload, contentDescription = "Import Subject Pack")
                    }
                    FilterChip(
                        selected = true,
                        onClick = {
                            selectedLang = if (selectedLang == MotherTongue.AMHARIC) MotherTongue.AFAAN_OROMO else MotherTongue.AMHARIC
                        },
                        label = { Text(selectedLang.label) },
                        leadingIcon = { Icon(Icons.Default.Translate, contentDescription = "Switch Language", modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            AnimatedContent(
                targetState = navState,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "reader_page_transition"
            ) { state ->
                when (state) {
                    // LEVEL 1: GRADE HUB PAGE
                    is ReaderNavState.GradeHub -> {
                        GradeHubPage(
                            onSelectGrade = { grade -> navState = ReaderNavState.SubjectHub(grade) }
                        )
                    }

                    // LEVEL 2: SUBJECT HUB PAGE
                    is ReaderNavState.SubjectHub -> {
                        SubjectHubPage(
                            grade = state.grade,
                            allChapters = allChapters,
                            onSelectSubject = { subject -> navState = ReaderNavState.ChapterList(state.grade, subject) }
                        )
                    }

                    // LEVEL 3: CHAPTER LIST PAGE
                    is ReaderNavState.ChapterList -> {
                        val chaptersForSubject = allChapters.filter {
                            it.grade == state.grade && it.subject.equals(state.subject, ignoreCase = true)
                        }
                        ChapterListPage(
                            grade = state.grade,
                            subject = state.subject,
                            chapters = chaptersForSubject,
                            onSelectChapter = { chapterId ->
                                navState = ReaderNavState.ReaderDetail(state.grade, state.subject, chapterId)
                            }
                        )
                    }

                    // LEVEL 4: READER DETAIL PAGE
                    is ReaderNavState.ReaderDetail -> {
                        val chapter = allChapters.find { it.id == state.chapterId }
                        if (chapter != null) {
                            val isBookmarked = savedBookmarks.any { it.chapterId == chapter.id }
                            ReaderDetailPage(
                                chapter = chapter,
                                lang = selectedLang,
                                isBookmarked = isBookmarked,
                                onToggleBookmark = {
                                    scope.launch {
                                        if (isBookmarked) {
                                            dbHelper.deleteBookmark(chapter.id)
                                            Toast.makeText(context, "Bookmark removed", Toast.LENGTH_SHORT).show()
                                        } else {
                                            dbHelper.insertBookmark(
                                                BookmarkModel(
                                                    chapterId = chapter.id,
                                                    subject = chapter.subject,
                                                    grade = chapter.grade,
                                                    titleEn = chapter.titleEn
                                                )
                                            )
                                            Toast.makeText(context, "Chapter bookmarked!", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                onStartQuiz = { showQuizDialog = true },
                                onSharePack = { CurriculumPackHelper.shareChapterPack(context, listOf(chapter)) }
                            )

                            // Quiz Dialog
                            if (showQuizDialog) {
                                ChapterQuizDialog(
                                    chapter = chapter,
                                    lang = selectedLang,
                                    onDismiss = { showQuizDialog = false }
                                )
                            }
                        } else {
                            Text("Chapter not found", modifier = Modifier.padding(16.dp))
                        }
                    }
                }
            }
        }
    }

    // Saved Bookmarks Manager Dialog
    if (showBookmarksDialog) {
        Dialog(onDismissRequest = { showBookmarksDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(0.92f).padding(16.dp)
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
                            Icon(Icons.Default.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Saved Bookmarks", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { showBookmarksDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                    HorizontalDivider()
                    if (savedBookmarks.isEmpty()) {
                        Text(
                            text = "No saved bookmarks yet. Tap the bookmark icon on any chapter to save it here for quick access!",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        savedBookmarks.forEach { bmk ->
                            OutlinedCard(
                                onClick = {
                                    val targetChapter = allChapters.find { it.id == bmk.chapterId }
                                    if (targetChapter != null) {
                                        navState = ReaderNavState.ReaderDetail(targetChapter.grade, targetChapter.subject, targetChapter.id)
                                    }
                                    showBookmarksDialog = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Grade ${bmk.grade} ${bmk.subject}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = bmk.titleEn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            scope.launch { dbHelper.deleteBookmark(bmk.chapterId) }
                                        }
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Delete Bookmark")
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
private fun GradeHubPage(onSelectGrade: (Int) -> Unit) {
    val grades = listOf(
        Pair(9, "Secondary School • Grade 9 Core Courses"),
        Pair(10, "Secondary School • Grade 10 Core Courses"),
        Pair(11, "Preparatory School • Grade 11 Advanced"),
        Pair(12, "National Exam Prep • Grade 12 Advanced")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Select Your Academic Grade Level:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        grades.forEach { (gradeNum, description) ->
            ElevatedCard(
                onClick = { onSelectGrade(gradeNum) },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$gradeNum",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Grade $gradeNum",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Select Grade",
                        tint = MaterialTheme.colorScheme.primary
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
    val subjects = listOf(
        Triple("Physics", "⚛️", Color(0xFF1565C0)),
        Triple("Chemistry", "🧪", Color(0xFFC62828)),
        Triple("Biology", "🧬", Color(0xFF2E7D32)),
        Triple("Mathematics", "📐", Color(0xFFE65100))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "GRADE $grade STEM COURSES",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Text(
            text = "Select a Subject Course:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        subjects.forEach { (subjectName, emoji, themeColor) ->
            val count = allChapters.count {
                it.grade == grade && it.subject.equals(subjectName, ignoreCase = true)
            }

            ElevatedCard(
                onClick = { onSelectSubject(subjectName) },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = emoji, style = MaterialTheme.typography.headlineMedium)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = subjectName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$count Unit Chapters Available",
                                style = MaterialTheme.typography.bodySmall,
                                color = themeColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Select Subject",
                        tint = themeColor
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
    onSelectChapter: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
    ) {
        item {
            Text(
                text = "Grade $grade $subject • Unit Chapters:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (chapters.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("No pre-packaged chapters for Grade $grade $subject yet.", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Use the 'Import Subject Pack' button at the top to add JSON chapter packs for this course!", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        } else {
            items(chapters) { chapter ->
                ElevatedCard(
                    onClick = { onSelectChapter(chapter.id) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = chapter.titleEn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${chapter.titleAm} • ${chapter.titleOm}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📖 ${chapter.sections.size} Sections • 📌 ${chapter.glossary.size} Terms",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Start Lesson →",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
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
    lang: MotherTongue,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onStartQuiz: () -> Unit,
    onSharePack: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
    ) {
        item {
            ChapterHeaderCard(
                chapter = chapter,
                lang = lang,
                isBookmarked = isBookmarked,
                onToggleBookmark = onToggleBookmark,
                onStartQuiz = onStartQuiz
            )
        }

        items(chapter.sections) { section ->
            BilingualSectionCard(section = section, lang = lang)
        }

        item {
            Text(
                text = "Key Scientific Terms",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(chapter.glossary) { term ->
            GlossaryCard(term = term, lang = lang)
        }
    }
}
