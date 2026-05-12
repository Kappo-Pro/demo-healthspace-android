package com.vitalflow.app.ui.home.evaluation.evaluationsummary

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.EvaluationSession
import com.vitalflow.app.databinding.EvaluationListFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.utils.Constants.SESSION_ID
import com.vitalflow.app.utils.findNavControllerSafely
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EvaluatonListFragment() :
    BaseFragment<EvaluationListFragmentBinding, EvaluationListViewModel>(),
    EvaluationListAdapter.ItemClickListener {

    override val viewModel: EvaluationListViewModel by viewModels()
    private val adapter by lazy { EvaluationListAdapter(this@EvaluatonListFragment) }

    private var sessionId = ""
    private var sessionHandled = false

    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): EvaluationListFragmentBinding {
        return EvaluationListFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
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

    private fun init() {
        sessionId = arguments?.getString(SESSION_ID) ?: ""

        with(binding) {
            rvEvaluation.adapter = adapter
            val dividerItemDecoration =
                DividerItemDecoration(rvEvaluation.context, LinearLayoutManager.VERTICAL)
            rvEvaluation.addItemDecoration(dividerItemDecoration)

            ivMenu.setOnClickListener {
                navigateByAction(EvaluatonListFragmentDirections.actionEvaluationListFragmentToMenuFragment())
            }

            binding.rvEvaluation.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)

                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val visibleItemCount = layoutManager.childCount
                    val totalItemCount = layoutManager.itemCount
                    val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                    if (dy > 0) { // Scrolling down
                        if (visibleItemCount + firstVisibleItemPosition >= totalItemCount && viewModel.currentPage < viewModel.total) {
                            viewModel.loadNextPage()
                        }
                    } else if (dy < 0) { // Scrolling up
                        if (firstVisibleItemPosition == 0 && viewModel.currentPage > 1) {
                            viewModel.loadPreviousPage()
                        }
                    }
                }
            })
        }
    }

    private fun observeViewModel() {
        viewModel.evaluationList.observe(viewLifecycleOwner) { response ->
            if (response.isNotEmpty()) {
                adapter.submitList(response.toList())
                binding.rvEvaluation.visibility = View.VISIBLE
                binding.emptyStateLayout.root.visibility = View.GONE

                if (viewModel.currentPage < viewModel.total) {
                    viewModel.loadNextPage()
                }

                if (sessionHandled) return@observe

                val matchedItem = response?.find { it.id == sessionId }

                matchedItem?.let {
                    sessionHandled = true
                    onItemClicked(it)
                }
            } else {
                binding.rvEvaluation.visibility = View.GONE
                binding.emptyStateLayout.root.visibility = View.VISIBLE
            }
        }
    }

    override fun onItemClicked(item: EvaluationSession) {
        val gson = Gson()
        val gsonData = gson.toJson(item)
        navigateByAction(
            EvaluatonListFragmentDirections.actionEvaluationListFragmentToEvaluationDetailsFragment(
                gsonData
            )
        )
    }


}
