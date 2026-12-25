package com.support.play.module.presentation.earning.model

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize
import java.util.concurrent.TimeUnit

@Keep
@Parcelize
data class SessionLibMilestone internal constructor(
    @SerializedName("durationInSec") val durationToCompleteMilestone: Long = 0L,
    @SerializedName("rewardInCredits") val rewardForMilestoneInCredits: Double = 0.0,
    @SerializedName("rewardInUSD") val rewardForMilestoneInUSD: String = "",
    @SerializedName("isRewarded") var isMilestoneCompleted: Boolean = false,
    @SerializedName("totalDurationInSec") val totalDurationInSec: Long = 0L,
) : Parcelable {

    fun getStepName(): String {
        return TimeUnit.SECONDS.toHours(durationToCompleteMilestone).toString().plus("h")
    }

    fun getCurrentStepsProgress(currentSpentTime: Long): Int {
        if (currentSpentTime < this.durationToCompleteMilestone) {
            val currentStepTime = durationToCompleteMilestone.minus(currentSpentTime)
            return totalDurationInSec.minus(currentStepTime).toInt()
        } else {
            return totalDurationInSec.toInt()
        }
    }
}

internal enum class MilestoneViewType {
    NORMAL_SESSION, NIGHT_SESSION
}