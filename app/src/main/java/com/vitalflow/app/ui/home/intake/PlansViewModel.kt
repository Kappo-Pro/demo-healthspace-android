package com.vitalflow.app.ui.home.intake

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.vitalflow.app.MyApplication
import com.vitalflow.app.data.api.ApiResponse
import com.vitalflow.app.data.api.makeApiCall
import com.vitalflow.app.data.domain_repository.IAuthRepository
import com.vitalflow.app.data.model.response.PlanResponse
import com.vitalflow.app.data.model.beam.PlanTypeBeam
import com.vitalflow.app.data.model.beam.WellnessCheckBeam
import com.vitalflow.app.data.model.response.SelectedUserDetails
import com.vitalflow.app.data.repository.IntakeProcessRepository
import com.vitalflow.app.ui.base.BaseViewModel
import com.vitalflow.app.utils.Constants.PRE_EXISTING
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class PlansViewModel  @Inject constructor(
    private val application: Application,
    private val repository: IntakeProcessRepository,
    private val authRepository: IAuthRepository
) : BaseViewModel() {

    private val _planTypes = MutableLiveData<List<PlanResponse>>()
    val planTypes: LiveData<List<PlanResponse>> = _planTypes

    private val _planSaveResponse = MutableLiveData<PlanResponse>()
    val planSaveResponse: LiveData<PlanResponse> = _planSaveResponse

    val userPreferencesManager = (application as MyApplication).userPreferencesManager
    var userResponse = SelectedUserDetails()

    private val _navigateToLogin = MutableLiveData<Boolean>()
    val navigateToLogin: LiveData<Boolean> = _navigateToLogin

    var planSelected = MutableLiveData<Boolean>(false)

    init {

            viewModelScope.launch {
                userPreferencesManager.selectedUserDetailsFlow
                    .distinctUntilChanged()
                    .collectLatest { userDetailsString ->
                        if (!userDetailsString.isNullOrEmpty()) {
                            val userDetails = try {
                                Gson().fromJson(userDetailsString, SelectedUserDetails::class.java)
                            } catch (e: Exception) {
                                null
                            }
                            if (userDetails?.id != null) {
                                userResponse = userDetails

                                getPlans()
                            }
                        }
                    }
            }

    }

    fun getPlans() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {

            val response = makeApiCall { repository.getPlanDetails(userResponse.id) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        loadTemplates(response.data.planType)
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }


    private fun loadTemplates(planType: String?) {
        showProgress()

        viewModelScope.launch(Dispatchers.IO) {

            val results = mutableListOf<PlanResponse>()

            val keys = when (PlanType.from(planType)) {
                PlanType.EARLY_INTERVENTION ->
                    listOf(PlanType.SCREENING, PlanType.EARLY_INTERVENTION)

                PlanType.SCREENING ->
                    listOf(PlanType.SCREENING)

                PlanType.VIRTUAL_PT ->
                    listOf(
                        PlanType.SCREENING,
                        PlanType.EARLY_INTERVENTION,
                        PlanType.VIRTUAL_PT
                    )

                null -> emptyList()
            }

            keys.forEach { key ->
                val response = makeApiCall {
                    repository.getPlanByPlanType(key.key)
                }

                when (response) {
                    is ApiResponse.Success -> {
                        if (response.data != null) {
                            results.add(response.data)
                        } else {
                            getOfflinePlan(key.key)?.let { results.add(it) }
                        }
                    }

                    is ApiResponse.Error -> {
                        // API failed → fallback
                        getOfflinePlan(key.key)?.let { results.add(it) }
                    }
                }
            }

            withContext(Dispatchers.Main) {
                hideProgress()

                if (results.isNotEmpty()) {
                    _planTypes.value = results
                } else {
                    hideProgressAndShowMsg("No plans available")
                }
            }
        }
    }






    fun hitSelectPlan(item: PlanResponse) {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val planTypeBeam = PlanTypeBeam(item.planType)
            val response = makeApiCall { repository.savePlan(userResponse.id,planTypeBeam) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        item.planType?.let { saveIntakeValues(it,PRE_EXISTING,false,response.data) }

                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    fun updateWellNessCheck() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch {
            val wellnessCheckBeam = WellnessCheckBeam(true)
            val response = makeApiCall { repository.wellnessCheck(userResponse.id, wellnessCheckBeam) }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()

                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }
            }
        }
    }

    fun saveIntakeValues(
        planType: String,
        currentPosition: String,
        isCompleted: Boolean,
        data: PlanResponse
    ) {
        viewModelScope.launch {
            userPreferencesManager.saveThreeValues(planType, currentPosition, isCompleted)
            _planSaveResponse.postValue(data)
        }
    }


    fun hitLogout() {
        showProgress()
        CoroutineScope(Dispatchers.IO).launch{
            val response = makeApiCall { authRepository.logout() }
            withContext(Dispatchers.Main) {
                when (response) {
                    is ApiResponse.Success -> {
                        hideProgress()
                        userPreferencesManager.clearLoginAndUserDetails()
                        _navigateToLogin.postValue(true)
                    }
                    is ApiResponse.Error -> {
                        hideProgressAndShowMsg(response.message)
                    }
                }

            }
        }

    }

    private val offlinePlans = mapOf(

        PlanType.SCREENING.key to PlanResponse(
            id = "028328b3-d651-5888-b03d-8882ab317737",
            clientId = "8037af99-6d6b-5e20-8a4c-b885ea4b3c49",
            planType = "screening",
            title = "Get Your Movement Credit Score updated",
            description = "<p>Movement and posture screening to assess your flexibility.</p>" +
                    "<p>Tailored report with personal insights.</p>" +
                    "<p>Recommendations to improve your score.</p>",
            thumbnail = null,
            createdAt = "2025-06-04T22:22:33.515Z",
            updatedAt = "2025-10-23T13:37:42.311Z"
        ),

        PlanType.EARLY_INTERVENTION.key to PlanResponse(
            id = "cd612183-dc30-5819-bef0-ac04d57d9c2b",
            clientId = "8037af99-6d6b-5e20-8a4c-b885ea4b3c49",
            planType = "earlyIntervention",
            title = "Commit to Prevention and Early Intervention",
            description = "<p>All movement credit score features.</p>" +
                    "<p>Tailored Let’s Move programming to improve flexibility + strength + endurance.</p>" +
                    "<p>Personalized recommendations and training guides.</p>",
            thumbnail = null,
            createdAt = "2025-06-04T22:22:35.434Z",
            updatedAt = "2025-10-23T13:37:44.532Z"
        ),

        PlanType.VIRTUAL_PT.key to PlanResponse(
            id = "276bad2d-d479-5b20-a538-a91249c9fcfc",
            clientId = "8037af99-6d6b-5e20-8a4c-b885ea4b3c49",
            planType = "virtualPt",
            title = "Recover and Rejuvenate with Virtual Support",
            description = "<p>Virtual evaluation.</p>" +
                    "<p>Assignment of personalized care plan for recovery.</p>" +
                    "<p>Asynchronous guided Let’s Move rehab sessions.</p>" +
                    "<p>Virtual monitoring with 1:1 support.</p>" +
                    "<p>Movement and posture screening.</p>",
            thumbnail = null,
            createdAt = "2025-06-04T22:22:37.564Z",
            updatedAt = "2025-10-23T13:37:47.431Z"
        )
    )

    private fun getOfflinePlan(planType: String): PlanResponse? {
        return offlinePlans[planType]
    }

}

enum class PlanType(val key: String) {
    SCREENING("screening"),
    EARLY_INTERVENTION("earlyIntervention"),
    VIRTUAL_PT("virtualPt");

    companion object {
        fun from(planType: String?): PlanType? {
            return values().find { it.key.equals(planType, ignoreCase = true) }
        }
    }
}

