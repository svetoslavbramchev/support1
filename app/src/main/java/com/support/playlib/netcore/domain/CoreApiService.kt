package com.support.playlib.netcore.domain

import androidx.annotation.Keep
import com.support.playlib.netcore.ServiceRoutes
import com.support.playlib.netcore.data.CoreObjectEntity
import com.support.playlib.netcore.model.AppConfig
import com.support.playlib.netcore.model.SessionInfo
import com.support.playlib.netcore.model.User
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Response

@Keep
interface CoreApiService {

    @POST(ServiceRoutes.VERSION_CHECK)
    suspend fun versionCheck(@Body params: MutableMap<String, Any>): Response<CoreObjectEntity<AppConfig>>

    @POST(ServiceRoutes.REGISTER_DEVICE)
    suspend fun registerDevice(@Body params: MutableMap<String, Any>): Response<CoreObjectEntity<SessionInfo>>

    @POST(ServiceRoutes.GET_USER)
    suspend fun getUser(@Body params: MutableMap<String, Any>): Response<CoreObjectEntity<User>>

}