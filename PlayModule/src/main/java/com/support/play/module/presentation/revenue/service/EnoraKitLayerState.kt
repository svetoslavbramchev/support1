package com.support.play.module.presentation.revenue.service

import com.support.play.module.presentation.revenue.model.EnoraKitOrbitAdsRevenue
import com.support.play.module.presentation.revenue.state.EnoraKitLayerUiState

internal data class EnoraKitLayerState(
    val packageNameToOpenApp: String? = null,
    var floatingState: EnoraKitLayerUiState = EnoraKitLayerUiState.EMPTY,
    val cycleAdsEarning: EnoraKitOrbitAdsRevenue? = null
)
