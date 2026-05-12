package com.vitalflow.app.ui.auth.register

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.widget.doAfterTextChanged
import androidx.databinding.Observable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.google.gson.Gson
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.model.beam.RegisterationBeam
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.databinding.RegisterFragmentBinding
import com.vitalflow.app.utils.SpinnerListener
import com.vitalflow.app.utils.findNavControllerSafely
import com.vitalflow.app.utils.showMenu
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@AndroidEntryPoint
class RegisterFragment() : BaseFragment<RegisterFragmentBinding, RegisterViewModel>() {

    override val viewModel: RegisterViewModel by viewModels()

    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): RegisterFragmentBinding {
        return RegisterFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()

        val args: RegisterFragmentArgs by navArgs()
        val registerBeam = Gson().fromJson(args.registerBeam, RegisterationBeam::class.java)

        viewModel.updateValues(registerBeam)
    }

    private fun init() {
        with(binding) {

            viewModel.weight.observe(viewLifecycleOwner) { value ->
                if (etWeight.text.toString() != value) {
                    etWeight.setText(value)
                    etWeight.setSelection(etWeight.text?.length?:0)
                }
            }

            viewModel.currentMetricHeight.addOnPropertyChangedCallback(
                object : Observable.OnPropertyChangedCallback() {
                    override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                        val value = viewModel.currentMetricHeight.get() ?: ""
                        if (etHeightCm.text.toString() != value) {
                            etHeightCm.setText(value)
                            etHeightCm.setSelection(etHeightCm.text?.length?:0)
                        }
                    }
                }
            )

            viewModel.currentImperialHeightFeet.addOnPropertyChangedCallback(
                object : Observable.OnPropertyChangedCallback() {
                    override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                        val value = viewModel.currentImperialHeightFeet.get() ?: ""
                        if (etHeightFeet.text.toString() != value) {
                            etHeightFeet.setText(value)
                            etHeightFeet.setSelection(etHeightFeet.text?.length?:0)
                        }
                    }
                }
            )

            viewModel.currentImperialHeightInches.addOnPropertyChangedCallback(
                object : Observable.OnPropertyChangedCallback() {
                    override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                        val value = viewModel.currentImperialHeightInches.get() ?: ""
                        if (etHeightInches.text.toString() != value) {
                            etHeightInches.setText(value)
                            etHeightInches.setSelection(etHeightInches.text?.length?:0)
                        }
                    }
                }
            )

            etWeight.doAfterTextChanged {
                viewModel.weight.value = it?.toString() ?: ""
            }

            etHeightCm.doAfterTextChanged {
                viewModel.currentMetricHeight.set(it?.toString() ?: "")
            }

            etHeightFeet.doAfterTextChanged {
                viewModel.currentImperialHeightFeet.set(it?.toString() ?: "")
            }

            etHeightInches.doAfterTextChanged {
                viewModel.currentImperialHeightInches.set(it?.toString() ?: "")
            }

            ivBack.setOnClickListener {
                navigateByAction(RegisterFragmentDirections.actionRegisterFragmentToCreateaccountfragment())
            }

            ivLogout?.setOnClickListener {
                viewModel.hitLogout()
            }

            btnDone.setOnClickListener {
                if (viewModel.isRegistered.value == true) viewModel.validateUpdate()
                else viewModel.validate()
            }

            tvDob.setOnClickListener {
                viewModel.selectDate(requireActivity())

            }

            tvGender.setOnClickListener {

                val genderList = arrayListOf("Male", "Female")

                showMenu(
                    requireContext(),
                    genderList,
                    tvGender,
                    object : SpinnerListener {
                        override fun onSelect(text: String) {
                            tvGender.text = text
                            viewModel.setGender(text)
                            viewModel.registerationBeamOBj.data?.gender = text
                            viewModel.updateBeamOBj.gender = text
                            viewModel.visiblePreg.postValue(text == "Female")
                        }
                    })
            }

            ivAgree?.setOnClickListener {
                viewModel.isTermsAgrees.value = viewModel.isTermsAgrees.value != true
                viewModel.updateBeamOBj.consentPolicyRead = viewModel.isTermsAgrees.value
            }

            tvConditions?.setOnClickListener {
                viewModel.showTermsDialog(requireContext())
            }

            tvWeightDropdown.setOnClickListener {
                val unitList = arrayListOf("Kg", "Lb")

                showMenu(
                    requireContext(),
                    unitList,
                    tvWeightDropdown,
                    object : SpinnerListener {
                        override fun onSelect(text: String) {
                            tvWeightDropdown.text = text
                            val newSystem = if (text == "Lb") "imperial" else "metric"
                            switchMeasurementSystem(newSystem)
                        }
                    }
                )
            }

            tvHeightDropdown.setOnClickListener {

                val unitList = arrayListOf("Cm", "Ft")

                showMenu(
                    requireContext(),
                    unitList,
                    tvHeightDropdown,
                    object : SpinnerListener {
                        override fun onSelect(text: String) {
                            tvHeightDropdown.text = text
                            val newSystem = if (text == "Ft") "imperial" else "metric"
                            switchMeasurementSystem(newSystem)
                        }
                    }
                )
            }

            tvHeightInchesDropdown.setOnClickListener {

                val unitList = arrayListOf("Cm", "Ft")

                showMenu(
                    requireContext(),
                    unitList,
                    tvHeightInchesDropdown,
                    object : SpinnerListener {
                        override fun onSelect(text: String) {
                            tvHeightInchesDropdown.text = text
                            val newSystem = if (text == "Ft") "imperial" else "metric"
                            switchMeasurementSystem(newSystem)
                        }
                    }
                )
            }

        }
    }

    private fun observeViewModel() {
        viewModel.navigateToLogin.observe(viewLifecycleOwner) {
            navigateByAction(RegisterFragmentDirections.actionRegisterFragmentToLoginFragment())
        }
        viewModel.registerResponse.observe(viewLifecycleOwner) {
            // navigateByAction(RegisterFragmentDirections.actionRegisterFragmentToSplashFragment())
            if (it != null) {
                navigateByAction(RegisterFragmentDirections.actionRegisterFragmentToChoosePlansFragment())
                viewModel._registerResponse.postValue(null)
            }
        }
    }

//    fun chooseHeightType(tvDropDown: AppCompatTextView) {
//        val weightTypeList = arrayListOf("Cm", "In")
//
//        showMenu(
//            requireContext(),
//            weightTypeList,
//            tvDropDown,
//            object : SpinnerListener {
//                override fun onSelect(text: String) {
//                    tvDropDown.text = text
//                    viewModel.measurementSystem.set(if (text == "In" || text == "Lb") "imperial" else "metric")
//                }
//            })
//    }

    private fun switchMeasurementSystem(newSystem: String) {

        val previousSystem = viewModel.measurementSystem.get()
        if (previousSystem == newSystem) return

        val currentWeight = viewModel.weight.value?.toDoubleOrNull()
        if (currentWeight != null) {
            val convertedWeight = if (newSystem == "imperial") {
                currentWeight / 0.453592
            } else {
                currentWeight * 0.453592
            }
            viewModel.weight.value = convertedWeight.roundToInt().toString()
        }

        if (newSystem == "imperial") {
            val cm = viewModel.currentMetricHeight.get()?.toDoubleOrNull()
            if (cm != null && cm > 0) {
                val totalInches = cm / 2.54
                val feet = totalInches.toInt() / 12
                val inches = (totalInches - (feet * 12)).toInt()

                viewModel.currentImperialHeightFeet.set(feet.toString())
                viewModel.currentImperialHeightInches.set(inches.toString())
            }

        } else {
            val feet = viewModel.currentImperialHeightFeet.get()?.toDoubleOrNull()
            val inches = viewModel.currentImperialHeightInches.get()?.toDoubleOrNull()

            if (feet != null && inches != null) {
                val totalInches = (feet * 12) + inches
                val cm = totalInches * 2.54

                viewModel.currentMetricHeight.set(cm.roundToInt().toString())
            }
        }

        viewModel.measurementSystem.set(newSystem)
    }
}
