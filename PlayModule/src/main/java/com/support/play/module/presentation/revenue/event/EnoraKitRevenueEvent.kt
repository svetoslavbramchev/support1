package com.support.play.module.presentation.revenue.event

import com.support.play.module.foundation.core.EnoraKitProCoreViewModel
import com.support.play.module.foundation.core.EnoraKitViewIntent
import com.support.play.module.presentation.revenue.model.EnoraKitOrbitAdsRevenue
import com.support.play.module.presentation.revenue.model.EnoraKitRevenueData
import com.support.play.module.presentation.revenue.model.EnoraKitJourneyReward
import com.google.gson.JsonObject

internal sealed class EnoraKitRevenueEvent : EnoraKitViewIntent {
    // Get game info
    data class RequestOngoingSessionInfo(val wantToCreateSession: Boolean = false) :
        EnoraKitRevenueEvent()

    data class ResponseOngoingSessionInfo(
        val sessionData: EnoraKitRevenueData?,
        val additionalData: JsonObject?,
        val wantToCreateSession: Boolean = false
    ) : EnoraKitRevenueEvent()

    data class ResponseNewSessionInfo(
        val sessionData: EnoraKitRevenueData?,
        val additionalData: JsonObject?
    ) : EnoraKitRevenueEvent()

    data class RequestSyncFocusTime(val focusTimeInSec: String?) : EnoraKitRevenueEvent()
    data class ResponseSyncFocusTime(
        val sessionData: EnoraKitRevenueData?,
        val additionalData: JsonObject?
    ) : EnoraKitRevenueEvent()

    data class RequestEndSession(val focusTimeInSec: String?) : EnoraKitRevenueEvent()
    data class ResponseEndSession(
        val sessionData: EnoraKitRevenueData?,
        val additionalData: JsonObject?
    ) : EnoraKitRevenueEvent()

    data object RequestRewardForAd : EnoraKitRevenueEvent()
    data class ResponseRewardForAd(val reward: EnoraKitOrbitAdsRevenue?) :
        EnoraKitRevenueEvent()

    /*data class RequestUserStatistics(val focusTimeInSec: String?) : SessionEvent()
    data class ResponseUserStatistics(val userState: UserStatistics) : SessionEvent()*/
    data class ErrorSessionInfo(
        val loadingType: EnoraKitProCoreViewModel.LoadingType,
        val errorMessage: String
    ) : EnoraKitRevenueEvent()

    data class OnSecurityException(
        val loadingType: EnoraKitProCoreViewModel.LoadingType,
        val errorMessage: String
    ) : EnoraKitRevenueEvent()

    data class RequestClaimMilestoneLevel(val focusTimeInSec: String?) : EnoraKitRevenueEvent()
    data class ResponseMilestoneLevelClaimed(val milestoneReward: EnoraKitJourneyReward?) :
        EnoraKitRevenueEvent()


    data class RequestLevelUp(val currentLevel: String?) : EnoraKitRevenueEvent()
    data class ResponseLevelUp(
        val sessionData: EnoraKitRevenueData?,
        val additionalData: JsonObject?
    ) : EnoraKitRevenueEvent()
}