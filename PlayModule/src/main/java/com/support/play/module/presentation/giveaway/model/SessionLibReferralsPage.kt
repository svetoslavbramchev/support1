package com.support.play.module.presentation.giveaway.model

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
internal data class SessionLibReferralsPage(
    @SerializedName("pageTitle")
    var pageTile: String? = null,
    var pageSubTitle: String? = null,
    var pageDescription: String? = null,
    var noReferralSubTitle: String? = null,
    var noReferralErrorMessage: String? = null,
    var infoPageTitle: String? = null,
    var infoPageSubTitle: String? = null,
    var infoPageDescription: String? = null,
    var users: MutableList<SessionLibReferralUser>? = null

) {
    fun getMyReferralPageDetails(): ReferralLibMyReferralPageDetails {
        return ReferralLibMyReferralPageDetails(
            pageTile = pageTile,
            pageSubTitle = pageSubTitle,
            pageDescription = pageDescription,
            noReferralSubTitle = noReferralSubTitle,
            noReferralErrorMessage = noReferralErrorMessage,
            infoPageTitle = infoPageTitle,
            infoPageSubTitle = infoPageSubTitle,
            infoPageDescription = infoPageDescription
        )
    }

    @Keep
    inner class ReferralLibMyReferralPageDetails(
        var pageTile: String? = null,
        var pageSubTitle: String? = null,
        var pageDescription: String? = null,
        var noReferralSubTitle: String? = null,
        var noReferralErrorMessage: String? = null,
        var infoPageTitle: String? = null,
        var infoPageSubTitle: String? = null,
        var infoPageDescription: String? = null
    )
}
