package com.support.play.module.foundation.entities

import androidx.annotation.Keep

@Keep
data class EnoraKitValueTrackingEvent internal constructor(
    val eventKey: String,
    val eventValue: String,
)
