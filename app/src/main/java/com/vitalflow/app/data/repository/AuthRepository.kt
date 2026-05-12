package com.vitalflow.app.data.repository

import com.vitalflow.app.data.api.ApiService
import com.vitalflow.app.data.datastore.UserPreferencesManager
import com.vitalflow.app.data.model.beam.ForgotPasswordBeam
import com.vitalflow.app.data.model.beam.LoginBeam
import com.vitalflow.app.data.model.beam.RegisterationBeam
import com.vitalflow.app.data.model.response.InviteCodeResponse
import com.vitalflow.app.data.model.response.RegisterationResponse
import com.vitalflow.app.data.model.response.UserResponse
import com.vitalflow.app.di.ApiService1
import com.vitalflow.app.data.domain_repository.IAuthRepository
import com.vitalflow.app.data.model.beam.ResetPasswordBeam
import com.vitalflow.app.data.model.beam.UserDetailsUpdateBeam
import com.vitalflow.app.data.model.response.ConsentPolicyResponse
import com.vitalflow.app.data.model.response.ForgotPasswordResponse
import com.vitalflow.app.data.model.response.ResetPasswordResponse
import javax.inject.Inject

class AuthRepository @Inject constructor(
    @ApiService1 private val apiService: ApiService,
    userPreferencesManager: UserPreferencesManager
) : IAuthRepository {
    override suspend fun createAccount(registerationBeam: RegisterationBeam): RegisterationResponse {
        return apiService.createAccount(registerationBeam)
    }

    override suspend fun updateUser(userId: String?,userDetailsBeam: UserDetailsUpdateBeam): UserResponse {
        return apiService.updateUser(userId,userDetailsBeam)
    }

    override suspend fun inviteCode(inviteCode :String?): InviteCodeResponse? {
        return apiService.inviteCode(inviteCode)
    }

    override suspend fun login(loginBeam :LoginBeam?): RegisterationResponse {
        return apiService.login(loginBeam)
    }

    override suspend fun logout() {
        return apiService.logout()
    }

    override suspend fun forgotPassword(forgotPasswordBeam: ForgotPasswordBeam?): ForgotPasswordResponse {
        return apiService.forgotPassowrd(forgotPasswordBeam)
    }

    override suspend fun getUserDetails(userId: String?): UserResponse {
        return apiService.getUserDetails(userId)
    }



}
