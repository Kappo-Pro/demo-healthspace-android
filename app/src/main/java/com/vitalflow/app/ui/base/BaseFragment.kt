package com.vitalflow.app.ui.base

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import androidx.navigation.NavDirections
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.navOptions
import com.vitalflow.app.utils.CustomProgressDialog
import com.vitalflow.app.utils.findNavControllerSafely

abstract class BaseFragment<BINDING : ViewDataBinding, VM : BaseViewModel> : Fragment() {
    val TAG: String = javaClass.simpleName

     var _binding: BINDING? = null
    protected val binding get() = _binding!!
    private val progressDialog by lazy { CustomProgressDialog(requireContext()) }

    abstract val viewModel: VM

    abstract fun onViewReady()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = getFragmentBinding(inflater, container)
        // Enable data binding lifecycle owner
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeToastMessages()
        setupDataBinding()
        onViewReady()
    }

    abstract fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): BINDING

    // New method to handle data binding setup
    protected open fun setupDataBinding() {
        try {
            // Get the field name of the ViewModel in the binding class
            val viewModelField = binding.javaClass.getDeclaredField("viewModel")
            viewModelField.isAccessible = true
            // Set the ViewModel instance to the binding
            viewModelField.set(binding, viewModel)
        } catch (e: Exception) {
            Log.e(TAG, "Error setting up data binding: ${e.message}")
        }
    }

    override fun onResume() {
        super.onResume()
        onActive()
    }
    open fun onActive() {

    }
    override fun onDestroyView() {
        super.onDestroyView()
        hideProgress()
        _binding = null
    }

    private fun observeToastMessages() {
        viewModel.toastMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.showMessage(null)
            }
        }

        viewModel.progress.observe(viewLifecycleOwner) {
            if (it) {
                Log.d(TAG, "showProgress: is progressDialog showing? ${progressDialog.isShowing}")
                showProgress()
            } else {
                Log.d(TAG, "hideProgress: is progressDialog showing? ${progressDialog.isShowing}")
                hideProgress()
              //  viewModel.showMessage(null) // Reset the message
            }
        }
    }

    protected fun navigateByAction(action: NavDirections, builder: (NavOptionsBuilder.() -> Unit)? = null) {
        try {
            if (builder != null) {
//                val options = NavOptions.Builder().apply(builder).build()
//                findNavControllerSafely()?.navigate(action, options)
                val options = navOptions(builder)
                findNavControllerSafely()?.navigate(action, options)
            } else {
                findNavControllerSafely()?.navigate(action)
            }
        } catch (e: Exception) {
            Log.e(TAG, "exception at navigation ${e.message}")
        } catch (e: InterruptedException) {
            e.printStackTrace()
        }
    }

    fun showProgress() {
        requireActivity().currentFocus?.clearFocus()
        if (!progressDialog.isShowing) {
            progressDialog.show()
        }
    }

    fun hideProgress() {
        requireActivity().currentFocus?.clearFocus()
        if (progressDialog.isShowing) {
            progressDialog.dismiss()
        }
    }

}


