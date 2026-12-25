package com.support.play.module.presentation.earning.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
internal data class SessionLibMilestoneReward(
    @SerializedName("userCredits") var userCredits: Double = 0.0,
    @SerializedName("userCreditsInUSD") var userCreditsInUSD: Float = 0f,
    @SerializedName("rewardInCredits") var milestoneRewardInCredits: Double = 0.0,
    @SerializedName("durationInSec") var milestoneLevelDuration: Long = 0L,
    @SerializedName("rewardInUSD") var milestoneRewardInUSD: String = "",
) : Parcelable{}
