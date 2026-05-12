package com.vitalflow.app.ui.home.omnirom.omniromcaptures

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.vitalflow.app.databinding.OmniromcapturesDetailsFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OmniRomCapturesDetailsFragment() : BaseFragment<OmniromcapturesDetailsFragmentBinding, OmniRomCapturesDetailsViewModel>() {

    override val viewModel: OmniRomCapturesDetailsViewModel by viewModels()

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): OmniromcapturesDetailsFragmentBinding {
        return OmniromcapturesDetailsFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }

    private fun init() {

    }

    private fun observeViewModel() {

    }

}
