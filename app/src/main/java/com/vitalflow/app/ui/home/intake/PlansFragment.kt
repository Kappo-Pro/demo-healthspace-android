package com.vitalflow.app.ui.home.intake

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.google.android.material.tabs.TabLayoutMediator
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.PlanResponse
import com.vitalflow.app.databinding.ChoosePlansFragmentBinding
import com.vitalflow.app.databinding.ChooseplansIntakeFragmentBinding
import com.vitalflow.app.databinding.PlansFragmentBinding
import com.vitalflow.app.databinding.PreconditionsFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.ui.home.HomeFragmentDirections
import com.vitalflow.app.utils.findNavControllerSafely
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PlansFragment() : BaseFragment<PlansFragmentBinding, PlansViewModel>(), ChoosePlansAdapter.ItemClickListener {

    override val viewModel: PlansViewModel by viewModels()
    private val adapter by lazy { ChoosePlansAdapter(this@PlansFragment) }

    var selectedPlan  : PlanResponse ?=null

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): PlansFragmentBinding {
        return PlansFragmentBinding.inflate(inflater, container, false)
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
              //
                  .setPopUpTo(R.id.plansFragment, true)
                .build()
            navController.navigate(
                R.id.action_plansFragment_to_choosePlansFragment,
                null,
                navOptions
            )
        }
        val callback = object : OnBackPressedCallback(true ) {
            override fun handleOnBackPressed() {
                performBackNavigation()
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
        binding.rv.adapter = adapter


        binding.ivBack.setOnClickListener {
            performBackNavigation()
        }

        binding.ivLogout.setOnClickListener {
            viewModel.hitLogout()
        }

        binding.btnProceed.setOnClickListener {
              selectedPlan?.let { item ->
                  viewModel.hitSelectPlan(item)
                  viewModel.updateWellNessCheck()
              }

        }
    }




    private fun observeViewModel() {
        viewModel.navigateToLogin.observe(viewLifecycleOwner) {
            navigateByAction(PlansFragmentDirections.actionPlansFragmentToLoginFragment())
        }
        viewModel.planTypes.observe(viewLifecycleOwner) { response ->
            adapter.submitList(response)
        }

        viewModel.planSaveResponse.observe(viewLifecycleOwner) {
           if (it.id?.isNotEmpty() == true){
               if (it.planType.equals("virtualPt")){
                   navigateByAction(PlansFragmentDirections.actionPlansFragmentToPainAssesmentFragment())
               } else{
                   navigateByAction(PlansFragmentDirections.actionPlansFragmentToPreconditionsFragment())
               }

           }
        }
    }

    override fun onItemClicked(item: PlanResponse) {

        val currentList = viewModel.planTypes.value

        val updatedList = currentList?.map { plan ->
            if (plan.id == item.id) {
                plan.copy(isSelected = true)
            } else {
                plan.copy(isSelected = false)
            }
        }

        viewModel.planSelected.postValue(true)

        adapter.submitList(updatedList) {
            adapter.notifyDataSetChanged()
        }
        selectedPlan  = item

    }

}
