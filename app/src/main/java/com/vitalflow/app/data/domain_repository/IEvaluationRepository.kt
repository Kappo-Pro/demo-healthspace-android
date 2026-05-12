package com.vitalflow.app.data.domain_repository

import com.vitalflow.app.data.model.beam.EvaluateRequest
import com.vitalflow.app.data.model.response.EvaluationResponse
import com.vitalflow.app.data.model.response.EvaluationSession
import com.vitalflow.app.data.model.response.LetsMoveSummaryListResponse
import com.vitalflow.app.data.model.response.LetsMoveSummaryResponse
import com.vitalflow.app.data.model.response.OmniRomExerciseResponse
import com.vitalflow.app.data.model.response.OmniRomSummaryResponse
import com.vitalflow.app.data.model.response.PainAssessmentsResponse
import com.vitalflow.app.data.model.response.ProgramsResponse

interface IEvaluationRepository {

    suspend fun painAssessments(id : String?): PainAssessmentsResponse

    suspend fun getEvaluation(userId: String?,page: String?,limit:String?): EvaluationResponse
    suspend fun evaluate(evaluateRequest: EvaluateRequest?): EvaluationSession

    suspend fun getOmniRomExercises(userId: String?): OmniRomExerciseResponse
    suspend fun getOmniRomPrograms(programId: String?): OmniRomSummaryResponse
    suspend fun getProgramTemplates(userId: String?): ProgramsResponse
    suspend fun getLetsMoveSummary(userId: String?): LetsMoveSummaryResponse
    suspend fun getProgramSessions(
        programId: String?,
        limit: Int = 10,
        page: Int = 1
    ): LetsMoveSummaryListResponse
}

