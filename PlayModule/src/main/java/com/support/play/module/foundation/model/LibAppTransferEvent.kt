package com.support.play.module.foundation.model

import androidx.annotation.Keep

@Keep
data class LibAppTransferFirebaseEvent internal constructor(
    val eventKey: String,
    val eventValue: String,
)
