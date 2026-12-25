package com.support.play.module.presentation.giveaway.model

import android.os.Parcelable
import com.support.play.module.toolkit.SessionLibViewUtil
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize
import kotlin.random.Random

@Parcelize
internal data class SessionLibReferralUser(
    @SerializedName("referralId") var id: String? = null,
    @SerializedName("username") var userName: String? = null,
    @SerializedName("registrationDate") var registrationDate: Long = 0L,
    @SerializedName("referralPhoto") var image: String? = null,
    @SerializedName("rewardCreditStats") var rewardCreditStats: CreditStatus = CreditStatus.PENDING,
    @SerializedName("referralReward") var credits: String? = null,
) : Parcelable {
    fun getName(): String? {
        return if (userName.isNullOrEmpty().not()) {
            userName
        } else {
            "Anonymous"
        }
    }

    fun getDate(): String? {
        return SessionLibViewUtil.getFormattedDate(time = registrationDate) ?: "00/00/0000"
    }

    fun getUserPhoto(): String? {
        if (image.isNullOrEmpty()) {
            image = "avatar_" + Random.nextInt(1, 20)
        }
        return image
    }

    enum class CreditStatus {
        @SerializedName("pending")
        PENDING,

        @SerializedName("credited")
        CREDITED
    }
}