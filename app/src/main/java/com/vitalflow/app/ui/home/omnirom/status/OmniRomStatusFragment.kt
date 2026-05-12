package com.vitalflow.app.ui.home.omnirom.status

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.vitalflow.app.R
import com.vitalflow.app.databinding.OmniromStatusFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.utils.Constants.OMNIROM
import com.vitalflow.app.utils.Constants.PROGRAM_ID
import com.vitalflow.app.utils.Constants.SESSION_ID
import com.vitalflow.app.utils.findNavControllerSafely
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OmniRomStatusFragment : BaseFragment<OmniromStatusFragmentBinding, OmniRomStatusViewModel>(){

    override val viewModel: OmniRomStatusViewModel by viewModels()
    var timer : String?=null
    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): OmniromStatusFragmentBinding {
        return OmniromStatusFragmentBinding.inflate(inflater, container, false)

    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }

    private fun init() {
         timer = arguments?.getString("timer")
        val patientResultsBeam = arguments?.getString("patientResultsBeam")
        val currentProgram = arguments?.getString("currentProgramBeam")

        viewModel.setData(patientResultsBeam,currentProgram,timer)

        with(binding){
            btnTryAgain.setOnClickListener {
                viewModel.navigateToOmniRomScan()
            }
            btnSubmit.setOnClickListener {
                viewModel.hitSubmitPatientResults()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.navigateToREsults.observe(viewLifecycleOwner){
            if (it==true){
                navigateByAction(OmniRomStatusFragmentDirections.actionOmniRomStatusFragmentToPermissionsFragment(OMNIROM))
            }else if (it==false){
                val (planType, currentPosition, isCompleted) = viewModel.intakeValues.value ?: Triple(null, null, null)
                if (isCompleted!=true) {
                    navigateByAction(OmniRomStatusFragmentDirections.actionOmniRomStatusFragmentToChoosePlansIntakeFragment())
                } else {
                    val bundle = Bundle().apply {
                        putString(SESSION_ID, viewModel.sessionResponseDat.id)
                        putString(PROGRAM_ID, viewModel.currentProgram.programId)
                    }
                    val action = OmniRomStatusFragmentDirections.actionOmniRomStatusFragmentToOmniSummaryFragment()
                    findNavControllerSafely()?.navigate(action.actionId, bundle)
                }
            }
        }

        viewModel.screenshotBitmap.observe(viewLifecycleOwner){
            if (it!=null){
                binding.ivScreenshot.setImageBitmap(it)
            }
        }

        viewModel.uploadProgress.observe(viewLifecycleOwner) { percent ->
            binding.uploadProgressContainer.visibility = View.VISIBLE
            if (percent <= 0) {
                binding.progressUpload.isIndeterminate = true
                binding.tvUploadStatus.text = getString(R.string.str_uploading_)
            } else {
                binding.progressUpload.isIndeterminate = false
                binding.progressUpload.progress = percent
                binding.tvUploadStatus.text = getString(R.string.str_uploading_with_value, percent)
            }
        }
    }
}
