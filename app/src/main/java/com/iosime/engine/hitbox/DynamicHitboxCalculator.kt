package com.iqoo.iosime.engine.hitbox

import android.graphics.RectF

class DynamicHitboxCalculator {
    private val hitboxPool = Array(30) { RectF() }
    private val baseWidth = 120f
    private val baseHeight = 138f
    private val gap = 8f

    data class KeyData(val char: String, val col: Int, val row: Int, val widthMultiplier: Float = 1f)

    fun calculate(keys: List<KeyData>, contextString: String): Array<RectF> {
        for (i in keys.indices) {
            val key = keys[i]
            val rect = hitboxPool[i]
            
            val left = key.col * (baseWidth + gap) + gap
            val top = key.row * (baseHeight + gap) + gap
            val right = left + (baseWidth * key.widthMultiplier)
            val bottom = top + baseHeight
            
            val probability = getMockProbability(key.char, contextString)
            
            val eMax = 1.35f
            val eMin = 0.70f
            val alpha = 12f
            val scale = eMin + (eMax - eMin) * (1f / (1f + Math.exp((-alpha * (probability - 0.5f)).toDouble()))).toFloat()
            
            val centerX = (left + right) / 2f
            val centerY = (top + bottom) / 2f
            val halfW = (baseWidth * key.widthMultiplier / 2f) * scale
            val halfH = (baseHeight / 2f) * scale
            
            rect.set(centerX - halfW, centerY - halfH, centerX + halfW, centerY + halfH)
        }
        return hitboxPool
    }

    private fun getMockProbability(char: String, context: String): Float {
        if (context.endsWith("nguy") && (char == "E" || char == "A")) return 0.95f
        if (context.endsWith("nguy") && (char == "Z" || char == "W")) return 0.05f
        return 0.5f
    }
}