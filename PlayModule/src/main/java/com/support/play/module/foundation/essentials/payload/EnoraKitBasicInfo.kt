package com.support.play.module.foundation.essentials.payload

import com.support.play.module.presentation.valueboost.model.EnoraKitValueBoostConfig
import com.support.play.module.presentation.nightrealm.model.EnoraKitNightRealmConfig
import com.google.gson.annotations.SerializedName

internal data class EnoraKitBasicInfo(
    @SerializedName("doubleRevenueConfig") var doubleRevenueConfig: EnoraKitValueBoostConfig? = null,
    @SerializedName("shouldShowOverlayMinimizeMode") var shouldShowOverlayMinimizeMode: Boolean = true,
    @SerializedName("nightSessionConfig") var nightSessionConfig: EnoraKitNightRealmConfig? = null,
)


