package com.vitalflow.app.ui.home.intake

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.FunctionalGoalsResponse
import com.vitalflow.app.databinding.GoalsFragmentBinding
import com.vitalflow.app.databinding.HomeFragmentBinding
import com.vitalflow.app.databinding.PreconditionsFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.ui.home.HomeFragmentDirections
import com.vitalflow.app.ui.home.omnirom.bodypoints.OmniRomBodyPointsAdapter
import com.vitalflow.app.utils.Constants.POSTURE_ANALYSIS
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GoalsFragment() : BaseFragment<GoalsFragmentBinding, GoalsViewModel>(), GoalsAdapter.ItemClickListener {

    override val viewModel: GoalsViewModel by viewModels()
    private val adapter by lazy { GoalsAdapter(this@GoalsFragment) }


    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): GoalsFragmentBinding {
        return GoalsFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()

    }


    private fun init() {
        fun performBackNavigation() {
            val navController = findNavController()
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.goalsFragment, true)
                .build()
            if (viewModel.intakeValues.value?.second.equals("PAIN_ASSESSMENT") ){
                navController.navigate(
                    R.id.action_goalsFragment_to_painAssessmentFragment,
                    null,
                    navOptions
                )
            }else {
                navController.navigate(
                    R.id.action_goalsFragment_to_preconditionsFragment,
                    null,
                    navOptions
                )
            }

        }
        val callback = object : OnBackPressedCallback(true ) {
            override fun handleOnBackPressed() {
                performBackNavigation()
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)

        binding.ivBack.setOnClickListener {
            performBackNavigation()
        }

        binding.ivLogout.setOnClickListener {
            viewModel.hitLogout()
        }

        binding.rv.adapter = adapter
    }


    private fun observeViewModel() {
        var selectedGoals = 0

        viewModel.navigateToLogin.observe(viewLifecycleOwner) {
            navigateByAction(GoalsFragmentDirections.actionGoalsFragmentToLoginFragment())
        }
        viewModel.goalsResponse.observe(viewLifecycleOwner) {
            if (it.isNotEmpty()){
                adapter.submitList(it)
            }
        }
        viewModel.goalsSelectionResponse.observe(viewLifecycleOwner) {
            if (it!=null){
              navigateByAction(GoalsFragmentDirections.actionGoalsFragmentToSpendYourDayFragment())
            }
        }

        viewModel.selectedGoalCount.observe(viewLifecycleOwner) {
            selectedGoals = it
        }

        binding.btnProceed.setOnClickListener {
            if (selectedGoals == 0) {
                viewModel.showMessage(getString(R.string.select_at_least_one))
                return@setOnClickListener
            }
            viewModel.saveFunctionalGoals()
        }
    }

    override fun onItemClicked(item: FunctionalGoalsResponse) {
        item.functionalGoalId?.let { id ->
            if (viewModel.selectedGoalsIds.contains(id)) {
                viewModel.selectedGoalsIds.remove(id)
                item.isSelected = false
            } else {
                viewModel.selectedGoalsIds.add(id)
                item.isSelected = true
            }

            viewModel.selectedGoalCount.postValue(viewModel.selectedGoalsIds.size)
            adapter.notifyDataSetChanged()
        }
    }




}
