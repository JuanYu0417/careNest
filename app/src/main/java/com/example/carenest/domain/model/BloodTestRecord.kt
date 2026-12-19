package com.example.carenest.domain.model

import java.time.LocalDate

/**
 * A single blood test result set. Every measurement is optional because a
 * laboratory visit does not always include every test.
 *
 * The flat structure maps 1:1 onto a future Room `@Entity` table.
 */
data class BloodTestRecord(
    val id: Long = 0,
    val testDate: LocalDate,
    val totalCholesterol: Double? = null,
    val ldlCholesterol: Double? = null,
    val hdlCholesterol: Double? = null,
    val triglycerides: Double? = null,
    val fastingGlucose: Double? = null,
    val postMealGlucose: Double? = null,
    val hba1c: Double? = null,
) {
    fun valueOf(field: BloodTestField): Double? = when (field) {
        BloodTestField.TOTAL_CHOLESTEROL -> totalCholesterol
        BloodTestField.LDL_CHOLESTEROL -> ldlCholesterol
        BloodTestField.HDL_CHOLESTEROL -> hdlCholesterol
        BloodTestField.TRIGLYCERIDES -> triglycerides
        BloodTestField.FASTING_GLUCOSE -> fastingGlucose
        BloodTestField.POST_MEAL_GLUCOSE -> postMealGlucose
        BloodTestField.HBA1C -> hba1c
    }

    companion object {
        fun from(id: Long, testDate: LocalDate, values: Map<BloodTestField, Double>) =
            BloodTestRecord(
                id = id,
                testDate = testDate,
                totalCholesterol = values[BloodTestField.TOTAL_CHOLESTEROL],
                ldlCholesterol = values[BloodTestField.LDL_CHOLESTEROL],
                hdlCholesterol = values[BloodTestField.HDL_CHOLESTEROL],
                triglycerides = values[BloodTestField.TRIGLYCERIDES],
                fastingGlucose = values[BloodTestField.FASTING_GLUCOSE],
                postMealGlucose = values[BloodTestField.POST_MEAL_GLUCOSE],
                hba1c = values[BloodTestField.HBA1C],
            )
    }
}
