package com.vitalflow.app.ui.home.omnirom.results

import android.Manifest
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.data.model.response.OmniRomExerciseResponse
import com.vitalflow.app.data.model.response.ProgramResponse
import com.vitalflow.app.databinding.BottomsheetOmniromsummaryMailBinding
import com.vitalflow.app.databinding.BottomsheetRomeditsessionBinding
import com.vitalflow.app.databinding.FragmentDatesBinding
import com.vitalflow.app.databinding.ItemQrcodeBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.utils.BottomSheetUtils
import com.vitalflow.app.utils.Constants.OMNIROM_SUMMARY
import com.vitalflow.app.utils.generateQrCode
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import androidx.core.graphics.createBitmap
import com.vitalflow.app.utils.Constants.SESSION_ID
import kotlinx.coroutines.flow.catch

@AndroidEntryPoint
class DatesFragment : BaseFragment<FragmentDatesBinding, DatesViewModel>(),
    OmniRomExerciseEditListAdapter.ItemClickListener {


    override val viewModel: DatesViewModel by viewModels()

    private lateinit var adapter: DatesAdapter

    // private var item: OmniRomExerciseResponse.Daum? = null
    private var isLoading = false
    private var sessionId = ""
    private var sessionHandled = false
    private var editExerciseAdapter: OmniRomExerciseEditListAdapter? = null
    private var editExerciseDialog: BottomSheetDialog? = null
    private var emailDialog: BottomSheetDialog? = null
    private val PERMISSION_REQUEST_CODE = 100
    private var exerciseSessionID: String? = null

    private var downloadPdfUrl: String = ""
    private var downloadedFilePathForEmailTemplate: String = ""
    private lateinit var downloadHelper: DownloadHelper
    private var qrDialog: AlertDialog? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        arguments?.getString(ARG_DAUM)?.let {
            exerciseSessionID = it
            // item = Gson().fromJson(it, OmniRomExerciseResponse.Daum::class.java)
        }
    }


    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentDatesBinding {
        return FragmentDatesBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViews()
        setupRecyclerViewPagination()
        observeViewModel()

        downloadHelper = DownloadHelper(requireContext())
    }

    private fun init() {
        sessionId = arguments?.getString(SESSION_ID) ?: ""
        fun performBackNavigation() {
            val navController = findNavController()
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.datesFragment, true)
                .build()
            navController.navigate(
                R.id.action_datesFragment_to_summaryFragment,
                null,
                navOptions
            )
        }

        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                performBackNavigation()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        with(binding) {
            btnCompleted.setOnClickListener {
                if(!isLoading) {
                    viewModel?._isCompleted?.value = true
                    exerciseSessionID?.let { viewModel?.loadDates(it, isCompleted = true) }
                }
            }

            btnInCompleted.setOnClickListener {
                if(!isLoading) {
                    viewModel?._isCompleted?.value = false
                    exerciseSessionID?.let { viewModel?.loadDates(it, isCompleted = false) }
                }
            }


            ivBack.setOnClickListener {
                performBackNavigation()
            }
        }
        exerciseSessionID?.let { viewModel.loadDates(it, isCompleted = true) }

    }


    private fun isTablet(): Boolean {
        return resources.configuration.screenLayout and
                Configuration.SCREENLAYOUT_SIZE_MASK >=
                Configuration.SCREENLAYOUT_SIZE_LARGE
    }

    private fun setupViews() {
        adapter = DatesAdapter { session, actionType ->
            viewModel.selectedSession = session

            when (actionType) {
                DatesAdapter.ActionType.VIEW_CHART -> {
                    if (session.completed == true) {
                        navigateToChartFragment(session)
                    } else {
                        if (session.romPatientResults?.isNotEmpty() == true) {
                            navigateToChartFragment(session)
                        } else viewModel.showMessage("No Scans Found")
                    }
                }

                DatesAdapter.ActionType.SHOW_QR -> {
                    //viewModel.getPdfUrl(session.id,"QR")
                    viewModel.getPdfUrl(viewModel.selectedSession?.id, "QR")
                    //  showQRCodeDialog(requireContext())
                }

                DatesAdapter.ActionType.DOWNLOAD_PDF -> {
                    if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {

                        checkAndRequestPermissions()

                    } else {

                        viewModel.getPdfUrl(session.id, "PDF")
                    }
                }

                DatesAdapter.ActionType.EDIT_SESSION -> {
                    viewModel.getProgramDetailsOfSession(session.romProgramId)
                }

                DatesAdapter.ActionType.SEND_MAIL -> {
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                        // Android 9 and below → needs READ/WRITE permissions
                        checkAndRequestPermissions(isForEmailTemplate = true)
                    } else {
                        // Android 10 and above → no storage permission required
                        viewModel.getPdfForEmailTemplate(session.id)
                        viewModel.getEmailTemplate()
                    }
                }
            }
        }
        binding.datesRecyclerView.adapter = adapter
    }


    private fun navigateToChartFragment(session: DaumSum) {
        /* val bundle = Bundle().apply {
             putString("daum_sum", Gson().toJson(session))
             putBoolean(MainActivity.SHOW_CHART_BOTTOM_NAV, true)
             putString("source_fragment", "dates_fragment")
             putString("original_daum_item", arguments?.getString(ARG_DAUM))
         }

         findNavController().navigate(R.id.chartFragment, bundle)*/
        session.id?.let {
            exerciseSessionID?.let { itemExerciseId ->
                navigateByAction(
                    DatesFragmentDirections.actionDatesFragmentToChartFragment(it, itemExerciseId)
                )
            }
        }
    }

    private fun setupRecyclerViewPagination() {
        binding.datesRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                if (!isLoading && (visibleItemCount + firstVisibleItemPosition >= totalItemCount - 5)
                    && firstVisibleItemPosition >= 0 && totalItemCount >= 5
                ) {
                    exerciseSessionID?.let {
                        viewModel.loadNextPage()
                    }
                }
            }
        })
    }


    private fun observeViewModel() {
        viewModel.sessions.observe(viewLifecycleOwner) { sessions ->
            adapter.submitList(sessions)
            adapter.notifyDataSetChanged()
            binding.emptyStateContainer.root.visibility =
                if (sessions.isEmpty()) View.VISIBLE else View.GONE
            binding.datesRecyclerView.visibility =
                if (sessions.isEmpty()) View.GONE else View.VISIBLE

            if (sessionHandled) return@observe

            val matchedItem = sessions?.find { it.id == sessionId }

            matchedItem?.let {
                sessionHandled = true
                navigateToChartFragment(it)
            }
        }

        viewModel.exercisesList.observe(viewLifecycleOwner) {
            showEditExercisesBottomSheet(it)
        }

        viewModel.showEmptyState.observe(viewLifecycleOwner) { showEmpty ->
            binding.emptyStateContainer.root.visibility = if (showEmpty) View.VISIBLE else View.GONE
            binding.datesRecyclerView.visibility = if (showEmpty) View.GONE else View.VISIBLE
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            isLoading = loading
            binding.loadingProgressBar.visibility = if (loading) View.VISIBLE else View.GONE

            if (loading && viewModel.currentPage == 1) {
                binding.datesRecyclerView.visibility = View.GONE
                binding.emptyStateContainer.root.visibility = View.GONE
            }
        }

        viewModel.navigateToOmni.observe(viewLifecycleOwner) { response ->

            if (response) {
                editExerciseDialog?.let {
                    if (it.isShowing) {
                        it.dismiss()
                        editExerciseDialog = null
                    }
                }

                viewModel.saveCameraNavDetails()
                navigateByAction(
                    DatesFragmentDirections.actionDatesFragmentToPermissionsFragment(
                        OMNIROM_SUMMARY
                    )
                )
            }

        }
        viewModel.onSectionNameSaved.observe(viewLifecycleOwner) { isSaved ->
            if (isSaved) {
                exerciseSessionID?.let {
                    viewModel.loadDates(
                        it,
                        isCompleted = viewModel.isCompleted.value == true
                    )
                }
                viewModel._onSectionNameSaved.value = false
            }
        }

        viewModel.showQRCode.observe(viewLifecycleOwner) {
            if (it) {
                viewModel._showQRCode.postValue(false)
                showQRCodeDialog(requireContext())
            }
        }
        viewModel.downloadEmailTemplatePdf.observe(viewLifecycleOwner) {
            if (it.isNotEmpty()) {
                downloadPdfUrl = it
            }
        }

        viewModel.emailTemplateResponse.observe(viewLifecycleOwner) { response ->
            response?.let {
                val body = it.templateBody
                if (!body.isNullOrBlank()) {
                    showEmailBottomSheet()
                }
            }
        }

    }

    private fun showEditExercisesBottomSheet(items: List<ProgramResponse.Exercise>) {
        if (editExerciseDialog == null) {
            val dialog = BottomSheetDialog(requireContext())
            val popupBinding =
                BottomsheetRomeditsessionBinding.inflate(LayoutInflater.from(requireContext()))
            editExerciseAdapter = OmniRomExerciseEditListAdapter(this)

            popupBinding.rvExericseLIst.apply {
                layoutManager = LinearLayoutManager(context)
                adapter = editExerciseAdapter
            }

            dialog.setContentView(popupBinding.root)
            dialog.setOnShowListener {
                val bottomSheet =
                    dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
                bottomSheet?.setBackgroundColor(Color.TRANSPARENT)
            }
            BottomSheetUtils.expand(dialog)

            viewModel?.isCompleted?.value?.let {
                if (!it){
                    val hasEmptyValues = items.any { it.reference?.value == null || it.reference?.value.toString().isEmpty() }

                    if (hasEmptyValues) {
                        popupBinding.btnScanSelect.text = "Complete Scan"
                        viewModel.addExercisesWithNullReference(items)
                    }
                }
            }


            dialog.show()
            dialog.setOnDismissListener {

                editExerciseDialog = null
            }
            editExerciseDialog = dialog
            popupBinding.ivDone.setOnClickListener {
                viewModel.hitSaveSectionName(popupBinding.etSectionName.text.toString().trim())
            }

            popupBinding.btnScanSelect.setOnClickListener {
                if (viewModel.exerciseList.isEmpty()) {
                    Toast.makeText(requireContext(), "Select any exercises", Toast.LENGTH_SHORT)
                        .show()
                    return@setOnClickListener
                }
                viewModel.showTimerBottomSheet(requireContext())
            }

        }

        editExerciseAdapter?.updateItems(items)
    }

    private var emailBottomSheetDialog: BottomSheetDialog? = null

    @SuppressLint("SetJavaScriptEnabled")
    private fun showEmailBottomSheet() {

        // Check if dialog is already showing
        if (emailBottomSheetDialog?.isShowing == true) {
            Log.d("BottomSheet", "Already opened")
            return
        }
        emailBottomSheetDialog = BottomSheetDialog(requireContext())
        val popupBinding =
            BottomsheetOmniromsummaryMailBinding.inflate(LayoutInflater.from(requireContext()))
        emailBottomSheetDialog?.setContentView(popupBinding.root)

        emailBottomSheetDialog?.setOnShowListener {
            val bottomSheet =
                emailBottomSheetDialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.setBackgroundColor(Color.TRANSPARENT)
        }

        val webView = popupBinding.webView
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true

        // Escape quotes in template to avoid JS crash
        val safeTemplate = viewModel.emailTemplateResponse.value?.templateBody
            ?.replace("\\", "\\\\")
            ?.replace("\"", "\\\"")
            ?.replace("\n", "")
            ?.replace("\r", "")

        val htmlContent = """
                    <!DOCTYPE html>
                    <html>
                    <head>
                      <meta name="viewport" content="width=device-width, initial-scale=1, user-scalable=no">
                      <link href="https://cdn.jsdelivr.net/npm/quill@2.0.3/dist/quill.snow.css" rel="stylesheet" />
                    </head>
                    <body style="margin:0;padding:0;background-color:transparent;">
                      <div id="editor"></div>
                    
                      <script src="https://cdn.jsdelivr.net/npm/quill@2.0.3/dist/quill.js"></script>
                      <script>
                        var quill = new Quill('#editor', {
                          theme: 'snow',
                          modules: {
                            toolbar: [
                              [{ 'font': [] }],
                              [{ 'size': [] }],
                              [{ 'script': 'sub' }, { 'script': 'super' }],
                              ['link', 'image'],
                              ['bold', 'italic', 'underline', 'strike'],
                              [{ 'color': [] }, { 'background': [] }],
                              [{ 'list': 'ordered' }, { 'list': 'bullet' }],
                              [{ 'indent': '-1' }, { 'indent': '+1' }],
                              [{ 'align': [] }],
                              ['clean']
                            ]
                          }
                        });
                    
                        // Load template safely into Quill
                        quill.clipboard.dangerouslyPasteHTML(`$safeTemplate`);
                    
                        function getQuillHTML() {
                          return quill.root.innerHTML;
                        }
                      </script>
                    </body>
                    </html>
                    """
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true

        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                Log.d("WebView", "Editor loaded")
            }
        }

        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
        BottomSheetUtils.expand(emailBottomSheetDialog!!)

        with(popupBinding) {
            llOpenReport.setOnClickListener {
                openPdfReport()
            }
            llSendEmail.setOnClickListener {
                sendEmailTemplate(etEmail.text.toString(), viewModel.emailTemplateResponse.value?.templateBody?:"")
            }
        }
        emailBottomSheetDialog?.show()
    }


    private fun checkAndRequestPermissions(isForEmailTemplate: Boolean = false) {
        if (ContextCompat.checkSelfPermission(
                requireActivity(),
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                PERMISSION_REQUEST_CODE
            )
        } else {
            if (isForEmailTemplate) {
                viewModel.getPdfForEmailTemplate(viewModel.selectedSession?.id)
                viewModel.getEmailTemplate()
            } else {
                viewModel.getPdfUrl(viewModel.selectedSession?.id, "pdf")
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "DatesFragment"
        private const val ARG_DAUM = "daum"

        fun newInstance(item: OmniRomExerciseResponse.Daum) = DatesFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_DAUM, Gson().toJson(item))
            }
        }
    }

    override fun onItemClicked(item: ProgramResponse.Exercise) {
        viewModel.addOrRemoveExercises(item)
    //    editExerciseAdapter?.updateItems(viewModel.exercisesList.value ?: listOf())
    }

    /* fun showQRCodeDialog() {
         val dialog = BottomSheetDialog(requireContext())
         val popupBinding = ItemQrcodeBinding.inflate(LayoutInflater.from(context))

         val pdf = "https://risecxlibrary.blob.core.windows.net/rom/79373bb8-2f14-4674-885c-53c6ec7efbf61757921149364.pdf"
         val qrCodeBitmap = generateQrCode(pdf, 400)
         if (qrCodeBitmap != null) {
             popupBinding.ivQrCode.setImageBitmap(qrCodeBitmap)
         }
         // popupBinding.tvDesc.text = consentPolicy
         dialog.setContentView(popupBinding.root)
         dialog.show()
     }*/

    fun showQRCodeDialog(context: Context) {
        if (qrDialog?.isShowing == true) return

        val popupBinding = ItemQrcodeBinding.inflate(LayoutInflater.from(context))

        qrDialog = AlertDialog.Builder(context)
            .setView(popupBinding.root)
            .setCancelable(true)
            .create()

        qrDialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)

        with(popupBinding) {
            val qrCodeBitmap = viewModel.pdfUrl?.let { generateQrCode(it, 500) }
            ivQrCode.setImageBitmap(qrCodeBitmap)

            ivBack.setOnClickListener {
                qrDialog?.dismiss()
            }

            btnShareQR.setOnClickListener {
                ivBack.visibility = View.GONE
                btnShareQR.visibility = View.GONE

                shareBitmap(context, cardContainer)

                ivBack.visibility = View.VISIBLE
                btnShareQR.visibility = View.VISIBLE
            }
        }

        qrDialog?.show()
    }

    private fun shareBitmap(context: Context, view: View) {
        try {
            val bitmap = createBitmap(view.width, view.height)
            val canvas = Canvas(bitmap)
            view.draw(canvas)

            val cachePath = File(context.cacheDir, "My_Images")
            if (!cachePath.exists()) cachePath.mkdirs()

            val file = File(cachePath, "share_card_${System.currentTimeMillis()}.png")
            val stream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.close()

            val authority = "${context.packageName}.provider"
            val contentUri = FileProvider.getUriForFile(context, authority, file)

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(intent, "Share QR Card"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun sendEmailTemplate(email: String, message: String) {
        if (downloadPdfUrl.isNotEmpty()) {
            if(email.isNotEmpty()){
                deleteFileIfExists()
                showProgress()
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
                            hideProgress()
                            if (filePath.isNotEmpty()) {
                                downloadedFilePathForEmailTemplate = filePath
                                viewModel.convertSessionTemplateEmailToMultipart(
                                    attachment = getFileUri(),
                                    emails = email,
                                    message = message
                                )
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
                Toast.makeText(requireContext(), "Please enter your email", Toast.LENGTH_SHORT)
                    .show()
            }
        } else {
            Toast.makeText(requireContext(), "Your report is generating. Try again in a few mins.", Toast.LENGTH_SHORT)
                .show()
        }

    }

    fun openPdfReport() {
        if (downloadPdfUrl.isNotEmpty()) {
            deleteFileIfExists()
            showProgress()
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
                        hideProgress()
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
            Toast.makeText(requireContext(), "Your report is generating. Try again in a few mins.", Toast.LENGTH_SHORT)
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
            Toast.makeText(requireContext(), "Your report is generating. Try again in a few mins.", Toast.LENGTH_SHORT)
                .show()
            return
        }

        // Always use FileProvider for local filePath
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

    override fun onDestroy() {
        super.onDestroy()
        deleteFileIfExists()
    }

    fun deleteFileIfExists(): Boolean {
        downloadedFilePathForEmailTemplate = ""
        if (downloadedFilePathForEmailTemplate.isBlank()) return false
        val file = File(downloadedFilePathForEmailTemplate)
        return file.takeIf { it.exists() }?.delete() ?: false
    }
}
