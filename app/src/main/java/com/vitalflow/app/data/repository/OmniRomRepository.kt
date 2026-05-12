package com.vitalflow.app.data.repository

import com.vitalflow.app.data.api.ApiService
import com.vitalflow.app.data.domain_repository.IOmniRomRepository
import com.vitalflow.app.data.model.beam.PatientResultsBeam
import com.vitalflow.app.data.model.beam.PostureAnalysisCreateSessionBeam
import com.vitalflow.app.data.model.beam.PostureAnaylsisResultsBeam
import com.vitalflow.app.data.model.beam.RomSectionNameRequest
import com.vitalflow.app.data.model.beam.SessionBeam
import com.vitalflow.app.data.model.beam.SurveyBeam
import com.vitalflow.app.data.model.beam.UpdatePatientResultsBeam
import com.vitalflow.app.data.model.response.AnnotationResponse
import com.vitalflow.app.data.model.response.EndSessionResponse
import com.vitalflow.app.data.model.response.LetsMoveSessionResultsReponse
import com.vitalflow.app.data.model.response.OmniRomEmailTemplateResponse
import com.vitalflow.app.data.model.response.OmniRomExerciseResponse
import com.vitalflow.app.data.model.response.OmniRomSummaryResponse
import com.vitalflow.app.data.model.response.PatientResponse
import com.vitalflow.app.data.model.response.PostureAnalysisCreateSessionResponse
import com.vitalflow.app.data.model.response.PostureAnalyticsResponse
import com.vitalflow.app.data.model.response.ProgramResponse
import com.vitalflow.app.data.model.response.SessionResponse
import com.vitalflow.app.data.model.response.SurveyListResponse
import com.vitalflow.app.data.model.response.SurveyPostResponse
import com.vitalflow.app.data.model.response.SurveyResponse
import com.vitalflow.app.data.model.response.SurveySummaryResponse
import com.vitalflow.app.di.ApiService1
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import javax.inject.Inject

class OmniRomRepository @Inject constructor(
    @ApiService1 private val apiService: ApiService,

    ) : IOmniRomRepository {


    override suspend fun createRomSessions(sessionBeam: SessionBeam?): SessionResponse? {
        return apiService.createRomSessions(sessionBeam)
    }

    override suspend fun omniRomProgramDetails(programId: String?): ProgramResponse? {
        return apiService.omniRomProgramDetails(programId)
    }

    override suspend fun omniPatientResult(patientResultsBeam: RequestBody): PatientResponse? {
        return apiService.omniPatientResult(patientResultsBeam)
    }

    override suspend fun updateOmniPatientResult(patientResultsBeam: RequestBody, resultId : String?): PatientResponse? {
        return apiService.updateOmniPatientResult(patientResultsBeam,resultId)
    }

    override suspend fun omniRomEndSession(sessionId : String?): EndSessionResponse? {
        return apiService.omniRomEndSession(sessionId)
    }

    override suspend fun saveOmniRomSessionName(sessionId : String?,romSectionNameRequest: RomSectionNameRequest?): EndSessionResponse? {
        return apiService.saveOmniRomSessionName(sessionId,romSectionNameRequest)
    }


    override suspend fun getOmniRomExercises(userId: String?, limit: Int, page: Int): OmniRomExerciseResponse {
        return apiService.getOmniRomExercises(userId, limit, page)
    }

    override suspend fun getOmniRomPrograms(
        programId: String?,
        limit: Int,
        page: Int,
        completed : String
    ): OmniRomSummaryResponse {
        return apiService.getOmniRomPrograms(programId, limit, page, completed)
    }

    override suspend fun getRomAnnotations(romResultId : String?): AnnotationResponse? {
        return apiService.getRomAnnotations(romResultId)
    }


    override suspend fun getSurveySummary(userId: String?): SurveySummaryResponse {
        return apiService.getSurveySummary(userId)
    }

    override suspend fun getSurveySession(sessionId: String?): SurveyListResponse {
        return apiService.getSurveySession(sessionId)
    }

    override suspend fun getSurveyResponse(userId: String?): SurveyResponse {
        return apiService.getSurveyResponse(userId)
    }

    override suspend fun createSurveySession(surveyId: String?, surveyBeam: SurveyBeam): SurveyPostResponse {
        return apiService.createSurveySession(surveyId, surveyBeam)
    }

    override suspend fun postureAnalysisCreateSession( postureAnalysisCreateSessionBeam: PostureAnalysisCreateSessionBeam?): PostureAnalysisCreateSessionResponse? {
        return apiService.postureAnalysisCreateSession(postureAnalysisCreateSessionBeam)
    }

    override suspend fun postureAnalysisResult(postureAnaylsisResultsBeam: PostureAnaylsisResultsBeam?): PostureAnalyticsResponse? {
        return apiService.postureAnalysisResult(postureAnaylsisResultsBeam)
    }

    override suspend fun getPdfFromRomSummary(romProgramId: String?): Response<ResponseBody>? {
        return apiService.getPdfFromRomSummary(romProgramId)
    }

    override suspend fun getOmniRomSummaryEmailTemplate(): OmniRomEmailTemplateResponse {
        return apiService.getOmniRomSummaryEmailTemplate()
    }

    override suspend fun sendOmniRomSessionTemplateEmail(
        sessionId: String,
        emails: RequestBody,
        message: RequestBody,
        name: RequestBody,
        assessmentDate: RequestBody,
        mustSendEmail: RequestBody,
        attachment: MultipartBody.Part?
    ): Response<ResponseBody> {
        return apiService.sendOmniRomSessionTemplateEmail(
            sessionId = sessionId,
            emails = emails,
            message = message,
            name = name,
            assessmentDate = assessmentDate,
            mustSendEmail = mustSendEmail,
            attachment = attachment
        )
    }


}


