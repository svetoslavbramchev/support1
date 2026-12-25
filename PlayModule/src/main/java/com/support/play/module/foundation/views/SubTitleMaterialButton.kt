package com.support.play.module.foundation.views

import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Resources
import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.util.AttributeSet
import android.util.TypedValue
import androidx.core.content.res.ResourcesCompat
import androidx.core.content.res.use
import com.support.play.module.R
import com.support.play.module.toolkit.SessionLibCustomTypefaceSpan
import com.google.android.material.button.MaterialButton

class SubTitleMaterialButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : MaterialButton(context, attrs, defStyleAttr) {

    private var _mainText: CharSequence = ""
    private var _subtitleText: String = ""
    var subtitleText: String?
        get() = _subtitleText
        set(value) {
            _subtitleText = value ?: ""
            updateText()
        }

    private var _subtitleTextSize: Float = textSize.pxToSp
    var subtitleTextSize: Float
        get() = _subtitleTextSize
        set(value) {
            _subtitleTextSize = value
            updateText()
        }

    private var _subtitleTextColor: ColorStateList? = textColors
    var subtitleTextColor: ColorStateList?
        get() = _subtitleTextColor
        set(value) {
            _subtitleTextColor = value
            updateText()
        }

    private var _subtitleTypeface: Typeface? = null
    var subtitleTypeface: Typeface?
        get() = _subtitleTypeface
        set(value) {
            _subtitleTypeface = value
            updateText()
        }

    private var _subtitleAllCaps: Boolean = false
    var subtitleAllCaps: Boolean
        get() = _subtitleAllCaps
        set(value) {
            _subtitleAllCaps = value
            updateText()
        }

    init {
        context.obtainStyledAttributes(attrs, R.styleable.SubtitleMaterialButton).use { typed ->
            subtitleText = typed.getString(R.styleable.SubtitleMaterialButton_smb_subtitle) ?: ""

            val sizePx =
                typed.getDimension(R.styleable.SubtitleMaterialButton_smb_subtitleTextSize, -1f)
            if (sizePx != -1f) subtitleTextSize = sizePx.pxToSp

            subtitleTextColor =
                typed.getColorStateList(R.styleable.SubtitleMaterialButton_smb_subtitleTextColor)
                    ?: textColors

            subtitleAllCaps =
                typed.getBoolean(R.styleable.SubtitleMaterialButton_smb_subtitleAllCaps, false)

            val fontResId =
                typed.getResourceId(R.styleable.SubtitleMaterialButton_smb_subtitleFont, 0)
            if (fontResId != 0) {
                subtitleTypeface = ResourcesCompat.getFont(context, fontResId)
            }

            // Capture initial android:text or tools:text for preview
            if (_mainText.isEmpty()) {
                _mainText = super.getText() ?: ""
            }
        }

        updateText()
    }

    override fun setText(text: CharSequence?, type: BufferType?) {
        _mainText = text ?: ""
        updateText()
    }

    private val Float.pxToSp: Float
        get() = this / TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP, 1f, Resources.getSystem().displayMetrics
        )

    private fun updateText() {
        val mainText = _mainText.ifEmpty { super.getText() }

        if (isInEditMode) {
            val previewText = StringBuilder().apply {
                append(mainText)
                if (!subtitleText.isNullOrEmpty()) {
                    append("\n")
                    append(subtitleText)
                }
            }.toString()
            super.setText(previewText)
            return
        }

        val builder = SpannableStringBuilder()
        builder.append(mainText)

        if (!subtitleText.isNullOrEmpty()) {
            val start = builder.length
            builder.append("\n")
            val subText = if (subtitleAllCaps) subtitleText?.uppercase() else subtitleText
            builder.append(subText)

            builder.setSpan(
                AbsoluteSizeSpan(subtitleTextSize.toInt(), true),
                start,
                builder.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            val color = subtitleTextColor?.getColorForState(drawableState, currentTextColor)
                ?: currentTextColor
            builder.setSpan(
                ForegroundColorSpan(color),
                start,
                builder.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            subtitleTypeface?.let {
                builder.setSpan(
                    SessionLibCustomTypefaceSpan("", it),
                    start,
                    builder.length,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }

        super.setText(builder, BufferType.SPANNABLE)
        setLineSpacing(0f, 1.0f)
    }

    override fun drawableStateChanged() {
        super.drawableStateChanged()
        updateText()
    }
}
