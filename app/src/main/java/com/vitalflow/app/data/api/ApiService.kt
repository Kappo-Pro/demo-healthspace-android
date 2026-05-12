package com.vitalflow.app.data.api

import com.vitalflow.app.data.model.beam.EvaluateRequest
import com.vitalflow.app.data.model.beam.ForgotPasswordBeam
import com.vitalflow.app.data.model.beam.LetsMoveCreateSessionBeam
import com.vitalflow.app.data.model.beam.LoginBeam
import com.vitalflow.app.data.model.beam.PatientResultsBeam
import com.vitalflow.app.data.model.beam.PostureAnalysisCreateSessionBeam
import com.vitalflow.app.data.model.beam.PostureAnaylsisResultsBeam
import com.vitalflow.app.data.model.beam.RefreshTokenBeam
import com.vitalflow.app.data.model.beam.RegisterationBeam
import com.vitalflow.app.data.model.beam.ResetPasswordBeam
import com.vitalflow.app.data.model.beam.RomSectionNameRequest
import com.vitalflow.app.data.model.beam.SessionBeam
import com.vitalflow.app.data.model.response.ActivityStreamImageResponse
import com.vitalflow.app.data.model.beam.SurveyBeam
import com.vitalflow.app.data.model.beam.UpdatePatientResultsBeam
import com.vitalflow.app.data.model.beam.UserProfileUpdateBeam
import com.vitalflow.app.data.model.response.ActivityStreamResponse
import com.vitalflow.app.data.model.response.AnnotationResponse
import com.vitalflow.app.data.model.response.ConsentPolicyResponse
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.data.model.response.DeleteAccountResponse
import com.vitalflow.app.data.model.response.EndSessionResponse
import com.vitalflow.app.data.model.response.EvaluationResponse
import com.vitalflow.app.data.model.response.EvaluationSession
import com.vitalflow.app.data.model.response.ForgotPasswordResponse
import com.vitalflow.app.data.model.response.FunctionalGoalsResponse
import com.vitalflow.app.data.model.beam.FunctionalGoalsSaveBeam
import com.vitalflow.app.data.model.response.InviteCodeResponse
import com.vitalflow.app.data.model.response.LetsMoveCreateSessionResponse
import com.vitalflow.app.data.model.response.LetsMoveSessionResultsReponse
import com.vitalflow.app.data.model.response.LetsMoveSummaryListResponse
import com.vitalflow.app.data.model.response.LetsMoveSummaryResponse
import com.vitalflow.app.data.model.response.OmniRomExerciseResponse
import com.vitalflow.app.data.model.response.OmniRomSummaryResponse
import com.vitalflow.app.data.model.response.PainAssessmentsResponse
import com.vitalflow.app.data.model.response.PatientResponse
import com.vitalflow.app.data.model.response.PlanResponse
import com.vitalflow.app.data.model.beam.PlanTypeBeam
import com.vitalflow.app.data.model.beam.UserDetailsUpdateBeam
import com.vitalflow.app.data.model.beam.WellnessCheckBeam
import com.vitalflow.app.data.model.response.FunctionalGoalsSaveResponse
import com.vitalflow.app.data.model.response.OmniRomEmailTemplateResponse
import com.vitalflow.app.data.model.response.PostureAnalysisCreateSessionResponse
import com.vitalflow.app.data.model.response.PostureAnalyticsResponse
import com.vitalflow.app.data.model.response.PostureReportResponse
import com.vitalflow.app.data.model.response.PostureSummaryResponse
import com.vitalflow.app.data.model.response.PreConditionsResponse
import com.vitalflow.app.data.model.response.PreExistingAgreeResponse
import com.vitalflow.app.data.model.response.PreExistingConditionsResponse
import com.vitalflow.app.data.model.response.ProgramResponse
import com.vitalflow.app.data.model.response.RefreshTokenResponse
import com.vitalflow.app.data.model.response.ProgramsResponse
import com.vitalflow.app.data.model.response.RegisterationResponse
import com.vitalflow.app.data.model.response.ResetPasswordResponse
import com.vitalflow.app.data.model.response.SessionResponse
import com.vitalflow.app.data.model.response.SurveyListResponse
import com.vitalflow.app.data.model.response.SurveyPostResponse
import com.vitalflow.app.data.model.response.SurveyResponse
import com.vitalflow.app.data.model.response.SurveySummaryResponse
import com.vitalflow.app.data.model.response.UserResponse

import com.vitalflow.app.data.model.response.UserAdminResponse
import com.vitalflow.app.data.model.response.UserProfileUpdateResponse
import com.vitalflow.app.data.model.response.WellnessCheckResponse
import com.vitalflow.app.data.model.response.WholeDayActivityResponse

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @GET("clients/invite-code/{inviteCode}")
    suspend fun inviteCode(@Path("inviteCode") inviteCode: String?): InviteCodeResponse

    @POST("auth/register")
    suspend fun createAccount(@Body registerationBeam: RegisterationBeam?): RegisterationResponse

    @PATCH("users/{userId}")
    suspend fun updateUser(@Path("userId") userId: String?,@Body userDetailsBeam : UserDetailsUpdateBeam?): UserResponse

    @POST("auth/sign-in")
    suspend fun login(@Body loginBeam: LoginBeam?): RegisterationResponse

    @GET("settings/consent-policy")
    suspend fun consentPolicy(): ConsentPolicyResponse?

    @POST("auth/refresh-token")
    suspend fun refreshToken(@Body refreshTokenBeam: RefreshTokenBeam): RefreshTokenResponse

    @POST("auth/sign-out")
    suspend fun logout()

    @POST("auth/password-recovery")
    suspend fun forgotPassowrd(@Body forgotPasswordBeam: ForgotPasswordBeam?): ForgotPasswordResponse

    @GET("users/{userId}")
    suspend fun getUserDetails(@Path("userId") userId: String?): UserResponse

    @PATCH("users/{userId}/update-password")
    suspend fun resetPassword(
        @Path("userId") userId: String?,
        @Body resetPasswordBeam: ResetPasswordBeam?
    ): ResetPasswordResponse

    @PATCH("users/{userId}")
    suspend fun updateUserDetails(
        @Path("userId") userId: String?,
        @Body updateBeam: UserProfileUpdateBeam?
    ): UserProfileUpdateResponse

    @GET("evaluation/pain-assessments/options/{id}")
    suspend fun painAssessments(
        @Path("id") id: String?,
    ): PainAssessmentsResponse


    @GET("evaluation/{userId}")
    suspend fun getEvaluation(
        @Path("userId") userId: String?,
        @Query("page") page: String?,
        @Query("limit") limit: String?,
    ): EvaluationResponse


    @POST("evaluation")
    suspend fun evaluate(
        @Body evaluateRequest: EvaluateRequest?
    ): EvaluationSession

    @GET("evaluation/sessions/{evaluationSessionId}")
    suspend fun getEvaluationSession(
        @Path("evaluationSessionId") evaluationSessionId: String?
    ): EvaluationSession?

    @POST("rom/sessions")
    suspend fun createRomSessions(@Body sessionBeam: SessionBeam?): SessionResponse?

    @GET("rom/programs/{programId}")
    suspend fun omniRomProgramDetails(
        @Path("programId") programId: String?,
    ): ProgramResponse

    @POST("rom/sessions/patient-results")
    suspend fun omniPatientResult(@Body patientResultsBeam: RequestBody): PatientResponse

    @PATCH("rom/sessions/patient-results/{resultId}")
    suspend fun updateOmniPatientResult(
        @Body patientResultsBeam: RequestBody,
        @Path("resultId") resultId: String?,
    ): PatientResponse

    @PATCH("rom/sessions/{sessionId}/complete")
    suspend fun omniRomEndSession(@Path("sessionId") sessionId: String?): EndSessionResponse

    @PATCH("rom/sessions/{sessionId}")
    suspend fun saveOmniRomSessionName(
        @Path("sessionId") sessionId: String?,
        @Body romSectionNameRequest: RomSectionNameRequest?
    ): EndSessionResponse

    @GET("rom/programs/patients/{userId}")
    suspend fun getOmniRomExercises(
        @Path("userId") userId: String?,
        @Query("limit") limit: Int = 10,
        @Query("page") page: Int = 1,
        @Query("sessions") sessions: Boolean = true
    ): OmniRomExerciseResponse

    @GET("rom/sessions/programs/{programId}")
    suspend fun getOmniRomPrograms(
        @Path("programId") programId: String?,
        @Query("limit") limit: Int = 10,
        @Query("page") page: Int = 1,
        @Query("completed") completed: String = "true"
    ): OmniRomSummaryResponse

    @GET("rom/session/{sessionId}")
    suspend fun getOmniRomSelectedSession(
        @Path("sessionId") sessionId: String?,
    ): DaumSum

    @GET("program/users/{userId}")
    suspend fun getProgramTemplates(
        @Path("userId") userId: String?,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10,
        @Query("search") search: String? = null
    ): ProgramsResponse

    @GET("rom/sessions/patient-results/{romResultId}/annotations")
    suspend fun getRomAnnotations(
        @Path("romResultId") romResultId: String?,
    ) : AnnotationResponse

    @POST("program/sessions")
    suspend fun createLetsMoveSessions(@Body letsMoveCreateSessionBeam: LetsMoveCreateSessionBeam?): LetsMoveCreateSessionResponse?


    @Multipart
    @POST("program/sessions/results")
    suspend fun createLetsMoveSessionResults(
        @Part video: MultipartBody.Part?,
        @Part("programSessionId") programSessionId: RequestBody,
        @Part("programExerciseId") programExerciseId: RequestBody,
        @Part("exerciseDifficultyLevel") exerciseDifficultyLevel: RequestBody
    ): LetsMoveSessionResultsReponse?

    @Multipart
    @POST("rom/sessions/{sessionId}/pdf")
    suspend fun sendOmniRomSessionTemplateEmail(
        @Path("sessionId") sessionId: String,          // dynamic session ID
        @Part("emails[0]") emails: RequestBody?,
        @Part("message") message: RequestBody?,
        @Part("name") name: RequestBody?,
        @Part("assessmentDate") assessmentDate: RequestBody?,
        @Part("mustSendEmail") mustSendEmail: RequestBody?,
        @Part attachment: MultipartBody.Part?
    ): Response<ResponseBody>

    @PATCH("program/sessions/{sessionId}/complete")
    suspend fun letsmoveEndSession(@Path("sessionId") sessionId: String?): LetsMoveCreateSessionResponse?


    @GET("program/users/{userId}")
    suspend fun getLetsMoveSummary(
        @Path("userId") userId: String?,
        @Query("limit") limit: Int = 10,
        @Query("page") page: Int = 1,
        @Query("sessions") sessions: Boolean = true
    ): LetsMoveSummaryResponse

    @GET("program/{programId}/sessions")
    suspend fun getProgramSessions(
        @Path("programId") programId: String?,
        @Query("limit") limit: Int = 10,
        @Query("page") page: Int = 1
    ): LetsMoveSummaryListResponse

    @GET("program/sessions/{sessionId}")
    suspend fun getLetsMoveSelectedProgramSession(
        @Path("sessionId") sessionId: String?
    ): LetsMoveSummaryListResponse.ResponseDataItem?

    @GET("survey/{userId}")
    suspend fun getSurveySummary(
        @Path("userId") userId: String?,
        @Query("limit") limit: Int = 10,
        @Query("page") page: Int = 1,
        @Query("sessions") sessions: Boolean = true
    ): SurveySummaryResponse

    @GET("survey/sessions/{sessionId}")
    suspend fun getSurveySession(
        @Path("sessionId") sessionId: String?,
        @Query("limit") limit: Int = 10,
        @Query("page") page: Int = 1
    ): SurveyListResponse

    @GET("survey/{userId}")
    suspend fun getSurveyResponse(
        @Path("userId") userId: String?,
        @Query("limit") limit: Int = 10,
        @Query("page") page: Int = 1
    ): SurveyResponse

    @POST("survey/session/{surveyId}")
    suspend fun createSurveySession(
        @Path("surveyId") surveyId: String?,
        @Body surveyBeam: SurveyBeam
    ): SurveyPostResponse

    @GET("survey/result/{surveyResultId}")
    suspend fun getSurveyResult(
        @Path("surveyResultId") surveyResultId: String?,
    ): SurveyListResponse.DaumList?

    @Multipart
    @POST("activity-stream/post")
    suspend fun postActivityStream(
        @Part("userId") userId: RequestBody?,
        @Part("message") message: RequestBody?,
        @Part images: MultipartBody.Part?,
        @Part videos: MultipartBody.Part?,
    ): ActivityStreamImageResponse

    @GET("activity-stream/history/{userId}")
    suspend fun activityStreamHistory(
        @Path("userId") userId: String?,
        @Query("startDate") startDate: String?,
        @Query("endDate") endDate: String?,
    ): ActivityStreamResponse

    @POST("posture-analytics/sessions")
    suspend fun postureAnalysisCreateSession(@Body postureAnalysisCreateSessionBeam: PostureAnalysisCreateSessionBeam?): PostureAnalysisCreateSessionResponse?

    @POST("posture-analytics")
    suspend fun postureAnalysisResult(@Body postureAnaylsisResultsBeam: PostureAnaylsisResultsBeam?): PostureAnalyticsResponse?

    @GET("posture-analytics/sessions/users/{userId}")
    suspend fun getPostureSessions(
        @Path("userId") userId: String?,
        @Query("limit") limit: Int = 10,
        @Query("page") page: Int = 1
    ): PostureSummaryResponse

    @GET("posture-analytics/sessions/{sessionId}/report")
    suspend fun getPostureSessionReport(
        @Path("sessionId") sessionId: String?,
    ): PostureReportResponse

    @GET("posture-analytics/mobility-report/sessions/{sessionId}")
    suspend fun getPostureMobilityReport(
        @Path("sessionId") sessionId: String?,
    ): Response<ResponseBody>

    @GET("rom/mobility-report/sessions/{romProgramId}")
    @Headers("Accept: text/plain")
    suspend fun getPdfFromRomSummary(
        @Path("romProgramId") romProgramId: String?,
    ): Response<ResponseBody>

    @GET("settings/templates/email/rom")
    suspend fun getOmniRomSummaryEmailTemplate(
    ): OmniRomEmailTemplateResponse

    @GET("users")
    suspend fun getUserAdminList(
        @Query("name") name: String? = null
    ): List<UserAdminResponse>

    @DELETE("users/{userId}")
    suspend fun deleteAccount(
        @Path("userId") userId: String?,
    ): DeleteAccountResponse?

    @GET("users/daily-activity-distribution/{userId}")
    suspend fun getWholeDayActivity(
        @Path("userId") userId: String?,
    ): WholeDayActivityResponse?

    @PATCH("users/daily-activity-distribution/{userId}")
    suspend fun patchWholeDayActivity(
        @Path("userId") userId: String?,
        @Body wholeDayActivity: WholeDayActivityResponse?,
    ): WholeDayActivityResponse?

    @POST("users/daily-activity-distribution/{userId}")
    suspend fun postWholeDayActivity(
        @Path("userId") userId: String?,
        @Body wholeDayActivity: WholeDayActivityResponse?,
    ): WholeDayActivityResponse?

    @PATCH("users/{userId}/wellness-check")
    suspend fun wellnessCheck(
        @Path("userId") userId: String?,
        @Body wellnessCheckBeam: WellnessCheckBeam?,
    ) : WellnessCheckResponse

    @POST("users/functional-goals/{userId}")
    suspend fun saveFunctionalGoals(
        @Path("userId") userId: String?,
        @Body functionalGoalIds: FunctionalGoalsSaveBeam?,
    ) : FunctionalGoalsSaveResponse

    @PATCH("users/functional-goals/{userId}")
    suspend fun patchFunctionalGoals(
        @Path("userId") userId: String?,
        @Body functionalGoalIds: FunctionalGoalsSaveBeam?,
    )

    @GET("settings/functional-goals")
    suspend fun getFunctionalGoalById(
        @Query("functionalGoalId") functionalGoalId: String?,
    ): FunctionalGoalsResponse

    @PATCH("users/{userId}/pre-existing-conditions/agree")
    suspend fun patchPreExistingConditions(
        @Path("userId") userId: String?
    ) : PreConditionsResponse

    @GET("settings/plans/templates")
    suspend fun getPlanByPlanType(
        @Query("plan") plan: String?,
    ): PlanResponse

    @GET("plans/users/{userId}")
    suspend fun getPlanDetails(
        @Path("userId") userId: String?,
    ): PlanResponse

    @PATCH("plans/users/{userId}")
    suspend fun savePlan(
        @Path("userId") userId: String?,
        @Body planType: PlanTypeBeam?,
    ): PlanResponse

    @GET("settings/pre-existing-conditions")
    suspend fun preExistingConditions(): PreExistingConditionsResponse

    @PATCH("users/{userId}/pre-existing-conditions/agree")
    suspend fun updatePreExistingConditionsAgree(
        @Path("userId") userId: String?,
    ): PreExistingAgreeResponse



}
