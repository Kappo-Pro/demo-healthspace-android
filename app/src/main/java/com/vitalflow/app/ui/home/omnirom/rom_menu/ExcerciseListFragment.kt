package com.vitalflow.app.ui.home.omnirom.rom_menu

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.vitalflow.app.MainActivity
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.ProgramResponse
import com.vitalflow.app.databinding.ExerciselistFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.utils.Constants.CUSTOM_ROM
import com.vitalflow.app.utils.Constants.STATNDARD_ROM
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ExcerciseListFragment() : BaseFragment<ExerciselistFragmentBinding, ExerciseListViewModel>(), ExerciseListAdapter.ItemClickListener {

    override val viewModel: ExerciseListViewModel by viewModels()
    private val adapter by lazy { ExerciseListAdapter(this@ExcerciseListFragment) }

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): ExerciselistFragmentBinding {
        return ExerciselistFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }

    private fun init() {

        fun performBackNavigation() {
            viewModel.getCameraNavPrgoramData()

            viewModel.previoudData.observe(viewLifecycleOwner) { previousDataBundle ->
                if (previousDataBundle != null) {

                    val navController = findNavController()
                    val navOptions = NavOptions.Builder()
                        .setPopUpTo(R.id.excerciseListFragment, true)
                        .build()
                    if (previousDataBundle == CUSTOM_ROM) {
                        navController.navigate(
                            R.id.action_excerciseListFragment_to_omniRomIntroFragment,
                            null,
                            navOptions
                        )
                    } else  if (previousDataBundle == STATNDARD_ROM) {
                        navController.navigate(
                            R.id.action_excerciseListFragment_to_omniRomBodyPointsFragment,
                            null,
                            navOptions
                        )
                    } else {
                        navController.navigate(
                            R.id.action_excerciseListFragment_to_datesFragment,
                            null,
                            navOptions
                        )
                    }
                }
            }
        }
        val callback = object : OnBackPressedCallback(true ) {
            override fun handleOnBackPressed() {
                performBackNavigation()
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)



        binding.rv1.adapter = adapter
        //adapter.submitList(viewModel.sortedExercises)
        // Initially hide the empty state
        binding.emptyState.root.visibility = View.GONE

        binding.ivClose.setOnClickListener {

          //navigateByAction(ExcerciseListFragmentDirections.actionExcerciseListFragmentToOmniROMFragment(viewModel.timerSecondsRequired.value.toString()))
//          viewModel.selectedProgram.tryAgain =true
//            viewModel.reset()
           // viewModel.isMovedToOthersharedFrag = true
           (requireActivity() as MainActivity).navigateToBottomNavItem(R.id.omniROMFragment)
          //  findNavController().navigate(R.id.omniROMFragment)


        }
    }
    override fun onActive() {
        super.onActive()
        viewModel.initData()
    }

    private fun observeViewModel() {
        viewModel.exercisesLiveData.observe(viewLifecycleOwner) {
            // Check if the list is empty after the API response
            checkForEmptyState(it)
        }
        viewModel.moveToProgram.observe(viewLifecycleOwner) {
            if (it==true){
                (requireActivity() as MainActivity).navigateToBottomNavItem(R.id.omniROMFragment)
                viewModel.resetMoveToProgram()
            }
        }
    }

    private fun checkForEmptyState(exerciseList: List<ProgramResponse.Exercise>) {
        // Use the existing sortedExercises from your ViewModel
       // val exerciseList = viewModel.exercisesLiveData.value

        if (exerciseList?.isEmpty() == true) {
            // Show empty state
            binding.emptyState.root.visibility = View.VISIBLE
            binding.rv1.visibility = View.GONE
        } else {
            // Show recycler view with data
            binding.emptyState.root.visibility = View.GONE
            binding.rv1.visibility = View.VISIBLE
            adapter.submitList(exerciseList)
            adapter.notifyDataSetChanged()
        }
    }

    override fun onItemClicked(item: ProgramResponse.Exercise) {
        // Handle item click
     //   viewModel.saveSelectedExec(item)
        viewModel.saveSelectedExercise(item)

    }



}
