package com.support.play.module.foundation.model

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class SessionLibUserInfo(
    @SerializedName(value = "id", alternate = ["_id"]) var userId: String? = null,
    @SerializedName("username") var userName: String? = null,
    @SerializedName("email") var email: String? = null,
    @SerializedName("showCycleAds") var showCycleAds: Boolean = false,
    @SerializedName("canUseTransparentOverlay") var canUseTransparentOverlay: Boolean = false,
    @SerializedName("isOnProduction") var isOnProduction: Boolean = false,
    @Transient var dailyEarningLimitReached: Boolean = false,
    var xpCurrencyValue: String = "XP",
    var usdCurrencyValue: String = "USD",
)
