package com.support.play.module.foundation.config.state

import com.support.play.module.foundation.base.SessionLibAdvanceBaseViewModel
import com.support.play.module.foundation.base.SessionLibViewState
import com.support.play.module.foundation.config.model.SessionLibConfig
import com.support.play.module.presentation.chest.model.SessionLibChestConfig
import com.support.play.module.presentation.giveaway.model.SessionLibGiveAwayConfig
import com.support.play.module.presentation.newappslist.model.SessionLibNewAppsConfig


internal data class SessionLibConfigUiState(
    val loadingState: Pair<SessionLibAdvanceBaseViewModel.LoadingType, SessionLibAdvanceBaseViewModel.LoadingState> = Pair(
        SessionLibAdvanceBaseViewModel.LoadingType.EMPTY_STATE,
        SessionLibAdvanceBaseViewModel.LoadingState.PROCESSING
    ),
    var sessionLibConfig: SessionLibConfig? = null,
    var newAppsConfig: SessionLibNewAppsConfig? = null,
    var chestConfig: SessionLibChestConfig? = null,
    var giveAwayConfig: SessionLibGiveAwayConfig? = null,
    val errorMessage: String? = null,

    ) : SessionLibViewState {
    companion object {
        val defaultValue = SessionLibConfigUiState(
            loadingState = Pair(
                SessionLibAdvanceBaseViewModel.LoadingType.EMPTY_STATE,
                SessionLibAdvanceBaseViewModel.LoadingState.PROCESSING
            ),
            sessionLibConfig = null,
            errorMessage = null,
            newAppsConfig = null,
            chestConfig = null,
            giveAwayConfig = null
        )
    }
}