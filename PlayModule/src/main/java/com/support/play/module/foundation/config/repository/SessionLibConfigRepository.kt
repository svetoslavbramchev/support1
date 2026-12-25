package com.support.play.module.foundation.config.repository

import com.support.play.module.foundation.config.model.SessionLibConfig
import com.support.play.module.foundation.network.client.SessionLibRetroClient.REFERRAL_API_SERVICE
import com.support.play.module.foundation.network.client.SessionLibRetroClient.SESSION_API_SERVICE
import com.support.play.module.foundation.network.data.SessionLibBaseApiResponse
import com.support.play.module.foundation.network.data.SessionLibObjectBaseModel
import com.support.play.module.presentation.chest.model.SessionLibChestConfig
import com.support.play.module.presentation.giveaway.model.SessionLibGiveAwayConfig
import com.support.play.module.presentation.newappslist.model.SessionLibNewAppsConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlin.coroutines.CoroutineContext

internal object SessionLibConfigRepository : SessionLibBaseApiResponse(),
    CoroutineScope {

    override val coroutineContext: CoroutineContext
        get() = Dispatchers.IO

    suspend fun getSessionLibConfiguration(
        param: MutableMap<String, Any>
    ): Flow<SessionLibObjectBaseModel<SessionLibConfig>?> {
        return flow<SessionLibObjectBaseModel<SessionLibConfig>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.getSessionLibConfiguration(param) })
            }
        }.flowOn(coroutineContext)
    }

    suspend fun getNewAppsConfiguration(
        param: MutableMap<String, Any>
    ): Flow<SessionLibObjectBaseModel<SessionLibNewAppsConfig>?> {
        return flow<SessionLibObjectBaseModel<SessionLibNewAppsConfig>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.getNewAppsConfiguration(param) })
            }
        }.flowOn(coroutineContext)
    }

    suspend fun getChestConfiguration(
        param: MutableMap<String, Any>
    ): Flow<SessionLibObjectBaseModel<SessionLibChestConfig>?> {
        return flow<SessionLibObjectBaseModel<SessionLibChestConfig>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.getChestConfiguration(param) })
            }
        }.flowOn(coroutineContext)
    }

    suspend fun getGiveAwayConfiguration(
        param: MutableMap<String, Any>
    ): Flow<SessionLibObjectBaseModel<SessionLibGiveAwayConfig>?> {
        return flow<SessionLibObjectBaseModel<SessionLibGiveAwayConfig>?> {
            kotlin.runCatching {
                emit(safeApiCall { REFERRAL_API_SERVICE.getGiveAwayConfiguration(param) })
            }
        }.flowOn(coroutineContext)
    }
}