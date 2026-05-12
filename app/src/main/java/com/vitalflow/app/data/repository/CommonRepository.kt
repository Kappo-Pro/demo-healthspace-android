package com.vitalflow.app.data.repository

import com.vitalflow.app.data.api.ApiService
import com.vitalflow.app.data.domain_repository.ICommonRepository
import com.vitalflow.app.data.model.beam.ResetPasswordBeam
import com.vitalflow.app.data.model.beam.SurveyBeam
import com.vitalflow.app.data.model.beam.UserProfileUpdateBeam
import com.vitalflow.app.data.model.response.ActivityStreamImageResponse
import com.vitalflow.app.data.model.response.ActivityStreamResponse
import com.vitalflow.app.data.model.response.ConsentPolicyResponse
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.data.model.response.DeleteAccountResponse
import com.vitalflow.app.data.model.response.EvaluationSession
import com.vitalflow.app.data.model.response.LetsMoveSummaryListResponse
import com.vitalflow.app.data.model.response.PostureReportResponse
import com.vitalflow.app.data.model.response.PostureSummaryResponse
import com.vitalflow.app.data.model.response.ResetPasswordResponse
import com.vitalflow.app.data.model.response.SurveyListResponse
import com.vitalflow.app.data.model.response.SurveyPostResponse
import com.vitalflow.app.data.model.response.SurveyResponse
import com.vitalflow.app.data.model.response.SurveySummaryResponse
import com.vitalflow.app.data.model.response.UserAdminResponse
import com.vitalflow.app.data.model.response.UserProfileUpdateResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import javax.inject.Inject

class CommonRepository @Inject constructor(
    @com.vitalflow.app.di.ApiService1 private val apiService: ApiService
) : ICommonRepository {



    override suspend fun postActivityStream(
        userId: RequestBody?,
        message: RequestBody?,
     images: MultipartBody.Part?,
        videos: MultipartBody.Part?,
    ): ActivityStreamImageResponse {
        return apiService.postActivityStream(userId,message,images,videos)
    }

    override suspend fun activityStreamHistory(
        userId: String?,
        startDate: String?,
        endDate: String?,
    ): ActivityStreamResponse {
        return apiService.activityStreamHistory(userId,startDate,endDate)
    }

    override suspend fun getLetsMoveSelectedProgramSession(sessionId: String?): LetsMoveSummaryListResponse.ResponseDataItem? {
        return apiService.getLetsMoveSelectedProgramSession(sessionId)
    }

    override suspend fun getEvaluationSession(sessionId: String?): EvaluationSession? {
        return apiService.getEvaluationSession(sessionId)
    }

    override suspend fun getSurveyResult(surveyResultId: String?): SurveyListResponse. DaumList? {
        return apiService.getSurveyResult(surveyResultId)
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
    override suspend fun getPostureSessions(
        userId: String?,
        limit: Int,
        page: Int
    ): PostureSummaryResponse {
        return apiService.getPostureSessions(userId, limit, page)
    }

    override suspend fun getPostureSessionReport(sessionId: String?): PostureReportResponse {
        return apiService.getPostureSessionReport(sessionId)
    }

    override suspend fun getPostureMobilityReport(sessionId: String?): Response<ResponseBody> {
        return apiService.getPostureMobilityReport(sessionId)
    }

    override suspend fun getOmniRomSelectedSession(sessionId: String?): DaumSum {
        return apiService.getOmniRomSelectedSession(sessionId)
    }

    override suspend fun deleteAccount(
        userId: String?
    ): DeleteAccountResponse? {
        return apiService.deleteAccount(userId)
    }
    override suspend fun getUserAdminList(
        name: String?
    ): List<UserAdminResponse> {
        return apiService.getUserAdminList(name)
    }

    override suspend fun resetPassword(userId : String?,resetPasswordBeam: ResetPasswordBeam?): ResetPasswordResponse {
        return apiService.resetPassword(userId,resetPasswordBeam)
    }

    override suspend fun updateUserDetails(userId : String?,userProfileUpdateBeam: UserProfileUpdateBeam?): UserProfileUpdateResponse {
        return apiService.updateUserDetails(userId,userProfileUpdateBeam)
    }

    override suspend fun consentPolicy(): ConsentPolicyResponse? {
        return apiService.consentPolicy()
    }

}
