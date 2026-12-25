package com.support.play.module.presentation.earning.model

import android.content.Context
import android.os.Parcelable
import androidx.annotation.Keep
import com.support.play.module.R
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.buildora.SessionLibManager.currencyDollar
import com.support.play.module.buildora.SessionLibManager.currencyUsd
import com.support.play.module.presentation.chest.model.SessionLibChestItem
import com.support.play.module.presentation.chest.model.SessionLibChestReward
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize
import java.util.Locale
import kotlin.math.ceil

@Keep
@Parcelize
data class SessionLibEarningData internal constructor(
    @SerializedName("_id") val sessionId: String? = null,
    @SerializedName("userId") val userId: String,
    @SerializedName("status") val status: SessionState? = null,
    @SerializedName("focusedTimeInSec") var focusedTimeInSec: Long = 0L,
    @SerializedName("maxFocusedTimeInSec") var maxFocusedTimeInSec: Long = 0L,
    @SerializedName("totalFocusedTimeInSec") var totalFocusedTimeInSec: Long = 0L,
    @SerializedName("focusedTimeInSecToday") var focusedTimeInSecToday: Long = 0L,
    @SerializedName("lastFocusedTimeInSec") var lastFocusedTimeInSec: Long = 0L,
    @SerializedName("currentLevel") val currentLevel: String = "1",
    @SerializedName("character") val character: String? = null,
    @SerializedName("currentEarningsData") val currentEarningsData: CurrentEarningsData,
    @SerializedName("timeLeftForNextLevelInSec") var timeLeftForNextLevelInSec: Long = 0L,
    @SerializedName("percentageLeftForNextLevel") val percentageLeftForNextLevel: Double = 0.0,
    @SerializedName("showSessionMilestoneReward") var shouldShowMilestoneCompletedReward: Boolean = false,
    @SerializedName("sessionMilestoneRewards") var dailySessionMilestone: List<SessionLibMilestone>? = null,
    @SerializedName("sessionMilestoneResetDurationInSec") val sessionMilestoneResetInterval: Long = 24,
    @SerializedName("currentChestData") val chestConfig: SessionLibChestItem? = null,
    @SerializedName("chestReward") val chestReward: SessionLibChestReward? = null,
    @SerializedName("chestRewardEarnedInSessionUSD") val chestRewardEarnedInSessionUSD: Float? = null,
    @SerializedName("milestoneRewardInSessionUSD") val milestoneRewardInSessionUSD: Float? = null,
) : Parcelable {

    fun getPercentageLeftForNextLevel(): String {
        return "$percentageLeftForNextLevel%"
    }

    var totalSpentSessionTime: Long
        get() = focusedTimeInSec
        set(value) {
            focusedTimeInSec = value
        }

    var timeLeftForNextLevel: Long
        get() = timeLeftForNextLevelInSec
        set(value) {
            timeLeftForNextLevelInSec = value
        }

    var totalSpentSessionTimeToday: Long
        get() = focusedTimeInSecToday
        set(value) {
            focusedTimeInSecToday = value
        }

    fun needToClaimMileStoneLevel(): Boolean {
        return if (dailySessionMilestone.isNullOrEmpty().not()) {
            dailySessionMilestone?.any { it.durationToCompleteMilestone <= totalSpentSessionTimeToday && it.isMilestoneCompleted.not() } == true
        } else {
            false
        }
    }

    fun getLevelUpLabelMin(context: Context): String {
        val minutes = "0"
        return "$minutes ${context.getString(R.string.session_lib_min)}"
    }

    fun getLevelUpLabelMiddle(context: Context): String {
        val minutes = ceil((maxFocusedTimeInSec / 60.0) / 2).toInt()
        return "$minutes ${context.getString(R.string.session_lib_min)}"
    }

    fun getLevelUpLabelMax(context: Context): String {
        val minutes = maxFocusedTimeInSec / 60
        return "$minutes ${context.getString(R.string.session_lib_min)}"
    }

    fun getCurrentLevelProgress(): Int {
        val level = currentLevel.toInt()
        val max = maxFocusedTimeInSec.toInt()
        val total = totalSpentSessionTime.toInt()

        return if (level <= 1) {
            total.coerceAtMost(max)
        } else {
            (total - max * (level - 1)).coerceIn(0, max)
        }
    }

    fun getTotalBalanceWithCurrency(): String {
        var amount = 0.0f
        if (SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true && currentEarningsData.hasValidNightSessionEarning()) {
            currentEarningsData.nightSessionEarningRewardInUSD?.let { value ->
                if (value.isNotEmpty() && value != "null") {
                    amount = value.toFloat()
                }
            }
        } else {
            currentEarningsData._earningInUSD?.let { value ->
                if (value.isNotEmpty() && value != "null") {
                    amount = value.toFloat()
                }
            }
        }
        currentEarningsData._earningInUSD?.let { value ->
            if (value.isNotEmpty() && value != "null") {
                amount = value.toFloat()
            }
        }
        chestRewardEarnedInSessionUSD?.let {
            amount = amount + it
        }
        milestoneRewardInSessionUSD?.let {
            amount = amount + it
        }
        return String.format(Locale.ENGLISH, "${currencyDollar()}%.4f", amount)
    }

    fun getChestRewardWithCurrency(): String {
        var amount = 0.0f
        chestRewardEarnedInSessionUSD?.let { value ->
            amount = value
        }
        return String.format(Locale.ENGLISH, "<b>${currencyDollar()}</b> %.4f", amount)
    }

    fun getMilestoneRewardWithCurrency(): String {
        var amount = 0.0f
        milestoneRewardInSessionUSD?.let { value ->
            amount = value
        }
        return String.format(Locale.ENGLISH, "<b>${currencyDollar()}</b> %.4f", amount)
    }

    fun hasLevelCompleted(): Boolean {
        val currentProgress = getCurrentLevelProgress()
        return if (currentProgress == 0 || maxFocusedTimeInSec == 0L) false
        else (currentProgress >= maxFocusedTimeInSec)
    }

    @Keep
    @Parcelize
    data class CurrentEarningsData(
        @SerializedName("earningInCredits") val earningInCredits: Double = 0.0,
        @SerializedName("earningInGivvyCoins") val earningInGivvyCoins: Double = 0.0,
        @SerializedName("earningInUSD") val _earningInUSD: String? = null,
        @SerializedName("earnedCharityPoints") val charityPoint: String? = null,
        @SerializedName("earningInUserCurrency") val earningInUserCurrency: String,
        @SerializedName("GCminingSpeedPerHour") val gCminingSpeedPerMin: String? = null,
        @SerializedName("shouldShowBigReward") val shouldShowBigReward: Boolean,
        @SerializedName("userCredits") val userCredits: Double = 0.0,
        @SerializedName("userCreditsInUSD") val userCreditsInUSD: Float = 0f,
        @SerializedName("userXP") var userXP: Long = 0,
        @SerializedName("userXPInUSD") var userXPInUSD: Float = 0f,
        @SerializedName("percentageLeftToCompleteGrowth") val earningPercentForACoin: Int = 0,
        @SerializedName("nightSessionRewardInCredits") var nightSessionRewardInCredits: Double = 0.0,
        @SerializedName("nightSessionEarningRewardInUSD") var nightSessionEarningRewardInUSD: String? = null,
    ) : Parcelable {

        fun getLeftGrowthPercentage(): String {
            return "$earningPercentForACoin%"
        }

        fun getEarningInGivvyCoins(): String {
            return "$earningInGivvyCoins"
        }

        fun getGcmSpeed(): String {
            return "${String.format(Locale.ENGLISH, "%.2f", gCminingSpeedPerMin?.toFloat())} GC/H"
        }

        fun getBalanceWithCurrency(): String {
            var amount = 0.0f
            _earningInUSD?.let { value ->
                if (value.isNotEmpty() && value != "null") {
                    amount = value.toFloat()
                }
            }
            return String.format(Locale.ENGLISH, "${currencyDollar()}%.4f", amount)
        }

        fun getBalanceWithCurrencyFormatted(shouldShowDollarSign: Boolean = false): String {
            var amount = 0.0f
            _earningInUSD?.let { value ->
                if (value.isNotEmpty() && value != "null") {
                    amount = value.toFloat()
                }
            }
            val currency = if (shouldShowDollarSign) currencyDollar() else currencyUsd()
            return String.format(Locale.ENGLISH, "<b>${currency}</b> %.4f", amount)
        }

        fun getNightSessionEarning(shouldShowDollarSign: Boolean = false): String {
            var amount = 0.0f
            nightSessionEarningRewardInUSD?.let { value ->
                if (value.isNotEmpty() && value != "null") {
                    amount = value.toFloat()
                }
            }
            val currency = if (shouldShowDollarSign) currencyDollar() else currencyUsd()
            return String.format(Locale.ENGLISH, "<b>${currency}</b> %.4f", amount)
        }

        fun hasValidNightSessionEarning(): Boolean {
            nightSessionEarningRewardInUSD?.let { value ->
                if (value.isNotEmpty() && value != "null") {
                    return true
                }
            }
            return false
        }
    }
}

enum class SessionState(val value: String) {
    @SerializedName("")
    NONE(""),

    @SerializedName("in_progress")
    IN_PROGRESS("in_progress"),

    @SerializedName("completed")
    COMPLETED("completed")
}
