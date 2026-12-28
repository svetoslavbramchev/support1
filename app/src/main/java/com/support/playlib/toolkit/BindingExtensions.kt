package com.support.playlib.toolkit

import android.graphics.Outline
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatRadioButton
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.view.marginTop
import androidx.databinding.BindingAdapter
import com.support.playlib.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.text.DecimalFormat
import java.util.Locale


object BindingExtensions {
    @JvmStatic
    @BindingAdapter(value = ["android:isVisible"], requireAll = false)
    fun isVisible(view: View, isVisible: Boolean) {
        if (isVisible) {
            view.visibility = View.VISIBLE
        } else {
            view.visibility = View.GONE
        }
    }

    @JvmStatic
    @BindingAdapter(value = ["android:isInVisible"], requireAll = false)
    fun isInVisible(view: View, isInVisible: Boolean) {
        if (isInVisible) {
            view.visibility = View.INVISIBLE
        } else {
            view.visibility = View.VISIBLE
        }
    }

    @JvmStatic
    @BindingAdapter(value = ["android:isGone"], requireAll = false)
    fun isGone(view: View, isGone: Boolean) {
        if (isGone) {
            view.visibility = View.GONE
        } else {
            view.visibility = View.VISIBLE
        }
    }

    @JvmStatic
    @BindingAdapter(value = ["android:isInvisible"], requireAll = false)
    fun isInvisible(view: View, isInvisible: Boolean) {
        if (isInvisible) {
            view.visibility = View.INVISIBLE
        } else {
            view.visibility = View.VISIBLE
        }
    }

    @JvmStatic
    @BindingAdapter(value = ["android:isSelected"], requireAll = false)
    fun isSelected(view: View, isSelected: Boolean) {
        view.isSelected = isSelected
    }

    @JvmStatic
    @BindingAdapter(value = ["android:setImageSelector"], requireAll = false)
    @Suppress("unused")
    fun setImageSelector(view: ImageView, isSelected: Boolean) {
        if (isSelected) ViewHelper.setImageButtonSelector(view)
    }

    @JvmStatic
    @BindingAdapter(value = ["android:setBounceSelector"], requireAll = false)
    @Suppress("unused")
    fun setBounceSelector(view: View, isSelected: Boolean) {
        if (isSelected) ViewHelper.setBounceButtonSelector(view)
    }

    @JvmStatic
    @BindingAdapter(value = ["android:setButtonSelector"], requireAll = false)
    @Suppress("unused")
    fun setButtonSelector(view: View, isSelected: Boolean) {
        if (isSelected) ViewHelper.setButtonSelector(view)
    }

    @JvmStatic
    @BindingAdapter(value = ["android:setTextViewSelector"], requireAll = false)
    @Suppress("unused")
    fun setTextViewSelector(view: View, isSelected: Boolean) {
        if (isSelected) ViewHelper.setTextViewSelector(view)
    }

    @JvmStatic
    @BindingAdapter(value = ["android:setDisabled", "android:setDisabledAlpha"], requireAll = false)
    fun setDisabled(view: View, isDisable: Boolean, disabledAlpha: Float) {
        if (isDisable.not()) {
            view.alpha = disabledAlpha
        } else {
            view.alpha = 1.0f
        }
    }

    @JvmStatic
    @BindingAdapter(value = ["android:setValue"], requireAll = false)
    fun setValue(view: View, value: String?) {
        if (value != null) {
            when (view) {
                is MaterialButton -> {
                    view.text = value
                }

                is AppCompatRadioButton -> {
                    view.text = value
                }

                is Button -> {
                    view.text = value
                }

                is TextInputEditText -> {
                    view.setText(value)
                }

                is AppCompatTextView -> {
                    view.text = value
                }

                is EditText -> {
                    view.setText(value)
                }

                is TextView -> {
                    view.text = value
                }

            }
        } else {
            when (view) {
                is TextView -> {
                    view.text = ""
                }
            }
        }
    }

    @JvmStatic
    @BindingAdapter(value = ["android:setNumberPattern"], requireAll = false)
    fun setNumberPattern(textView: TextView, value: String?) {
        value?.let {
            if ((it == "null").not()) {
                val str = it.split(".")[0]
                val pattern: StringBuilder = StringBuilder(str.reversed())
                for (i in pattern.length downTo 1) {
                    if (i % 3 == 0) {
                        pattern.insert(i, " ")
                    } else {
                        pattern.insert(i, "")
                    }
                }
                textView.text = pattern.reverse().toString().trim()
            }
        }
    }

    @JvmStatic
    @BindingAdapter(
        value = ["android:setNumberPattern", "android:setNumericPatternType", "android:setNumericPatternPostFix"],
        requireAll = false
    )
    fun setNumberPattern(
        textView: TextView,
        value: String?,
        patterns: String? = null,
        postfix: String? = null,
    ) {

        val patternValue = if (patterns.isNullOrEmpty()) " " else patterns
        value?.let {
            if ((it == "null").not()) {
                val numericString = when {
                    it.contains("K", ignoreCase = true) -> {
                        it.replace("k", "000")
                    }

                    it.contains("M", ignoreCase = true) -> {
                        it.replace("M", "000000")
                    }

                    it.contains("B", ignoreCase = true) -> {
                        it.replace("B", "000000000")
                    }

                    else -> {
                        it
                    }
                }
                var formattedString = DecimalFormat("#,###.##").format(numericString.toDouble())
                formattedString = formattedString.replace(",", patternValue)
                textView.text = (postfix ?: "").plus(formattedString.trim())
            }
        }
    }

    @JvmStatic
    @BindingAdapter(
        value = ["android:setNumericAdverb", "android:setDecimalScale"], requireAll = false
    )
    fun setNumericAdverb(
        textView: TextView,
        actualValue: Double,
        decimalScale: String?,
    ) {
        val formattedString =
            DecimalFormat(decimalScale ?: "###,###,###,###,###").format(actualValue)
        textView.text = formattedString
    }


    @JvmStatic
    @BindingAdapter(value = ["android:setTimer"], requireAll = false)
    fun setTimer(textView: TextView, seconds: Long) {
        var seconds = seconds
        seconds /= 1000
        val s = seconds % 60
        val m = seconds / 60 % 60
        val h = seconds / (60 * 60) % 24
        val d = seconds / (60 * 60 * 24) % 365
        textView.text = if (h > 0) {
            String.format(Locale.ENGLISH, "%02d:%02d:%02d", h, m, s)
        } else if (m > 0) {
            String.format(Locale.ENGLISH, "%02d:%02d", m, s)
        } else {
            String.format(Locale.ENGLISH, "00:%02d", s)
        }
    }

    @JvmStatic
    @BindingAdapter(
        value = ["android:setBounceSelector", "android:showShadow", "android:justElevate", "android:needRounded"],
        requireAll = false
    )
    fun setBounceSelector(
        view: View,
        isSelected: Boolean,
        showShadow: Boolean?,
        justElevate: Boolean?,
        needRounded: Boolean?,
    ) {
        if (showShadow !== null && showShadow) {
            val showShadowBounds = justElevate ?: false
            val needRoundedShadow = needRounded ?: false
            val viewOutlineProvider: ViewOutlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(
                        0, 0, view.width, view.height, when {
                            needRoundedShadow -> {
                                (view.height).toFloat()
                            }

                            (view.width - view.height) > 200 -> {
                                (view.height / 8).toFloat()
                            }

                            else -> {
                                (view.height / 3.8).toFloat()
                            }
                        }
                    )
                }
            }

            view.z = ViewHelper.dipToPixel(view, 4).toFloat()
            val param = view.layoutParams as ViewGroup.MarginLayoutParams
            param.setMargins(3, view.marginTop, 3, 10)
            view.layoutParams = param
            if (!showShadowBounds) {
                view.outlineProvider = viewOutlineProvider
                view.clipToOutline = true
            }
        }
        if (isSelected) {
            ViewHelper.setBounceButtonSelector(view)
        }
    }

    @JvmStatic
    @BindingAdapter(value = ["android:setBouncingEffect"], requireAll = false)
    fun setBouncingEffect(view: View, startEffect: Boolean) {
        if (startEffect) view.startAnimation(
            AnimationUtils.loadAnimation(
                view.context, R.anim.bouncing_effect
            )
        )
    }
}