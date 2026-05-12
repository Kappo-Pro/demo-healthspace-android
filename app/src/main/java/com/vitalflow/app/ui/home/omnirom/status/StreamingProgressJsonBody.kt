package com.vitalflow.app.ui.home.omnirom.status

import com.google.gson.Gson
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody
import okio.Buffer
import okio.BufferedSink
import okio.ForwardingSink
import okio.buffer

class StreamingProgressJsonBody<T>(
    private val gson: Gson,
    private val data: T,
    private val onProgress: (percent: Int, remainingSeconds: Int) -> Unit
) : RequestBody() {

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    @Volatile
    private var cachedLength: Long = -1L

    override fun contentType(): MediaType = mediaType

    override fun contentLength(): Long {
        if (cachedLength != -1L) return cachedLength

        val buffer = Buffer()
        val writer = buffer.outputStream().writer(Charsets.UTF_8)
        gson.toJson(data, writer)
        writer.flush() // DO NOT close

        cachedLength = buffer.size
        return cachedLength
    }

    override fun writeTo(sink: BufferedSink) {
        val total = contentLength()
        var written = 0L

        val startTimeMs = System.currentTimeMillis()

        val countingSink = object : ForwardingSink(sink) {
            override fun write(source: Buffer, byteCount: Long) {
                super.write(source, byteCount)
                written += byteCount

                val elapsedMs = System.currentTimeMillis() - startTimeMs
                val speedBytesPerSec =
                    if (elapsedMs > 0) (written * 1000) / elapsedMs else 0

                val remainingBytes = total - written
                val remainingSeconds =
                    if (speedBytesPerSec > 0)
                        (remainingBytes / speedBytesPerSec).toInt()
                    else
                        -1

                val percent = ((written * 100) / total)
                    .toInt()
                    .coerceIn(0, 100)

                onProgress(percent, remainingSeconds)
            }
        }

        val bufferedCountingSink = countingSink.buffer()

        val writer = bufferedCountingSink.outputStream().writer(Charsets.UTF_8)
        gson.toJson(data, writer)
        writer.flush() // DO NOT close
        bufferedCountingSink.flush()
    }
}
