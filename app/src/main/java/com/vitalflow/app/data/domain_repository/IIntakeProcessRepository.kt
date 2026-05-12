package com.vitalflow.app.data.domain_repository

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

interface IIntakeProcessRepository {
    suspend fun getWholeDayActivity(userId: String?): WholeDayActivityResponse?

    suspend fun patchWholeDayActivity(
        userId: String?,
        wholeDayActivity: WholeDayActivityResponse?,
    ): WholeDayActivityResponse?

    suspend fun postWholeDayActivity(
        userId: String?,
        wholeDayActivity: WholeDayActivityResponse?,
    ): WholeDayActivityResponse?

    suspend fun wellnessCheck(userId: String?, wellnessCheckBeam: WellnessCheckBeam?) : WellnessCheckResponse

    suspend fun saveFunctionalGoals(
        userId: String?,
        functionalGoalIds: FunctionalGoalsSaveBeam?
    ) : FunctionalGoalsSaveResponse

    suspend fun patchFunctionalGoals(
        userId: String?,
        functionalGoalIds: FunctionalGoalsSaveBeam?,
    )

    suspend fun getFunctionalGoalById(
        functionalGoalId: String?,
    ): FunctionalGoalsResponse

    suspend fun patchPreExistingConditions(
        userId: String?
    ) : PreConditionsResponse

    suspend fun getPlanByPlanType(
        plan: String?,
    ): PlanResponse

    suspend fun getPlanDetails(
        userId: String?,
    ): PlanResponse

    suspend fun savePlan(
        userId: String?,
        planType: PlanTypeBeam?,
    ): PlanResponse

    suspend fun preExistingConditions(): PreExistingConditionsResponse

    suspend fun updatePreExistingConditionsAgree(
        userId: String?,
    ): PreExistingAgreeResponse
}
