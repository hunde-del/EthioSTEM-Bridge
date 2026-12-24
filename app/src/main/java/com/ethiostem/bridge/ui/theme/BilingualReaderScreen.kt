package com.ethiostem.bridge.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Quiz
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
import com.ethiostem.bridge.ui.theme.*
import com.ethiostem.bridge.util.CurriculumPackHelper
import kotlinx.coroutines.launch

enum class MotherTongue(val label: String) {
    ENGLISH("English"),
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

    // Back handler for nested reader screens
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
        containerColor = WarmIvoryBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WarmIvoryBackground),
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
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DarkPlumText)
                            }
                        } else {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = VioletPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        val titleText = when (val state = navState) {
                            is ReaderNavState.GradeHub -> "STEM Curriculum Grades"
                            is ReaderNavState.SubjectHub -> "Grade ${state.grade} Courses"
                            is ReaderNavState.ChapterList -> "Grade ${state.grade} ${state.subject}"
                            is ReaderNavState.ReaderDetail -> "Unit Lesson View"
                        }
                        Text(titleText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkPlumText)
                    }
                },
                actions = {
                    IconButton(onClick = { showBookmarksDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = "Saved Bookmarks",
                            tint = if (savedBookmarks.isNotEmpty()) VioletPrimary else MutedPlumGray
                        )
                    }
                    IconButton(onClick = { packPickerLauncher.launch(arrayOf("application/json", "*/*")) }) {
                        Icon(Icons.Default.FileUpload, contentDescription = "Import Subject Pack", tint = DarkPlumText)
                    }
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
                                selectedLang = selectedLang,
                                onLangSelected = { selectedLang = it },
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
                                onStartQuiz = { showQuizDialog = true }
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
                color = StandardCardWhite,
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
                            Icon(Icons.Default.Bookmark, contentDescription = null, tint = VioletPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Saved Bookmarks", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DarkPlumText)
                        }
                        IconButton(onClick = { showBookmarksDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = DarkPlumText)
                        }
                    }
                    HorizontalDivider(color = SubtleBorder)
                    if (savedBookmarks.isEmpty()) {
                        Text(
                            text = "No saved bookmarks yet. Tap the bookmark icon on any chapter to save it here!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedPlumGray,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        savedBookmarks.forEach { bmk ->
                            Surface(
                                onClick = {
                                    val targetChapter = allChapters.find { it.id == bmk.chapterId }
                                    if (targetChapter != null) {
                                        navState = ReaderNavState.ReaderDetail(targetChapter.grade, targetChapter.subject, targetChapter.id)
                                    }
                                    showBookmarksDialog = false
                                },
                                color = WarmIvoryBackground,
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
                                            color = VioletPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = bmk.titleEn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkPlumText
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            scope.launch { dbHelper.deleteBookmark(bmk.chapterId) }
                                        }
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Delete Bookmark", tint = MutedPlumGray)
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
        Pair(9, "Secondary School • Grade 9 Core STEM"),
        Pair(10, "Secondary School • Grade 10 Core STEM"),
        Pair(11, "Preparatory School • Grade 11 Advanced"),
        Pair(12, "National Exam Prep • Grade 12 Advanced")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Select Your Academic Grade Level:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DarkPlumText
        )

        grades.forEach { (gradeNum, description) ->
            val isHighlighted = gradeNum == 9
            Surface(
                onClick = { onSelectGrade(gradeNum) },
                color = if (isHighlighted) LavenderSelected else StandardCardWhite,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isHighlighted) 2.dp else 1.dp,
                        color = if (isHighlighted) VioletPrimary else SubtleBorder,
                        shape = RoundedCornerShape(18.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .padding(18.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = if (isHighlighted) VioletPrimary else WarmIvoryBackground,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$gradeNum",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isHighlighted) Color.White else VioletPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Grade $gradeNum",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkPlumText
                                )
                                if (isHighlighted) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        color = VioletPrimary,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "Active Course",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedPlumGray
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Select Grade",
                        tint = VioletPrimary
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
        Triple("Physics", "⚛️", VioletPrimary),
        Triple("Chemistry", "🧪", PeachText),
        Triple("Biology", "🧬", MintText),
        Triple("Mathematics", "📐", DarkPlumText)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            color = LavenderSelected,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "GRADE $grade STEM COURSES",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = VioletPrimary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Text(
            text = "Select a Subject Course:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DarkPlumText
        )

        subjects.forEach { (subjectName, emoji, themeColor) ->
            val count = allChapters.count {
                it.grade == grade && it.subject.equals(subjectName, ignoreCase = true)
            }
            val isPhysicsHighlighted = subjectName == "Physics"

            Surface(
                onClick = { onSelectSubject(subjectName) },
                color = if (isPhysicsHighlighted) LavenderSelected else StandardCardWhite,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isPhysicsHighlighted) 2.dp else 1.dp,
                        color = if (isPhysicsHighlighted) VioletPrimary else SubtleBorder,
                        shape = RoundedCornerShape(18.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .padding(18.dp)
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
                                fontWeight = FontWeight.Bold,
                                color = DarkPlumText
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
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
    ) {
        item {
            Text(
                text = "Grade $grade $subject • Unit Chapters:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkPlumText
            )
        }

        if (chapters.isEmpty()) {
            item {
                Surface(
                    color = StandardCardWhite,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, SubtleBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("No pre-packaged chapters for Grade $grade $subject yet.", fontWeight = FontWeight.Bold, color = DarkPlumText)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Use the 'Import Subject Pack' button at top right to add JSON chapter packs!", style = MaterialTheme.typography.bodySmall, color = MutedPlumGray)
                    }
                }
            }
        } else {
            items(chapters) { chapter ->
                val isCurrentElectricityHighlighted = chapter.id.contains("current_electricity") || chapter.titleEn.contains("Current Electricity", ignoreCase = true)
                Surface(
                    onClick = { onSelectChapter(chapter.id) },
                    color = if (isCurrentElectricityHighlighted) LavenderSelected else StandardCardWhite,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isCurrentElectricityHighlighted) 2.dp else 1.dp,
                            color = if (isCurrentElectricityHighlighted) VioletPrimary else SubtleBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = chapter.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = DarkPlumText,
                                modifier = Modifier.weight(1f)
                            )
                            if (isCurrentElectricityHighlighted) {
                                Surface(
                                    color = VioletPrimary,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "Current Unit",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${chapter.titleAm} • ${chapter.titleOm}",
                            style = MaterialTheme.typography.bodySmall,
                            color = VioletPrimary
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
                                color = MutedPlumGray
                            )
                            Text(
                                text = "Start Lesson →",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = VioletPrimary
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
    selectedLang: MotherTongue,
    onLangSelected: (MotherTongue) -> Unit,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onStartQuiz: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        // 1. Chapter Header Card (with progress line & bookmark)
        item {
            ChapterHeaderCard(
                chapter = chapter,
                progress = 0.70f,
                isBookmarked = isBookmarked,
                onToggleBookmark = onToggleBookmark
            )
        }

        // 2. Segmented Language Selector (English, Amharic, Afaan Oromo)
        item {
            SegmentedLanguageSelector(
                selectedLang = selectedLang,
                onLangSelected = onLangSelected
            )
        }

        // 3. Deep-plum Formula Band
        item {
            PlumFormulaBand()
        }

        // 4. English Excerpt Card + Lavender Explanation Card
        items(chapter.sections) { section ->
            BilingualSectionCard(
                section = section,
                selectedLang = selectedLang
            )
        }

        // 5. Worked Example (Peach surface #F9E6D9, #884226 text)
        item {
            PeachWorkedExampleCard()
        }

        // 6. Key Scientific Terms / Glossary
        item {
            Text(
                text = "Key Scientific Terms",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkPlumText,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        items(chapter.glossary) { term ->
            GlossaryCard(term = term, selectedLang = selectedLang)
        }

        // 7. Bottom "Start self-check" Button
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onStartQuiz,
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Default.Quiz, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Start self-check", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
