package com.vitalflow.app.ui.home.omnirom.results
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

class DownloadHelper(private val context: Context) {

    companion object {
        private const val STATIC_FILE_NAME = "downloaded_file.pdf"   // 👈 constant name
    }

    private val client = OkHttpClient()

    /**
     * Downloads a file without polling or broadcast receiver.
     * Saves directly to internal storage with a static filename.
     */
    fun downloadFile(url: String): Flow<String> = flow {

        val request = Request.Builder()
            .url(url)
            .build()

        val response = client.newCall(request).execute()

        if (!response.isSuccessful) {
            throw Exception("Download failed: ${response.code}")
        }

        // Target file in internal storage
        val internalFile = File(context.filesDir, STATIC_FILE_NAME)

        // Save downloaded bytes to internal storage
        response.body?.byteStream().use { input ->
            FileOutputStream(internalFile).use { output ->
                input?.copyTo(output)
            }
        }

        // Path ready
        emit(internalFile.absolutePath)

    }.flowOn(Dispatchers.IO)
}
