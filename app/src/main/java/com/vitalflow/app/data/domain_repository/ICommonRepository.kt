package com.vitalflow.app.data.domain_repository

import com.vitalflow.app.data.model.beam.ResetPasswordBeam
import com.vitalflow.app.data.model.response.UserAdminResponse
import com.vitalflow.app.data.model.beam.SurveyBeam
import com.vitalflow.app.data.model.beam.UserProfileUpdateBeam
import com.vitalflow.app.data.model.response.ActivityStreamImageResponse
import com.vitalflow.app.data.model.response.ActivityStreamResponse
import com.vitalflow.app.data.model.response.ConsentPolicyResponse
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.data.model.response.EvaluationSession
import com.vitalflow.app.data.model.response.LetsMoveSummaryListResponse
import com.vitalflow.app.data.model.response.PostureSummaryResponse
import com.vitalflow.app.data.model.response.SurveyListResponse
import com.vitalflow.app.data.model.response.SurveyPostResponse
import com.vitalflow.app.data.model.response.SurveyResponse
import com.vitalflow.app.data.model.response.SurveySummaryResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import com.vitalflow.app.data.model.response.DeleteAccountResponse
import com.vitalflow.app.data.model.response.PostureReportResponse
import com.vitalflow.app.data.model.response.ResetPasswordResponse
import com.vitalflow.app.data.model.response.UserProfileUpdateResponse
import okhttp3.ResponseBody
import retrofit2.Response

interface ICommonRepository {
    suspend fun postActivityStream(
        userId: RequestBody?,
        message: RequestBody?,
        images: MultipartBody.Part?,
        videos: MultipartBody.Part?
    ): ActivityStreamImageResponse

    suspend fun activityStreamHistory(
        userId: String?,
        startDate: String?,
        endDate: String?,
    ): ActivityStreamResponse

    suspend fun getLetsMoveSelectedProgramSession(sessionId: String?): LetsMoveSummaryListResponse.ResponseDataItem?

    suspend fun getEvaluationSession(sessionId: String?): EvaluationSession?

    suspend fun getSurveyResult(surveyResultId: String?): SurveyListResponse.DaumList?
    suspend fun getSurveySummary(userId: String?): SurveySummaryResponse
    suspend fun getSurveySession(sessionId: String?): SurveyListResponse

    suspend fun getSurveyResponse(userId: String?): SurveyResponse

    suspend fun createSurveySession(surveyId: String?, surveyBeam: SurveyBeam): SurveyPostResponse

    suspend fun getPostureSessions(
        userId: String?,
        limit: Int = 10,
        page: Int = 1
    ): PostureSummaryResponse

    suspend fun getPostureSessionReport(sessionId: String?): PostureReportResponse
    suspend fun getPostureMobilityReport(sessionId: String?): Response<ResponseBody>
    suspend fun getOmniRomSelectedSession(sessionId: String?): DaumSum
    suspend fun deleteAccount(userId: String?): DeleteAccountResponse?
    suspend fun getUserAdminList(
        name: String? = null
    ): List<UserAdminResponse>

    suspend fun resetPassword(
        userId: String?,
        resetPasswordBeam: ResetPasswordBeam?
    ): ResetPasswordResponse

    suspend fun updateUserDetails(
        userId: String?,
        userProfileUpdateBeam: UserProfileUpdateBeam?
    ): UserProfileUpdateResponse

    suspend fun consentPolicy(): ConsentPolicyResponse?
}
