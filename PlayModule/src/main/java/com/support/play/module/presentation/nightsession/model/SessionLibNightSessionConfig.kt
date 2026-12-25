package com.support.play.module.presentation.nightsession.model

import android.content.Context
import android.os.Parcelable
import android.text.SpannableStringBuilder
import android.text.Spanned
import androidx.databinding.BaseObservable
import com.support.play.module.R
import com.support.play.module.foundation.extension.getColorFromAttr
import com.support.play.module.foundation.extension.getFontFromAttr
import com.support.play.module.foundation.extension.isNotNullOrEmpty
import com.support.play.module.foundation.extension.setColoredTextFromHtml
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
internal data class SessionLibNightSessionConfig(
    @SerializedName("title") var title: String? = null,
    @SerializedName("sessionTitle") var sessionTitle: String? = null,
    @SerializedName("sessionDescription") var sessionDescription: String? = null,
    @SerializedName("chargeUpTitle") var chargeUpTitle: String? = null,
    @SerializedName("chargeUpDescription") var chargeUpDescription: String? = null,
    @SerializedName("doubleEarningTitle") var doubleEarningTitle: String? = null,
    @SerializedName("doubleEarningDescription") var doubleEarningDescription: String? = null,
    @SerializedName("buttonText") var buttonText: String? = null,
    @SerializedName("buttonSubText") var buttonSubText: String? = null,
    @SerializedName("buttonSubWithAdLabelText") var buttonSubWithAdLabelText: String = "2X your earnings - Ad plays on start",
    @SerializedName("sessionPageDescription") var sessionPageDescription: String? = null,
    @SerializedName("sessionEndMessage") var sessionEndMessage: String? = null,
    @SerializedName("sessionRewardMessage") var sessionRewardMessage: String? = null,
    @SerializedName("earnedPercentage") var earnedPercentage: Int = 50,
    @SerializedName("shouldShowNightSessionFeature") var shouldShowNightSessionFeature: Boolean = true,
    @SerializedName("shouldDialogCancelable") var shouldDialogCancelable: Boolean = false,
    @SerializedName("shouldShowCloseIcon") var shouldShowCloseIcon: Boolean = false,
    @SerializedName("canStartNightSession") var canStartNightSession: Boolean = false,
    @SerializedName("sessionNotAvailableMessage") var sessionNotAvailableMessage: String? = null,
) : BaseObservable(), Parcelable {

    fun getFormattedSessionTitle(context: Context): Spanned {
        sessionTitle?.let { source ->
            if (source.isNotNullOrEmpty()) {
                return source.setColoredTextFromHtml(
                    color = context.getColorFromAttr(R.attr.sessionLibHighlightPrimaryColor)
                )
            }
        }
        return SpannableStringBuilder("")
    }

    fun getFormattedSessionDescription(context: Context): Spanned {
        sessionDescription?.let { source ->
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

    fun getFormattedChargeUpTitle(context: Context): Spanned {
        chargeUpTitle?.let { source ->
            if (source.isNotNullOrEmpty()) {
                return source.setColoredTextFromHtml(
                    color = context.getColorFromAttr(R.attr.sessionLibHighlightPrimaryColor)
                )
            }
        }
        return SpannableStringBuilder("")
    }

    fun getFormattedChargeUpDescription(context: Context): Spanned {
        chargeUpDescription?.let { source ->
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

    fun getFormattedDoubleEarningTitle(context: Context): Spanned {
        doubleEarningTitle?.let { source ->
            if (source.isNotNullOrEmpty()) {
                return source.setColoredTextFromHtml(
                    color = context.getColorFromAttr(R.attr.sessionLibHighlightPrimaryColor)
                )
            }
        }
        return SpannableStringBuilder("")
    }

    fun getFormattedDoubleEarningDescription(context: Context): Spanned {
        doubleEarningDescription?.let { source ->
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

    companion object {
        fun getStaticData(): SessionLibNightSessionConfig {
            return SessionLibNightSessionConfig(
                title = "Night Session",
                sessionTitle = "Earn More\n<b>While You Sleep</b>",
                sessionDescription = "<b>Turn your nights into profit: </b><c>Earn 2x</c> more while you sleep and wake up to a <c>bigger reward</c>. The Night Session runs from <c>8:00 PM to 8:00 AM</c>.",
                chargeUpTitle = "<b>Charge up</b>\nand earn 15% more",
                chargeUpDescription = "If you keep your <b>phone Charging</b> in during the Night Session, your <b>earnings will automatically increase by an</b> <c>additional 15%</c>",
                doubleEarningTitle = "Double\nYour Earnings",
                doubleEarningDescription = "Complete a <b>5-hour Night Session</b> and we’ll <c>double everything</c> you Have earned <b>including the bonuses</b> above And the best part? <b>It all happens while you sleep!</b>",
                buttonText = "Night Session",
                buttonSubText = "Double your earnings",
                sessionPageDescription = "Complete 5 hours\nand double Your rewards",
                sessionEndMessage = "Are you sure you want to stop your session before completing 5 hours? If yes, you will lose your extra 50% more earnings.",
                sessionRewardMessage = "Great job! Your session is complete and as a bonus, you've earned 50% more than usual. Keep it up!",
                sessionNotAvailableMessage = "Night session is currently unavailable. It will be available from 8:00 PM to 8:00 AM",
                earnedPercentage = 50,
                shouldShowNightSessionFeature = true,
                shouldDialogCancelable = false,
                shouldShowCloseIcon = false,
            )
        }
    }
}