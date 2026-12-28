package com.support.play.module.foundation.essentials.state

import com.support.play.module.foundation.core.EnoraKitProCoreViewModel
import com.support.play.module.foundation.core.EnoraKitViewState
import com.support.play.module.foundation.essentials.payload.EnoraKitBasicInfo
import com.support.play.module.presentation.vault.model.EnoraKitVaultConfig
import com.support.play.module.presentation.rewardcenter.model.EnoraKitRewardCenterConfig
import com.support.play.module.presentation.discoverapps.model.EnoraKitDiscoverAppConfig


internal data class EnoraKitBasicInfoUiState(
    val loadingState: Pair<EnoraKitProCoreViewModel.LoadingType, EnoraKitProCoreViewModel.LoadingState> = Pair(
        EnoraKitProCoreViewModel.LoadingType.EMPTY_STATE,
        EnoraKitProCoreViewModel.LoadingState.PROCESSING
    ),
    var sessionConfig: EnoraKitBasicInfo? = null,
    var newAppsConfig: EnoraKitDiscoverAppConfig? = null,
    var chestConfig: EnoraKitVaultConfig? = null,
    var giveAwayConfig: EnoraKitRewardCenterConfig? = null,
    val errorMessage: String? = null,

    ) : EnoraKitViewState {
    companion object {
        val defaultValue = EnoraKitBasicInfoUiState(
            loadingState = Pair(
                EnoraKitProCoreViewModel.LoadingType.EMPTY_STATE,
                EnoraKitProCoreViewModel.LoadingState.PROCESSING
            ),
            sessionConfig = null,
            errorMessage = null,
            newAppsConfig = null,
            chestConfig = null,
            giveAwayConfig = null
        )
    }
}