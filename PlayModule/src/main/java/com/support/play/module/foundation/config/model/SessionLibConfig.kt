package com.support.play.module.foundation.config.model

import com.support.play.module.presentation.doublerevenue.model.SessionLibDoubleRevenueConfig
import com.support.play.module.presentation.nightsession.model.SessionLibNightSessionConfig
import com.google.gson.annotations.SerializedName

internal data class SessionLibConfig(
    @SerializedName("doubleRevenueConfig") var doubleRevenueConfig: SessionLibDoubleRevenueConfig? = null,
    @SerializedName("shouldShowOverlayMinimizeMode") var shouldShowOverlayMinimizeMode: Boolean = true,
    @SerializedName("nightSessionConfig") var nightSessionConfig: SessionLibNightSessionConfig? = null,
)


