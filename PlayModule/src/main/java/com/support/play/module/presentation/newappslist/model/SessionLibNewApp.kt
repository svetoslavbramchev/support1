package com.support.play.module.presentation.newappslist.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
internal data class SessionLibNewApp(
    @SerializedName("appName") val appName: String? = null,
    @SerializedName("packageName") val packageName: String? = null,
    @SerializedName("realName") val realName: String? = null,
    @SerializedName("logo") val logo: String? = null,
    @SerializedName("url") val url: String? = null,
    @SerializedName("rating") val rating: Float = 0.0f,
    @SerializedName("price") val price: String = "AD",
) : Parcelable
