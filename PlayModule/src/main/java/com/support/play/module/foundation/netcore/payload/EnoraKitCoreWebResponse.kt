package com.support.play.module.foundation.netcore.payload

import com.support.play.module.foundation.netcore.EnoraKitWebEndpoints
import com.support.play.module.foundation.netcore.payload.EnoraKitResultResolver.getErrorMessage
import com.support.play.module.foundation.netcore.payload.EnoraKitResultResolver.handleErrorResponse
import com.support.play.module.toolkit.EnoraKitViewBridge.printLog
import retrofit2.Response
import javax.net.ssl.SSLHandshakeException

internal abstract class EnoraKitCoreWebResponse {
    suspend fun <T> safeApiCall(apiCall: suspend () -> Response<EnoraKitCoreObjectModel<T>>): EnoraKitCoreObjectModel<T> {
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
                error(EnoraKitWebEndpoints.ERROR_CODE_SSL, handleErrorResponse(e))
            } else {
                error(EnoraKitWebEndpoints.RESPONSE_ERROR, handleErrorResponse(e))
            }
        }
    }

    private fun <T> error(errorCode: Int, errorMessage: String): EnoraKitCoreObjectModel<T> =
        EnoraKitCoreObjectModel.Error(errorCode, errorMessage, null)

    suspend fun <T> safeApiCallList(apiCall: suspend () -> Response<EnoraKitCoreListModel<T>>): EnoraKitCoreListModel<T> {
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
                listError(EnoraKitWebEndpoints.ERROR_CODE_SSL, handleErrorResponse(e))
            } else {
                listError(EnoraKitWebEndpoints.RESPONSE_ERROR, handleErrorResponse(e))
            }
        }
    }

    private fun <T> listError(errorCode: Int, errorMessage: String): EnoraKitCoreListModel<T> =
        EnoraKitCoreListModel.Error(errorCode, errorMessage, null)
}