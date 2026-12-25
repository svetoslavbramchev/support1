package com.support.play.module.presentation.giveaway.event


import androidx.paging.PagingData
import com.support.play.module.foundation.base.SessionLibViewIntent
import com.support.play.module.presentation.giveaway.model.SessionLibReferralsPage
import com.support.play.module.presentation.giveaway.model.SessionLibReferralUser

internal sealed class SessionLibGiveAwayEvent : SessionLibViewIntent {

    // Get Program info Events
    data class RequestMyReferralUsers(val isInitialLoad: Boolean) : SessionLibGiveAwayEvent()
    data class OnMyReferralPageDetailsAvailable(
        val programInfo: SessionLibReferralsPage.ReferralLibMyReferralPageDetails?,
        val myUser: SessionLibReferralUser?
    ) : SessionLibGiveAwayEvent()

    data class OnMyReferralListAvailable(
        val users: PagingData<SessionLibReferralUser>?,
    ) : SessionLibGiveAwayEvent()

    data class OnMyReferralPageDetailsFailure(val errorMessage: String?) :
        SessionLibGiveAwayEvent()


}