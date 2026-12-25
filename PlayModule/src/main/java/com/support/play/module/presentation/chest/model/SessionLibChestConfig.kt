package com.support.play.module.presentation.chest.model

import android.os.Parcelable
import androidx.databinding.BaseObservable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class SessionLibChestConfig(
    @SerializedName("title") var title: String? = null,
    @SerializedName("textLabel1") var textLabel1: String = "is Reached",
    @SerializedName("textLabel2") var textLabel2: String = "To unlock",
    @SerializedName("textLabel3") var textLabel3: String = "to new chest",
    @SerializedName("textLabel4") var textLabel4: String = "You got",
    @SerializedName("textLabel5") var textLabel5: String = "Time remaining",
    @SerializedName("textLabel6") var textLabel6: String = "Total Time",
    @SerializedName("textLabel7") var textLabel7: String = "Keep playing to unlock!",
    @SerializedName("textLabel8") var textLabel8: String = "You will receive a new chest after",
    @SerializedName("textLabel9") var textLabel9: String = "Chest",
    @SerializedName("textLabel10") var textLabel10: String = "Types",
    @SerializedName("featureUnavailableTitle") var featureUnavailableTitle: String = "The chest will be",
    @SerializedName("featureUnavailableSubTitle") var featureUnavailableSubTitle: String = "Available soon",
    @SerializedName("shouldShowFeature") var shouldShowFeature: Boolean = false,
    @SerializedName("shouldShowDefaultView") var shouldShowDefaultView: Boolean = false,
    @SerializedName("chestRewardData") var chestRewardData: SessionLibChestItem? = null,
    @SerializedName("chestRewardList") var chestRewardList: MutableList<SessionLibChestItem>? = null,
) : BaseObservable(), Parcelable {
    fun getRemainingTimeLabel(): String {
        return if (chestRewardData?.isChestClaimedToday == true) textLabel3 else textLabel2
    }

    fun getHeaderLabel(): String {
        return if (chestRewardData?.isChestClaimedToday == true) textLabel4 else textLabel6
    }

    fun getEarningInstruction(): String {
        return if (chestRewardData?.isChestClaimedToday == false) textLabel7 else textLabel8.plus(" ${chestRewardData?.getRemainingTime()}")
    }

    fun isChestClaimedToday(): Boolean {
        return chestRewardData?.isChestClaimedToday ?: false
    }

    fun getChestType1() = getChestType(0)

    fun getChestType2() = getChestType(1)

    fun getChestType3() = getChestType(2)

    fun getChestType4() = getChestType(3)

    fun getChestType(index: Int): SessionLibChestItem? {
        return chestRewardList?.getOrNull(index)
    }
}