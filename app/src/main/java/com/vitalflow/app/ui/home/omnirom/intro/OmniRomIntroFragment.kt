package com.vitalflow.app.ui.home.omnirom.intro

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.OmniRomExerciseResponse
import com.vitalflow.app.databinding.OmniromIntroFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.ui.home.HomeFragmentDirections
import com.vitalflow.app.utils.Constants.HOME
import com.vitalflow.app.utils.Constants.OMNIROM
import com.vitalflow.app.utils.Constants.POSTURE_ANALYSIS
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OmniRomIntroFragment :
    BaseFragment<OmniromIntroFragmentBinding, OmniRomIntroViewModel>(),
    CompletedProgramsListAdapter.ItemClickListener {

    override val viewModel: OmniRomIntroViewModel by viewModels()
    private val adapter by lazy { CompletedProgramsListAdapter(this@OmniRomIntroFragment) }

    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): OmniromIntroFragmentBinding {
        return OmniromIntroFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }

    private fun init() {

        fun performBackNavigation() {
            viewModel.getOmniIntroNavPrgoramData()

            viewModel.previoudData.observe(viewLifecycleOwner) { previousDataBundle ->
                if (previousDataBundle != null) {

                    val navController = findNavController()
                    if (navController.currentDestination?.id != R.id.omniRomIntroFragment) {
                        return@observe
                    }
                    val navOptions = NavOptions.Builder()
                        .setPopUpTo(R.id.omniRomIntroFragment, true)
                        .build()
                    if (previousDataBundle == HOME) {
                        navController.navigate(
                            R.id.action_omniRomIntroFragment_to_homeFragment,
                            null,
                            navOptions
                        )
                    } else {
                        navController.navigate(
                            R.id.action_omniRomIntroFragment_to_menuFragment,
                            null,
                            navOptions
                        )
                    }
                }
            }
        }

        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                performBackNavigation()
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        with(binding) {
            val layoutManager = LinearLayoutManager(requireContext())
            rv1.layoutManager = layoutManager
            rv1.adapter = adapter

            // Pagination scroll listener
            rv1.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    if (dy <= 0) return

                    val visibleItemCount = layoutManager.childCount
                    val totalItemCount = layoutManager.itemCount
                    val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                    val isNearEnd =
                        visibleItemCount + firstVisibleItemPosition >= totalItemCount - 3 &&
                                firstVisibleItemPosition >= 0 &&
                                totalItemCount >= viewModel.pageSize

                    if (isNearEnd) {
                        viewModel.loadNextPage()
                    }
                }
            })

            linearMotion.setOnClickListener {
                navigateByAction(
                    OmniRomIntroFragmentDirections
                        .actionOmniRomIntroFragmentToOmniRomBodyPointsFragment()
                )
            }
            ivMenu.setOnClickListener {
                navigateByAction(
                    OmniRomIntroFragmentDirections
                        .actionOmniRomIntroFragmentToMenuFragment()
                )
            }
            linearPostureAnalysis.setOnClickListener {
              viewModel.showChooseCameraPostureAnalysisBottomSheet(requireContext())
            }
        }
    }

    private fun observeViewModel() {
        viewModel.programResponse.observe(viewLifecycleOwner) {
            adapter.submitList(it)
        }

        viewModel.navigateToOmni.observe(viewLifecycleOwner) {
            if (it == true) {
                viewModel.saveCameraNavDetails()
                navigateByAction(
                    OmniRomIntroFragmentDirections
                        .actionOmniRomIntroFragmentToPermissionFragment(OMNIROM)
                )
            }
        }

        viewModel.showEmptyState.observe(viewLifecycleOwner) { showEmpty ->
            binding.emptyState.root.visibility = if (showEmpty) View.VISIBLE else View.GONE
            binding.rv1.visibility = if (showEmpty) View.GONE else View.VISIBLE
        }

        viewModel.navigateToPostureAnalysis.observe(viewLifecycleOwner) {
            if (it){
                navigateByAction(
                    OmniRomIntroFragmentDirections
                        .actionOmniRomIntroFragmentToPermissionFragment(
                            POSTURE_ANALYSIS
                        )
                )
                viewModel.resetPostureAnalysis()
            }
        }
    }

    override fun onItemClicked(item: OmniRomExerciseResponse.Daum) {
        viewModel.showSampleVideos(item, requireContext())
    }
}

