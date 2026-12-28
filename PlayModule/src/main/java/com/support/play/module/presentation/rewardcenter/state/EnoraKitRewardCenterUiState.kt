package com.support.play.module.presentation.rewardcenter.state

import androidx.paging.PagingData
import com.support.play.module.foundation.core.EnoraKitProCoreViewModel
import com.support.play.module.foundation.core.EnoraKitViewState
import com.support.play.module.presentation.rewardcenter.model.EnoraKitInviteScreen
import com.support.play.module.presentation.rewardcenter.model.EnoraKitInviteUser


internal data class EnoraKitRewardCenterUiState(
    val loadingState: Pair<EnoraKitProCoreViewModel.LoadingType, EnoraKitProCoreViewModel.LoadingState> = Pair(
        EnoraKitProCoreViewModel.LoadingType.EMPTY_STATE,
        EnoraKitProCoreViewModel.LoadingState.PROCESSING
    ),
    val users: PagingData<EnoraKitInviteUser>? = null,
    val leaderboardProgramInfo: EnoraKitInviteScreen.ReferralLibMyReferralPageDetails? = null,
    val errorMessage: String? = null,

    ) : EnoraKitViewState {
    companion object {
        val defaultValue = EnoraKitRewardCenterUiState(
            loadingState = Pair(
                EnoraKitProCoreViewModel.LoadingType.EMPTY_STATE,
                EnoraKitProCoreViewModel.LoadingState.PROCESSING
            ),
            users = null,
            leaderboardProgramInfo = null,
            errorMessage = null
        )
    }
}