package com.support.play.module.presentation.earning.state

import com.support.play.module.foundation.base.SessionLibAdvanceBaseViewModel
import com.support.play.module.foundation.base.SessionLibViewState
import com.support.play.module.foundation.network.data.SessionLibBaseModel
import com.support.play.module.presentation.earning.model.SessionLibMilestoneReward
import com.support.play.module.presentation.earning.model.SessionLibCycleAdsEarnings
import com.support.play.module.presentation.earning.model.SessionLibEarningData
import com.google.gson.JsonObject


internal data class SessionLibEarningUiState(
    var loadingState: Pair<SessionLibAdvanceBaseViewModel.LoadingType, SessionLibAdvanceBaseViewModel.LoadingState> = Pair(
        SessionLibAdvanceBaseViewModel.LoadingType.EMPTY_STATE,
        SessionLibAdvanceBaseViewModel.LoadingState.NONE
    ),
    var sessionData: SessionLibEarningData? = null,
    val additionalData: JsonObject? = null,
    var result: SessionLibBaseModel? = null,
    var cycleAdsEarning: SessionLibCycleAdsEarnings? = null,
    var previouslyClaimedMileStone: SessionLibMilestoneReward? = null,
    var errorMessage: String? = null,
) : SessionLibViewState {

    companion object {
        val defaultValue = SessionLibEarningUiState(
            loadingState = Pair(
                SessionLibAdvanceBaseViewModel.LoadingType.EMPTY_STATE,
                SessionLibAdvanceBaseViewModel.LoadingState.NONE
            ),
            sessionData = null,
            result = null,
            cycleAdsEarning = null,
            additionalData = null,
            previouslyClaimedMileStone = null,
            errorMessage = null,
        )
    }

    fun clearState() {
        loadingState = Pair(
            SessionLibAdvanceBaseViewModel.LoadingType.EMPTY_STATE,
            SessionLibAdvanceBaseViewModel.LoadingState.NONE
        )
    }
}
