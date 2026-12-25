package com.support.play.module.presentation.earning.model

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class SessionLibPendingRewardData(
    var title: String? = "",
    var subtitle: String? = "",
    var description: String? = "",
    var reward: String? = "",
    var earnedCredits: Int? = 0
) : Parcelable