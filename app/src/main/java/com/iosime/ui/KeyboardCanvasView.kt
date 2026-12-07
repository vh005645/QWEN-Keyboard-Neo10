package com.iqoo.iosime.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputConnection
import androidx.core.content.ContextCompat
import com.iqoo.iosime.R
import com.iqoo.iosime.engine.hitbox.DynamicHitboxCalculator
import com.iqoo.iosime.engine.input.TelexProcessor

class KeyboardCanvasView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER; textSize = 52f }
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x40000000 }

    private val hitboxCalculator = DynamicHitboxCalculator()
    private val telexProcessor = TelexProcessor()
    
    private var isDarkMode = false
    private var currentContext = ""
    private var popupChar = ""
    private var popupX = 0f
    private var popupY = 0f
    private var showPopup = false
    var inputConnection: InputConnection? = null

    private val keys = listOf(
        DynamicHitboxCalculator.KeyData("Q", 0, 0), DynamicHitboxCalculator.KeyData("W", 1, 0),
        DynamicHitboxCalculator.KeyData("E", 2, 0), DynamicHitboxCalculator.KeyData("R", 3, 0),
        DynamicHitboxCalculator.KeyData("T", 4, 0), DynamicHitboxCalculator.KeyData("Y", 5, 0),
        DynamicHitboxCalculator.KeyData("U", 6, 0), DynamicHitboxCalculator.KeyData("I", 7, 0),
        DynamicHitboxCalculator.KeyData("O", 8, 0), DynamicHitboxCalculator.KeyData("P", 9, 0),
        DynamicHitboxCalculator.KeyData("A", 0, 1, 1.1f), DynamicHitboxCalculator.KeyData("S", 1, 1),
        DynamicHitboxCalculator.KeyData("D", 2, 1), DynamicHitboxCalculator.KeyData("F", 3, 1),
        DynamicHitboxCalculator.KeyData("G", 4, 1), DynamicHitboxCalculator.KeyData("H", 5, 1),
        DynamicHitboxCalculator.KeyData("J", 6, 1), DynamicHitboxCalculator.KeyData("K", 7, 1),
        DynamicHitboxCalculator.KeyData("L", 8, 1), DynamicHitboxCalculator.KeyData("⌫", 9, 1, 1.1f),
        DynamicHitboxCalculator.KeyData("Z", 0, 2), DynamicHitboxCalculator.KeyData("X", 1, 2),
        DynamicHitboxCalculator.KeyData("C", 2, 2), DynamicHitboxCalculator.KeyData("V", 3, 2),
        DynamicHitboxCalculator.KeyData("B", 4, 2), DynamicHitboxCalculator.KeyData("N", 5, 2),
        DynamicHitboxCalculator.KeyData("M", 6, 2)
    )

    init {
        setWillNotDraw(false)
        updateColors()
    }

    fun setDarkMode(dark: Boolean) {
        isDarkMode = dark
        updateColors()
        invalidate()
    }

    private fun updateColors() {
        bgPaint.color = ContextCompat.getColor(context, if (isDarkMode) R.color.ios_bg_dark else R.color.ios_bg_light)
        paint.color = ContextCompat.getColor(context, if (isDarkMode) R.color.ios_text_dark else R.color.ios_text_light)
    }

    fun updateContext(text: String) {
        currentContext = text
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(bgPaint.color)
        val hitboxes = hitboxCalculator.calculate(keys, currentContext)

        for (i in keys.indices) {
            val key = keys[i]
            val rect = hitboxes[i]
            
            canvas.drawRoundRect(rect.left, rect.top + 4f, rect.right, rect.bottom + 4f, 12f, 12f, shadowPaint)
            
            val visualW = 120f * key.widthMultiplier
            val visualH = 138f
            val visualLeft = key.col * 128f + 8f
            val visualTop = key.row * 146f + 8f
            val visualRect = RectF(visualLeft, visualTop, visualLeft + visualW, visualTop + visualH)
            
            bgPaint.color = ContextCompat.getColor(context, if (isDarkMode) R.color.ios_key_dark else R.color.ios_key_light)
            canvas.drawRoundRect(visualRect, 12f, 12f, bgPaint)
            
            paint.color = ContextCompat.getColor(context, if (isDarkMode) R.color.ios_text_dark else R.color.ios_text_light)
            canvas.drawText(key.char, visualRect.centerX(), visualRect.centerY() + 18f, paint)
        }

        if (showPopup) {
            bgPaint.color = 0xFFFFFFFF.toInt()
            paint.color = 0xFF000000.toInt()
            val popupRect = RectF(popupX - 60f, popupY - 160f, popupX + 60f, popupY - 40f)
            canvas.drawRoundRect(popupRect, 16f, 16f, bgPaint)
            canvas.drawText(popupChar, popupRect.centerX(), popupRect.centerY() + 18f, paint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                val x = event.x
                val y = event.y
                val hitboxes = hitboxCalculator.calculate(keys, currentContext)
                
                var bestKey: DynamicHitboxCalculator.KeyData? = null
                var bestScore = -1f

                for (i in keys.indices) {
                    val rect = hitboxes[i]
                    if (rect.contains(x, y)) {
                        val key = keys[i]
                        val dist = Math.hypot((x - rect.centerX()).toDouble(), (y - rect.centerY()).toDouble()).toFloat()
                        val prob = if (currentContext.endsWith("nguy") && key.char == "E") 0.95f else 0.5f
                        val score = prob / (dist + 0.1f)
                        
                        if (score > bestScore) {
                            bestScore = score
                            bestKey = key
                        }
                    }
                }

                if (bestKey != null) {
                    popupChar = bestKey.char
                    popupX = (bestKey.col * 128f + 8f) + (60f * bestKey.widthMultiplier)
                    popupY = bestKey.row * 146f + 8f
                    showPopup = true
                    invalidate()
                }
            }
            MotionEvent.ACTION_UP -> {
                if (showPopup) {
                    val ic = inputConnection
                    if (ic != null) {
                        if (popupChar == "⌫") {
                            ic.deleteSurroundingText(1, 0)
                        } else {
                            val rawText = currentContext + popupChar.lowercase()
                            val processed = telexProcessor.process(rawText)
                            // Commit ký tự cuối cùng đã được xử lý Telex
                            val charToCommit = processed.takeLast(1)
                            ic.commitText(charToCommit, 1)
                            currentContext = processed
                        }
                    }
                    showPopup = false
                    invalidate()
                    performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
                }
            }
        }
        return true
    }
}