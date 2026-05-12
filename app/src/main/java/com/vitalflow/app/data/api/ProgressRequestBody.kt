package com.vitalflow.app.data.api

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okio.BufferedSink
import java.io.IOException

class ProgressRequestBody(
    private val context: Context,
    private val uri: Uri,
    private val contentType: String,
    private val onProgress: (Int) -> Unit
) : RequestBody() {

    override fun contentType() = contentType.toMediaTypeOrNull()

    override fun writeTo(sink: BufferedSink) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: throw IOException("Unable to open URI")

            val totalBytes = inputStream.available().toLong()
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)

            var uploadedBytes = 0L
            var read: Int

            inputStream.use { input ->
                while (input.read(buffer).also { read = it } != -1) {
                    uploadedBytes += read
                    sink.write(buffer, 0, read)

                    val progress = ((uploadedBytes * 100) / totalBytes).toInt()
                    onProgress(progress)
                }
            }
        } catch (e: Exception) {
            onProgress(-1) // special signal for failure
            throw e
        }

    }
}
