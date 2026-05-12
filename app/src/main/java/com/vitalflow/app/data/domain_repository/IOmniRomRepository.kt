package com.vitalflow.app.data.domain_repository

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
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body

interface IOmniRomRepository {

    suspend fun createRomSessions(@Body sessionBeam: SessionBeam?): SessionResponse?

     suspend fun omniRomProgramDetails(programId: String?): ProgramResponse?

    suspend fun omniPatientResult(patientResultsBeam: RequestBody): PatientResponse?

     suspend fun updateOmniPatientResult(patientResultsBeam: RequestBody, resultId : String?): PatientResponse?

    suspend fun omniRomEndSession(sessionID: String?): EndSessionResponse?

    suspend fun saveOmniRomSessionName(sessionID: String?,romSectionNameRequest: RomSectionNameRequest?): EndSessionResponse?

    suspend fun getOmniRomExercises(userId: String?, limit: Int = 10, page: Int = 1): OmniRomExerciseResponse
    suspend fun getOmniRomPrograms(
        programId: String?,
        limit: Int = 10,
        page: Int = 1,
        completed : String
    ): OmniRomSummaryResponse

     suspend fun getRomAnnotations(romResultId : String?): AnnotationResponse?
    suspend fun  getSurveySummary(userId: String?): SurveySummaryResponse
    suspend fun  getSurveySession(sessionId: String?): SurveyListResponse

    suspend fun  getSurveyResponse(userId: String?): SurveyResponse

    suspend fun createSurveySession(surveyId: String?, surveyBeam: SurveyBeam): SurveyPostResponse
     suspend fun postureAnalysisCreateSession( postureAnalysisCreateSessionBeam: PostureAnalysisCreateSessionBeam?): PostureAnalysisCreateSessionResponse?

     suspend fun postureAnalysisResult(postureAnaylsisResultsBeam: PostureAnaylsisResultsBeam?): PostureAnalyticsResponse?
    suspend fun getPdfFromRomSummary(romProgramId: String?): Response<ResponseBody>?
    suspend fun getOmniRomSummaryEmailTemplate(): OmniRomEmailTemplateResponse

    suspend fun sendOmniRomSessionTemplateEmail(
        sessionId: String,
        emails: RequestBody,
        message: RequestBody,
        name: RequestBody,
        assessmentDate: RequestBody,
        mustSendEmail: RequestBody,
        attachment: MultipartBody.Part?,
    ): Response<ResponseBody>

}

