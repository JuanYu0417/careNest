package com.example.carenest.domain

import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.BloodTestRecord
import com.example.carenest.domain.model.HealthStatus
import java.time.LocalDate

/** One measured value of a test on a given date. */
data class TrendPoint(
    val recordId: Long,
    val date: LocalDate,
    val value: Double,
    val status: HealthStatus,
)

/** Which way the value moved since the previous measurement. */
enum class TrendDirection { UP, DOWN, SAME }

/** Change between the two latest measurements. */
data class TrendChange(
    val previous: TrendPoint,
    val difference: Double,
    val direction: TrendDirection,
)

/** Everything the trend screen shows for one test. */
data class FieldTrend(
    val field: BloodTestField,
    /** Oldest first. */
    val points: List<TrendPoint>,
    val normalRange: NormalRange,
    /** Null when there are fewer than two measurements. */
    val change: TrendChange?,
) {
    val latest: TrendPoint? get() = points.lastOrNull()
}

object TrendAnalyzer {

    fun trendFor(field: BloodTestField, records: List<BloodTestRecord>): FieldTrend {
        // Keep only records where this test was measured, oldest first.
        val points = records
            .filter { it.valueOf(field) != null }
            .map { record ->
                val value = record.valueOf(field)!!
                TrendPoint(record.id, record.testDate, value, HealthEvaluator.evaluate(field, value))
            }
            .sortedBy { it.date }

        var change: TrendChange? = null
        if (points.size >= 2) {
            val previous = points[points.size - 2]
            val difference = points.last().value - previous.value
            val direction = when {
                difference > 0 -> TrendDirection.UP
                difference < 0 -> TrendDirection.DOWN
                else -> TrendDirection.SAME
            }
            change = TrendChange(previous, difference, direction)
        }

        return FieldTrend(field, points, HealthEvaluator.normalRange(field), change)
    }

    /** Tests that have at least one measurement. */
    fun measuredFields(records: List<BloodTestRecord>): List<BloodTestField> =
        BloodTestField.entries.filter { field -> records.any { it.valueOf(field) != null } }
}
