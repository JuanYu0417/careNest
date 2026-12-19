package com.example.carenest.domain

import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.BloodTestRecord
import com.example.carenest.domain.model.HealthStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class TrendAnalyzerTest {

    private fun record(id: Long, day: Int, fasting: Double? = null, hdl: Double? = null) =
        BloodTestRecord(
            id = id,
            testDate = LocalDate.of(2026, 1, day),
            fastingGlucose = fasting,
            hdlCholesterol = hdl,
        )

    @Test
    fun points_areSortedOldestFirst_andSkipUnmeasured() {
        val records = listOf(record(3, 20, fasting = 5.0), record(2, 10), record(1, 5, fasting = 6.5))
        val trend = TrendAnalyzer.trendFor(BloodTestField.FASTING_GLUCOSE, records)
        assertEquals(listOf(1L, 3L), trend.points.map { it.recordId })
    }

    @Test
    fun singlePoint_hasNoChange() {
        val trend = TrendAnalyzer.trendFor(BloodTestField.FASTING_GLUCOSE, listOf(record(1, 1, fasting = 5.0)))
        assertNull(trend.change)
    }

    @Test
    fun valueGoingDown_givesDownChange() {
        val records = listOf(record(1, 1, fasting = 7.5), record(2, 2, fasting = 6.8))
        val change = TrendAnalyzer.trendFor(BloodTestField.FASTING_GLUCOSE, records).change!!
        assertEquals(TrendDirection.DOWN, change.direction)
        assertEquals(-0.7, change.difference, 0.0001)
    }

    @Test
    fun valueGoingUp_givesUpChange() {
        val records = listOf(record(1, 1, hdl = 0.9), record(2, 2, hdl = 1.1))
        val change = TrendAnalyzer.trendFor(BloodTestField.HDL_CHOLESTEROL, records).change!!
        assertEquals(TrendDirection.UP, change.direction)
    }

    @Test
    fun sameValue_givesSameChange() {
        val records = listOf(record(1, 1, fasting = 5.4), record(2, 2, fasting = 5.4))
        val change = TrendAnalyzer.trendFor(BloodTestField.FASTING_GLUCOSE, records).change!!
        assertEquals(TrendDirection.SAME, change.direction)
    }

    @Test
    fun measuredFields_listsOnlyFieldsWithData() {
        val records = listOf(record(1, 1, fasting = 5.0), record(2, 2, hdl = 1.3))
        assertEquals(
            listOf(BloodTestField.HDL_CHOLESTEROL, BloodTestField.FASTING_GLUCOSE),
            TrendAnalyzer.measuredFields(records),
        )
    }

    @Test
    fun normalRange_matchesEvaluatorThresholds() {
        BloodTestField.entries.forEach { field ->
            val range = HealthEvaluator.normalRange(field)
            range.min?.let { assertEquals(field.name, HealthStatus.NORMAL, HealthEvaluator.evaluate(field, it)) }
            range.max?.let { assertEquals(field.name, HealthStatus.NORMAL, HealthEvaluator.evaluate(field, it - 0.01)) }
        }
    }
}
