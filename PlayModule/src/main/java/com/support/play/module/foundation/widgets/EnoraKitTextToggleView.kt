package com.support.play.module.foundation.widgets

import android.animation.ValueAnimator
import android.content.Context
import android.content.res.TypedArray
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.View
import androidx.core.content.res.ResourcesCompat
import com.support.play.module.R
import kotlin.math.max

class EnoraKitTextToggleView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    internal var isChecked: Boolean = false
        set(value) {
            val wasOn = field
            field = value
            if (wasOn != value) {
                updateBackgroundDrawable()
                refreshDrawableState() // Inform the view that its state has changed
                animateThumbPosition()
            }
        }

    private var onDrawable: Drawable? = null
    private var offDrawable: Drawable? = null
    private var thumbDrawable: Drawable? = null

    private val thumbPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Public properties for customization
    var textColor: Int = Color.WHITE
        set(value) {
            field = value
            textPaint.color = value
            invalidate()
        }
    var onText: String = "ON"
        set(value) {
            field = value
            invalidate()
        }
    var offText: String = "OFF"
        set(value) {
            field = value
            invalidate()
        }

    private var backgroundCornerRadius: Float = 0f
    private var thumbPaddingStart: Float = 0f
    private var thumbPaddingEnd: Float = 0f
    private var thumbPaddingTop: Float = 0f
    private var thumbPaddingBottom: Float = 0f
    private var textContentPadding: Float = 0f
    private var textSize: Float = 0f

    // Variables for animation
    private var thumbAnimator: ValueAnimator? = null
    private var animatedThumbX = 0f

    // An interface to provide a type-safe listener
    interface OnCheckedChangeListener {
        fun onCheckedChanged(view: View, isChecked: Boolean)
    }

    private var onCheckedChangeListener: OnCheckedChangeListener? = null

    init {
        val typedArray = context.theme.obtainStyledAttributes(
            attrs,
            R.styleable.ToggleTextSwitch,
            0, 0
        )
        try {
            isChecked = typedArray.getBoolean(R.styleable.ToggleTextSwitch_tts_isChecked, false)
            onText = typedArray.getString(R.styleable.ToggleTextSwitch_tts_onText) ?: onText
            offText = typedArray.getString(R.styleable.ToggleTextSwitch_tts_offText) ?: offText
            backgroundCornerRadius =
                typedArray.getDimension(R.styleable.ToggleTextSwitch_tts_backgroundCornerRadius, 0f)
            thumbPaddingStart =
                typedArray.getDimension(R.styleable.ToggleTextSwitch_tts_thumbPaddingStart, 0f)
            thumbPaddingEnd =
                typedArray.getDimension(R.styleable.ToggleTextSwitch_tts_thumbPaddingEnd, 0f)
            thumbPaddingTop =
                typedArray.getDimension(R.styleable.ToggleTextSwitch_tts_thumbPaddingTop, 0f)
            thumbPaddingBottom =
                typedArray.getDimension(R.styleable.ToggleTextSwitch_tts_thumbPaddingBottom, 0f)
            textContentPadding =
                typedArray.getDimension(R.styleable.ToggleTextSwitch_tts_textContentPadding, 0f)
            textSize = typedArray.getDimension(R.styleable.ToggleTextSwitch_tts_textSize, 0f)

            val textColorStateList =
                typedArray.getColorStateList(R.styleable.ToggleTextSwitch_tts_textColor)
            textColor = textColorStateList?.defaultColor ?: Color.WHITE

            val fontResourceId =
                typedArray.getResourceId(R.styleable.ToggleTextSwitch_tts_fontFamily, 0)
            if (fontResourceId != 0) {
                val typeface = ResourcesCompat.getFont(context, fontResourceId)
                textPaint.typeface = typeface
            }

            onDrawable =
                getBackgroundDrawable(typedArray, R.styleable.ToggleTextSwitch_tts_onBackground)
            offDrawable =
                getBackgroundDrawable(typedArray, R.styleable.ToggleTextSwitch_tts_offBackground)

            thumbDrawable = typedArray.getDrawable(R.styleable.ToggleTextSwitch_tts_thumbBackground)

        } finally {
            typedArray.recycle()
        }

        textPaint.color = textColor
        updateBackgroundDrawable()

        setOnClickListener {
            this.isChecked = !this.isChecked
            onCheckedChangeListener?.onCheckedChanged(this, this.isChecked)
        }
    }

    private fun getBackgroundDrawable(typedArray: TypedArray, styleableId: Int): Drawable? {
        val value = typedArray.peekValue(styleableId)
        if (value == null) return null

        return if (value.type >= 28) {
            val color = typedArray.getColor(styleableId, 0)
            GradientDrawable().apply {
                setColor(color)
                cornerRadius = backgroundCornerRadius
            }
        } else {
            val drawable = typedArray.getDrawable(styleableId)
            if (drawable is GradientDrawable) {
                drawable.cornerRadius = backgroundCornerRadius
            }
            drawable
        }
    }

    private fun updateBackgroundDrawable() {
        background = if (isChecked) onDrawable else offDrawable
    }

    private fun animateThumbPosition() {
        if (width == 0 || height == 0) return

        val thumbHeight = height.toFloat() - thumbPaddingTop - thumbPaddingBottom
        val thumbWidth = thumbHeight
        val thumbRadius = thumbWidth / 2f

        val startX = animatedThumbX
        val endX = if (isChecked) {
            width - thumbPaddingEnd - thumbRadius
        } else {
            thumbPaddingStart + thumbRadius
        }

        thumbAnimator?.cancel()
        thumbAnimator = ValueAnimator.ofFloat(startX, endX).apply {
            duration = 200 // milliseconds
            addUpdateListener {
                animatedThumbX = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    fun setOnCheckedChangeListener(listener: OnCheckedChangeListener?) {
        this.onCheckedChangeListener = listener
    }

    fun isChecked(): Boolean = isChecked

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val thumbHeight = h.toFloat() - thumbPaddingTop - thumbPaddingBottom
        val thumbRadius = thumbHeight / 2f
        animatedThumbX = if (isChecked) {
            w - thumbPaddingEnd - thumbRadius
        } else {
            thumbPaddingStart + thumbRadius
        }
    }

    override fun onCreateDrawableState(extraSpace: Int): IntArray {
        val drawableState = super.onCreateDrawableState(extraSpace + 1)
        if (isChecked) {
            mergeDrawableStates(drawableState, CHECKED_STATE_SET)
        }
        return drawableState
    }

    override fun drawableStateChanged() {
        super.drawableStateChanged()
        // Manually update the state of the thumb drawable
        thumbDrawable?.state = drawableState
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredHeight = (resources.displayMetrics.density * 60).toInt()
        val height = resolveSize(desiredHeight, heightMeasureSpec)

        val thumbSize = height - thumbPaddingTop - thumbPaddingBottom

        // Set the text size from the attribute or fallback to the dynamic calculation
        textPaint.textSize = if (textSize > 0) textSize else thumbSize * 0.4f
        val maxTextWidth = max(textPaint.measureText(onText), textPaint.measureText(offText))

        val desiredWidth = (thumbPaddingStart + thumbSize + textContentPadding * 2 + maxTextWidth + thumbPaddingEnd).toInt()
        val width = resolveSize(desiredWidth, widthMeasureSpec)

        setMeasuredDimension(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val thumbHeight = height.toFloat() - thumbPaddingTop - thumbPaddingBottom
        val thumbWidth = thumbHeight // Assume the thumb is a circle/square
        val thumbRadius = thumbWidth / 2f

        // Draw the thumb using the animated position
        val thumbCenterY = height / 2f

        if (thumbDrawable is ColorDrawable) {
            thumbPaint.color = (thumbDrawable as ColorDrawable).color
            canvas.drawCircle(animatedThumbX, thumbCenterY, thumbRadius, thumbPaint)
        } else {
            val drawableLeft = (animatedThumbX - thumbRadius).toInt()
            val drawableTop = (thumbCenterY - thumbRadius).toInt()
            val drawableRight = (animatedThumbX + thumbRadius).toInt()
            val drawableBottom = (thumbCenterY + thumbRadius).toInt()

            thumbDrawable?.bounds = Rect(drawableLeft, drawableTop, drawableRight, drawableBottom)
            thumbDrawable?.draw(canvas)
        }

        // Set the text size from the attribute or fallback to the dynamic calculation
        textPaint.textSize = if (textSize > 0) textSize else thumbWidth * 0.4f
        val text = if (isChecked) onText else offText
        val textY = height / 2f - ((textPaint.descent() + textPaint.ascent()) / 2)
        textPaint.textAlign = Paint.Align.CENTER

        if (isChecked) {
            // Text on the left side, apply padding from the start
            val textLeftBound = thumbPaddingStart + textContentPadding
            val textRightBound = width - thumbPaddingEnd - thumbWidth
            val textX = (textLeftBound + textRightBound) / 2f
            canvas.drawText(text, textX, textY, textPaint)
        } else {
            // Text on the right side, apply padding from the end
            val textLeftBound = thumbPaddingStart + thumbWidth
            val textRightBound = width - thumbPaddingEnd - textContentPadding
            val textX = (textLeftBound + textRightBound) / 2f
            canvas.drawText(text, textX, textY, textPaint)
        }
    }

    companion object {
        private val CHECKED_STATE_SET = intArrayOf(android.R.attr.state_checked)
    }
}