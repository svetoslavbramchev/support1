package com.support.play.module.presentation.giveaway.model

import android.os.Parcelable
import androidx.databinding.BaseObservable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
internal data class SessionLibGiveAwayConfig(
    @SerializedName("currentGiveaway") var currentGiveaway: SessionLibGiveAway? = null,
    @SerializedName("giveAwayAdditionalData") var giveAwayAdditionalData: SessionLibGiveAwayInfo? = null,
    @SerializedName("pastGiveaways") var pastGiveaways: MutableList<SessionLibGiveAway>? = null,
    @SerializedName("verifiedReferralUserList") var verifiedReferralUserList: MutableList<SessionLibReferralUser>? = null,
) : BaseObservable(), Parcelable {


}