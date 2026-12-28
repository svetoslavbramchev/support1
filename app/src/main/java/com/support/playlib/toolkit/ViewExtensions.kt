package com.support.playlib.toolkit

import android.content.res.Resources
import android.os.Build
import android.os.Build.VERSION.SDK_INT
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.Px
import androidx.core.view.marginBottom
import androidx.core.view.marginEnd
import androidx.core.view.marginLeft
import androidx.core.view.marginRight
import androidx.core.view.marginStart
import androidx.core.view.marginTop
import androidx.core.view.updatePaddingRelative

@ColorInt
fun View.getColor(@ColorRes colorRes: Int) = context.getColorCompat(colorRes)
fun View.getColorList(@ColorRes res: Int) = context.getColorListCompat(res)
fun View.getDrawable(@DrawableRes res: Int) = context.getDrawableCompat(res)

@ColorInt
fun View.getThemeColor(@AttrRes res: Int) = context.getThemeColor(res)
fun Int.toPx(): Int = (this * Resources.getSystem().displayMetrics.density).toInt()

fun View.handleVisualOverlaps(
    marginInsteadOfPadding: Boolean = true,
    gravity: Int,
    isLandScape: Boolean = false,
) {
    val marginTop = marginTop
    val marginBottom = marginBottom
    val marginLeft = marginLeft
    val marginRight = marginRight

    val paddingTop = paddingTop
    val paddingBottom = paddingBottom
    val paddingLeft = paddingLeft
    val paddingRight = paddingRight

    setOnApplyWindowInsetsListener { view, insets ->
        if (isActivated.not()) {
            val insetLeft = insets.systemWindowInsetLeft
            val insetRight = insets.systemWindowInsetRight
            val insetTop = insets.systemWindowInsetTop
            val insetBottom = insets.systemWindowInsetBottom

            if (isLandScape) {
                if (marginInsteadOfPadding) {
                    when (gravity) {
                        Gravity.TOP -> {
                            view.updateMargin(start = insetLeft + marginLeft)
                        }

                        Gravity.BOTTOM -> {
                            view.updateMargin(end = insetRight + marginRight)
                        }

                        else -> {
                            view.updateMargin(
                                start = insetLeft + marginLeft, end = insetRight + marginRight
                            )
                        }
                    }
                } else {
                    when (gravity) {
                        Gravity.TOP -> {
                            view.updatePaddingRelative(start = insetLeft + paddingLeft)
                        }

                        Gravity.BOTTOM -> {
                            view.updatePaddingRelative(end = insetRight + paddingRight)
                        }

                        else -> {
                            view.updatePaddingRelative(
                                start = insetLeft + paddingLeft, end = insetRight + paddingRight
                            )
                        }
                    }
                }
            } else {
                if (marginInsteadOfPadding) {
                    when (gravity) {
                        Gravity.TOP -> {
                            view.updateMargin(top = insetTop + marginTop)
                        }

                        Gravity.BOTTOM -> {
                            view.updateMargin(bottom = insetBottom + marginBottom)
                        }

                        else -> {
                            view.updateMargin(
                                top = insetTop + marginTop,
                                bottom = insetBottom + marginBottom
                            )
                        }
                    }
                } else {
                    when (gravity) {
                        Gravity.TOP -> {
                            view.updatePaddingRelative(top = insetTop + paddingTop)
                        }

                        Gravity.BOTTOM -> {
                            view.updatePaddingRelative(bottom = insetBottom + paddingBottom)
                        }

                        else -> {
                            view.updatePaddingRelative(
                                top = insetTop + paddingTop,
                                bottom = insetBottom + paddingBottom
                            )
                        }
                    }
                }
            }
            post { isActivated = true }
        }
        insets
    }
}

fun View.updateMargin(
    @Px top: Int = 0, @Px bottom: Int = 0, @Px start: Int = 0, @Px end: Int = 0,
) {
    val params = layoutParams as ViewGroup.MarginLayoutParams
    params.setMargins(
        if (start == 0) marginStart else start,
        if (top == 0) marginTop else top,
        if (end == 0) marginEnd else end,
        if (bottom == 0) marginBottom else bottom
    )
    layoutParams = params
}

fun View.hide() {
    visibility = View.GONE
}

fun View.show() {
    visibility = View.VISIBLE
}

fun View.invisible() {
    visibility = View.INVISIBLE
}

fun View.hapticFeedbackEnabled() {
    this.isHapticFeedbackEnabled = true
    if (SDK_INT >= Build.VERSION_CODES.P) {
        this.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_PRESS)
    } else {
        this.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }
}
