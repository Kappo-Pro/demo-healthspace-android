package com.vitalflow.app.ui.home.theme

import android.content.Context.MODE_PRIVATE
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import com.vitalflow.app.R
import com.vitalflow.app.databinding.FragmentThemeBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.utils.findNavControllerSafely
import com.vitalflow.app.utils.setStatusBarColor
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ThemeFragment() : BaseFragment<FragmentThemeBinding, ThemeViewModel>() {

    override val viewModel: ThemeViewModel by viewModels()

    override fun onViewReady() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
    }

    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentThemeBinding {
        return FragmentThemeBinding.inflate(inflater, container, false)
    }

    private fun init() {
        fun performBackNavigation() {
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.themeFragment, true)
                .build()
            findNavControllerSafely()?.navigate(
                R.id.action_ThemeFragment_to_menuFragment,
                null,
                navOptions
            )
        }

        binding.cardDefault.setOnClickListener {
            setAppTheme(R.style.Theme_VitalFlow_Default, R.color.color_13071B, false)
            performBackNavigation()
        }

        binding.cardDark.setOnClickListener {
            setAppTheme(R.style.Theme_VitalFlow_Dark, R.color.black, false)
            performBackNavigation()
        }

        binding.cardVibrant.setOnClickListener {
            setAppTheme(R.style.Theme_VitalFlow_Vibrant, R.color.white, true)
            performBackNavigation()
        }
    }

    private fun setAppTheme(themeResId: Int, color: Int, isLightTheme: Boolean) {
        requireActivity().setTheme(themeResId)

        val prefs = requireContext().getSharedPreferences("app_prefs", MODE_PRIVATE)
        prefs.edit { putInt("selected_theme", themeResId) }
        prefs.edit { putInt("selected_theme_status_bar", color) }
        prefs.edit { putBoolean("is_light_theme", isLightTheme) }

        setStatusBarColor(
            requireActivity().window,
            requireContext(), color, isLightTheme
        )
        requireActivity().recreate()
    }
}

