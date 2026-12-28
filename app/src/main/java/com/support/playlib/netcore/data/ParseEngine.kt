package com.support.playlib.netcore.data

import com.support.playlib.netcore.ServiceRoutes
import com.google.gson.Gson
import okhttp3.ResponseBody
import retrofit2.Response

object ParseEngine {
    fun baseError(error: ResponseBody?): CoreEntity {
        return try {
            Gson().fromJson(error!!.charStream(), CoreEntity::class.java)
        } catch (e: Exception) {
            CoreEntity(0, CoreResultHandler.handleErrorResponse(e))
        }
    }

    fun <T> baseError(response: Response<T>): CoreEntity {
        return try {
            return if (response.code() == ServiceRoutes.RESPONSE_OK || response.code() == ServiceRoutes.RESPONSE_CREATED) {
                val baseModel = Gson().fromJson(response.body().toString(), CoreEntity::class.java)
                baseModel.code = response.code()
                baseModel
            } else {
                val error = Gson().fromJson(response.errorBody()?.string(), CoreEntity::class.java)
                error.code = response.code()
                error.message = error.message
                error
            }
        } catch (e: Exception) {
            CoreEntity(response.code(), CoreResultHandler.handleErrorResponse(e))
        }
    }
}