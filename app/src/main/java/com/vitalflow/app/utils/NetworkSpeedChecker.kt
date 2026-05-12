package com.vitalflow.app.utils

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object NetworkSpeedChecker {

    suspend fun getDownloadSpeedMbps(context: Context, testUrl: String): Float {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL(testUrl)
                val connection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = 5000
                connection.readTimeout = 5000

                val startTime = System.currentTimeMillis()
                val inputStream = connection.inputStream
                val buffer = ByteArray(1024)
                var totalBytes = 0
                var bytesRead: Int

                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    totalBytes += bytesRead
                    // Limit to 500 KB max for speed test
                    if (totalBytes >= 500 * 1024) break
                }

                val endTime = System.currentTimeMillis()
                val durationSec = (endTime - startTime) / 1000f
                inputStream.close()

                // Speed in Mbps
                val speedMbps = (totalBytes * 8 / 1_000_000f) / durationSec
                speedMbps
            } catch (e: Exception) {
                0f
            }
        }
    }
}

