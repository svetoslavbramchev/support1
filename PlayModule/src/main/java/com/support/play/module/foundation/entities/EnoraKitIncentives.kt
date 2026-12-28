package com.support.play.module.foundation.entities

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class EnoraKitIncentives internal constructor(
    @SerializedName("earnCredits")
    var earnCredits: Double = 0.0,
    @SerializedName("credits")
    var credits: Double = 0.0,
    @SerializedName("percentOfMinCashOut")
    var percentOfMinCashOut: Double = 0.0,
    @SerializedName("userBalance")
    var userBalance: Double = 0.0,
    var userBalanceDouble: Double = 0.0,
    @SerializedName("timestampForDailyGift")
    var timestampForDailyGift: Long = 0L,
) : Parcelable {

}