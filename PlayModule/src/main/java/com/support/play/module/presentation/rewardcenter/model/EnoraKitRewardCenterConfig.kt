package com.support.play.module.presentation.rewardcenter.model

import android.os.Parcelable
import androidx.databinding.BaseObservable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
internal data class EnoraKitRewardCenterConfig(
    @SerializedName("currentGiveaway") var currentGiveaway: EnoraKitRewardCenter? = null,
    @SerializedName("giveAwayAdditionalData") var giveAwayAdditionalData: EnoraKitRewardCenterInfo? = null,
    @SerializedName("pastGiveaways") var pastGiveaways: MutableList<EnoraKitRewardCenter>? = null,
    @SerializedName("verifiedReferralUserList") var verifiedReferralUserList: MutableList<EnoraKitInviteUser>? = null,
) : BaseObservable(), Parcelable {


}