package com.support.play.module.foundation.network.domain

import com.support.play.module.foundation.config.model.SessionLibConfig
import com.support.play.module.foundation.network.SessionLibApiEndpoints
import com.support.play.module.foundation.network.data.SessionLibBaseModel
import com.support.play.module.foundation.network.data.SessionLibObjectBaseModel
import com.support.play.module.presentation.chest.model.SessionLibChestConfig
import com.support.play.module.presentation.earning.model.SessionLibCycleAdsEarnings
import com.support.play.module.presentation.earning.model.SessionLibMilestoneReward
import com.support.play.module.presentation.newappslist.model.SessionLibNewAppsConfig
import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

internal interface SessionLibGeneralApiService {

    @POST(SessionLibApiEndpoints.CREATE_NEW_SESSION)
    suspend fun createNewSession(@Body params: MutableMap<String, Any>): Response<SessionLibObjectBaseModel<JsonObject>>

    @POST(SessionLibApiEndpoints.GET_ACTIVE_SESSION)
    suspend fun getActiveSession(@Body params: MutableMap<String, Any>): Response<SessionLibObjectBaseModel<JsonObject>>

    /*   @POST(SessionLibApiEndpoints.GET_USER_STATISTICS)
       suspend fun getUserStatistics(@Body params: MutableMap<String, Any>): Response<SessionLibObjectBaseModel<UserStatistics>>*/
    @POST(SessionLibApiEndpoints.END_SESSION)
    suspend fun endActiveSession(@Body params: MutableMap<String, Any>): Response<SessionLibObjectBaseModel<JsonObject>>

    @POST(SessionLibApiEndpoints.SAVE_FOCUSED_TIME)
    suspend fun saveFocusedTime(@Body params: MutableMap<String, Any>): Response<SessionLibObjectBaseModel<JsonObject>>

    @POST(SessionLibApiEndpoints.LEVEL_UP_SESSION)
    suspend fun levelUpSession(@Body params: MutableMap<String, Any>): Response<SessionLibObjectBaseModel<JsonObject>>

    @POST(SessionLibApiEndpoints.GET_CYCLIC_AD_REWARD)
    suspend fun getCyclicAdReward(@Body params: MutableMap<String, Any>): Response<SessionLibObjectBaseModel<SessionLibCycleAdsEarnings>>

    @POST(SessionLibApiEndpoints.GET_SESSION_MILESTONE_REWARD)
    suspend fun claimSessionMilestoneReward(@Body params: MutableMap<String, Any>): Response<SessionLibObjectBaseModel<SessionLibMilestoneReward>>

    @POST(SessionLibApiEndpoints.GET_SESSION_LIB_CONFIG)
    suspend fun getSessionLibConfiguration(@Body params: MutableMap<String, Any>?): Response<SessionLibObjectBaseModel<SessionLibConfig>>

    @POST(SessionLibApiEndpoints.GET_NEW_APPS_CONFIG)
    suspend fun getNewAppsConfiguration(@Body params: MutableMap<String, Any>?): Response<SessionLibObjectBaseModel<SessionLibNewAppsConfig>>

    @POST(SessionLibApiEndpoints.GET_CHEST_CONFIG)
    suspend fun getChestConfiguration(@Body params: MutableMap<String, Any>?): Response<SessionLibObjectBaseModel<SessionLibChestConfig>>

    @POST(SessionLibApiEndpoints.SEND_YOUTUBE_PLAYBACK_LOGS)
    suspend fun sendYoutubePlaybackLogs(@Body params: MutableMap<String, Any>): Response<SessionLibObjectBaseModel<SessionLibBaseModel>>
}