package com.example.canvasanimation

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.BounceInterpolator
import android.view.animation.CycleInterpolator
import kotlin.math.pow
import kotlin.math.sqrt

class InteractiveCanvasView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Paints
    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rectPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 15f
        strokeCap = Paint.Cap.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.DKGRAY
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.GRAY
        textSize = 35f
        textAlign = Paint.Align.CENTER
    }

    // Properties for animation
    private var circleRadius = 150f
    private var rectSize = 250f
    
    private var circleX = 0f
    private var circleY = 0f
    private var rectLeft = 0f
    private var rectTop = 0f
    private var lineX1 = 0f
    private var lineY1 = 0f
    private var lineX2 = 0f
    private var lineY2 = 0f

    // Animated values
    private var circleScale = 1f
    private var circleColor = Color.parseColor("#4285F4") // Google Blue
    private var rectRotation = 0f
    private var rectOffsetX = 0f
    private var rectColor = Color.parseColor("#EA4335") // Google Red
    private var lineAlpha = 255
    private var lineStrokeWidth = 15f
    private var lineColor = Color.parseColor("#34A853") // Google Green
    
    private val argbEvaluator = ArgbEvaluator()

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        circleX = w / 4f
        circleY = h / 3f
        rectLeft = w * 3/4f - rectSize / 2
        rectTop = h / 3f - rectSize / 2
        lineX1 = w * 0.2f
        lineY1 = h * 0.75f
        lineX2 = w * 0.8f
        lineY2 = h * 0.75f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Title
        textPaint.textSize = 60f
        canvas.drawText("Enhanced Graphics Dashboard", width / 2f, 150f, textPaint)
        
        textPaint.textSize = 40f
        textPaint.isFakeBoldText = false
        canvas.drawText("Tap shapes to see complex transitions!", width / 2f, 220f, textPaint)
        textPaint.isFakeBoldText = true

        // 1. Draw Circle (Scale + Color Transition)
        circlePaint.color = circleColor
        canvas.save()
        canvas.scale(circleScale, circleScale, circleX, circleY)
        canvas.drawCircle(circleX, circleY, circleRadius, circlePaint)
        canvas.restore()
        
        // Circle Labels
        canvas.drawText("Circle", circleX, circleY + circleRadius + 60f, labelPaint)
        canvas.drawText("r = ${circleRadius.toInt()}", circleX, circleY + circleRadius + 110f, labelPaint)

        // 2. Draw Rectangle (Rotate + Shake + Color)
        rectPaint.color = rectColor
        canvas.save()
        canvas.translate(rectOffsetX, 0f)
        canvas.rotate(rectRotation, rectLeft + rectSize / 2, rectTop + rectSize / 2)
        canvas.drawRect(rectLeft, rectTop, rectLeft + rectSize, rectTop + rectSize, rectPaint)
        canvas.restore()
        
        // Rectangle Labels
        canvas.drawText("Square", rectLeft + rectSize / 2, rectTop + rectSize + 60f, labelPaint)
        canvas.drawText("${rectSize.toInt()}x${rectSize.toInt()}", rectLeft + rectSize / 2, rectTop + rectSize + 110f, labelPaint)

        // 3. Draw Line (Width + Alpha + Color)
        linePaint.color = lineColor
        linePaint.alpha = lineAlpha
        linePaint.strokeWidth = lineStrokeWidth
        canvas.drawLine(lineX1, lineY1, lineX2, lineY2, linePaint)
        
        // Line Label
        canvas.drawText("Line Segment", (lineX1 + lineX2) / 2, lineY1 + 60f, labelPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val x = event.x
            val y = event.y

            // Circle collision
            val dist = sqrt((x - circleX).pow(2) + (y - circleY).pow(2))
            if (dist <= circleRadius * circleScale) {
                animateCircleCompound()
                return true
            }

            // Rect collision
            if (x >= rectLeft + rectOffsetX && x <= rectLeft + rectSize + rectOffsetX && 
                y >= rectTop && y <= rectTop + rectSize) {
                animateRectCompound()
                return true
            }

            // Line collision
            if (x >= lineX1 && x <= lineX2 && y >= lineY1 - 50 && y <= lineY1 + 50) {
                animateLineCompound()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun animateCircleCompound() {
        // Scale Animation
        ValueAnimator.ofFloat(1f, 1.4f, 1f).apply {
            duration = 800
            interpolator = BounceInterpolator()
            addUpdateListener {
                circleScale = it.animatedValue as Float
                invalidate()
            }
            start()
        }
        
        // Color Animation (Blue -> Amber -> Blue)
        val amber = Color.parseColor("#FFC107")
        val blue = Color.parseColor("#4285F4")
        ValueAnimator.ofObject(argbEvaluator, blue, amber, blue).apply {
            duration = 800
            addUpdateListener {
                circleColor = it.animatedValue as Int
                invalidate()
            }
            start()
        }
    }

    private fun animateRectCompound() {
        // Rotation
        ValueAnimator.ofFloat(0f, 360f).apply {
            duration = 1000
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                rectRotation = it.animatedValue as Float
                invalidate()
            }
            start()
        }
        
        // Shake Effect
        ValueAnimator.ofFloat(0f, 20f).apply {
            duration = 500
            interpolator = CycleInterpolator(3f)
            addUpdateListener {
                rectOffsetX = it.animatedValue as Float
                invalidate()
            }
            start()
        }
        
        // Color Change (Red -> Deep Purple -> Red)
        val red = Color.parseColor("#EA4335")
        val purple = Color.parseColor("#673AB7")
        ValueAnimator.ofObject(argbEvaluator, red, purple, red).apply {
            duration = 1000
            addUpdateListener {
                rectColor = it.animatedValue as Int
                invalidate()
            }
            start()
        }
    }

    private fun animateLineCompound() {
        // Stroke Width Animation
        ValueAnimator.ofFloat(15f, 40f, 15f).apply {
            duration = 600
            addUpdateListener {
                lineStrokeWidth = it.animatedValue as Float
                invalidate()
            }
            start()
        }
        
        // Alpha + Color (Green -> Orange)
        val green = Color.parseColor("#34A853")
        val orange = Color.parseColor("#FF9800")
        ValueAnimator.ofObject(argbEvaluator, green, orange, green).apply {
            duration = 600
            addUpdateListener {
                lineColor = it.animatedValue as Int
                invalidate()
            }
            start()
        }
        
        ValueAnimator.ofInt(255, 100, 255).apply {
            duration = 600
            addUpdateListener {
                lineAlpha = it.animatedValue as Int
                invalidate()
            }
            start()
        }
    }
}
