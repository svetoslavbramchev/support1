package com.support.play.module.foundation.model

import androidx.annotation.Keep

@Keep
data class LibMonetizationFirebaseEvent internal constructor(
    val eventKey: String,
    val eventValue: String,
)
