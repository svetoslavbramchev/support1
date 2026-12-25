package com.support.play.module.presentation.giveaway.state

import androidx.paging.PagingData
import com.support.play.module.foundation.base.SessionLibAdvanceBaseViewModel
import com.support.play.module.foundation.base.SessionLibViewState
import com.support.play.module.presentation.giveaway.model.SessionLibReferralsPage
import com.support.play.module.presentation.giveaway.model.SessionLibReferralUser


internal data class SessionLibGiveAwayUiState(
    val loadingState: Pair<SessionLibAdvanceBaseViewModel.LoadingType, SessionLibAdvanceBaseViewModel.LoadingState> = Pair(
        SessionLibAdvanceBaseViewModel.LoadingType.EMPTY_STATE,
        SessionLibAdvanceBaseViewModel.LoadingState.PROCESSING
    ),
    val users: PagingData<SessionLibReferralUser>? = null,
    val leaderboardProgramInfo: SessionLibReferralsPage.ReferralLibMyReferralPageDetails? = null,
    val errorMessage: String? = null,

    ) : SessionLibViewState {
    companion object {
        val defaultValue = SessionLibGiveAwayUiState(
            loadingState = Pair(
                SessionLibAdvanceBaseViewModel.LoadingType.EMPTY_STATE,
                SessionLibAdvanceBaseViewModel.LoadingState.PROCESSING
            ),
            users = null,
            leaderboardProgramInfo = null,
            errorMessage = null
        )
    }
}