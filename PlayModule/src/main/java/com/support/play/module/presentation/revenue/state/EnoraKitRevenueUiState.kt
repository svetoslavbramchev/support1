package com.support.play.module.presentation.revenue.state

import com.support.play.module.foundation.core.EnoraKitProCoreViewModel
import com.support.play.module.foundation.core.EnoraKitViewState
import com.support.play.module.foundation.netcore.payload.EnoraKitCoreModel
import com.support.play.module.presentation.revenue.model.EnoraKitJourneyReward
import com.support.play.module.presentation.revenue.model.EnoraKitOrbitAdsRevenue
import com.support.play.module.presentation.revenue.model.EnoraKitRevenueData
import com.google.gson.JsonObject


internal data class EnoraKitRevenueUiState(
    var loadingState: Pair<EnoraKitProCoreViewModel.LoadingType, EnoraKitProCoreViewModel.LoadingState> = Pair(
        EnoraKitProCoreViewModel.LoadingType.EMPTY_STATE,
        EnoraKitProCoreViewModel.LoadingState.NONE
    ),
    var sessionData: EnoraKitRevenueData? = null,
    val additionalData: JsonObject? = null,
    var result: EnoraKitCoreModel? = null,
    var orbitAdsEarning: EnoraKitOrbitAdsRevenue? = null,
    var previouslyClaimedMileStone: EnoraKitJourneyReward? = null,
    var errorMessage: String? = null,
) : EnoraKitViewState {

    companion object {
        val defaultValue = EnoraKitRevenueUiState(
            loadingState = Pair(
                EnoraKitProCoreViewModel.LoadingType.EMPTY_STATE,
                EnoraKitProCoreViewModel.LoadingState.NONE
            ),
            sessionData = null,
            result = null,
            orbitAdsEarning = null,
            additionalData = null,
            previouslyClaimedMileStone = null,
            errorMessage = null,
        )
    }

    fun clearState() {
        loadingState = Pair(
            EnoraKitProCoreViewModel.LoadingType.EMPTY_STATE,
            EnoraKitProCoreViewModel.LoadingState.NONE
        )
    }
}
