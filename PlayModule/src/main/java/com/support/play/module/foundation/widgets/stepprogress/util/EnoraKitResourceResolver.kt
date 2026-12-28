package com.support.play.module.foundation.widgets.stepprogress.util

import android.content.Context
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat

internal object EnoraKitResourceResolver {
    @ColorInt
    fun provideColor(context: Context, @ColorRes colorRes: Int): Int =
        ContextCompat.getColor(context, colorRes)
}