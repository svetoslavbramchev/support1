package com.support.play.module.foundation.views

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.Gravity
import android.view.animation.BounceInterpolator
import android.view.animation.OvershootInterpolator
import androidx.appcompat.widget.AppCompatTextView
import com.support.play.module.R
import kotlin.math.max

class AnimatedReplaceTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : AppCompatTextView(context, attrs, defStyle) {

    enum class Direction { NONE, LEFT_TO_RIGHT, RIGHT_TO_LEFT }
    enum class AnimType { NORMAL, BOUNCE, SLOT_MACHINE, SCRAMBLE, SMART_DIFF }

    var charAnimDuration = 220L
    var charDelay = 80L
    var animationDirection = Direction.RIGHT_TO_LEFT
    var animationType = AnimType.NORMAL
    var animateOnSetText = true

    private var oldText = ""
    private var targetText = ""
    var maxLen = 0
        private set

    private val progress = mutableListOf<Float>()
    private val animators = mutableListOf<ValueAnimator>()
    private val charWidths = mutableListOf<Float>()
    private val fixedCharIndices = mutableSetOf<Int>()
    private var paintDraw: Paint? = null

    private var staggerFactor = 0.08f
    private var staggerCurve = 1

    init {
        paintDraw = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = this@AnimatedReplaceTextView.typeface ?: Typeface.DEFAULT
            textSize = this@AnimatedReplaceTextView.textSize
            color = currentTextColor
        }

        if (isInEditMode) {
            oldText = text?.toString() ?: "Preview"
            targetText = oldText
        }

        attrs?.let {
            val a = context.obtainStyledAttributes(it, R.styleable.AnimatedReplaceTextView)

            charAnimDuration =
                a.getInteger(
                    R.styleable.AnimatedReplaceTextView_charAnimDuration,
                    charAnimDuration.toInt()
                ).toLong()

            charDelay =
                a.getInteger(
                    R.styleable.AnimatedReplaceTextView_charDelay,
                    charDelay.toInt()
                ).toLong()

            animateOnSetText =
                a.getBoolean(R.styleable.AnimatedReplaceTextView_animateOnSetText, true)

            animationDirection =
                when (a.getInt(R.styleable.AnimatedReplaceTextView_animationDirection, 2)) {
                    0 -> Direction.NONE
                    1 -> Direction.LEFT_TO_RIGHT
                    else -> Direction.RIGHT_TO_LEFT
                }

            animationType =
                when (a.getInt(R.styleable.AnimatedReplaceTextView_animationType, 0)) {
                    1 -> AnimType.BOUNCE
                    2 -> AnimType.SLOT_MACHINE
                    3 -> AnimType.SCRAMBLE
                    4 -> AnimType.SMART_DIFF
                    else -> AnimType.NORMAL
                }

            a.getString(R.styleable.AnimatedReplaceTextView_fixedChars)?.let { str ->
                str.split(",").mapNotNull { it.trim().toIntOrNull() }.forEach {
                    fixedCharIndices.add(it)
                }
            }

            staggerFactor =
                a.getFloat(R.styleable.AnimatedReplaceTextView_staggerFactor, 0.08f)
            staggerCurve =
                a.getInt(R.styleable.AnimatedReplaceTextView_staggerCurve, 1)

            a.recycle()
        }
    }

    /* -----------------------------------------------------------
       🔴 CRITICAL FIX: proper measurement for wrap_content
       ----------------------------------------------------------- */
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (isInEditMode || maxLen == 0 || charWidths.isEmpty()) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
            return
        }

        val paint = paintDraw ?: run {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
            return
        }

        val charW = charWidths.first()
        val desiredWidth =
            (charW * maxLen + paddingLeft + paddingRight).toInt()

        val fm = paint.fontMetrics
        val desiredHeight =
            (fm.bottom - fm.top + paddingTop + paddingBottom).toInt()

        setMeasuredDimension(
            resolveSize(desiredWidth, widthMeasureSpec),
            resolveSize(desiredHeight, heightMeasureSpec)
        )
    }

    private fun prepareCharWidths() {
        val paint = paintDraw ?: return
        charWidths.clear()

        val charsToMeasure: List<Char> = when {
            targetText.all { it.isDigit() } -> ('0'..'9').toList()
            targetText.all { it.isLetter() } -> ('A'..'Z') + ('a'..'z')
            else -> targetText.toList()
        }

        val maxWidth = charsToMeasure.maxOf { ch ->
            paint.measureText(ch.toString())
        }

        repeat(maxLen) { charWidths.add(maxWidth) }
    }

    override fun setText(text: CharSequence?, type: BufferType?) {
        if (isInEditMode) {
            super.setText(text, type)
            return
        }

        if (!animateOnSetText) {
            oldText = text?.toString() ?: ""
            targetText = oldText
            super.setText(text, type)
            requestLayout()
            return
        }

        oldText = this.text?.toString() ?: ""
        targetText = text?.toString() ?: ""

        prepareAndStartAnimation()
        super.setText(text, type)
        requestLayout() // 👈 REQUIRED so wrap_content recalculates
    }

    private fun prepareAndStartAnimation() {
        animators.forEach { it.cancel() }
        animators.clear()

        maxLen = max(oldText.length, targetText.length)
        oldText = oldText.padEnd(maxLen)
        targetText = targetText.padEnd(maxLen)

        val changed = BooleanArray(maxLen) { i -> oldText[i] != targetText[i] }

        progress.clear()
        for (i in 0 until maxLen) {
            progress.add(
                if (animationType == AnimType.SMART_DIFF &&
                    (!changed[i] || i in fixedCharIndices)
                ) 1f else 0f
            )
        }

        prepareCharWidths()

        for (i in 0 until maxLen) {
            val animIndex =
                if (animationDirection == Direction.RIGHT_TO_LEFT) maxLen - 1 - i else i

            if (animationType == AnimType.SMART_DIFF &&
                (!changed[animIndex] || animIndex in fixedCharIndices)
            ) continue

            val anim = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = charAnimDuration
                startDelay =
                    if (animationDirection == Direction.NONE) 0L else i * charDelay
            }

            if (animationType == AnimType.BOUNCE)
                anim.interpolator = OvershootInterpolator(1.2f)

            anim.addUpdateListener {
                progress[animIndex] = it.animatedValue as Float
                invalidate()
            }

            animators.add(anim)
        }

        animators.forEach { it.start() }
    }

    override fun onDraw(canvas: Canvas) {
        if (isInEditMode) {
            super.onDraw(canvas)
            return
        }

        val paint = paintDraw ?: return
        paint.color = currentTextColor
        paint.textSize = textSize
        paint.typeface = typeface ?: Typeface.DEFAULT

        val charW = charWidths.firstOrNull() ?: paint.measureText("0")
        val totalWidth = charW * maxLen

        val isRtl = layoutDirection == LAYOUT_DIRECTION_RTL

        val startX = when (gravity and Gravity.HORIZONTAL_GRAVITY_MASK) {
            Gravity.CENTER_HORIZONTAL ->
                paddingLeft + (width - paddingLeft - paddingRight - totalWidth) / 2f

            Gravity.END ->
                if (isRtl) paddingLeft.toFloat()
                else width - paddingRight - totalWidth

            Gravity.START ->
                if (isRtl) width - paddingRight - totalWidth
                else paddingLeft.toFloat()

            else -> paddingLeft.toFloat()
        }

        var x = startX
        val fm = paint.fontMetrics
        val baselineY =
            paddingTop + (height - paddingTop - paddingBottom - fm.bottom + fm.top) / 2f - fm.top
        val fontHeight = fm.bottom - fm.top

        for (i in 0 until maxLen) {
            val progRaw = progress.getOrElse(i) { 1f }

            val animIndex =
                if (animationDirection == Direction.RIGHT_TO_LEFT) maxLen - 1 - i else i

            // 🔒 math safety (prevents first/last disappearing)
            val delayFactor = (staggerFactor * animIndex).coerceAtMost(0.99f)
            val progressAdj =
                ((progRaw - delayFactor) / (1f - delayFactor)).coerceIn(0f, 1f)

            val animProgress = when (staggerCurve) {
                1 -> OvershootInterpolator(1.2f).getInterpolation(progressAdj)
                2 -> BounceInterpolator().getInterpolation(progressAdj)
                else -> progressAdj
            }

            val oldC = oldText[i]
            val newC = targetText[i]
            val isFixed =
                (animationType == AnimType.SMART_DIFF && oldC == newC) ||
                        i in fixedCharIndices

            val offsetOld = (charW - paint.measureText(oldC.toString())) / 2f
            val offsetNew = (charW - paint.measureText(newC.toString())) / 2f

            if (isFixed) {
                paint.alpha = 255
                canvas.drawText(newC.toString(), x + offsetNew, baselineY, paint)
                x += charW
                continue
            }

            paint.alpha = 255
            canvas.drawText(
                oldC.toString(),
                x + offsetOld,
                baselineY - animProgress * fontHeight,
                paint
            )

            paint.alpha = (255 * animProgress).toInt()
            canvas.drawText(
                newC.toString(),
                x + offsetNew,
                baselineY + (1f - animProgress) * fontHeight,
                paint
            )

            x += charW
        }
    }
}
