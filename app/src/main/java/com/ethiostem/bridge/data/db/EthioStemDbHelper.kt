package com.ethiostem.bridge.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

data class BookmarkModel(
    val chapterId: String,
    val subject: String,
    val grade: Int,
    val titleEn: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class QuizResultModel(
    val id: Int = 0,
    val chapterId: String,
    val subject: String,
    val score: Int,
    val totalQuestions: Int,
    val percentage: Int,
    val timestamp: Long = System.currentTimeMillis()
)

class EthioStemDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    private val _bookmarksFlow = MutableStateFlow<List<BookmarkModel>>(emptyList())
    val bookmarksFlow: Flow<List<BookmarkModel>> = _bookmarksFlow.asStateFlow()

    init {
        refreshBookmarks()
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS bookmarks (
                chapterId TEXT PRIMARY KEY,
                subject TEXT NOT NULL,
                grade INTEGER NOT NULL,
                titleEn TEXT NOT NULL,
                timestamp INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS quiz_results (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                chapterId TEXT NOT NULL,
                subject TEXT NOT NULL,
                score INTEGER NOT NULL,
                totalQuestions INTEGER NOT NULL,
                percentage INTEGER NOT NULL,
                timestamp INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS bookmarks")
        db.execSQL("DROP TABLE IF EXISTS quiz_results")
        onCreate(db)
    }

    fun isBookmarked(chapterId: String): Boolean {
        if (chapterId.isBlank()) return false
        val db = readableDatabase
        db.rawQuery("SELECT 1 FROM bookmarks WHERE chapterId = ?", arrayOf(chapterId)).use { cursor ->
            return cursor.moveToFirst()
        }
    }

    suspend fun insertBookmark(bookmark: BookmarkModel) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("chapterId", bookmark.chapterId)
            put("subject", bookmark.subject)
            put("grade", bookmark.grade)
            put("titleEn", bookmark.titleEn)
            put("timestamp", bookmark.timestamp)
        }
        db.insertWithOnConflict("bookmarks", null, values, SQLiteDatabase.CONFLICT_REPLACE)
        refreshBookmarks()
    }

    suspend fun deleteBookmark(chapterId: String) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        db.delete("bookmarks", "chapterId = ?", arrayOf(chapterId))
        refreshBookmarks()
    }

    private fun refreshBookmarks() {
        try {
            val list = mutableListOf<BookmarkModel>()
            val db = readableDatabase
            db.rawQuery("SELECT chapterId, subject, grade, titleEn, timestamp FROM bookmarks ORDER BY timestamp DESC", null).use { cursor ->
                while (cursor.moveToNext()) {
                    list.add(
                        BookmarkModel(
                            chapterId = cursor.getString(0),
                            subject = cursor.getString(1),
                            grade = cursor.getInt(2),
                            titleEn = cursor.getString(3),
                            timestamp = cursor.getLong(4)
                        )
                    )
                }
            }
            _bookmarksFlow.value = list
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun insertQuizResult(result: QuizResultModel) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("chapterId", result.chapterId)
            put("subject", result.subject)
            put("score", result.score)
            put("totalQuestions", result.totalQuestions)
            put("percentage", result.percentage)
            put("timestamp", result.timestamp)
        }
        db.insert("quiz_results", null, values)
    }

    suspend fun getQuizResultsForChapter(chapterId: String): List<QuizResultModel> = withContext(Dispatchers.IO) {
        val list = mutableListOf<QuizResultModel>()
        try {
            val db = readableDatabase
            db.rawQuery(
                "SELECT id, chapterId, subject, score, totalQuestions, percentage, timestamp FROM quiz_results WHERE chapterId = ? ORDER BY timestamp DESC",
                arrayOf(chapterId)
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    list.add(
                        QuizResultModel(
                            id = cursor.getInt(0),
                            chapterId = cursor.getString(1),
                            subject = cursor.getString(2),
                            score = cursor.getInt(3),
                            totalQuestions = cursor.getInt(4),
                            percentage = cursor.getInt(5),
                            timestamp = cursor.getLong(6)
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        list
    }

    suspend fun getAllQuizResults(): List<QuizResultModel> = withContext(Dispatchers.IO) {
        val list = mutableListOf<QuizResultModel>()
        try {
            val db = readableDatabase
            db.rawQuery(
                "SELECT id, chapterId, subject, score, totalQuestions, percentage, timestamp FROM quiz_results ORDER BY timestamp DESC",
                null
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    list.add(
                        QuizResultModel(
                            id = cursor.getInt(0),
                            chapterId = cursor.getString(1),
                            subject = cursor.getString(2),
                            score = cursor.getInt(3),
                            totalQuestions = cursor.getInt(4),
                            percentage = cursor.getInt(5),
                            timestamp = cursor.getLong(6)
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        list
    }

    companion object {
        private const val DATABASE_NAME = "ethiostem_bridge_db.db"
        private const val DATABASE_VERSION = 1

        @Volatile
        private var INSTANCE: EthioStemDbHelper? = null

        fun getInstance(context: Context): EthioStemDbHelper {
            return INSTANCE ?: synchronized(this) {
                val instance = EthioStemDbHelper(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
