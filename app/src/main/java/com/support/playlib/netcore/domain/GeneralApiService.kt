package com.support.playlib.netcore.domain

import androidx.annotation.Keep
import com.support.playlib.netcore.ApiEndpoints
import com.support.playlib.netcore.data.ObjectBaseModel
import com.support.playlib.netcore.model.AppConfig
import com.support.playlib.netcore.model.SessionInfo
import com.support.playlib.netcore.model.User
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Response

@Keep
interface GeneralApiService {

    @POST(ApiEndpoints.VERSION_CHECK)
    suspend fun versionCheck(@Body params: MutableMap<String, Any>): Response<ObjectBaseModel<AppConfig>>

    @POST(ApiEndpoints.REGISTER_DEVICE)
    suspend fun registerDevice(@Body params: MutableMap<String, Any>): Response<ObjectBaseModel<SessionInfo>>

    @POST(ApiEndpoints.GET_USER)
    suspend fun getUser(@Body params: MutableMap<String, Any>): Response<ObjectBaseModel<User>>

}