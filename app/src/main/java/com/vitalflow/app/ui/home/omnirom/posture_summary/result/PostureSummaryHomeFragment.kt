package com.vitalflow.app.ui.home.omnirom.posture_summary.result

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.content.FileProvider
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.PostureSummaryResponse
import com.vitalflow.app.databinding.FragmentPostureSummaryHomeBinding
import com.vitalflow.app.ui.home.omnirom.results.DownloadHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.io.File

@AndroidEntryPoint
class PostureSummaryHomeFragment : BottomSheetDialogFragment() {
    private var _binding: FragmentPostureSummaryHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PostureSummaryResultViewModel by viewModels()
    private lateinit var adapter: PostureSummaryHomeAdapter
    private var postureDaum: PostureSummaryResponse.PostureDaum? = null
    private var downloadedFilePathForEmailTemplate: String = ""
    private lateinit var downloadHelper: DownloadHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
        arguments?.getString(ARG_POSTURE_DATA)?.let {
            postureDaum = Gson().fromJson(it, PostureSummaryResponse.PostureDaum::class.java)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPostureSummaryHomeBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val bottomSheet = view.parent as View
        val behavior = BottomSheetBehavior.from(bottomSheet)
        behavior.state = BottomSheetBehavior.STATE_EXPANDED
        behavior.isDraggable = false

        downloadHelper = DownloadHelper(requireContext())

        val layoutParams = bottomSheet.layoutParams
        layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
        bottomSheet.layoutParams = layoutParams

        postureDaum?.let { viewModel.loadPostureData(it) }

        binding.bottomNavigation.setOnItemSelectedListener(null)

        binding.bottomNavigation.menu.findItem(R.id.posture_home).isChecked = true
        binding.bottomNavigation.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.posture_home -> {
                    true
                }

                R.id.posture_results -> {
                    postureDaum?.let { data ->
                        PostureSummaryResultFragment.newInstance(data).show(
                            parentFragmentManager,
                            PostureSummaryResultFragment.TAG
                        )
                        dismiss()
                    }
                    true
                }

                R.id.posture_action -> {
                    postureDaum?.let { data ->
                        PostureSummaryActionPlanFragment.newInstance(data).show(
                            parentFragmentManager,
                            PostureSummaryActionPlanFragment.TAG
                        )
                        dismiss()
                    }
                    true
                }

                else -> false
            }
        }

        binding.shareButton.setOnClickListener {
            viewModel.showShareBottomSheet(requireActivity(), postureDaum?.id)
        }

        binding.backButton.setOnClickListener {
            dismiss()
        }

        setupViews()
    }

    private fun setupViews() {
        viewModel.hasIssues.observe(viewLifecycleOwner) { hasIssue ->
            if (hasIssue) {
                viewModel.issuesData.observe(viewLifecycleOwner) { issues ->
                    val totalScore = issues?.totalScore ?: 0
                    adapter = PostureSummaryHomeAdapter(totalScore, requireContext())
                    binding.posturePersonas.adapter = adapter
                }
            } else {
                adapter = PostureSummaryHomeAdapter(0, requireContext())
                binding.posturePersonas.adapter = adapter
            }

            viewModel.postureData.observe(viewLifecycleOwner) { data ->
                adapter.submitPostureData(data)
            }
        }

        viewModel.showMessage.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                viewModel._showMessage.postValue(null)
            }
        }

        viewModel.downloadPdfUrl.observe(viewLifecycleOwner) { url ->
            if (url?.isNotBlank() == true) openPdfReport(url)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingOverlay.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    fun openPdfReport(downloadPdfUrl: String) {
        if (downloadPdfUrl.isNotEmpty()) {
            deleteFileIfExists()
            viewModel.showProgress()
            viewLifecycleOwner.lifecycleScope.launch {
                downloadHelper.downloadFile(downloadPdfUrl)
                    .catch { e ->
                        viewModel.hideProgress()
                        Toast.makeText(
                            requireContext(),
                            "Invalid URL, Please Contact Administrator",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .collect { filePath ->
                        viewModel.hideProgress()

                        if (filePath.isNotEmpty()) {
                            downloadedFilePathForEmailTemplate = filePath
                            openPdfAtPath(downloadedFilePathForEmailTemplate)
                        } else {
                            Toast.makeText(
                                requireContext(),
                                "File download failed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
            }
        } else {
            Toast.makeText(
                requireContext(),
                "Your report is generating. Try again in a few mins.",
                Toast.LENGTH_SHORT
            )
                .show()
        }

    }

    private fun openPdfAtPath(filePath: String) {
        if (filePath.isBlank()) {
            Toast.makeText(
                requireContext(),
                "Your report is generating. Try again in a few mins.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val file = File(filePath)
        if (!file.exists()) {
            Toast.makeText(
                requireContext(),
                "Your report is generating. Try again in a few mins.",
                Toast.LENGTH_SHORT
            )
                .show()
            return
        }

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(getFileUri(), "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), "No PDF viewer found!", Toast.LENGTH_LONG).show()
        }
    }

    private fun getFileUri(): Uri {
        return FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.provider",
            File(downloadedFilePathForEmailTemplate)
        )
    }

    fun deleteFileIfExists(): Boolean {
        downloadedFilePathForEmailTemplate = ""
        if (downloadedFilePathForEmailTemplate.isBlank()) return false
        val file = File(downloadedFilePathForEmailTemplate)
        return file.takeIf { it.exists() }?.delete() ?: false
    }

    companion object {
        const val TAG = "PostureSummaryHomeFragment"
        private const val ARG_POSTURE_DATA = "postureData"

        fun newInstance(postureDaum: PostureSummaryResponse.PostureDaum) =
            PostureSummaryHomeFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_POSTURE_DATA, Gson().toJson(postureDaum))
                }
            }
    }
}
