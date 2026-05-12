package com.vitalflow.app.ui.home.evaluation.painassessment

import android.content.Context
import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.vitalflow.app.R
import com.vitalflow.app.data.model.beam.EvaluateRequest
import com.vitalflow.app.databinding.FragmentPainAssessmentBinding
import com.vitalflow.app.databinding.LayoutPainDetailsPopupBinding
import com.vitalflow.app.databinding.LayoutPainPopupBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.utils.BottomSheetUtils
import com.vitalflow.app.utils.findNavControllerSafely
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PainAssessmentFragment :
    BaseFragment<FragmentPainAssessmentBinding, PainAssessmentViewModel>() {

    override val viewModel: PainAssessmentViewModel by viewModels()
    lateinit var adapter: PainDetailsAdapter
    var previouseBodyPointId : Int ?= null
    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentPainAssessmentBinding {
        return FragmentPainAssessmentBinding.inflate(inflater, container, false)
    }

    private fun setupBodyClickListeners() {

    }

    override fun onViewReady() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        setupBodyClickListeners()
    }

    private fun init() {

        fun performBackNavigation() {
            val navController = findNavController()
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.painAssessmentFragment, true)
                .build()

            if (viewModel.intakeValues.value?.third==false ){
                navController.navigate(
                    R.id.action_painAssessmentFragment_to_plansFragment,
                    null,
                    navOptions
                )
            }else {
               findNavControllerSafely()?.popBackStack()
            }

        }
        val callback = object : OnBackPressedCallback(true ) {
            override fun handleOnBackPressed() {
                performBackNavigation()
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
        with(binding){
            btnFront.setOnClickListener {
                viewModel?._isFrontBodyVisible?.postValue(true)
                btnFront.setBackgroundResource(R.drawable.bg_solid_switch)
                btnBackView.setBackgroundColor(Color.TRANSPARENT)
            }

            btnBackView.setOnClickListener {
                viewModel?._isFrontBodyVisible?.postValue(false)
                btnFront.setBackgroundColor(Color.TRANSPARENT)
                btnBackView.setBackgroundResource(R.drawable.bg_solid_switch)

//                btnBack.setBackgroundColor(resources.getColor(R.color.color_53389e))
//                btnFront.setBackgroundColor(resources.getColor(R.color.color_6941C6))

            }

            btnBack.setOnClickListener {
                performBackNavigation()
            }
            btnNext.setOnClickListener {
                navigateByAction(PainAssessmentFragmentDirections.actionPainAssessmentFragmentToHealthSignsFragment(viewModel?.getEvalutionJsonString()))
            }
            ivRightShoulder.setOnClickListener {
               validateBodyPoint(requireContext(),26,"Right Shoulder")


            }
            ivLeftShoulder.setOnClickListener {
               validateBodyPoint(requireContext(),2,"Left Shoulder")
            }
            ivRightElbow.setOnClickListener {
                validateBodyPoint(requireContext(),22,"Right Elbow")
            }
            ivLeftElbow.setOnClickListener {
              validateBodyPoint(requireContext(),4,"Left Elbow")
            }
            ivRightHip.setOnClickListener {
              validateBodyPoint(requireContext(),24,"Right Hip")
            }
            ivLeftHip.setOnClickListener {
                validateBodyPoint(requireContext(),8,"Left Hip")
            }
            ivRightKnee.setOnClickListener {
              validateBodyPoint(requireContext(),25,"Right Knee")
            }

            ivLeftKnee.setOnClickListener {
               validateBodyPoint(requireContext(),10,"Left Knee")
            }
            ivRightAnkle.setOnClickListener {
              validateBodyPoint(requireContext(),20,"Right Ankle")
            }
            ivLeftAnkle.setOnClickListener {
               validateBodyPoint(requireContext(),12,"Left Ankle")
            }

            ivNeck.setOnClickListener {
             validateBodyPoint(requireContext(),13,"Neck")
            }
            ivBack.setOnClickListener {
                validateBodyPoint(requireContext(),14,"Back")
            }
            ivLowBack.setOnClickListener {
              validateBodyPoint(requireContext(),15,"Low Back")
            }
            ivLeftGlute.setOnClickListener {
              validateBodyPoint(requireContext(),16,"Low Glute")
            }
            ivRightGlute.setOnClickListener {
             validateBodyPoint(requireContext(),23,"Right Glute")
            }
            ivLeftcalf.setOnClickListener {
              validateBodyPoint(requireContext(),18,"Low Calf")
            }
            ivRightcalf.setOnClickListener {
              validateBodyPoint(requireContext(),21,"Right Calf")
            }
            ivLeftwrist.setOnClickListener {
              validateBodyPoint(requireContext(),6,"Low Calf")
            }
            ivRightwrist.setOnClickListener { validateBodyPoint(requireContext(),27,"Right Calf")
            }
        }
    }





    private fun showEditDeleteMenu(context: Context, bodyPart: String, bodyPartId: Int?) {
        val dialog = BottomSheetDialog(context)
        val popupBinding = LayoutPainPopupBinding.inflate(LayoutInflater.from(context))

        val menuItems = listOf(
            MenuItem(bodyPart, isHeader = true),
            MenuItem("Edit"),
            MenuItem("Delete"),
            MenuItem("Cancel")
        )

        val adapter = PopupMenuAdapter(menuItems, null) { item, _ ->
            when (item.title) {
                "Edit" -> onEditSelected(item,bodyPartId,bodyPart,context)
                "Delete" -> onDeleteSelected(item,bodyPartId)
                "Cancel" -> Unit
            }
            dialog.dismiss()
        }


        popupBinding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = adapter
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
        }

        dialog.setContentView(popupBinding.root)
        BottomSheetUtils.expand(dialog)
        dialog.show()
    }

    fun validateBodyPoint(context: Context, bodyPartId: Int?, bodyPart: String){
        var foundMatch = false

        viewModel.evaluationResponse.value?.data?.forEach { evaluationSession ->
            evaluationSession.painAssessments?.forEach { painAssessment ->
                if (painAssessment.strapiBodyPointId == bodyPartId) {

                    foundMatch = true
                    return@forEach
                }
            }
        }

        viewModel.evaluateRequest?.painAssessments?.forEach { painAssessment ->
            if (painAssessment.strapiBodyPointId == bodyPartId) {

                foundMatch = true
                return@forEach
            }
        }

        if (!foundMatch) {
            if (previouseBodyPointId!=null) {
                if (previouseBodyPointId !=bodyPartId){
                    Log.d("evaluateReqestData","data ${viewModel.evaluateRequest}")
                    viewModel.evaluateRequest = EvaluateRequest()
//                    viewModel.removeBodyPoint(previouseBodyPointId)
                }
            }
            previouseBodyPointId = bodyPartId
            showPainDetailsPopup(context, bodyPartId, bodyPart)
        }else {
            showEditDeleteMenu(context, bodyPart,bodyPartId)
        }
    }

    fun showPainDetailsPopup(context: Context, bodyPartId: Int?, bodyPart: String, isUpdate: Boolean=false) {
        val dialog = BottomSheetDialog(context)
        val popupBinding = LayoutPainDetailsPopupBinding.inflate(LayoutInflater.from(context))

        val selectedAssessment = viewModel.evaluateRequest
            ?.painAssessments
            ?.firstOrNull { it.strapiBodyPointId == bodyPartId }

        viewModel.evaluateRequest = EvaluateRequest().apply {
            painAssessments = selectedAssessment?.let { mutableListOf(it) } ?: mutableListOf()
        }

        CoroutineScope(Dispatchers.Main).launch {
           viewModel. loadAllPainOptions(bodyPartId)
            val menuItems = mutableListOf(
                PainDetailsItem("Aggravating Factors"),
                PainDetailsItem("Relieving Factors"),
                PainDetailsItem("Causes"),
                PainDetailsItem("Duration"),
                PainDetailsItem("Frequency"),
                PainDetailsItem("Status")
            )

            menuItems.forEach { item ->
                when (item.title) {
                    "Aggravating Factors" -> {
                        item.selectedOptions =
                            viewModel. evaluateRequest?.painAssessments?.firstOrNull()?.strapiAggravatingFactorsIds
                                ?.mapNotNull { id ->
                                    id?.let { nonNullId ->
                                        viewModel. _aggravatingFacResponse.value?.data?.find { it.id == nonNullId }
                                            ?.name?.let { Pair(nonNullId, it) }
                                    }
                                } ?: emptyList()
                    }

                    "Relieving Factors" -> {
                        item.selectedOptions =
                            viewModel.evaluateRequest?.painAssessments?.firstOrNull()?.strapiRelievingFactorsIds
                                ?.mapNotNull { id ->
                                    id?.let { nonNullId ->
                                        viewModel.  _relievingFacResponse.value?.data?.find { it.id == nonNullId }
                                            ?.name?.let { Pair(nonNullId, it) }
                                    }
                                } ?: emptyList()
                    }

                    "Causes" -> {
                        item.selectedOptions =
                            viewModel.evaluateRequest?.painAssessments?.firstOrNull()?.strapiPainCausesIds
                                ?.mapNotNull { id ->
                                    id?.let { nonNullId ->
                                        viewModel.  _painCausesResponse.value?.data?.find { it.id == nonNullId }
                                            ?.name?.let { Pair(nonNullId, it) }
                                    }
                                } ?: emptyList()
                    }

                    "Duration" -> {
                        item.selectedOptions =
                            viewModel. evaluateRequest?.painAssessments?.firstOrNull()?.strapiPainDurationId?.let { id ->
                                viewModel. _painDurationResponse.value?.data?.find { it.id == id }?.name?.let {
                                        listOf(
                                        Pair(id, it)
                                    )
                                }
                            } ?: emptyList()
                    }

                    "Frequency" -> {
                        item.selectedOptions =
                            viewModel. evaluateRequest?.painAssessments?.firstOrNull()?.strapiPainFrequencyId?.let { id ->
                                viewModel. _painFrequenceResponse.value?.data?.find { it.id == id }?.name?.let {
                                      listOf(
                                        Pair(id, it)
                                    )
                                }
                            } ?: emptyList()
                    }

                    "Status" -> {
                        item.selectedOptions =
                            viewModel.evaluateRequest?.painAssessments?.firstOrNull()?.strapiPainStatusId?.let { id ->
                                viewModel._painStatusResponse.value?.data?.find { it.id == id }?.name?.let {
                                    listOf(
                                        Pair(id, it)
                                    )
                                }
                            } ?: emptyList()
                    }
                }
            }

            adapter = PainDetailsAdapter(menuItems, bodyPartId) { item, _ ->
                when (item.title) {
                    "Aggravating Factors" -> {
                        val innerDialog = viewModel.onAggravatingFactorsSelected(context, item.title)
                        innerDialog.setOnDismissListener {
                            val selectedOptions =
                                viewModel.evaluateRequest?.painAssessments?.firstOrNull()?.strapiAggravatingFactorsIds
                                    ?.mapNotNull { id ->
                                        id?.let { nonNullId ->
                                            viewModel._aggravatingFacResponse.value?.data?.find { it.id == nonNullId }
                                               ?.name?.let { Pair(nonNullId, it) }
                                        }
                                    } ?: emptyList()

                            // Ensure a new instance is created to trigger UI refresh
                            Log.d("selectedOptions", "selectedOptions ${selectedOptions}")
                            adapter.updateItem("Aggravating Factors", selectedOptions.toList())
                            adapter.notifyDataSetChanged()
                        }
                    }

                    "Relieving Factors" -> {
                        val innerDialog = viewModel.onRelievingFactorsSelected(context, item.title)
                        innerDialog.setOnDismissListener {
                            val selectedOptions =
                                viewModel. evaluateRequest?.painAssessments?.firstOrNull()?.strapiRelievingFactorsIds
                                    ?.mapNotNull { id ->
                                        id?.let { nonNullId ->
                                            viewModel.  _relievingFacResponse.value?.data?.find { it.id == nonNullId }
                                                ?.name?.let { Pair(nonNullId, it) }
                                        }
                                    } ?: emptyList()

                            // Create a new instance of the list to trigger UI refresh
                            adapter.updateItem("Relieving Factors", selectedOptions.toList())
                            adapter.notifyDataSetChanged()
                        }
                    }

                    "Causes" -> {
                        val innerDialog = viewModel.onCausesOfPainSelected(context, item.title)
                        innerDialog.setOnDismissListener {
                            val selectedOptions =
                                viewModel. evaluateRequest?.painAssessments?.firstOrNull()?.strapiPainCausesIds
                                    ?.mapNotNull { id ->
                                        id?.let { nonNullId ->
                                            viewModel. _painCausesResponse.value?.data?.find { it.id == nonNullId }
                                               ?.name?.let { Pair(nonNullId, it) }
                                        }
                                    } ?: emptyList()

                            // Force UI update by using a new list instance
                            adapter.updateItem("Causes", selectedOptions.toList())
                            adapter.notifyDataSetChanged()
                        }
                    }


                    "Duration" -> {
                        val innerDialog = viewModel.onDurationOfPainSelected(context, item.title)
                        innerDialog.setOnDismissListener {
                            val selectedOptions =
                                viewModel.evaluateRequest?.painAssessments?.firstOrNull()?.strapiPainDurationId?.let { id ->
                                    viewModel._painDurationResponse.value?.data?.find { it.id == id }?.name?.let {
                                        listOf(
                                            Pair(id, it)
                                        )
                                    }
                                } ?: emptyList()
                            adapter.updateItem("Duration", selectedOptions)
                            adapter.notifyDataSetChanged()
                        }
                    }

                    "Frequency" -> {
                        val innerDialog = viewModel.onFrequencyOfPainSelected(context, item.title)
                        innerDialog.setOnDismissListener {
                            val selectedOptions =
                                viewModel. evaluateRequest?.painAssessments?.firstOrNull()?.strapiPainFrequencyId?.let { id ->
                                    viewModel.   _painFrequenceResponse.value?.data?.find { it.id == id }?.name?.let {
                                        listOf(
                                            Pair(id, it)
                                        )
                                    }
                                } ?: emptyList()
                            adapter.updateItem("Frequency", selectedOptions)
                            adapter.notifyDataSetChanged()
                        }
                    }

                    "Status" -> {
                        val innerDialog = viewModel.onPainStatusSelected(context, item.title)
                        innerDialog.setOnDismissListener {
                            val selectedOptions =
                                viewModel.evaluateRequest?.painAssessments?.firstOrNull()?.strapiPainStatusId?.let { id ->
                                    viewModel. _painStatusResponse.value?.data?.find { it.id == id }?.name?.let {
                                        listOf(
                                            Pair(id, it)
                                        )
                                    }
                                } ?: emptyList()
                            adapter.updateItem("Status", selectedOptions)
                            adapter.notifyDataSetChanged()
                        }
                    }
                }
            }
            adapter.notifyDataSetChanged()
            popupBinding.apply {
                tvTitle.text = bodyPart


                recyclerView.layoutManager = LinearLayoutManager(context)
                recyclerView.adapter = adapter
                recyclerView.addItemDecoration(
                    DividerItemDecoration(
                        context,
                        DividerItemDecoration.VERTICAL
                    )
                )

                ivClose.setOnClickListener {
                    var foundMatch = false

                    viewModel.evaluationResponse.value?.data?.forEach { evaluationSession ->
                        evaluationSession.painAssessments?.forEach { painAssessment ->
                            if (painAssessment.strapiBodyPointId == bodyPartId) {

                                Log.d("paindetails","paindetails ${painAssessment.strapiBodyPointId} ${bodyPartId}")
                                foundMatch = true
                                return@forEach
                            }
                        }
                    }

                    if(foundMatch) {
                        Log.d("paindetails","${viewModel.evaluateRequest?.painAssessments}")

                        viewModel.evaluateRequest = EvaluateRequest()

                            viewModel.backupPainAssess?.let { backupList ->
                                viewModel.evaluateRequest?.painAssessments = backupList.toMutableList()
                            }
                        viewModel.backupPainAssess = null
                    }
                    dialog.dismiss()
                }
                if (isUpdate) {
                    val data =
                        viewModel.evaluateRequest?.painAssessments?.find { it.strapiBodyPointId == bodyPartId }
                    data?.let {
                        painSeekBar.progress = it.painLevel ?: 0
                        tvDiscomfort.text = "Discomfort Level: ${it.painLevel ?: 0}"
                        tvDiscStatus.text = "${it.painLevel ?: 0}"
                    }
                }
                else{
                    val painAssessments = viewModel.evaluateRequest?.painAssessments
                    if (!painAssessments.isNullOrEmpty()) {
                        val painLevel = painAssessments[0]?.painLevel
                        painSeekBar.progress = painLevel ?: 0
                    }
                }
                painSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {
                        tvDiscomfort.text = "Discomfort Level: $progress"
                        tvDiscStatus.text = "${progress ?: 0}"
                    }

                    override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                    override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                })

                btnSave.setOnClickListener {
                    if ((viewModel.evaluateRequest?.painAssessments?.size ?: 0) > 0) {
                        if (viewModel.evaluateRequest?.painAssessments?.get(0)?.strapiAggravatingFactorsIds?.isEmpty() == true) {
                            viewModel.showMessage("Select at least one Aggravating factor")
                            return@setOnClickListener
                        }
                        if (viewModel.evaluateRequest?.painAssessments?.get(0)?.strapiRelievingFactorsIds?.isEmpty() == true) {
                            viewModel. showMessage("Select at least one Relieving factor")
                            return@setOnClickListener
                        }
                        if (viewModel.evaluateRequest?.painAssessments?.get(0)?.strapiPainCausesIds?.isEmpty() == true) {
                            viewModel.showMessage("Select at least one Cause of Pain")
                            return@setOnClickListener
                        }
                        if (viewModel.evaluateRequest?.painAssessments?.get(0)?.strapiPainDurationId == null) {
                            viewModel.showMessage("Select pain duration")
                            return@setOnClickListener
                        }
                        if (viewModel.evaluateRequest?.painAssessments?.get(0)?.strapiPainFrequencyId == null) {
                            viewModel.showMessage("Select pain frequency")
                            return@setOnClickListener
                        }
                        if (viewModel.evaluateRequest?.painAssessments?.get(0)?.strapiPainStatusId == null) {
                            viewModel. showMessage("Select pain status")
                            return@setOnClickListener
                        }
                        viewModel. updateEvaluateLogic(painSeekBar.progress, bodyPartId)
                        dialog.dismiss()
                    } else {
                        viewModel. showMessage("Select at least one Aggravating factor, Relieving factor, and Cause")
                    }
                    Log.d("evaluationRequest", "evaluationRequest: $viewModel.evaluateRequest")
                }
            }

            dialog.setContentView(popupBinding.root)
            BottomSheetUtils.expand(dialog)
            dialog.show()
        }
    }
    fun onEditSelected(item: MenuItem, bodyPartId: Int?, bodyPart: String, context: Context) {
        /*  evaluationResponse.value?.data?.forEach {
              it.painAssessments?.find { it.strapiBodyPointId == bodyPartId }
          }*/

        val painAssessmentSelected = viewModel.  evaluationResponse.value?.data
            ?.flatMap { it.painAssessments ?: emptyList() }
            ?.find { it.strapiBodyPointId == bodyPartId }
        viewModel.backupPainAssess = null

       viewModel.backupPainAssess = viewModel.evaluateRequest?.painAssessments

        viewModel.   transformSelectedPainAssessment(painAssessmentSelected)
        showPainDetailsPopup(context,bodyPartId,bodyPart,true)

    }

    fun onDeleteSelected(item: MenuItem, bodyPartId: Int?) {
        viewModel.showProgress()
//       viewModel. evaluationResponse.value?.data?.forEach { evaluationSession ->
//            evaluationSession.painAssessments = evaluationSession.painAssessments
//                ?.filterNot { it.strapiBodyPointId == bodyPartId }
//        }
        viewModel.bodyPartId = bodyPartId.toString()
//        viewModel.transFormResponseToReqeust()
//        viewModel.updateMedicalAndHealthData()
//        viewModel.showMessage("Deleted the selected body point")


       // viewModel.removeBodyPoint(bodyPartId)
        viewModel.removePainAssessmentLocally(bodyPartId)
        viewModel.hideProgress()
  //      viewModel.deleteBodyPointRequest()
    }


}
