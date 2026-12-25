package com.support.play.module.presentation.chest.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class SessionLibChestReward(
    @SerializedName("currentChestType") val currentChestType: Int = 0,
    @SerializedName("isChestClaimedToday") val isChestClaimedToday: Boolean = false,
    @SerializedName("lastChestRewardInCredits") val lastChestRewardInCredits: Double = 0.0,
) : Parcelable
