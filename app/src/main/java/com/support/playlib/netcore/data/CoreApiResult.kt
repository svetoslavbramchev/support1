package com.support.playlib.netcore.data

import android.util.Log
import com.support.playlib.netcore.ServiceRoutes
import com.support.playlib.netcore.data.CoreResultHandler.getErrorMessage
import com.support.playlib.netcore.data.CoreResultHandler.handleErrorResponse
import retrofit2.Response

abstract class CoreApiResult {
    suspend fun <T> safeApiCall(apiCall: suspend () -> Response<CoreObjectEntity<T>>): CoreObjectEntity<T> {
        try {
            val response = apiCall()
            if (response.isSuccessful) {
                val body = response.body()
                body?.let {
                    return it
                }
            }
            return error(response.code(), getErrorMessage(response.code()))
        } catch (e: Exception) {
            Log.e("Exception", e.message.toString())
            return error(ServiceRoutes.RESPONSE_ERROR, handleErrorResponse(e))
        }
    }


    private fun <T> error(errorCode: Int, errorMessage: String): CoreObjectEntity<T> =
        CoreObjectEntity.Error(errorCode, errorMessage, null)


    suspend fun <T> safeApiCallList(apiCall: suspend () -> Response<CoreListEntity<T>>): CoreListEntity<T> {
        try {
            val response = apiCall()
            if (response.isSuccessful) {
                val body = response.body()
                body?.let {
                    return it
                }
            }
            return listError(response.code(), getErrorMessage(response.code()))
        } catch (e: Exception) {
            Log.e("Exception", e.message.toString())
            return listError(ServiceRoutes.RESPONSE_ERROR, handleErrorResponse(e))
        }
    }

    private fun <T> listError(errorCode: Int, errorMessage: String): CoreListEntity<T> =
        CoreListEntity.Error(errorCode, errorMessage, null)
}