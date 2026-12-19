package com.example.carenest.domain

import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.BloodTestRecord
import com.example.carenest.domain.model.HealthStatus

/**
 * Classifies blood test values using general adult reference ranges
 * (based on common European / Finnish Current Care guideline limits).
 *
 * These ranges are informational only; personal treatment targets set by a
 * doctor may differ (e.g. stricter LDL targets for people with diabetes).
 */
object HealthEvaluator {

    fun evaluate(field: BloodTestField, value: Double): HealthStatus = when (field) {
        BloodTestField.TOTAL_CHOLESTEROL -> when {
            value < 5.0 -> HealthStatus.NORMAL
            value < 6.2 -> HealthStatus.BORDERLINE
            else -> HealthStatus.HIGH
        }

        BloodTestField.LDL_CHOLESTEROL -> when {
            value < 3.0 -> HealthStatus.NORMAL
            value < 4.1 -> HealthStatus.BORDERLINE
            else -> HealthStatus.HIGH
        }

        // For HDL ("good" cholesterol) a higher value is better.
        BloodTestField.HDL_CHOLESTEROL -> when {
            value < 1.0 -> HealthStatus.LOW
            value < 1.2 -> HealthStatus.BORDERLINE
            else -> HealthStatus.NORMAL
        }

        BloodTestField.TRIGLYCERIDES -> when {
            value < 1.7 -> HealthStatus.NORMAL
            value < 2.3 -> HealthStatus.BORDERLINE
            else -> HealthStatus.HIGH
        }

        BloodTestField.FASTING_GLUCOSE -> when {
            value < 3.9 -> HealthStatus.LOW
            value < 6.1 -> HealthStatus.NORMAL
            value < 7.0 -> HealthStatus.BORDERLINE
            else -> HealthStatus.HIGH
        }

        BloodTestField.POST_MEAL_GLUCOSE -> when {
            value < 3.9 -> HealthStatus.LOW
            value < 7.8 -> HealthStatus.NORMAL
            value < 11.1 -> HealthStatus.BORDERLINE
            else -> HealthStatus.HIGH
        }

        BloodTestField.HBA1C -> when {
            value < 5.7 -> HealthStatus.NORMAL
            value < 6.5 -> HealthStatus.BORDERLINE
            else -> HealthStatus.HIGH
        }
    }

    /**
     * The NORMAL band for [field], matching the thresholds in [evaluate].
     * A null bound means the range is open on that side.
     */
    fun normalRange(field: BloodTestField): NormalRange = when (field) {
        BloodTestField.TOTAL_CHOLESTEROL -> NormalRange(max = 5.0)
        BloodTestField.LDL_CHOLESTEROL -> NormalRange(max = 3.0)
        BloodTestField.HDL_CHOLESTEROL -> NormalRange(min = 1.2)
        BloodTestField.TRIGLYCERIDES -> NormalRange(max = 1.7)
        BloodTestField.FASTING_GLUCOSE -> NormalRange(min = 3.9, max = 6.1)
        BloodTestField.POST_MEAL_GLUCOSE -> NormalRange(min = 3.9, max = 7.8)
        BloodTestField.HBA1C -> NormalRange(max = 5.7)
    }

    /** Status per measured field; unmeasured fields are omitted. */
    fun evaluate(record: BloodTestRecord): Map<BloodTestField, HealthStatus> =
        BloodTestField.entries.mapNotNull { field ->
            record.valueOf(field)?.let { field to evaluate(field, it) }
        }.toMap()

    /** The most severe status in the record, or null if nothing was measured. */
    fun overallStatus(record: BloodTestRecord): HealthStatus? =
        evaluate(record).values.maxOrNull()
}
