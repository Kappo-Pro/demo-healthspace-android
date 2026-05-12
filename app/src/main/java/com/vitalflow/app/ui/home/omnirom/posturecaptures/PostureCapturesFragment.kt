package com.vitalflow.app.ui.home.omnirom.posturecaptures

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.vitalflow.app.databinding.OmniromcapturesFragmentBinding
import com.vitalflow.app.databinding.PosturecapturesFragmentBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.ui.home.omnirom.omniromcaptures.OmniRomCapturesViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PostureCapturesFragment() : BaseFragment<PosturecapturesFragmentBinding, PostureCapturesViewModel>() {

    override val viewModel: PostureCapturesViewModel by viewModels()

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): PosturecapturesFragmentBinding {
        return PosturecapturesFragmentBinding.inflate(inflater, container, false)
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
