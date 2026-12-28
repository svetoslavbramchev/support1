package com.support.play.module.presentation.discoverapps.model

import android.os.Parcelable
import androidx.databinding.BaseObservable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
internal data class EnoraKitDiscoverAppConfig(
    @SerializedName("title") var title: String? = null,
    @SerializedName("shouldShowFeature") var shouldShowFeature: Boolean = true,
    @SerializedName("shouldShowAdLabel") var canStartNightSession: Boolean = true,
    @SerializedName("newAppsList") var newAppsList: MutableList<EnoraKitDiscoverApp>? = null,
) : BaseObservable(), Parcelable {}