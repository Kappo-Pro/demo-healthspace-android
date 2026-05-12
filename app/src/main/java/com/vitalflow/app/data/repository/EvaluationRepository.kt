package com.vitalflow.app.data.repository

import com.vitalflow.app.data.api.ApiService
import com.vitalflow.app.data.domain_repository.IEvaluationRepository
import com.vitalflow.app.data.model.beam.EvaluateRequest
import com.vitalflow.app.data.model.response.EvaluationResponse
import com.vitalflow.app.data.model.response.EvaluationSession
import com.vitalflow.app.data.model.response.LetsMoveSummaryListResponse
import com.vitalflow.app.data.model.response.LetsMoveSummaryResponse
import com.vitalflow.app.data.model.response.OmniRomExerciseResponse
import com.vitalflow.app.data.model.response.OmniRomSummaryResponse
import com.vitalflow.app.data.model.response.PainAssessmentsResponse
import com.vitalflow.app.data.model.response.ProgramsResponse
import com.vitalflow.app.di.ApiService1
import javax.inject.Inject

class EvaluationRepository @Inject constructor(
    @ApiService1 private val apiService: ApiService,

    ) : IEvaluationRepository {


    override suspend fun painAssessments(id: String?): PainAssessmentsResponse {
        return apiService.painAssessments(id)
    }


    override suspend fun getEvaluation(userId: String?,page: String?,limit:String?): EvaluationResponse {
        return apiService.getEvaluation(userId,page,limit)
    }

    override suspend fun evaluate(evaluateRequest: EvaluateRequest?): EvaluationSession {
        return apiService.evaluate(evaluateRequest)
    }

    override suspend fun getOmniRomExercises(userId: String?): OmniRomExerciseResponse {
        return apiService.getOmniRomExercises(userId)
    }
    override suspend fun getOmniRomPrograms(programId: String?): OmniRomSummaryResponse {
        return apiService.getOmniRomPrograms(programId)
    }
    override suspend fun getProgramTemplates(userId: String?): ProgramsResponse {
        return apiService.getProgramTemplates(userId)
    }

    override suspend fun getLetsMoveSummary(userId: String?): LetsMoveSummaryResponse {
        return apiService.getLetsMoveSummary(userId)
    }
    override suspend fun getProgramSessions(
        programId: String?,
        limit: Int,
        page: Int
    ): LetsMoveSummaryListResponse {
        return apiService.getProgramSessions(programId, limit, page)
    }

}


