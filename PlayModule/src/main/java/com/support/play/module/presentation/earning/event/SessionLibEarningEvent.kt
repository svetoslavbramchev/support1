package com.support.play.module.presentation.earning.event

import com.support.play.module.foundation.base.SessionLibAdvanceBaseViewModel
import com.support.play.module.foundation.base.SessionLibViewIntent
import com.support.play.module.presentation.earning.model.SessionLibCycleAdsEarnings
import com.support.play.module.presentation.earning.model.SessionLibEarningData
import com.support.play.module.presentation.earning.model.SessionLibMilestoneReward
import com.google.gson.JsonObject

internal sealed class SessionLibEarningEvent : SessionLibViewIntent {
    // Get game info
    data class RequestOngoingSessionInfo(val wantToCreateSession: Boolean = false) :
        SessionLibEarningEvent()

    data class ResponseOngoingSessionInfo(
        val sessionData: SessionLibEarningData?,
        val additionalData: JsonObject?,
        val wantToCreateSession: Boolean = false
    ) : SessionLibEarningEvent()

    data class ResponseNewSessionInfo(
        val sessionData: SessionLibEarningData?,
        val additionalData: JsonObject?
    ) : SessionLibEarningEvent()

    data class RequestSyncFocusTime(val focusTimeInSec: String?) : SessionLibEarningEvent()
    data class ResponseSyncFocusTime(
        val sessionData: SessionLibEarningData?,
        val additionalData: JsonObject?
    ) : SessionLibEarningEvent()

    data class RequestEndSession(val focusTimeInSec: String?) : SessionLibEarningEvent()
    data class ResponseEndSession(
        val sessionData: SessionLibEarningData?,
        val additionalData: JsonObject?
    ) : SessionLibEarningEvent()

    data object RequestRewardForAd : SessionLibEarningEvent()
    data class ResponseRewardForAd(val reward: SessionLibCycleAdsEarnings?) :
        SessionLibEarningEvent()

    /*data class RequestUserStatistics(val focusTimeInSec: String?) : SessionEvent()
    data class ResponseUserStatistics(val userState: UserStatistics) : SessionEvent()*/
    data class ErrorSessionInfo(
        val loadingType: SessionLibAdvanceBaseViewModel.LoadingType,
        val errorMessage: String
    ) : SessionLibEarningEvent()

    data class OnSecurityException(
        val loadingType: SessionLibAdvanceBaseViewModel.LoadingType,
        val errorMessage: String
    ) : SessionLibEarningEvent()

    data class RequestClaimMilestoneLevel(val focusTimeInSec: String?) : SessionLibEarningEvent()
    data class ResponseMilestoneLevelClaimed(val milestoneReward: SessionLibMilestoneReward?) :
        SessionLibEarningEvent()


    data class RequestLevelUp(val currentLevel: String?) : SessionLibEarningEvent()
    data class ResponseLevelUp(
        val sessionData: SessionLibEarningData?,
        val additionalData: JsonObject?
    ) : SessionLibEarningEvent()
}