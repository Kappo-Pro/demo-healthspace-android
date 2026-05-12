package com.vitalflow.app.ui.home.omnirom.posture_summary.result

import android.app.Activity
import android.app.Application
import android.app.DownloadManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.util.Log
import android.view.LayoutInflater
import android.webkit.URLUtil
import android.widget.Toast
import androidx.compose.ui.semantics.error
import androidx.core.content.ContextCompat.getString
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.vitalflow.app.R
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.domain_repository.ICommonRepository
import com.vitalflow.app.data.model.response.PostureSummaryResponse
import com.vitalflow.app.databinding.BottomsheetPostureShareBinding
import com.vitalflow.app.utils.BottomSheetUtils
import com.vitalflow.app.utils.generateQrCode
import com.vitalflow.app.utils.processLink
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import javax.inject.Inject

data class PostureResult(
    val front: List<String>,
    val left: List<String>,
    val right: List<String>,
    val back: List<String>,
    val totalScore: Int
)

@HiltViewModel
class PostureSummaryResultViewModel @Inject constructor(
    private val application: Application, private val repository: ICommonRepository
) : ViewModel() {

    private val _postureData = MutableLiveData<PostureSummaryResponse.PostureDaum>()
    val postureData: LiveData<PostureSummaryResponse.PostureDaum> = _postureData

    private val _issuesLiveData = MutableLiveData<PostureResult>()
    val issuesData: LiveData<PostureResult> = _issuesLiveData


    val _showMessage = MutableLiveData<String>()
    val showMessage: LiveData<String> = _showMessage

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _downloadPdfUrl = MutableLiveData<String?>()
    val downloadPdfUrl: LiveData<String?> = _downloadPdfUrl

    private val _hasIssues = MutableLiveData<Boolean>(false)
    val hasIssues: LiveData<Boolean> = _hasIssues

    val _showQRCode = MutableLiveData<Boolean>(false)
    val showQRCode: LiveData<Boolean> = _showQRCode

    val gson = Gson()

    fun loadPostureData(postureDaum: PostureSummaryResponse.PostureDaum) {
        _postureData.value = postureDaum
        Log.d("PostureResultViewModel", "Loaded posture data: ${postureDaum.id}")

        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiCall { repository.getPostureSessionReport(postureDaum.id) }
            withContext(Dispatchers.Main) {

                when (response) {
                    is ApiResponse.Success -> {
                        _hasIssues.postValue(true)
                        val result = extractIssuesByView(gson.toJson(response.data))
                        _issuesLiveData.postValue(result)
                    }

                    is ApiResponse.Error -> {
                        _hasIssues.postValue(false)
                        Log.e(
                            "PostureResultViewModel",
                            "Error loading posture report: ${response.message}"
                        )
                    }
                }
            }
        }
    }

    fun extractIssuesByView(jsonString: String): PostureResult {
        val reportData = JSONObject(jsonString)
        val views = listOf("front", "back", "left", "right")

        val issuesMap = mutableMapOf<String, MutableList<String>>()
        var totalScore = 0

        for (view in views) {
            val viewIssues = mutableListOf<String>()
            val viewData = reportData.optJSONObject(view) ?: continue

            viewData.keys().forEach { key ->
                val value = viewData.optJSONObject(key) ?: return@forEach

                if (value.has("leftLeg") || value.has("rightLeg")) {
                    listOf("leftLeg", "rightLeg").forEach { leg ->
                        val legData = value.optJSONObject(leg)
                        val assessment = legData?.optJSONObject("assessment")
                        assessment?.keys()?.forEach { issue ->
                            if (assessment.optBoolean(issue, false)) {
                                if (!viewIssues.contains(issue)) {
                                    viewIssues.add(issue)
                                }
                                totalScore += 1
                            }
                        }
                    }
                } else if (value.has("assessment")) {
                    val assessment = value.optJSONObject("assessment")
                    assessment?.keys()?.forEach { issue ->
                        if (assessment.optBoolean(issue, false)) {
                            if (!viewIssues.contains(issue)) {
                                viewIssues.add(issue)
                            }
                            totalScore += 1
                        }
                    }
                }
            }

            if (viewIssues.isEmpty()) {
                viewIssues.add("Normal Assessment")
            }

            issuesMap[view] = viewIssues
        }

        return PostureResult(
            front = issuesMap["front"] ?: listOf("Normal Assessment"),
            back = issuesMap["back"] ?: listOf("Normal Assessment"),
            left = issuesMap["left"] ?: listOf("Normal Assessment"),
            right = issuesMap["right"] ?: listOf("Normal Assessment"),
            totalScore = totalScore
        )
    }

    fun startDownload(url: String?, context: Context) {
        try {
            val downloadManager =
                application.baseContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager


            val request = DownloadManager.Request(Uri.parse(url)).apply {

                setTitle("PDF Download")
                setDescription("Downloading PDF file...")


                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)


                setAllowedOverMetered(true)
                setAllowedOverRoaming(true)


                val fileName = URLUtil.guessFileName(url, null, "application/pdf")


                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }

            val downloadId = downloadManager.enqueue(request)

            _showMessage.postValue("Download Started !!")

        } catch (e: Exception) {
            e.printStackTrace()
            _showMessage.postValue("Invalid URL, Please Contact Administrator")
        }
    }

    fun showShareBottomSheet(activity: Activity, id: String?) {
        CoroutineScope(Dispatchers.IO).launch {
            _isLoading.postValue(true)
            val response = makeApiCall { repository.getPostureMobilityReport(id) }

            when (response) {
                is ApiResponse.Success -> {
                    val link = processLink(response.data.body()?.string(), activity)

                    withContext(Dispatchers.Main) {
                        if(link.isNullOrEmpty()) {
                            _showMessage.postValue("Link not Found, please try again later !!")
                        } else showBottomSheet(activity, link)
                    }

                    _isLoading.postValue(false)
                }

                is ApiResponse.Error -> {
                    _isLoading.postValue(false)

                    Log.e(
                        "PostureResultViewModel",
                        "Error loading posture report: ${response.message}"
                    )

                    withContext(Dispatchers.Main) {
                        Toast.makeText(activity, "Failed to load report link", Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            }
        }
    }

    private fun showBottomSheet(context: Context, link: String?) {
        val dialog = BottomSheetDialog(context)
        val popupBinding = BottomsheetPostureShareBinding.inflate(LayoutInflater.from(context))

        popupBinding.tvPdfLink.text = link ?: "No link found"

        popupBinding.copy.setOnClickListener {
            val clipboard =
                context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("PDF Link", link)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "Link copied to clipboard", Toast.LENGTH_SHORT).show()
        }

        popupBinding.download.setOnClickListener {
            startDownload(link, context)
        }

        popupBinding.btnViewReport.setOnClickListener {
            _downloadPdfUrl.postValue(link)
        }

        dialog.setContentView(popupBinding.root)
        BottomSheetUtils.expand(dialog)
        dialog.show()

    }

    fun showProgress() {
        _isLoading.postValue(true)
    }

    fun hideProgress() {
        _isLoading.postValue(false)
    }
}
