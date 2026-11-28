package com.example.carenest.domain

import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.BloodTestRecord
import com.example.carenest.domain.model.HealthStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class HealthEvaluatorTest {

    @Test
    fun totalCholesterol_thresholds() {
        assertEquals(HealthStatus.NORMAL, HealthEvaluator.evaluate(BloodTestField.TOTAL_CHOLESTEROL, 4.9))
        assertEquals(HealthStatus.BORDERLINE, HealthEvaluator.evaluate(BloodTestField.TOTAL_CHOLESTEROL, 5.0))
        assertEquals(HealthStatus.HIGH, HealthEvaluator.evaluate(BloodTestField.TOTAL_CHOLESTEROL, 6.2))
    }

    @Test
    fun hdl_lowIsBad() {
        assertEquals(HealthStatus.LOW, HealthEvaluator.evaluate(BloodTestField.HDL_CHOLESTEROL, 0.9))
        assertEquals(HealthStatus.BORDERLINE, HealthEvaluator.evaluate(BloodTestField.HDL_CHOLESTEROL, 1.1))
        assertEquals(HealthStatus.NORMAL, HealthEvaluator.evaluate(BloodTestField.HDL_CHOLESTEROL, 1.6))
    }

    @Test
    fun fastingGlucose_allStatuses() {
        assertEquals(HealthStatus.LOW, HealthEvaluator.evaluate(BloodTestField.FASTING_GLUCOSE, 3.5))
        assertEquals(HealthStatus.NORMAL, HealthEvaluator.evaluate(BloodTestField.FASTING_GLUCOSE, 5.5))
        assertEquals(HealthStatus.BORDERLINE, HealthEvaluator.evaluate(BloodTestField.FASTING_GLUCOSE, 6.5))
        assertEquals(HealthStatus.HIGH, HealthEvaluator.evaluate(BloodTestField.FASTING_GLUCOSE, 7.0))
    }

    @Test
    fun hba1c_thresholds() {
        assertEquals(HealthStatus.NORMAL, HealthEvaluator.evaluate(BloodTestField.HBA1C, 5.6))
        assertEquals(HealthStatus.BORDERLINE, HealthEvaluator.evaluate(BloodTestField.HBA1C, 6.0))
        assertEquals(HealthStatus.HIGH, HealthEvaluator.evaluate(BloodTestField.HBA1C, 6.5))
    }

    @Test
    fun overallStatus_isMostSevere() {
        val record = BloodTestRecord(
            testDate = LocalDate.of(2026, 1, 1),
            totalCholesterol = 4.5, // normal
            hdlCholesterol = 0.8,   // low
            hba1c = 6.8,            // high
        )
        assertEquals(HealthStatus.HIGH, HealthEvaluator.overallStatus(record))
    }

    @Test
    fun overallStatus_nullWhenNothingMeasured() {
        assertNull(HealthEvaluator.overallStatus(BloodTestRecord(testDate = LocalDate.of(2026, 1, 1))))
    }
}

class MeasurementFormatTest {

    @Test
    fun parse_acceptsCommaAndDot() {
        assertEquals(5.2, MeasurementFormat.parse("5,2")!!, 0.0001)
        assertEquals(5.2, MeasurementFormat.parse(" 5.2 ")!!, 0.0001)
        assertNull(MeasurementFormat.parse("abc"))
    }

    @Test
    fun sanitize_keepsDigitsAndSingleSeparator() {
        assertEquals("5.25", MeasurementFormat.sanitizeInput("5.2.5"))
        assertEquals("12,3", MeasurementFormat.sanitizeInput("1a2,3"))
        assertEquals("123456", MeasurementFormat.sanitizeInput("1234567"))
    }

    @Test
    fun format_usesLocale() {
        assertEquals("5.2", MeasurementFormat.format(5.2, Locale.US))
        assertEquals("5,2", MeasurementFormat.format(5.2, Locale.forLanguageTag("fi-FI")))
    }
}
