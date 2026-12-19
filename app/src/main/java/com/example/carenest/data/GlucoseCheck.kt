package com.example.carenest.data

enum class GlucoseStatus { LOW, NORMAL, HIGH }

/**
 * Classifies a fasting blood glucose value (mmol/L) using general adult limits:
 * below 3.9 is low, 3.9–6.0 is normal, 6.1 or more is high.
 */
fun checkGlucose(value: Double): GlucoseStatus = when {
    value < 3.9 -> GlucoseStatus.LOW
    value < 6.1 -> GlucoseStatus.NORMAL
    else -> GlucoseStatus.HIGH
}
