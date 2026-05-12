package com.vitalflow.app.ui.home.omnirom.summary

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.OmniRomExerciseResponse
import com.vitalflow.app.databinding.FragmentOmniSummaryBinding
import com.vitalflow.app.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OmniSummaryFragment : BaseFragment<FragmentOmniSummaryBinding, SummaryViewModel>() {

    override val viewModel: SummaryViewModel by viewModels()
    private lateinit var adapter: SummaryAdapter
    private var sessionId = ""
    private var programId = ""
    private var sessionHandled = false

    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentOmniSummaryBinding {
        return FragmentOmniSummaryBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
        setupBackButtonHandler()
        binding.menuButton.setOnClickListener {
            navigateByAction(OmniSummaryFragmentDirections.actionOmnisummaryFragmentToMenuFragment())
        }
    }

    private fun setupBackButtonHandler() {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {

                findNavController().navigate(R.id.menuFragment)
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
    }

    private fun init() {
        adapter = SummaryAdapter(mutableListOf()) { item ->
            onItemClicked(item)
        }

        sessionId = arguments?.getString("sessionId") ?: ""
        programId = arguments?.getString("programId") ?: ""

        binding.recyclerView.adapter = adapter
// Add scroll listener for pagination
        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val layoutManager = recyclerView.layoutManager as? LinearLayoutManager ?: return
                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                // Check if we need to load more
                if (!viewModel.isLoading.value!! && (visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                    && firstVisibleItemPosition >= 0) {

                    // Load next page
                    viewModel.loadNextPage()
                }
            }
        })
    }

    private fun observeViewModel() {
        viewModel.exerciseList.observe(viewLifecycleOwner) { response ->
            adapter.updateList(response)

            if (sessionHandled) return@observe

            val matchedItem = response?.data?.find { it.id == programId }

            matchedItem?.let {
                sessionHandled = true
                onItemClicked(it)
            }
        }
        viewModel.showEmptyState.observe(viewLifecycleOwner) { showEmpty ->
            binding.emptyState.root.visibility = if (showEmpty) View.VISIBLE else View.GONE
            binding.recyclerView.visibility = if (showEmpty) View.GONE else View.VISIBLE
        }
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            if (isLoading && viewModel.currentPage == 1) {
                binding.recyclerView.visibility = View.GONE
            } else if (!isLoading && viewModel.showEmptyState.value != true) {
                binding.recyclerView.visibility = View.VISIBLE
            }
        }
    }

    override fun onResume() {
        super.onResume()

        viewModel.loadNextPage()

    }


    private fun onItemClicked(item: OmniRomExerciseResponse.Daum) {
        if (item.exercises.isEmpty()){
            Toast.makeText(requireContext(),
                getString(R.string.no_exercises_data_available), Toast.LENGTH_SHORT).show()
            return
        }

        navigateByAction(OmniSummaryFragmentDirections.actionOmnisummaryFragmentToDatesFragment(item.id, sessionId))
    }

}
