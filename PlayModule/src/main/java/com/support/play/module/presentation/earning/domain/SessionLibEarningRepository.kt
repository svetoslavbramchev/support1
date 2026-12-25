package com.support.play.module.presentation.earning.domain

import com.support.play.module.foundation.network.client.SessionLibRetroClient.GENERAL_API_SERVICE
import com.support.play.module.foundation.network.client.SessionLibRetroClient.SESSION_API_SERVICE
import com.support.play.module.foundation.network.data.SessionLibBaseApiResponse
import com.support.play.module.foundation.network.data.SessionLibBaseModel
import com.support.play.module.foundation.network.data.SessionLibObjectBaseModel
import com.support.play.module.presentation.earning.model.SessionLibCycleAdsEarnings
import com.support.play.module.presentation.earning.model.SessionLibMilestoneReward
import com.google.gson.JsonObject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlin.coroutines.CoroutineContext

internal object SessionLibEarningRepository : SessionLibBaseApiResponse(), CoroutineScope {

    override val coroutineContext: CoroutineContext
        get() = Dispatchers.IO


    suspend fun createNewSession(
        param: MutableMap<String, Any>,
    ): Flow<SessionLibObjectBaseModel<JsonObject>?> {
        return flow<SessionLibObjectBaseModel<JsonObject>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.createNewSession(param) })
            }
        }.flowOn(coroutineContext)

    }

    suspend fun getActiveSession(
        param: MutableMap<String, Any>,
    ): Flow<SessionLibObjectBaseModel<JsonObject>?> {
        return flow<SessionLibObjectBaseModel<JsonObject>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.getActiveSession(param) })
            }
        }.flowOn(coroutineContext)

    }

    suspend fun saveFocusedTime(
        param: MutableMap<String, Any>
    ): Flow<SessionLibObjectBaseModel<JsonObject>?> {
        return flow<SessionLibObjectBaseModel<JsonObject>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.saveFocusedTime(param) })
            }
        }.flowOn(coroutineContext)
    }

    suspend fun levelUpSession(
        param: MutableMap<String, Any>
    ): Flow<SessionLibObjectBaseModel<JsonObject>?> {
        return flow<SessionLibObjectBaseModel<JsonObject>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.levelUpSession(param) })
            }
        }.flowOn(coroutineContext)
    }

    suspend fun endActiveSession(
        param: MutableMap<String, Any>,
    ): Flow<SessionLibObjectBaseModel<JsonObject>?> {
        return flow<SessionLibObjectBaseModel<JsonObject>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.endActiveSession(param) })
            }
        }.flowOn(coroutineContext)

    }

    suspend fun claimSessionMileStone(
        param: MutableMap<String, Any>
    ): Flow<SessionLibObjectBaseModel<SessionLibMilestoneReward>?> {
        return flow<SessionLibObjectBaseModel<SessionLibMilestoneReward>?> {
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


    suspend fun getCyclicAdsReward(
        param: MutableMap<String, Any>
    ): Flow<SessionLibObjectBaseModel<SessionLibCycleAdsEarnings>?> {
        return flow<SessionLibObjectBaseModel<SessionLibCycleAdsEarnings>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.getCyclicAdReward(param) })
            }
        }.flowOn(coroutineContext)
    }

    fun sendYoutubePlayEvent(
        param: MutableMap<String, Any>
    ): Flow<SessionLibObjectBaseModel<SessionLibBaseModel>?> {
        return flow<SessionLibObjectBaseModel<SessionLibBaseModel>?> {
            kotlin.runCatching {
                emit(safeApiCall { GENERAL_API_SERVICE.sendYoutubePlaybackLogs(param) })
            }
        }.flowOn(coroutineContext)
    }
}