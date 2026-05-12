package com.vitalflow.app.ui.home.intake

import android.app.AlertDialog
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.vitalflow.app.R
import com.vitalflow.app.databinding.HomeFragmentBinding
import com.vitalflow.app.databinding.PreconditionsFragmentBinding
import com.vitalflow.app.databinding.SpendyourdayFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.ui.home.HomeFragmentDirections
import com.vitalflow.app.ui.home.evaluation.evaluationsummary.EvaluatonListFragmentDirections
import com.vitalflow.app.ui.home.omnirom.bodypoints.OmniRomBodyPointsFragmentDirections
import com.vitalflow.app.utils.Constants.OMNIROM
import com.vitalflow.app.utils.Constants.POSTURE_ANALYSIS
import com.vitalflow.app.utils.getThemedColor
import com.vitalflow.app.utils.getThemedDrawable
import dagger.hilt.android.AndroidEntryPoint
import kotlin.text.equals

@AndroidEntryPoint
class SpendYourDayFragment() : BaseFragment<SpendyourdayFragmentBinding, SpendYourDayViewModel>() {

    override val viewModel: SpendYourDayViewModel by viewModels()
    var totalHrs = 0

    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): SpendyourdayFragmentBinding {
        return SpendyourdayFragmentBinding.inflate(inflater, container, false)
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
                .setPopUpTo(R.id.spendYourDayFragment, true)
                .build()
            navController.navigate(
                R.id.action_spendYourDayFragment_to_goalsFragment,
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

        binding.ivBack.setOnClickListener {
            performBackNavigation()
        }
        binding.ivLogout.setOnClickListener {
            viewModel.hitLogout()
        }
        binding.btnBasic.setOnClickListener {
            viewModel._isAdvanceVisible.postValue(false)
            binding.btnBasic.setBackgroundDrawable(
                context?.getThemedDrawable(
                    R.attr.btnDefault,
                    R.drawable.bg_solid_switch_radius_10dp
                )?.mutate()
            )
            binding.btnAdvance.setBackgroundColor(Color.TRANSPARENT)
        }

        binding.btnAdvance.setOnClickListener {
            viewModel._isAdvanceVisible.postValue(true)
            binding.btnBasic.setBackgroundColor(Color.TRANSPARENT)
            binding.btnAdvance.setBackgroundDrawable(
                context?.getThemedDrawable(
                    R.attr.btnDefault,
                    R.drawable.bg_solid_switch_radius_10dp
                )?.mutate()
            )

//                btnBack.setBackgroundColor(resources.getColor(R.color.color_53389e))
//                btnFront.setBackgroundColor(resources.getColor(R.color.color_6941C6))

        }

        binding.btnProceed.setOnClickListener {
            if (totalHrs !in 1..24) {
                viewModel.showMessage(getString(R.string.daily_activity_is_crossing_more_than_24hrs))
                return@setOnClickListener
            }
            viewModel.wholeDayActivityResponse.apply {
                sitting = binding.sittingSeekbar.progress
                standing = binding.standingSeekbar.progress
                sleeping = binding.sleepingSeekbar.progress
                bending = binding.bendingSeekbar.progress
                lifting = binding.liftingSeekbar.progress
                walking = binding.walkingSeekbar.progress
            }


            viewModel.hitWholeDayActivity()
        }

        // Function to update total hours
        fun updateTotalHours() {
            totalHrs = binding.sittingSeekbar.progress +
                    binding.standingSeekbar.progress +
                    binding.sleepingSeekbar.progress +
                    binding.bendingSeekbar.progress +
                    binding.liftingSeekbar.progress +
                    binding.walkingSeekbar.progress
            viewModel.updateTotalHours(totalHrs)
            binding.tvTotalHrs.text = "Total Hours Selected: $totalHrs h"
        }

        // Helper function to setup SeekBar listener
        fun setupSeekBar(
            seekBar: SeekBar,
            displayTextView: androidx.appcompat.widget.AppCompatTextView
        ) {
            seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    displayTextView.text = "${progress}h"
                    updateTotalHours()
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }

        // Initialize all SeekBars
        setupSeekBar(binding.sittingSeekbar, binding.tvSittingSelectedHrs)
        setupSeekBar(binding.standingSeekbar, binding.tvStandingSelectedHrs)
        setupSeekBar(binding.sleepingSeekbar, binding.tvSleepingSelectedHrs)
        setupSeekBar(binding.bendingSeekbar, binding.tvBendingSelectedHrs)
        setupSeekBar(binding.liftingSeekbar, binding.tvLiftingSelectedHrs)
        setupSeekBar(binding.walkingSeekbar, binding.tvWalkingSelectedHrs)

        // Initialize total hours at start
        updateTotalHours()
    }


    private fun observeViewModel() {
        viewModel.navigateToLogin.observe(viewLifecycleOwner) {
            navigateByAction(SpendYourDayFragmentDirections.actionSpendYourDayFragmentToLoginFragment())
        }
        viewModel.wholeDayREsponse.observe(viewLifecycleOwner) { response ->
            if (response?.id?.isNotEmpty() == true) {
                if (viewModel.intakeValues.value?.first.equals("virtualpt", ignoreCase = true)) {
                    viewModel.getUserDetails()

                } else {
                    navigateByAction(SpendYourDayFragmentDirections.actionSpendYourDayFragmentToChoosePlansIntakeFragment())
                }


            }
        }

        viewModel.userDetailsTriggered.observe(viewLifecycleOwner) {
            if (it == true) {
                navigateByAction(SpendYourDayFragmentDirections.actionSpendYourDayFragmentToHomeFragment())
            }
        }

    }

}
