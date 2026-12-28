package com.support.play.module.foundation.netcore.foundation

import com.support.play.module.foundation.essentials.payload.EnoraKitBasicInfo
import com.support.play.module.foundation.netcore.EnoraKitWebEndpoints
import com.support.play.module.foundation.netcore.payload.EnoraKitCoreModel
import com.support.play.module.foundation.netcore.payload.EnoraKitCoreObjectModel
import com.support.play.module.presentation.vault.model.EnoraKitVaultConfig
import com.support.play.module.presentation.revenue.model.EnoraKitOrbitAdsRevenue
import com.support.play.module.presentation.revenue.model.EnoraKitJourneyReward
import com.support.play.module.presentation.discoverapps.model.EnoraKitDiscoverAppConfig
import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

internal interface EnoraKitCommonWebService {

    @POST(EnoraKitWebEndpoints.CREATE_NEW_SESSION)
    suspend fun createNewSession(@Body params: MutableMap<String, Any>): Response<EnoraKitCoreObjectModel<JsonObject>>

    @POST(EnoraKitWebEndpoints.GET_ACTIVE_SESSION)
    suspend fun getActiveSession(@Body params: MutableMap<String, Any>): Response<EnoraKitCoreObjectModel<JsonObject>>

    /*   @POST(EnoraKitWebEndpoints.GET_USER_STATISTICS)
       suspend fun getUserStatistics(@Body params: MutableMap<String, Any>): Response<EnoraKitCoreObjectModel<UserStatistics>>*/
    @POST(EnoraKitWebEndpoints.END_SESSION)
    suspend fun endActiveSession(@Body params: MutableMap<String, Any>): Response<EnoraKitCoreObjectModel<JsonObject>>

    @POST(EnoraKitWebEndpoints.SAVE_FOCUSED_TIME)
    suspend fun saveFocusedTime(@Body params: MutableMap<String, Any>): Response<EnoraKitCoreObjectModel<JsonObject>>

    @POST(EnoraKitWebEndpoints.LEVEL_UP_SESSION)
    suspend fun levelUpSession(@Body params: MutableMap<String, Any>): Response<EnoraKitCoreObjectModel<JsonObject>>

    @POST(EnoraKitWebEndpoints.GET_ORBIT_AD_REWARD)
    suspend fun getOrbitAdReward(@Body params: MutableMap<String, Any>): Response<EnoraKitCoreObjectModel<EnoraKitOrbitAdsRevenue>>

    @POST(EnoraKitWebEndpoints.GET_SESSION_MILESTONE_REWARD)
    suspend fun claimSessionMilestoneReward(@Body params: MutableMap<String, Any>): Response<EnoraKitCoreObjectModel<EnoraKitJourneyReward>>

    @POST(EnoraKitWebEndpoints.GET_SESSION_CONFIG)
    suspend fun getEnoraKitConfiguration(@Body params: MutableMap<String, Any>?): Response<EnoraKitCoreObjectModel<EnoraKitBasicInfo>>

    @POST(EnoraKitWebEndpoints.GET_NEW_APPS_CONFIG)
    suspend fun getNewAppsConfiguration(@Body params: MutableMap<String, Any>?): Response<EnoraKitCoreObjectModel<EnoraKitDiscoverAppConfig>>

    @POST(EnoraKitWebEndpoints.GET_CHEST_CONFIG)
    suspend fun getChestConfiguration(@Body params: MutableMap<String, Any>?): Response<EnoraKitCoreObjectModel<EnoraKitVaultConfig>>

    @POST(EnoraKitWebEndpoints.SEND_YOUTUBE_PLAYBACK_LOGS)
    suspend fun sendYoutubePlaybackLogs(@Body params: MutableMap<String, Any>): Response<EnoraKitCoreObjectModel<EnoraKitCoreModel>>
}