package com.ethiostem.bridge.util

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import com.ethiostem.bridge.data.StemChapter
import com.google.gson.Gson
import java.io.File

/**
 * Provides read-only sharing of the official bundled curriculum packs.
 * Runtime user JSON import has been removed so only curated developer-bundled
 * content under assets/curriculum/ can appear in the app.
 */
object CurriculumPackHelper {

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
            context.startActivity(Intent.createChooser(shareIntent, "Share Official STEM Pack"))
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Share error: ${e.localizedMessage ?: "Check file_paths.xml"}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
