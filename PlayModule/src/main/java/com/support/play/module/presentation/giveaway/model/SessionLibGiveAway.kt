package com.support.play.module.presentation.giveaway.model

import android.os.Parcelable
import androidx.databinding.BaseObservable
import com.support.play.module.toolkit.SessionLibViewUtil
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
internal data class SessionLibGiveAway(
    @SerializedName("prize") var prize: String? = "0.00",
    @SerializedName("mileseconds") var timeLeftToUnlockInSec: Long = 0,
    @SerializedName("currentEntries") var currentEntries: Long = 0,
    @SerializedName("userEntries") var userEntries: Long = 0,
    @SerializedName("winnerName") val winnerName: String = "",
    @SerializedName("startDate") var startDate: Long = 0,
    @SerializedName("endDate") var endDate: Long = 0,
) : BaseObservable(), Parcelable {
    fun getRemainingTime(): String {
        return SessionLibViewUtil.convertToHHMMSS(timeLeftToUnlockInSec)
    }

    fun getWinningDate(): String {
        return SessionLibViewUtil.getFormattedDate(time = endDate) ?: "00/00/0000"
    }
}