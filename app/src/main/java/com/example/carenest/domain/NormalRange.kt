package com.example.carenest.domain

/**
 * Normal band of a measurement. [min] is inclusive and [max] exclusive, matching
 * [HealthEvaluator.evaluate]. A null bound means "no limit on that side".
 */
data class NormalRange(val min: Double? = null, val max: Double? = null) {

    operator fun contains(value: Double): Boolean =
        (min == null || value >= min) && (max == null || value < max)

    /** How far [value] lies outside the band; 0.0 when it is inside (or exactly on the exclusive [max]). */
    fun distanceFrom(value: Double): Double = when {
        min != null && value < min -> min - value
        max != null && value >= max -> value - max
        else -> 0.0
    }
}
