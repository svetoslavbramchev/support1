package com.support.play.module.foundation.widgets

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import com.support.play.module.R

class EnoraKitOutlinedGradientTextView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {

    private var textShader: LinearGradient? = null
    private var strokeShader: LinearGradient? = null
    private val strokePaint = Paint()

    private var strokeWidthPx: Float = 4f
    private var strokeColors: IntArray = intArrayOf(Color.YELLOW, Color.CYAN)
    private var textColors: IntArray = intArrayOf(Color.RED, Color.BLUE)
    private var orientation: Int = 1 // default top→bottom

    init {
        context.theme.obtainStyledAttributes(
            attrs, R.styleable.GradientStrokeTextView, 0, 0
        ).apply {
            try {
                strokeWidthPx = getDimension(R.styleable.GradientStrokeTextView_strokeWidth, 4f)

                val strokeColorRes =
                    getResourceId(R.styleable.GradientStrokeTextView_strokeColors, 0)
                if (strokeColorRes != 0) {
                    strokeColors = resources.getIntArray(strokeColorRes)
                }

                val textColorRes = getResourceId(R.styleable.GradientStrokeTextView_textColors, 0)
                if (textColorRes != 0) {
                    textColors = resources.getIntArray(textColorRes)
                }

                orientation = getInt(R.styleable.GradientStrokeTextView_gradientOrientation, 1)
            } finally {
                recycle()
            }
        }

        strokePaint.isAntiAlias = true
        strokePaint.style = Paint.Style.STROKE
        strokePaint.strokeWidth = strokeWidthPx
        strokePaint.textSize = textSize
        strokePaint.typeface = typeface
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        val (x0, y0, x1, y1) = when (orientation) {
            0 -> floatArrayOf(0f, 0f, width.toFloat(), 0f)   // left→right
            else -> floatArrayOf(0f, 0f, 0f, height.toFloat()) // top→bottom
        }

        textShader = LinearGradient(
            x0, y0, x1, y1,
            textColors,
            null,
            Shader.TileMode.CLAMP
        )

        strokeShader = LinearGradient(
            x0, y0, x1, y1,
            strokeColors,
            null,
            Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        val text = text.toString()
        val x = (width - paint.measureText(text)) / 2f
        val y = (height - (paint.descent() + paint.ascent())) / 2f

        // Draw stroke first
        strokePaint.shader = strokeShader
        canvas.drawText(text, x, y, strokePaint)

        // Draw fill on top
        paint.shader = textShader
        canvas.drawText(text, x, y, paint)
    }
}