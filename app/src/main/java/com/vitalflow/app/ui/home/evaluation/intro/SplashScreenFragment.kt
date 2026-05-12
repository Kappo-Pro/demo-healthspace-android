package com.vitalflow.app.ui.home.evaluation.intro

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import com.vitalflow.app.R
import com.vitalflow.app.databinding.FragmentSplashScreenBinding
import com.vitalflow.app.databinding.SplashScreenItemBinding
import com.vitalflow.app.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlin.math.abs

@AndroidEntryPoint
class SplashScreenFragment : BaseFragment<FragmentSplashScreenBinding, SplashScreenViewModel>() {

    override val viewModel: SplashScreenViewModel by viewModels()
    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentSplashScreenBinding {
        return FragmentSplashScreenBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        viewModel.isSplashScreenShown.observe(viewLifecycleOwner) { isShown ->
            if (isShown) {
                navigateToHome()
            } else {
                setupViewPager()
                viewModel.markSplashScreenShown()
            }
        }
    }

    private fun setupViewPager() {
        val viewPager: ViewPager2 = binding.viewPager
        val tabLayout = binding.dotsIndicator
        val startJourneyButton = binding.startjourneyButton

        viewPager.apply {
            offscreenPageLimit = 3  // Increase to ensure adjacent pages are loaded
            getChildAt(0).overScrollMode = RecyclerView.OVER_SCROLL_NEVER

            // Set page transformer to show adjacent slides
            setPageTransformer { page, position ->
                // Scale the page down as it moves away from center
                val scaleFactor = 0.85f + (1 - abs(position)) * 0.15f
                page.scaleX = scaleFactor
                page.scaleY = scaleFactor

                // Adjust alpha for side pages
                page.alpha = 0.5f + (1 - abs(position)) * 0.5f

                // Apply a slight vertical offset to create depth effect
                page.translationY = abs(position) * 50
            }
        }

        val adapter = SplashItemAdaptor(viewModel)
        viewPager.adapter = adapter

        TabLayoutMediator(tabLayout, viewPager) { _, _ -> }.attach()

        startJourneyButton.setOnClickListener {
            val currentItem = viewPager.currentItem
            if (currentItem < adapter.itemCount - 1) {
                viewPager.setCurrentItem(currentItem + 1, true)
            } else {
                navigateToHome()
            }
        }
    }

    private fun navigateToHome() {
        findNavController().navigate(R.id.action_splashFragment_to_homeFragment)
    }
}

class SplashItemAdaptor(private val viewModel: SplashScreenViewModel) :
    RecyclerView.Adapter<SplashItemAdaptor.SplashViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SplashViewHolder {
        val binding = SplashScreenItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SplashViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SplashViewHolder, position: Int) {
        holder.bind(
            imageRes = viewModel.splashImages[position],
            textRes = viewModel.splashTexts[position],
            headlineRes = viewModel.splashHeadlines[position], // Added headline binding
            logoRes = viewModel.splashLogos[position],
            isLogoVisible = position != 3, // Example: Hide logo on the last slide
            isHeadlineVisible = position != 3 // Example: Hide headline on the last slide
        )
    }

    override fun getItemCount(): Int = viewModel.splashImages.size

    class SplashViewHolder(private val binding: SplashScreenItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(imageRes: Int, textRes: Int,headlineRes: Int, logoRes: Int, isLogoVisible: Boolean,isHeadlineVisible: Boolean) {
            binding.imageRes = imageRes
            binding.textRes = textRes
            binding.headlineRes = headlineRes
            binding.logoRes = logoRes
            binding.isLogoVisible = isLogoVisible
            binding.isHeadlineVisible = isHeadlineVisible
            binding.executePendingBindings()
        }
    }
}
