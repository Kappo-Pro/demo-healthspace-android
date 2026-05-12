package com.vitalflow.app.ui.home.omnirom.results

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.data.model.response.RomPatientResultSum
import com.vitalflow.app.data.model.response.safeForJson
import com.vitalflow.app.databinding.FragmentMobilityBinding
import com.vitalflow.app.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MobilityFragment : BaseFragment<FragmentMobilityBinding, MobilityViewModel>() {

    override val viewModel: MobilityViewModel by viewModels()


    private lateinit var mobilityAdapter: MobilityAdapter
    private var daumSum: DaumSum? = null
    private var romSessionId: String? = null



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

      /*  arguments?.getString(ARG_DAUM_SUM)?.let {
            daumSum = Gson().fromJson(it, DaumSum::class.java)
        }

        arguments?.getString(ARG_ROM_SESSION_ID)?.let {
            romSessionId = it
        }*/
    }



    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentMobilityBinding {
        return FragmentMobilityBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }

    private fun init() {

        setupViews()
        setupRecyclerView()
        observeViewModel()

        val sessionId = getSessionId()
        sessionId?.let { viewModel.fetchRomSessionData(it) }

        // Process data based on what we have
      /*  daumSum?.let { existingDaumSum ->
            Log.d("MobilityFragment", "Setting existing DaumSum directly")
            // Set DaumSum on ViewModel first
            viewModel.setDaumSum(existingDaumSum)
            // Then set on adapter
            mobilityAdapter.setDaumSum(existingDaumSum)
        } ?: romSessionId?.let { sessionId ->
            Log.d("MobilityFragment", "Fetching ROM session data for ID: $sessionId")
            viewModel.fetchRomSessionData(sessionId)
        }*/


    }

    private fun getSessionId(): String? {
        val navController = findNavController()
        val chartSectionEntry = navController.getBackStackEntry(R.id.chartSection)
        return chartSectionEntry.arguments?.getString("session_id")
    }

    private fun setupViews() {
        fun performBackNavigation() {
            val item_exerciseId = arguments?.getString("item_exerciseId")
            val bundle = Bundle()
            if (item_exerciseId != null) {
                bundle.putString(ARG_DAUM, item_exerciseId)
            }
            val navController = findNavController()
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.datesFragment, true)
                .build()
            navController.navigate(
                R.id.action_mobilityFragment_to_datesFragment,
                bundle,
                navOptions
            )
        }
        val callback = object : OnBackPressedCallback(true ) {
            override fun handleOnBackPressed() {
                performBackNavigation()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        binding.menuButton.setOnClickListener {
            performBackNavigation()
        }
    }

    private fun setupRecyclerView() {
        mobilityAdapter = MobilityAdapter(object : MobilityAdapter.OnPhotoClickListener {
            override fun onPhotoClick(
                screenshotUrl: String?,
                resultId: String?,
                patientResult: RomPatientResultSum?,
                exerciseName: String?,
                actualValue: String?
            ) {
                val gson = Gson()

                val safePatientResult = patientResult?.safeForJson()
                val patientResultGsonData = gson.toJson(safePatientResult)

                navigateByAction(
                    MobilityFragmentDirections
                        .actionMobilityFragmentToExpandedScreenshotBottomSheetFragment(
                            screenshotUrl,
                            resultId,
                            patientResultGsonData,
                            exerciseName,
                            actualValue
                        )
                )
            }

        })

        binding.mobilityRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mobilityAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.daumSum.observe(viewLifecycleOwner) { fetchedDaumSum ->
            fetchedDaumSum?.let {
                daumSum = it
                mobilityAdapter.setDaumSum(it)
                Log.d("MobilityFragment", "DaumSum updated in ViewModel and set on adapter")
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "MobilityFragment"
        private const val ARG_DAUM_SUM = "daum_sum"
        private const val ARG_ROM_SESSION_ID = "rom_session_id"
        private const val ARG_DAUM = "daum"

        fun newInstance(daumSum: DaumSum) = MobilityFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_DAUM_SUM, Gson().toJson(daumSum))
            }
        }

        fun newInstance(romSessionId: String) = MobilityFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_ROM_SESSION_ID, romSessionId)
            }
        }
    }
}
