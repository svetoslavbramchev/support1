package com.support.play.module.presentation.giveaway.model

import android.content.Context
import android.os.Parcelable
import android.text.SpannableStringBuilder
import android.text.Spanned
import androidx.databinding.BaseObservable
import com.support.play.module.R
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.foundation.extension.formatCamelCase
import com.support.play.module.foundation.extension.getColorFromAttr
import com.support.play.module.foundation.extension.getFontFromAttr
import com.support.play.module.foundation.extension.isNotNullOrEmpty
import com.support.play.module.foundation.extension.setColoredTextFromHtml
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
internal data class SessionLibGiveAwayInfo(
    @SerializedName("shouldShowFeature") var shouldShowFeature: Boolean = true,
    @SerializedName("title") var title: String? = "Give away",
    @SerializedName("labelWin") var labelWin: String? = "Chance to win",
    @SerializedName("homePageButtonText") var homePageButtonText: String? = "Invite Now",
    @SerializedName("buttonText") var buttonText: String? = "Invite Friends",
    @SerializedName("subTitle") var subTitle: String? = "Refer a friend & earn a Ticket",
    @SerializedName("description") var description: String? = "Refer a friend, <b>earn $0.10 instantly</b>, plus 15% of their lifetime earnings. Share with friends, watch rewards grow!",
    @SerializedName("labelVerifiedUser") var labelVerifiedUser: String = "Those must be verified referrals.",
    @SerializedName("shareLinkMessage") var shareLinkMessage: String? = "Join the app with my referral code and enjoy amazing benefits!",
    @SerializedName("referralCode") var referralCode: String? = null,
    @SerializedName("appName") var appName: String? = null,
    @SerializedName("noFriendsAvailableMessage") var noFriendsAvailableMessage: String? = "Your list is empty. Don't waste time—invite your friends and start earning now!",
) : BaseObservable(), Parcelable {

    fun getFormattedDescription(context: Context): Spanned {
        description?.let { source ->
            if (source.isNotNullOrEmpty()) {
                return source.setColoredTextFromHtml(
                    color = context.getColorFromAttr(R.attr.sessionLibHighlightPrimaryColor),
                    colorAlt = context.getColorFromAttr(R.attr.sessionLibHighlightSecondaryColor),
                    typeface = context.getFontFromAttr(R.attr.sessionLibHighlightBoldFontFamily)
                )
            }
        }
        return SpannableStringBuilder("")
    }

    fun getFormattedAppName(): String {
        return appName.takeUnless { it.isNullOrEmpty() }
            ?: SessionLibManager.baseAppName.formatCamelCase()
    }
}