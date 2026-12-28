package com.support.play.module.presentation.revenue.domain

import com.support.play.module.foundation.netcore.client.EnoraKitRetroClient.GENERAL_API_SERVICE
import com.support.play.module.foundation.netcore.client.EnoraKitRetroClient.SESSION_API_SERVICE
import com.support.play.module.foundation.netcore.payload.EnoraKitCoreWebResponse
import com.support.play.module.foundation.netcore.payload.EnoraKitCoreModel
import com.support.play.module.foundation.netcore.payload.EnoraKitCoreObjectModel
import com.support.play.module.presentation.revenue.model.EnoraKitOrbitAdsRevenue
import com.support.play.module.presentation.revenue.model.EnoraKitJourneyReward
import com.google.gson.JsonObject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlin.coroutines.CoroutineContext

internal object EnoraKitRevenueRepository : EnoraKitCoreWebResponse(), CoroutineScope {

    override val coroutineContext: CoroutineContext
        get() = Dispatchers.IO


    suspend fun createNewSession(
        param: MutableMap<String, Any>,
    ): Flow<EnoraKitCoreObjectModel<JsonObject>?> {
        return flow<EnoraKitCoreObjectModel<JsonObject>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.createNewSession(param) })
            }
        }.flowOn(coroutineContext)

    }

    suspend fun getActiveSession(
        param: MutableMap<String, Any>,
    ): Flow<EnoraKitCoreObjectModel<JsonObject>?> {
        return flow<EnoraKitCoreObjectModel<JsonObject>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.getActiveSession(param) })
            }
        }.flowOn(coroutineContext)

    }

    suspend fun saveFocusedTime(
        param: MutableMap<String, Any>
    ): Flow<EnoraKitCoreObjectModel<JsonObject>?> {
        return flow<EnoraKitCoreObjectModel<JsonObject>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.saveFocusedTime(param) })
            }
        }.flowOn(coroutineContext)
    }

    suspend fun levelUpSession(
        param: MutableMap<String, Any>
    ): Flow<EnoraKitCoreObjectModel<JsonObject>?> {
        return flow<EnoraKitCoreObjectModel<JsonObject>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.levelUpSession(param) })
            }
        }.flowOn(coroutineContext)
    }

    suspend fun endActiveSession(
        param: MutableMap<String, Any>,
    ): Flow<EnoraKitCoreObjectModel<JsonObject>?> {
        return flow<EnoraKitCoreObjectModel<JsonObject>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.endActiveSession(param) })
            }
        }.flowOn(coroutineContext)

    }

    suspend fun claimSessionMileStone(
        param: MutableMap<String, Any>
    ): Flow<EnoraKitCoreObjectModel<EnoraKitJourneyReward>?> {
        return flow<EnoraKitCoreObjectModel<EnoraKitJourneyReward>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.claimSessionMilestoneReward(param) })
            }
        }.flowOn(coroutineContext)
    }

    /*suspend fun getUserStatistics(
        param: MutableMap<String, Any>,
    ): Flow<SessionLibObjectBaseModel<UserStatistics>?> {
        return flow<SessionLibObjectBaseModel<UserStatistics>?> {
            kotlin.runCatching {
                emit(safeApiCall { sessionApiClient.getUserStatistics(param) })
            }
        }.flowOn(coroutineContext)

    }*/


    suspend fun getOrbitAdsReward(
        param: MutableMap<String, Any>
    ): Flow<EnoraKitCoreObjectModel<EnoraKitOrbitAdsRevenue>?> {
        return flow<EnoraKitCoreObjectModel<EnoraKitOrbitAdsRevenue>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.getOrbitAdReward(param) })
            }
        }.flowOn(coroutineContext)
    }

    fun sendYoutubePlayEvent(
        param: MutableMap<String, Any>
    ): Flow<EnoraKitCoreObjectModel<EnoraKitCoreModel>?> {
        return flow<EnoraKitCoreObjectModel<EnoraKitCoreModel>?> {
            kotlin.runCatching {
                emit(safeApiCall { GENERAL_API_SERVICE.sendYoutubePlaybackLogs(param) })
            }
        }.flowOn(coroutineContext)
    }
}