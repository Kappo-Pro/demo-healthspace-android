package com.vitalflow.app.ui.home.omnirom.bodypoints

import android.content.res.Configuration
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.OmniROMProgramResponse
import com.vitalflow.app.databinding.OmniromBodypointsFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.utils.Constants.OMNIROM
import com.vitalflow.app.utils.getThemedColor
import com.vitalflow.app.utils.parseTimerString
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OmniRomBodyPointsFragment :
    BaseFragment<OmniromBodypointsFragmentBinding, OmniRomBodyPointsViewModel>(),
    OmniRomBodyPointsAdapter.ItemClickListener {

    override val viewModel: OmniRomBodyPointsViewModel by viewModels()
    private val adapter by lazy { OmniRomBodyPointsAdapter(this@OmniRomBodyPointsFragment) }

    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): OmniromBodypointsFragmentBinding {
        return OmniromBodypointsFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }


    private fun init() {
        with(binding) {
            fun performBackNavigation() {
                val navController = findNavController()
                val navOptions = NavOptions.Builder()
                    .setPopUpTo(R.id.omniRomBodyPointsFragment, true)
                    .build()

                navController.navigate(
                    R.id.action_omniRomBodyPointsFragment_to_omniRomIntroFragment,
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

            rvBodyData.adapter = adapter
            val dividerItemDecoration =
                DividerItemDecoration(requireContext(), LinearLayoutManager.VERTICAL)
            rvBodyData.addItemDecoration(dividerItemDecoration)

            ivBack.setOnClickListener {
                performBackNavigation()
            }
            btnNext.setOnClickListener {
                val selectedItem = viewModel.selectedProgram ?: return@setOnClickListener
                viewModel.showSampleVideos(selectedItem, requireContext())
            }
            setupButtonListeners()
        }
    }

    private fun setupButtonListeners() = with(binding) {

        fun selectButton(selected: View?) {
            val buttons = listOf(btnDefault, btnRegion, btnSpeciality)
            buttons.forEach { btn ->
                btn?.setBackgroundColor(Color.TRANSPARENT)
                btn.setTextColor(context?.getThemedColor(R.attr.textDefault) ?: R.color.white)
            }
            selected?.setBackgroundResource(R.drawable.bg_solid_switch_radius_10dp)
        }

        btnDefault?.setOnClickListener {
            viewModel.loadOmniROMPrograms()
            selectButton(btnDefault)
        }

        btnRegion?.setOnClickListener {
            viewModel.loadOmniROMProgramByScanType(REGION)
            selectButton(btnRegion)
        }

        btnSpeciality?.setOnClickListener {
            viewModel.loadOmniROMProgramByScanType(SPECIALITY)
            selectButton(btnSpeciality)
        }
    }

    private fun observeViewModel() {
        viewModel.bodyPoints.observe(viewLifecycleOwner) { response ->
            adapter.submitList(response)
        }

        viewModel.navigateToOmni.observe(viewLifecycleOwner) { response ->
            if (response) {
                val timerSeconds = parseTimerString(viewModel.selectedTimer.toString())
                viewModel.saveCameraNavDetails()
                navigateByAction(
                    OmniRomBodyPointsFragmentDirections.actionOmniRomBodyPointsFragmentToPermissionsFragment(
                        OMNIROM
                    )
                )
                viewModel._navigateToOmni.postValue(false)
            }

        }
    }

    override fun onItemClicked(item: OmniROMProgramResponse.ScanData) {
//        viewModel.selectedBodyPoint(item)

        viewModel.selectedBodyPosition = item
        viewModel.showRequiredBodyPoints(item.id)
        val currentList = viewModel._bodyPoints.value.orEmpty()


        val updatedList = currentList.map {
            it.copy(isSelected = it.id == item.id)
        }

        viewModel._bodyPoints.postValue(updatedList)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)

        Toast.makeText(requireContext(), "Configuration changed", Toast.LENGTH_SHORT)
            .show()
    }

    data class Bias(val x: Float, val y: Float)

}
