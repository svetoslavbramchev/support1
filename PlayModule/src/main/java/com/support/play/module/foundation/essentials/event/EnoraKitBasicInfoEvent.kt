package com.support.play.module.foundation.essentials.event

import com.support.play.module.foundation.core.EnoraKitProCoreViewModel
import com.support.play.module.foundation.core.EnoraKitViewIntent
import com.support.play.module.foundation.essentials.payload.EnoraKitBasicInfo
import com.support.play.module.presentation.vault.model.EnoraKitVaultConfig
import com.support.play.module.presentation.rewardcenter.model.EnoraKitRewardCenterConfig
import com.support.play.module.presentation.discoverapps.model.EnoraKitDiscoverAppConfig


internal sealed class EnoraKitBasicInfoEvent : EnoraKitViewIntent {

    data object RequestEnoraKitConfig : EnoraKitBasicInfoEvent()
    data class ResponseEnoraKitConfig(val sessionConfig: EnoraKitBasicInfo?) :
        EnoraKitBasicInfoEvent()

    data object RequestNewAppsConfig : EnoraKitBasicInfoEvent()
    data class ResponseNewAppsConfig(val newAppsConfig: EnoraKitDiscoverAppConfig?) :
        EnoraKitBasicInfoEvent()

    data class RequestChestConfig(val fetchData: Boolean = false) : EnoraKitBasicInfoEvent()
    data class ResponseChestConfig(val chestConfig: EnoraKitVaultConfig?) :
        EnoraKitBasicInfoEvent()

    data class RequestGiveAwayConfig(val fetchData: Boolean = false) : EnoraKitBasicInfoEvent()
    data class ResponseGiveAwayConfig(val giveAwayConfig: EnoraKitRewardCenterConfig?) :
        EnoraKitBasicInfoEvent()

    data class ErrorEnoraKitConfig(
        val loadingType: EnoraKitProCoreViewModel.LoadingType, val errorMessage: String
    ) : EnoraKitBasicInfoEvent()

    data object Empty : EnoraKitBasicInfoEvent()
}