package com.vitalflow.app.data.api

import android.util.Log
import com.vitalflow.app.BuildConfig
import com.vitalflow.app.data.datastore.UserPreferencesManager
import kotlinx.coroutines.runBlocking
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class BearerTokenInterceptor(
    private val userPreferencesManager: UserPreferencesManager,
    private val baseUrl: String,
    private val isStrApi: Boolean = false
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = if (!isStrApi) {
            runBlocking { userPreferencesManager.getToken() } ?: ""
        } else {
            "513ab1e327152ae1a3e562bedcbe0d084b4996b182ea4bc0ada5ead8b8c810410937ab353eda2d61c6a7132eba7bf1677d7bd2a5a37b01f92a4ffe8ef08a66a8210948d2d71b65cbad81a899879289a9882befa9c1d84deb773bb272dba9c5bcf1c0aa8e17eb8951c1c25c544e5f7242308396d829ac5dc64c451a91c1fe618c"
        }

        Log.d("NetworkModule", "Retrieved Token: $token")

        val newRequest = originalRequest.newBuilder()
            .apply {
                if (token?.isNotEmpty() == true) {
                    header("Authorization", "Bearer $token")
                    header("x-api-key", BuildConfig.API_KEY)
                }
            }
            .build()


        var response = chain.proceed(newRequest)
        //  val responseCode = response.code
        if (response.code == 401 && !isStrApi) {
            response.close()
            val refreshToken = runBlocking { userPreferencesManager.getRefreshToken() } ?: ""
            val newToken = refreshAccessToken(refreshToken, token.toString(), chain)


            if (!newToken.isNullOrEmpty()) {
                // Retry original request with new token
                val retriedRequest = originalRequest.newBuilder()
                    .header("Authorization", "Bearer $newToken")
                    .build()
                response = chain.proceed(retriedRequest)
            }

        }

        return response // Return the final response (either original or retried)
    }

    private fun refreshAccessToken(
        refreshToken: String,
        token: String,
        chain: Interceptor.Chain
    ): String? {

        if (refreshToken.isEmpty()) {
            SessionManager.forceLogout()
            return null
        }

        var refreshResponse: Response? = null
        return try {
            val requestBody = JSONObject().apply {
                put("refreshToken", refreshToken)
                put("token", token)
            }.toString().toRequestBody("application/json".toMediaTypeOrNull())

            val refreshUrl = baseUrl.trimEnd('/') + "/auth/refresh-token"

            val refreshRequest = Request.Builder()
                .url(refreshUrl)
                .post(requestBody)
                .build()

            val client = OkHttpClient.Builder().build()
            refreshResponse = client.newCall(refreshRequest).execute()

            val bodyString = refreshResponse.body?.string() ?: ""

            if (refreshResponse.code == 400 && bodyString.contains("Error while refreshing token")) {
                Log.e("Auth", "Refresh token invalid → force logout")
                SessionManager.forceLogout()
                return null
            }


            if (refreshResponse.isSuccessful) {
                Log.d("refreshResponse", "body: $bodyString")


                val json = JSONObject(bodyString)
                val newToken = json.getString("token")
                val newRefreshToken = json.getString("refreshToken")

                runBlocking {
                    userPreferencesManager.saveBearerToken(newToken)
                    userPreferencesManager.saveRefreshToken(newRefreshToken)
                }
                newToken

            } else {
                null
            }
        } catch (e: IOException) {
            e.printStackTrace()
            null
        } finally {
            refreshResponse?.close()
        }
    }
}
