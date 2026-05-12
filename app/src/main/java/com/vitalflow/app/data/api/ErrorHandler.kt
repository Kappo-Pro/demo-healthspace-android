package com.vitalflow.app.data.api

object ErrorHandler {

    fun <T> handleError(response: retrofit2.Response<T>): String {
        val errorBody = response.errorBody()?.string()
        return "Error: ${response.code()}, ${errorBody ?: "Unknown error"}"
    }

    fun handleException(exception: Exception): String {
        return "Network error: ${exception.localizedMessage ?: "Unknown exception"}"
    }
}

