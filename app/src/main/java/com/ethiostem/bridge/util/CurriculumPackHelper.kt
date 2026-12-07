package com.ethiostem.bridge.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.ethiostem.bridge.data.StemChapter
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object CurriculumPackHelper {
    private const val PACKS_DIR = "curriculum_packs"

    fun getPacksDir(context: Context): File {
        val dir = File(context.filesDir, PACKS_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getImportedPackFiles(context: Context): List<File> {
        return getPacksDir(context)
            .listFiles { file -> file.isFile && file.extension.equals("json", ignoreCase = true) }
            ?.toList()
            .orEmpty()
    }

    suspend fun importJsonPackFromUri(context: Context, uri: Uri): Result<File> =
        withContext(Dispatchers.IO) {
            try {
                val fileName = "pack_${System.currentTimeMillis()}.json"
                val destFile = File(getPacksDir(context), fileName)
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext Result.failure(Exception("Cannot read selected JSON file."))

                if (destFile.length() == 0L) {
                    destFile.delete()
                    return@withContext Result.failure(Exception("Selected file is empty."))
                }

                Result.success(destFile)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun shareChapterPack(context: Context, chapters: List<StemChapter>) {
        try {
            val baseCache = context.externalCacheDir ?: context.cacheDir
            val shareDir = File(baseCache, "shared_packs").apply { mkdirs() }
            val fileName = if (chapters.size == 1) {
                "EthioSTEM_G${chapters[0].grade}_${chapters[0].subject}.json"
            } else {
                "EthioSTEM_Full_Pack.json"
            }
            val outFile = File(shareDir, fileName)
            outFile.writeText(Gson().toJson(chapters))

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "EthioSTEM Bridge Subject Pack")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Offline STEM Pack"))
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Share error: ${e.localizedMessage ?: "Check file_paths.xml"}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
