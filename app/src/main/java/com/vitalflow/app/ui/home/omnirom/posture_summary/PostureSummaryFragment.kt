package com.vitalflow.app.ui.home.omnirom.posture_summary

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.PostureSummaryResponse
import com.vitalflow.app.databinding.FragmentPostureSummaryUpdatedBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.ui.home.omnirom.posture_summary.result.PostureSummaryHomeFragment
import com.vitalflow.app.utils.Constants.SESSION_ID
import com.vitalflow.app.utils.findNavControllerSafely
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PostureSummaryFragment :
    BaseFragment<FragmentPostureSummaryUpdatedBinding, PostureSummaryViewModel>() {

    override val viewModel: PostureSummaryViewModel by viewModels()
    private lateinit var adapter: PostureSummaryAdapter
    private var sessionId = ""
    private var sessionHandled = false

    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentPostureSummaryUpdatedBinding {
        return FragmentPostureSummaryUpdatedBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        fun performBackNavigation() {
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.nav_graph, true)
                .build()

            findNavControllerSafely()?.navigate(
                R.id.menuFragment,
                null,
                navOptions
            )
        }

        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                performBackNavigation()
            }
        }

        requireActivity()
            .onBackPressedDispatcher
            .addCallback(viewLifecycleOwner, callback)
    }

    override fun onViewReady() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()

        binding.menuButton.setOnClickListener {
            navigateByAction(PostureSummaryFragmentDirections.actionPosturesummaryFragmentUpdatedToMenuFragment())
        }
    }

    private fun init() {
        sessionId = arguments?.getString(SESSION_ID) ?: ""
        adapter = PostureSummaryAdapter { item ->
            onItemClicked(item)
        }

        val layoutManager = LinearLayoutManager(context)
        binding.datesRecyclerView.layoutManager = layoutManager
        val dividerItemDecoration =
            DividerItemDecoration(requireContext(), LinearLayoutManager.VERTICAL)
        binding.datesRecyclerView.addItemDecoration(dividerItemDecoration)
        binding.datesRecyclerView.adapter = adapter
        binding.datesRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                if ((viewModel.isLoading.value == false) &&
                    (visibleItemCount + firstVisibleItemPosition >= totalItemCount - 3) &&
                    firstVisibleItemPosition >= 0
                ) {
                    viewModel.loadNextPage()
                }
            }
        })
    }

    private fun observeViewModel() {
        viewModel.postureSessionsList.observe(viewLifecycleOwner) { items ->
            adapter.updateList(items)

            if (sessionHandled) return@observe

            val matchedItem = items.find { it.id == sessionId }

            matchedItem?.let {
                sessionHandled = true
                onItemClicked(it)
            }
        }

        viewModel.showEmptyState.observe(viewLifecycleOwner) { showEmpty ->
            binding.emptyState.root.visibility = if (showEmpty) View.VISIBLE else View.GONE
            binding.datesRecyclerView.visibility = if (showEmpty) View.GONE else View.VISIBLE
        }

        viewModel.isLoadingMore.observe(viewLifecycleOwner) { isLoading ->
            binding.loadMoreProgressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    private fun onItemClicked(item: PostureSummaryResponse.PostureDaum) {

        if (item.postureAnalytics.isEmpty()) {
            Toast.makeText(
                requireContext(),
                getString(R.string.no_postures_data_available), Toast.LENGTH_SHORT
            ).show()
            return
        }



//        val gson = Gson()
//        val gsonData = gson.toJson(item)
//
//        navigateByAction(
//            PostureSummaryFragmentDirections.actionPostureSummaryFragmentUpdatedToPostureSummaryHomeFragment(
//                gsonData
//            )
//        )

        if (item.postureAnalytics.size == 4) {
            PostureSummaryHomeFragment.newInstance(item).show(
                childFragmentManager,
                PostureSummaryHomeFragment.TAG
            )
        }
    }
}
