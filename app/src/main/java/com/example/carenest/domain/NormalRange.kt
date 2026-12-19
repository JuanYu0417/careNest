package com.example.carenest.domain

/**
 * Normal band of a measurement, drawn as a shaded area in the trend chart.
 * A null bound means "no limit on that side".
 */
data class NormalRange(val min: Double? = null, val max: Double? = null)
