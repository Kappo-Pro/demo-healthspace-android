package com.vitalflow.app.utils

import androidx.appcompat.app.AlertDialog
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.SurfaceTexture
import android.graphics.drawable.Drawable
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import android.util.TypedValue
import android.view.Surface
import android.view.View
import android.view.Window
import android.webkit.MimeTypeMap
import android.widget.ArrayAdapter
import android.widget.ListPopupWindow
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.ui.res.colorResource
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getString
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.fragment.findNavController
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

import com.vitalflow.app.R
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Date
import java.util.Hashtable
import java.util.Locale
import java.util.TimeZone
import kotlin.collections.set
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.vitalflow.app.data.api.ProgressRequestBody
import com.vitalflow.app.data.model.response.RomPatientResultSum
import com.vitalflow.app.utils.Constants.RISECX_LIBRARY_URL

fun Fragment.findNavControllerSafely(): NavController? {
    return if (isAdded) {
        findNavController()
    } else {
        null
    }
}
fun isValidEmail(email: String?): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
}
fun showMenu(
    context: Context,
    array: ArrayList<String>,
    view: View,
    listener: SpinnerListener
) {
    val popupMenu = ListPopupWindow(context)
    popupMenu.setAdapter(
        ArrayAdapter(
            context,
            R.layout.spinner_dropdown,
            array
        )
    )
    popupMenu.anchorView = view
    popupMenu.verticalOffset = -20
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
        popupMenu.setBackgroundDrawable(
            AppCompatResources.getDrawable(
                context,
                R.drawable.popup_solid_curve
            )
        )
    }
    popupMenu.isModal = true
    popupMenu.setOnDismissListener {
    }

    popupMenu.setOnItemClickListener { _, _, position, _ ->
        listener.onSelect(array[position])
        popupMenu.dismiss()
    }
    popupMenu.show()
}

fun formatDate(isoDate: String?): String {
    val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
    inputFormat.timeZone = TimeZone.getTimeZone("UTC")

    val date = inputFormat.parse(isoDate)

    val outputFormat = SimpleDateFormat("MMMM d, yyyy, h:mm a", Locale.getDefault())
    outputFormat.timeZone = TimeZone.getDefault()  // Use the system's default timezone

    return outputFormat.format(date)
}
fun formatDate3(isoDate: String?): String {
    val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
    inputFormat.timeZone = TimeZone.getTimeZone("UTC")

    val date = inputFormat.parse(isoDate)

    val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    outputFormat.timeZone = TimeZone.getDefault()  // Use the system's default timezone

    return outputFormat.format(date)
}
fun formatDate2(date: Date?): String {
    if (date == null) {
        return ""
    }
    val outputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    return outputFormat.format(date)
}
fun formatDateOnly(isoDate: String?): String {
    val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
    inputFormat.timeZone = TimeZone.getTimeZone("UTC")

    val date = inputFormat.parse(isoDate)

    val outputFormat = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
    outputFormat.timeZone = TimeZone.getDefault()  // Use the system's default timezone

    return outputFormat.format(date)
}
fun formatDateFromCustomString(dateString: String?): String {
    var date = try {
        // Try parsing with the human-readable format: "MMMM d, yyyy"
        val customFormat = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
        customFormat.timeZone = TimeZone.getDefault() // Use the system's default timezone
        customFormat.parse(dateString)
    } catch (e: Exception) {
        null
    }

    // If the custom format parsing fails, try parsing with the ISO 8601 format
    if (date == null) {
        try {
            val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            isoFormat.timeZone = TimeZone.getTimeZone("UTC")
            date = isoFormat.parse(dateString)
        } catch (e: Exception) {
            return "Invalid Date" // If both parsing methods fail, return "Invalid Date"
        }
    }

    // Now that the date is parsed, format it to "MMMM d, yyyy"
    val outputFormat = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
    outputFormat.timeZone = TimeZone.getDefault()  // Use the system's default timezone
    return outputFormat.format(date)
}
fun formatIsoToReadableDateTime(isoDate: String?): String {
    if (isoDate.isNullOrEmpty()) return "Invalid Date"

    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        inputFormat.timeZone = TimeZone.getTimeZone("UTC") // Parse as UTC

        val date = inputFormat.parse(isoDate)

        val outputFormat = SimpleDateFormat("MMMM d, yyyy, h:mm a", Locale.getDefault())
        outputFormat.timeZone = TimeZone.getDefault() // Convert to local timezone

        outputFormat.format(date!!)
    } catch (e: Exception) {
        "Invalid Date"
    }
}


fun parseIso8601Date(dateString: String?): Date? {
    if (dateString == null) {
        return null
    }

    return try {
        val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        isoFormat.timeZone = TimeZone.getTimeZone("UTC") // Important: Set to UTC
        isoFormat.parse(dateString)
    } catch (e: Exception) {
        null
    }
}

fun parseTimerString(timerString: String?): Long {
    return try {
        timerString?.split(" ")?.getOrNull(0)?.toLong()?.times(1000) ?: 5000
    } catch (e: Exception) {
        5000
    }
}
fun formatDateToLocalTime(date: Date?): String {
    if (date == null) {
        return ""
    }
    val outputFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
    outputFormat.timeZone = TimeZone.getDefault() // Convert to the device's local time zone
    return outputFormat.format(date)
}


fun uriToMultipart(uri: Uri,context: Context): MultipartBody.Part {
    val videoFile = File(getRealPathFromURI(uri,context)) // Convert URI to actual file path
    val requestFile = RequestBody.create("video/mp4".toMediaTypeOrNull(), videoFile)
    return MultipartBody.Part.createFormData("video", videoFile.name, requestFile)
}

fun createVideoMultipartWithProgress(
    uri: Uri,
    applicationContext: Context,
    onProgress: (Int) -> Unit

): MultipartBody.Part {

    val requestBody = ProgressRequestBody(
        context = applicationContext,
        uri = uri,
        contentType = "video/*",
        onProgress = onProgress
    )

    return MultipartBody.Part.createFormData(
        name = "video",
        filename = "exercise_video.mp4",
        body = requestBody
    )
}

fun uriToMultipartActivityStream(uri: Uri,context: Context): MultipartBody.Part {
    val videoFile = File(getRealPathFromURI(uri,context)) // Convert URI to actual file path
    val requestFile = RequestBody.create("video/mp4".toMediaTypeOrNull(), videoFile)
    return MultipartBody.Part.createFormData("videos", videoFile.name, requestFile)
}
fun getRealPathFromURI(contentUri: Uri,context: Context): String {
    val proj = arrayOf(MediaStore.Video.Media.DATA)
    val cursor = context.contentResolver.query(contentUri, proj, null, null, null)
    cursor?.moveToFirst()
    val columnIndex = cursor?.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
    val path = cursor?.getString(columnIndex ?: 0)
    cursor?.close()
    return path ?: ""
}


fun Uri.toMultipart(context: Context, partName: String = "images"): MultipartBody.Part? {
    val file = File(getRealPathFromUri(context, this) ?: return null)
    val requestFile = file.asRequestBody(getMimeType(context, this)?.toMediaTypeOrNull())
    return MultipartBody.Part.createFormData(partName, file.name, requestFile)
}
fun getRealPathFromUri(context: Context, uri: Uri): String? {
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val columnIndex = it.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                return it.getString(columnIndex)
            }
        }
    } else if (uri.scheme == "file") {
        return uri.path
    }
    return null
}
fun getMimeType(context: Context, uri: Uri): String? {
    var mime: String? = null
    if (uri.scheme == "content") {
        mime = context.contentResolver.getType(uri)
    } else {
        val extension = MimeTypeMap.getFileExtensionFromUrl(uri.toString())
        mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.lowercase(Locale.getDefault()))
    }
    return mime
}fun getFileFromContentUri(context: Context, uri: Uri): File? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val fileName = getFileName(context, uri) ?: "temp_file"
        val tempFile = File(context.cacheDir, fileName)
        FileOutputStream(tempFile).use { outputStream ->
            inputStream.copyTo(outputStream)
        }
        tempFile
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun getFileName(context: Context, uri: Uri): String? {
    var fileName: String? = null
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val displayNameColumnIndex = it.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                fileName = it.getString(displayNameColumnIndex)
            }
        }
    } else if (uri.scheme == "file") {
        fileName = uri.lastPathSegment
    }
    return fileName
}
fun Uri.toMultipartAlternative(context: Context, partName: String = "images"): MultipartBody.Part? {
    val file = getFileFromContentUri(context, this) ?: return null
    val requestFile = file.asRequestBody(getMimeType(context, this)?.toMediaTypeOrNull())
    return MultipartBody.Part.createFormData(partName, file.name, requestFile)
}
fun compressUsingMediaCodec(context: Context, inputUri: Uri): Uri? {
    try {
        val resolver = context.contentResolver
        val originalFile = getFileFromUri(context, inputUri)

        if (originalFile == null || !originalFile.exists()) {
            Log.e("CameraX", "Original file not found.")
            return null
        }

        val extractor = MediaExtractor()
        val pfd = resolver.openFileDescriptor(inputUri, "r") ?: return null
        extractor.setDataSource(pfd.fileDescriptor)

        val videoTrackIndex = findVideoTrack(extractor)
        if (videoTrackIndex == -1) {
            Log.e("CameraX", "No video track found.")
            return null
        }

        extractor.selectTrack(videoTrackIndex)

        val inputFormat = extractor.getTrackFormat(videoTrackIndex)
        val width = inputFormat.getInteger(MediaFormat.KEY_WIDTH)
        val height = inputFormat.getInteger(MediaFormat.KEY_HEIGHT)

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())
        val newFileName = "$timestamp.mp4"
        val appName = context.getString(R.string.app_name)
        val outputDirectory = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Videos/$appName")

        if (!outputDirectory.exists()) {
            outputDirectory.mkdirs()
        }

        val compressedVideoFile = File(outputDirectory, newFileName)

        val contentValues = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, newFileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, "Pictures/Videos/$appName")
        }

        val muxer: MediaMuxer
        try {
            muxer = MediaMuxer(compressedVideoFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        } catch (e: Exception) {
            Log.e("CameraX", "Failed to initialize MediaMuxer: ${e.message}")
            return null
        }

        val outputFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width / 2, height / 2).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, 500000)
            setInteger(MediaFormat.KEY_FRAME_RATE, 30)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        encoder.configure(outputFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        encoder.start()

        var videoTrack = -1
        var muxerStarted = false

        val bufferInfo = MediaCodec.BufferInfo()
        var inputDone = false
        var outputDone = false

        while (!outputDone) {
            if (!inputDone) {
                val inIndex = encoder.dequeueInputBuffer(10000)
                if (inIndex >= 0) {
                    val buffer = encoder.getInputBuffer(inIndex) ?: continue
                    val sampleSize = extractor.readSampleData(buffer, 0)
                    if (sampleSize < 0) {
                        encoder.queueInputBuffer(inIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                        inputDone = true
                    } else {
                        encoder.queueInputBuffer(inIndex, 0, sampleSize, extractor.sampleTime, 0)
                        extractor.advance()
                    }
                }
            }

            val outIndex = encoder.dequeueOutputBuffer(bufferInfo, 10000)
            if (outIndex >= 0) {
                val buffer = encoder.getOutputBuffer(outIndex) ?: continue

                // Ensure muxer is started only once
                if (!muxerStarted) {
                    val format = encoder.outputFormat
                    videoTrack = muxer.addTrack(format)
                    muxer.start()
                    muxerStarted = true
                }

                if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                    bufferInfo.size = 0
                }

                if (bufferInfo.size > 0) {
                    buffer.position(bufferInfo.offset)
                    buffer.limit(bufferInfo.offset + bufferInfo.size)
                    muxer.writeSampleData(videoTrack, buffer, bufferInfo)
                }

                encoder.releaseOutputBuffer(outIndex, false)

                if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                    outputDone = true
                }
            }
        }

        // Stop and release resources properly
        try {
            encoder.stop()
            encoder.release()
        } catch (e: Exception) {
            Log.e("CameraX", "Error stopping encoder: ${e.message}")
        }

        if (muxerStarted) {
            try {
                muxer.stop()
            } catch (e: Exception) {
                Log.e("CameraX", "Error stopping MediaMuxer: ${e.message}")
            }
        }

        muxer.release()
        extractor.release()
        pfd.close()

        val deleted = originalFile.delete()
        if (deleted) {
            Log.d("CameraX", "Original file deleted successfully.")
        } else {
            Log.w("CameraX", "Failed to delete the original file.")
        }


        resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues)

        return Uri.fromFile(compressedVideoFile)

    } catch (e: Exception) {
        Log.e("CameraX", "Video compression error: ${e.message}", e)
        return null
    }
}




fun findVideoTrack(extractor: MediaExtractor): Int {
    for (i in 0 until extractor.trackCount) {
        val format = extractor.getTrackFormat(i)
        val mime = format.getString(MediaFormat.KEY_MIME)
        if (mime?.startsWith("video/") == true) {
            return i
        }
    }
    return -1
}

fun getFileFromUri(context: Context, uri: Uri): File? {
    if (uri.scheme == "file") {
        return File(uri.path!!)
    } else if (uri.scheme == "content") {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val columnIndex = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATA)
                val filePath = cursor.getString(columnIndex)
                if (filePath != null) {
                    return File(filePath)
                }
            }
        }
    }
    return null
}
fun getFileSize(context: Context, uri: Uri): Long {
    val cursor = context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)
    var size: Long = -1

    cursor?.use {
        if (it.moveToFirst()) {
            size = it.getLong(it.getColumnIndexOrThrow(OpenableColumns.SIZE))
        }
    }
    return size
}


fun compressVideoSurfaceToSurface(context: Context, inputUri: Uri): Uri? {
    try {
        val resolver = context.contentResolver

        // 1. Set up MediaExtractor to read the source video.
        val extractor = MediaExtractor()
        val pfd = resolver.openFileDescriptor(inputUri, "r") ?: return null
        extractor.setDataSource(pfd.fileDescriptor)
        val trackIndex = (0 until extractor.trackCount).firstOrNull { i ->
            extractor.getTrackFormat(i).getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true
        } ?: return null
        extractor.selectTrack(trackIndex)
        val inputFormat = extractor.getTrackFormat(trackIndex)
        val inputMime = inputFormat.getString(MediaFormat.KEY_MIME)!!
        val width = inputFormat.getInteger(MediaFormat.KEY_WIDTH)
        val height = inputFormat.getInteger(MediaFormat.KEY_HEIGHT)

        // 2. Set up a decoder for the source video.
        val decoder = MediaCodec.createDecoderByType(inputMime)
        // Create a SurfaceTexture/Surface to receive decoder output.
        val dummyEncoderInputSurface = Surface(SurfaceTexture(0)) // temporary placeholder
        val codecSurface = CodecSurface(width, height, dummyEncoderInputSurface)
        val decoderOutputSurface = codecSurface.getSurface()
        decoder.configure(inputFormat, decoderOutputSurface, null, 0)
        decoder.start()

        // 3. Set up the encoder with desired output settings.
        val outputWidth = width / 2
        val outputHeight = height / 2
        val outputFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, outputWidth, outputHeight)
        outputFormat.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
        outputFormat.setInteger(MediaFormat.KEY_BIT_RATE, 500000)
        outputFormat.setInteger(MediaFormat.KEY_FRAME_RATE, 30)
        outputFormat.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        encoder.configure(outputFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        val encoderInputSurface = encoder.createInputSurface()
        encoder.start()

        // 4. Set up MediaMuxer to write the compressed video.
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())
        val newFileName = "$timestamp.mp4"
        val appName = context.getString(R.string.app_name)
        val outputDirectory = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Videos/$appName")
        if (!outputDirectory.exists()) {
            outputDirectory.mkdirs()
        }
        val outputFile = File(outputDirectory, newFileName)
        val muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var muxerStarted = false
        var muxerTrackIndex = -1

        // 5. Set up EGL context to draw decoder frames onto encoderInputSurface.
        var decoderDone = false
        var encoderDone = false
        val bufferInfo = MediaCodec.BufferInfo()
        while (!encoderDone) {
            // Drain decoder output.
            if (!decoderDone) {
                val decStatus = decoder.dequeueOutputBuffer(bufferInfo, 10000)
                when {
                    decStatus >= 0 -> {
                        decoder.releaseOutputBuffer(decStatus, true)
                    }
                    decStatus == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        // Decoder format changed.
                    }
                    decStatus == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                        // No output available.
                    }
                }
                // Check for end-of-stream.
                if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                    decoderDone = true
                }
            }

            // Drain encoder output.
            val encStatus = encoder.dequeueOutputBuffer(bufferInfo, 10000)
            if (encStatus >= 0) {
                val encodedData = encoder.getOutputBuffer(encStatus)
                if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                    bufferInfo.size = 0
                }
                if (bufferInfo.size != 0) {
                    encodedData?.position(bufferInfo.offset)
                    encodedData?.limit(bufferInfo.offset + bufferInfo.size)
                    if (!muxerStarted) {
                        val newFormat = encoder.outputFormat
                        muxerTrackIndex = muxer.addTrack(newFormat)
                        muxer.start()
                        muxerStarted = true
                    }
                    muxer.writeSampleData(muxerTrackIndex, encodedData!!, bufferInfo)
                }
                encoder.releaseOutputBuffer(encStatus, false)
                if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                    encoderDone = true
                }
            } else if (encStatus == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                val newFormat = encoder.outputFormat
                muxerTrackIndex = muxer.addTrack(newFormat)
                if (!muxerStarted) {
                    muxer.start()
                    muxerStarted = true
                }
            }
        }

        // 6. Clean up resources.
        decoder.stop()
        decoder.release()
        encoder.stop()
        encoder.release()
        muxer.stop()
        muxer.release()
        extractor.release()
        pfd.close()
        codecSurface.release()

        // Insert into MediaStore so it appears in the Gallery.
        val contentValues = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, newFileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, "Pictures/Videos/$appName")
        }
        resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues)

        return Uri.fromFile(outputFile)
    } catch (e: Exception) {
        Log.e("CameraX", "Surface-to-surface compression error: ${e.message}", e)
        return null
    }
}


fun showAlertDialog(
    context: Context,
    title: String,
    message: String,
    positiveButtonText: String = "OK",
    negativeButtonText: String? = null,
    onPositiveClick: (() -> Unit)? = null,
    onNegativeClick: (() -> Unit)? = null
) {
    val builder = AlertDialog.Builder(context)
    val dialog = builder.setTitle(title)
        .setMessage(message)
        .setPositiveButton(positiveButtonText, null)
        .setNegativeButton(negativeButtonText, null)
        .create()


    dialog.setOnShowListener {
        val positiveColor = context.getThemedColor(R.attr.btnDefault)
        val negativeColor = context.getThemedColor(R.attr.btnDefault)

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.apply {
            setTextColor(positiveColor)
            setOnClickListener {
                onPositiveClick?.invoke()
                dialog.dismiss()
            }
        }

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.apply {
            setTextColor(negativeColor)
            setOnClickListener {
                onNegativeClick?.invoke()
                dialog.dismiss()
            }
        }
    }


    dialog.show()
}
fun String.hexToColor(): Int {
    return try {
        Color.parseColor(this)
    } catch (e: IllegalArgumentException) {
        Color.RED // Default color if parsing fails
    }
}

fun generateQrCode(content: String, size: Int): Bitmap? {
    val writer = QRCodeWriter()
    val hints = Hashtable<EncodeHintType, Any>()
    hints[EncodeHintType.CHARACTER_SET] = "UTF-8"
    hints[EncodeHintType.ERROR_CORRECTION] = ErrorCorrectionLevel.H

    try {
        val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size, hints)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        for (x in 0 until size) {
            for (y in 0 until size) {
                bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
            }
        }
        return bitmap
    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }
}

fun JsonElement?.asDoubleOrNull(): Double? {
    if (this == null || this.isJsonNull) return null
    return try {
        when {
            this.isJsonPrimitive -> {
                val prim = this.asJsonPrimitive
                if (prim.isNumber) prim.asDouble
                else prim.asString.toDoubleOrNull()
            }
            this.isJsonObject -> {
                // if server sends { "value": 12.3 } or similar
                val obj = this.asJsonObject
                when {
                    obj.has("value") -> obj.get("value").asDoubleOrNull()
                    obj.has("validatedValue") -> obj.get("validatedValue").asDoubleOrNull()
                    else -> null
                }
            }
            else -> null
        }
    } catch (e: Exception) {
        null
    }
}


fun JsonElement?.asLRValueOrNull(): LRValue? {
    if (this == null || this.isJsonNull) return null

    return try {
        when {
            // Case 1: Direct primitive number
            this.isJsonPrimitive -> {
                val prim = this.asJsonPrimitive
                val value = when {
                    prim.isNumber -> prim.asDouble
                    prim.isString -> prim.asString.toDoubleOrNull()
                    else -> null
                }
                LRValue(left = value, right = null)
            }

            // Case 2: Object with left/right fields
            this.isJsonObject -> {
                val obj = this.asJsonObject

                val left = obj.get("left")?.asDoubleOrNull()
                val right = obj.get("right")?.asDoubleOrNull()

                // Some APIs send { "value": 12.3 } or { "validatedValue": 14.5 }
                val value = obj.get("value")?.asDoubleOrNull()

                when {
                    left != null || right != null -> LRValue(left, right)
                    value != null -> LRValue(left = value)
                    else -> null
                }
            }

            else -> null
        }
    } catch (e: Exception) {
        null
    }
}

fun extractValueForExercise(
    parent: RomPatientResultSum?,
    exerciseName: String?,
    resultValueElement: JsonElement?
): Double? {
    val extractedResult = extractRequiredFromJson(resultValueElement, exerciseName)

    val lr = parent?.validatedValuePt?.asLRValueOrNull()
        ?: parent?.validatedValue?.asLRValueOrNull()

    return when {
        exerciseName?.contains("left", ignoreCase = true) == true ->
            lr?.left ?: lr?.right ?: extractedResult

        exerciseName?.contains("right", ignoreCase = true) == true ->
            lr?.right ?: lr?.left ?: extractedResult

        else ->
            lr?.left ?: lr?.right ?: extractedResult
    }
}

fun extractRequiredFromJson(element: JsonElement?, exerciseName: String?): Double? {
    if (element == null || element.isJsonNull) return null

    if (element.isJsonPrimitive) return element.asDouble

    if (element.isJsonObject) {
        val obj = element.asJsonObject
        val left = obj.get("left")?.asDouble
        val right = obj.get("right")?.asDouble

        return when {
            exerciseName?.contains("left", ignoreCase = true) == true -> left ?: right
            exerciseName?.contains("right", ignoreCase = true) == true -> right ?: left
            else -> left ?: right
        }
    }
    return null
}

fun Double?.safe(): Double? =
    if (this == null || this.isFinite()) this else 0.0

fun Float?.safe(): Float? =
    if (this == null || this.isFinite()) this else 0f



data class LRValue(
    val left: Double? = null,
    val right: Double? = null
)


fun setStatusBarColor(
    window: Window,
    context: Context,
    color: Int,
    isLightTheme: Boolean
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
        window.decorView.setOnApplyWindowInsetsListener { view, insets ->
            view.setBackgroundColor(ContextCompat.getColor(context, color))
            view.setPadding(0, 0, 0, 0)
            insets
        }
    } else {
        window.statusBarColor = ContextCompat.getColor(context, color)
        window.navigationBarColor = ContextCompat.getColor(context, color)
    }

    if (isLightTheme) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
    } else {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
    }
}

@ColorInt
fun Context.getThemedColor(@AttrRes attr: Int, @ColorInt fallbackColor: Int = ContextCompat.getColor(this, android.R.color.black)): Int {
    val typedValue = TypedValue()

    if (theme.resolveAttribute(attr, typedValue, true)) {
        if (typedValue.type >= TypedValue.TYPE_FIRST_COLOR_INT && typedValue.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            return typedValue.data
        }

        if (typedValue.resourceId != 0) {
            return ContextCompat.getColor(this, typedValue.resourceId)
        }
    }

    return fallbackColor
}

@DrawableRes
fun Context.getThemedDrawable(
    @AttrRes attr: Int,
    @DrawableRes fallbackDrawable: Int
): Drawable? {
    val typedValue = TypedValue()

    if (theme.resolveAttribute(attr, typedValue, true)) {
        if (typedValue.resourceId != 0) {
            return ContextCompat.getDrawable(this, typedValue.resourceId)
        }
        if (typedValue.type == TypedValue.TYPE_REFERENCE && typedValue.data != 0) {
            return ContextCompat.getDrawable(this, typedValue.data)
        }
    }

    return ContextCompat.getDrawable(this, fallbackDrawable)
}

fun processLink(rawLink: String?, context: Context): String {
    val link = rawLink?.trim().orEmpty()
    val baseUrl = RISECX_LIBRARY_URL

    return when {
        link.isBlank() -> ""
        link.startsWith(baseUrl) -> link
        link.startsWith("http") -> link
        else -> baseUrl + link.removePrefix("/")
    }
}
