package com.example.carenest.domain

import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.BloodTestRecord
import com.example.carenest.domain.model.HealthStatus
import java.time.LocalDate
import kotlin.math.abs

/** One measured value of a field on a given test date. */
data class TrendPoint(
    val recordId: Long,
    val date: LocalDate,
    val value: Double,
    val status: HealthStatus,
)

/** Which way the value moved between the two latest measurements. */
enum class TrendDirection { UP, DOWN, SAME }

/** Whether that movement is good news, relative to the normal range. */
enum class TrendAssessment {
    /** Moved closer to (or into) the normal range. */
    IMPROVING,

    /** Moved further away from (or out of) the normal range. */
    WORSENING,

    /** Both values are in the normal range, or the distance did not change. */
    STEADY,
}

data class TrendChange(
    val previous: TrendPoint,
    val latest: TrendPoint,
    val difference: Double,
    val direction: TrendDirection,
    val assessment: TrendAssessment,
)

data class FieldTrend(
    val field: BloodTestField,
    /** Oldest first. */
    val points: List<TrendPoint>,
    val normalRange: NormalRange,
    /** Null when fewer than two measurements exist. */
    val change: TrendChange?,
) {
    val latest: TrendPoint? get() = points.lastOrNull()
}

object TrendAnalyzer {

    /** Differences smaller than this are treated as "no change" (values are entered with ≤ 2 decimals). */
    private const val EPSILON = 0.005

    fun trendFor(field: BloodTestField, records: List<BloodTestRecord>): FieldTrend {
        val points = records
            .mapNotNull { record ->
                record.valueOf(field)?.let { value ->
                    TrendPoint(record.id, record.testDate, value, HealthEvaluator.evaluate(field, value))
                }
            }
            .sortedWith(compareBy<TrendPoint> { it.date }.thenBy { it.recordId })

        val range = HealthEvaluator.normalRange(field)
        val change = if (points.size >= 2) {
            changeBetween(points[points.size - 2], points.last(), range)
        } else {
            null
        }
        return FieldTrend(field, points, range, change)
    }

    /** Fields that have at least one measurement, in declaration order. */
    fun measuredFields(records: List<BloodTestRecord>): List<BloodTestField> =
        BloodTestField.entries.filter { field -> records.any { it.valueOf(field) != null } }

    private fun changeBetween(previous: TrendPoint, latest: TrendPoint, range: NormalRange): TrendChange {
        val difference = latest.value - previous.value
        val direction = when {
            abs(difference) < EPSILON -> TrendDirection.SAME
            difference > 0 -> TrendDirection.UP
            else -> TrendDirection.DOWN
        }
        val wasNormal = previous.value in range
        val isNormal = latest.value in range
        val distanceChange = range.distanceFrom(latest.value) - range.distanceFrom(previous.value)
        val assessment = when {
            wasNormal && isNormal -> TrendAssessment.STEADY
            !wasNormal && isNormal -> TrendAssessment.IMPROVING
            wasNormal && !isNormal -> TrendAssessment.WORSENING
            distanceChange <= -EPSILON -> TrendAssessment.IMPROVING
            distanceChange >= EPSILON -> TrendAssessment.WORSENING
            else -> TrendAssessment.STEADY
        }
        return TrendChange(previous, latest, difference, direction, assessment)
    }
}
