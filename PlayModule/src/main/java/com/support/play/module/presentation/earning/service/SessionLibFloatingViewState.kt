package com.support.play.module.presentation.earning.service

import com.support.play.module.presentation.earning.model.SessionLibCycleAdsEarnings
import com.support.play.module.presentation.earning.state.SessionLibFloatingState

internal data class SessionLibFloatingViewState(
    val packageNameToOpenApp: String? = null,
    var floatingState: SessionLibFloatingState = SessionLibFloatingState.EMPTY,
    val cycleAdsEarning: SessionLibCycleAdsEarnings? = null
)
