package com.vitalflow.app.data.repository

import com.vitalflow.app.data.api.ApiService
import com.vitalflow.app.data.domain_repository.IIntakeProcessRepository
import com.vitalflow.app.data.model.beam.PlanTypeBeam
import com.vitalflow.app.data.model.response.FunctionalGoalsResponse
import com.vitalflow.app.data.model.beam.FunctionalGoalsSaveBeam
import com.vitalflow.app.data.model.beam.WellnessCheckBeam
import com.vitalflow.app.data.model.response.FunctionalGoalsSaveResponse
import com.vitalflow.app.data.model.response.PlanResponse
import com.vitalflow.app.data.model.response.PreConditionsResponse
import com.vitalflow.app.data.model.response.PreExistingAgreeResponse
import com.vitalflow.app.data.model.response.PreExistingConditionsResponse
import com.vitalflow.app.data.model.response.WellnessCheckResponse
import com.vitalflow.app.data.model.response.WholeDayActivityResponse
import com.vitalflow.app.di.ApiService1
import javax.inject.Inject

class IntakeProcessRepository @Inject constructor(
    @ApiService1 private val apiService: ApiService,

    ) : IIntakeProcessRepository {
    override suspend fun getWholeDayActivity(userId: String?): WholeDayActivityResponse? {
        return apiService.getWholeDayActivity(userId);
    }

    override suspend fun patchWholeDayActivity(
        userId: String?,
        wholeDayActivity: WholeDayActivityResponse?
    ): WholeDayActivityResponse? {
        return apiService.patchWholeDayActivity(userId, wholeDayActivity)
    }

    override suspend fun postWholeDayActivity(
        userId: String?,
        wholeDayActivity: WholeDayActivityResponse?
    ): WholeDayActivityResponse? {
        return apiService.postWholeDayActivity(userId, wholeDayActivity)
    }

    override suspend fun wellnessCheck(userId: String?, wellnessCheckBeam: WellnessCheckBeam?) : WellnessCheckResponse {
        return apiService.wellnessCheck(userId, wellnessCheckBeam)
    }

    override suspend fun saveFunctionalGoals(
        userId: String?,
        functionalGoalIds: FunctionalGoalsSaveBeam?
    ) : FunctionalGoalsSaveResponse {
        return apiService.saveFunctionalGoals(userId, functionalGoalIds);
    }

    override suspend fun patchFunctionalGoals(
        userId: String?,
        functionalGoalIds: FunctionalGoalsSaveBeam?
    ) {
        return apiService.patchFunctionalGoals(userId, functionalGoalIds)
    }

    override suspend fun getFunctionalGoalById(functionalGoalId: String?): FunctionalGoalsResponse {
        return apiService.getFunctionalGoalById(functionalGoalId)
    }

    override suspend fun patchPreExistingConditions(userId: String?) : PreConditionsResponse {
        return apiService.patchPreExistingConditions(userId)
    }

    override suspend fun getPlanByPlanType(plan: String?): PlanResponse {
        return apiService.getPlanByPlanType(plan)
    }

    override suspend fun getPlanDetails(
        userId: String?,
    ): PlanResponse {
        return apiService.getPlanDetails(userId)
    }

    override suspend fun savePlan(
        userId: String?,
        planType: PlanTypeBeam?
    ): PlanResponse {
        return apiService.savePlan(userId, planType)
    }

    override suspend fun preExistingConditions(): PreExistingConditionsResponse {
        return apiService.preExistingConditions()
    }

    override suspend fun updatePreExistingConditionsAgree(userId: String?): PreExistingAgreeResponse {
        return apiService.updatePreExistingConditionsAgree(userId)
    }
}

