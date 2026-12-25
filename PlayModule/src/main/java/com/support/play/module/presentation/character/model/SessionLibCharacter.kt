package com.support.play.module.presentation.character.model

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class SessionLibCharacter(
    @SerializedName("title") val title: String? = null,
    @SerializedName("character") val characterId: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("image") val image: Int? = null,
) : Parcelable
