package com.example.carenest.domain.model

/** Logical sections of the blood test form. */
enum class BloodTestGroup {
    CHOLESTEROL_AND_LIPIDS,
    BLOOD_GLUCOSE,
    LONG_TERM_GLUCOSE_CONTROL,
}

/**
 * Every measurable value in a blood test record.
 *
 * [minValid]/[maxValid] are plausibility limits used only for input validation
 * (catching typos such as 55 instead of 5.5). They are NOT reference ranges –
 * see [com.example.carenest.domain.HealthEvaluator] for those.
 */
enum class BloodTestField(
    val unit: MeasurementUnit,
    val group: BloodTestGroup,
    val minValid: Double,
    val maxValid: Double,
) {
    TOTAL_CHOLESTEROL(MeasurementUnit.MMOL_PER_LITRE, BloodTestGroup.CHOLESTEROL_AND_LIPIDS, 0.5, 20.0),
    LDL_CHOLESTEROL(MeasurementUnit.MMOL_PER_LITRE, BloodTestGroup.CHOLESTEROL_AND_LIPIDS, 0.1, 15.0),
    HDL_CHOLESTEROL(MeasurementUnit.MMOL_PER_LITRE, BloodTestGroup.CHOLESTEROL_AND_LIPIDS, 0.1, 5.0),
    TRIGLYCERIDES(MeasurementUnit.MMOL_PER_LITRE, BloodTestGroup.CHOLESTEROL_AND_LIPIDS, 0.1, 50.0),
    FASTING_GLUCOSE(MeasurementUnit.MMOL_PER_LITRE, BloodTestGroup.BLOOD_GLUCOSE, 0.5, 50.0),
    POST_MEAL_GLUCOSE(MeasurementUnit.MMOL_PER_LITRE, BloodTestGroup.BLOOD_GLUCOSE, 0.5, 50.0),
    HBA1C(MeasurementUnit.PERCENT, BloodTestGroup.LONG_TERM_GLUCOSE_CONTROL, 3.0, 20.0),
}
