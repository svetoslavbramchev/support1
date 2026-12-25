package com.support.play.module.presentation.chest.model

import android.content.Context
import android.os.Parcelable
import androidx.databinding.BaseObservable
import com.support.play.module.R
import com.support.play.module.buildora.SessionLibManager.currencyDollar
import com.support.play.module.foundation.extension.isNotNullOrEmpty
import com.support.play.module.toolkit.SessionLibViewUtil
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class SessionLibChestItem(
    @SerializedName("type", alternate = ["currentChestType"]) val type: Int = 0,
    @SerializedName("imageType", alternate = ["currentChestImageType"]) val imageType: String? = null,
    @SerializedName("name", alternate = ["currentChestName"]) val name: String? = null,
    @SerializedName("chancePercentage") val chancePercentage: String? = null,
    @SerializedName("requiredHourLabel") val requiredHourLabel: String? = null,
    @SerializedName("minRewardInUSD") val minRewardInUSD: String? = null,
    @SerializedName("maxRewardInUSD") val maxRewardInUSD: String? = null,
    @SerializedName("durationInSec") val durationInSec: Long = 0,
    @SerializedName("textLabel1") var textLabel1: String = "is Reached",
    @SerializedName("textLabel2") var textLabel2: String = "To unlock",
    @SerializedName("textLabel3") var textLabel3: String = "to new chest",
    @SerializedName("textLabel4") var textLabel4: String = "You got",
    @SerializedName("focusedTimeInSecToday") val focusedTimeInSecToday: Long = 0,
    @SerializedName("timeLeftToUnlockInSec") var timeLeftToUnlockInSec: Long = 0,
    @SerializedName("isChestClaimedToday") val isChestClaimedToday: Boolean = false,
    @SerializedName("lastChestRewardInUSD") val lastChestRewardInUSD: String? = null,
    @SerializedName("lastChestRewardType") val lastChestRewardType: Int = 0,
    @SerializedName("lastChestRewardName") val lastChestRewardName: String? = null,
    @SerializedName("lastChestRewardImageType") val lastChestRewardImageType: String? = null,
    @SerializedName("lastChestRewardDurationInSec") val lastChestRewardDurationInSec: Long = 0,
) : BaseObservable(), Parcelable {
    fun getEstimatedReward(): String {
        return "${currencyDollar()}$minRewardInUSD - ${currencyDollar()}$maxRewardInUSD"
    }

    fun getEarnedReward(): String {
        return if (isChestClaimedToday) "${currencyDollar()}$lastChestRewardInUSD" else getEstimatedReward()
    }

    fun getRemainingTime(): String {
        val remainingTime =
            if (isChestClaimedToday) timeLeftToUnlockInSec else (durationInSec - focusedTimeInSecToday)
        return SessionLibViewUtil.convertToHHMMSSLabel(remainingTime * 1000)
    }

    fun showTimeAndEarning(): String {
        return if (isChestClaimedToday) getEarnedReward()
        else SessionLibViewUtil.convertToHHMMSSLabel(focusedTimeInSecToday * 1000)
    }

    fun getSessionHourWithLabel(context: Context): String {
        val hours = getSessionHour()
        val label =
            if (hours > 1) context.getString(R.string.session_lib_hours) else context.getString(R.string.session_lib_hour)
        return "$hours $label"
    }

    fun getSessionHour(): Long {
        return if (isChestClaimedToday && lastChestRewardDurationInSec > 0) {
            lastChestRewardDurationInSec / 3600
        } else {
            durationInSec / 3600
        }
    }

    fun getMaxProgress(): Int {
        return if (isChestClaimedToday) {
            100
        } else {
            durationInSec.toInt()
        }
    }

    fun getCurrentProgress(): Int {
        return if (isChestClaimedToday) {
            100
        } else {
            focusedTimeInSecToday.toInt()
        }
    }

    fun getChestImage(): Int {
        return getChestImageBasedOnType(imageType ?: "1")
    }

    fun getChestImageBasedOnType(imageType: String): Int {
        return when (ChestImageType.from(imageType)) {
            ChestImageType.COMMON -> R.drawable.session_lib_ic_chest_common
            ChestImageType.RARE -> R.drawable.session_lib_ic_chest_rare
            ChestImageType.PREMIUM -> R.drawable.session_lib_ic_chest_premium
            ChestImageType.LEGENDARY -> R.drawable.session_lib_ic_chest_legendary
        }
    }

    fun getCurrentChestName(textLabel: String?): String {
        val chestName = if (isChestClaimedToday && lastChestRewardName.isNotNullOrEmpty()) {
            lastChestRewardName ?: ""
        } else {
            name ?: ""
        }
        return if (isChestClaimedToday) chestName.plus(" $textLabel") else chestName
    }

    fun getCurrentChestImage(): Int {
        return if (isChestClaimedToday && lastChestRewardImageType.isNotNullOrEmpty()) getChestImageBasedOnType(
            lastChestRewardImageType ?: imageType ?: "1"
        ) else getChestImage()
    }

    fun getRemainingTimeLabel(): String {
        return if (isChestClaimedToday) textLabel3 else textLabel2
    }

    enum class ChestImageType(val type: String?) {
        COMMON("1"), RARE("2"), PREMIUM("3"), LEGENDARY("4");

        companion object {
            fun from(type: String?): ChestImageType {
                return entries.find { it.type == type } ?: COMMON
            }
        }
    }
}
