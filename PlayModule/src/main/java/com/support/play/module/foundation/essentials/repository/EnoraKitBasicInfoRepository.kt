package com.support.play.module.foundation.essentials.repository

import com.support.play.module.foundation.essentials.payload.EnoraKitBasicInfo
import com.support.play.module.foundation.netcore.client.EnoraKitRetroClient.REFERRAL_API_SERVICE
import com.support.play.module.foundation.netcore.client.EnoraKitRetroClient.SESSION_API_SERVICE
import com.support.play.module.foundation.netcore.payload.EnoraKitCoreWebResponse
import com.support.play.module.foundation.netcore.payload.EnoraKitCoreObjectModel
import com.support.play.module.presentation.vault.model.EnoraKitVaultConfig
import com.support.play.module.presentation.rewardcenter.model.EnoraKitRewardCenterConfig
import com.support.play.module.presentation.discoverapps.model.EnoraKitDiscoverAppConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlin.coroutines.CoroutineContext

internal object EnoraKitBasicInfoRepository : EnoraKitCoreWebResponse(),
    CoroutineScope {

    override val coroutineContext: CoroutineContext
        get() = Dispatchers.IO

    suspend fun getEnoraKitConfiguration(
        param: MutableMap<String, Any>
    ): Flow<EnoraKitCoreObjectModel<EnoraKitBasicInfo>?> {
        return flow<EnoraKitCoreObjectModel<EnoraKitBasicInfo>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.getEnoraKitConfiguration(param) })
            }
        }.flowOn(coroutineContext)
    }

    suspend fun getNewAppsConfiguration(
        param: MutableMap<String, Any>
    ): Flow<EnoraKitCoreObjectModel<EnoraKitDiscoverAppConfig>?> {
        return flow<EnoraKitCoreObjectModel<EnoraKitDiscoverAppConfig>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.getNewAppsConfiguration(param) })
            }
        }.flowOn(coroutineContext)
    }

    suspend fun getChestConfiguration(
        param: MutableMap<String, Any>
    ): Flow<EnoraKitCoreObjectModel<EnoraKitVaultConfig>?> {
        return flow<EnoraKitCoreObjectModel<EnoraKitVaultConfig>?> {
            kotlin.runCatching {
                emit(safeApiCall { SESSION_API_SERVICE.getChestConfiguration(param) })
            }
        }.flowOn(coroutineContext)
    }

    suspend fun getGiveAwayConfiguration(
        param: MutableMap<String, Any>
    ): Flow<EnoraKitCoreObjectModel<EnoraKitRewardCenterConfig>?> {
        return flow<EnoraKitCoreObjectModel<EnoraKitRewardCenterConfig>?> {
            kotlin.runCatching {
                emit(safeApiCall { REFERRAL_API_SERVICE.getGiveAwayConfiguration(param) })
            }
        }.flowOn(coroutineContext)
    }
}