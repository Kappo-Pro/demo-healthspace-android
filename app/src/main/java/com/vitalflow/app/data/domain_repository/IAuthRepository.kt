package com.vitalflow.app.data.domain_repository

import com.vitalflow.app.data.model.beam.ForgotPasswordBeam
import com.vitalflow.app.data.model.beam.LoginBeam
import com.vitalflow.app.data.model.beam.RegisterationBeam
import com.vitalflow.app.data.model.beam.ResetPasswordBeam
import com.vitalflow.app.data.model.beam.UserDetailsUpdateBeam
import com.vitalflow.app.data.model.response.ConsentPolicyResponse
import com.vitalflow.app.data.model.response.ForgotPasswordResponse
import com.vitalflow.app.data.model.response.InviteCodeResponse
import com.vitalflow.app.data.model.response.RegisterationResponse
import com.vitalflow.app.data.model.response.ResetPasswordResponse
import com.vitalflow.app.data.model.response.UserResponse

interface IAuthRepository {

    suspend fun createAccount(registerationBeam: RegisterationBeam): RegisterationResponse
    suspend fun updateUser(userId: String?, userDetailsBeam: UserDetailsUpdateBeam): UserResponse
    suspend fun inviteCode(inviteCode: String?): InviteCodeResponse?
    suspend fun login(loginBeam: LoginBeam?): RegisterationResponse
    suspend fun logout()
    suspend fun forgotPassword(forgotPasswordBeam: ForgotPasswordBeam?): ForgotPasswordResponse
    suspend fun getUserDetails(userId: String?): UserResponse
}

