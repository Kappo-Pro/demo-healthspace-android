package com.vitalflow.app.data.api

import retrofit2.HttpException
import org.json.JSONObject
import java.io.IOException

suspend fun <T> makeApiCall(apiCall: suspend () -> T): ApiResponse<T> {
    return try {

        val response = apiCall()
        if (response == null) {
            ApiResponse.Error(
                message = "Empty response from server",
                code = -4
            )
        } else {
            ApiResponse.Success(response)
        }
    }

    catch (e: NoConnectivityException) {

        ApiResponse.Error(
            message = "No Internet Connection. Please check your network and try again.",
            code = -1
        )
    }
    catch (e: HttpException) {
        val errorBody = e.response()?.errorBody()?.string()
        val errorMessage = errorBody?.let {
            try {
                JSONObject(it).getString("message")
            } catch (ex: Exception) {
                "An error occurred"
            }
        } ?: "An HTTP error occurred"
        ApiResponse.Error(
            message = errorMessage,
            code = e.code()
        )
    }
    catch (e: IOException) {
        ApiResponse.Error(
            message = "Could not connect to the server. Please try again later.",
            code = -2
        )
    }
    catch (e: Exception) {
        ApiResponse.Error(
            message = e.message ?: "An unknown error occurred",
            code = -3
        )
    }
}

