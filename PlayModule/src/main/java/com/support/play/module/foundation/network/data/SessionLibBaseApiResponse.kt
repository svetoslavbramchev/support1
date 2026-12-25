package com.support.play.module.foundation.network.data

import com.support.play.module.foundation.network.SessionLibApiEndpoints
import com.support.play.module.foundation.network.data.SessionLibResponseHandler.getErrorMessage
import com.support.play.module.foundation.network.data.SessionLibResponseHandler.handleErrorResponse
import com.support.play.module.toolkit.SessionLibViewUtil.printLog
import retrofit2.Response
import javax.net.ssl.SSLHandshakeException

internal abstract class SessionLibBaseApiResponse {
    suspend fun <T> safeApiCall(apiCall: suspend () -> Response<SessionLibObjectBaseModel<T>>): SessionLibObjectBaseModel<T> {
        try {
            val response = apiCall()
            if (response.isSuccessful) {
                val body = response.body()
                body?.let { return it }
            }
            return error(response.code(), getErrorMessage(response.code()))
        } catch (e: Exception) {
            printLog("Exception", e.message.toString())
            return if (e is SSLHandshakeException) {
                error(SessionLibApiEndpoints.ERROR_CODE_SSL, handleErrorResponse(e))
            } else {
                error(SessionLibApiEndpoints.RESPONSE_ERROR, handleErrorResponse(e))
            }
        }
    }

    private fun <T> error(errorCode: Int, errorMessage: String): SessionLibObjectBaseModel<T> =
        SessionLibObjectBaseModel.Error(errorCode, errorMessage, null)

    suspend fun <T> safeApiCallList(apiCall: suspend () -> Response<SessionLibListBaseModel<T>>): SessionLibListBaseModel<T> {
        try {
            val response = apiCall()
            if (response.isSuccessful) {
                val body = response.body()
                body?.let { return it }
            }
            return listError(response.code(), getErrorMessage(response.code()))
        } catch (e: Exception) {
            printLog("Exception", e.message.toString())
            return if (e is SSLHandshakeException) {
                listError(SessionLibApiEndpoints.ERROR_CODE_SSL, handleErrorResponse(e))
            } else {
                listError(SessionLibApiEndpoints.RESPONSE_ERROR, handleErrorResponse(e))
            }
        }
    }

    private fun <T> listError(errorCode: Int, errorMessage: String): SessionLibListBaseModel<T> =
        SessionLibListBaseModel.Error(errorCode, errorMessage, null)
}