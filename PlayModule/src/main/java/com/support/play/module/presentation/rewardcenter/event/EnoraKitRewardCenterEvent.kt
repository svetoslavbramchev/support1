package com.support.play.module.presentation.rewardcenter.event


import androidx.paging.PagingData
import com.support.play.module.foundation.core.EnoraKitViewIntent
import com.support.play.module.presentation.rewardcenter.model.EnoraKitInviteScreen
import com.support.play.module.presentation.rewardcenter.model.EnoraKitInviteUser

internal sealed class EnoraKitRewardCenterEvent : EnoraKitViewIntent {

    // Get Program info Events
    data class RequestMyReferralUsers(val isInitialLoad: Boolean) : EnoraKitRewardCenterEvent()
    data class OnMyReferralPageDetailsAvailable(
        val programInfo: EnoraKitInviteScreen.ReferralLibMyReferralPageDetails?,
        val myUser: EnoraKitInviteUser?
    ) : EnoraKitRewardCenterEvent()

    data class OnMyReferralListAvailable(
        val users: PagingData<EnoraKitInviteUser>?,
    ) : EnoraKitRewardCenterEvent()

    data class OnMyReferralPageDetailsFailure(val errorMessage: String?) :
        EnoraKitRewardCenterEvent()


}