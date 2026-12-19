package com.example.carenest.ui.bloodtest.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.carenest.R
import com.example.carenest.domain.MeasurementFormat
import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.BloodTestGroup
import com.example.carenest.domain.model.HealthStatus
import com.example.carenest.domain.model.MeasurementUnit

/** Maps domain enums to user-visible string resources. */

@get:StringRes
val MeasurementUnit.symbolRes: Int
    get() = when (this) {
        MeasurementUnit.MMOL_PER_LITRE -> R.string.unit_mmol_per_litre
        MeasurementUnit.PERCENT -> R.string.unit_percent
    }

/** Localised unit symbol of this field, e.g. "mmol/L". */
@Composable
fun BloodTestField.unitText(): String = stringResource(unit.symbolRes)

/** A value with its unit, e.g. "5.4 mmol/L". */
@Composable
fun measurementText(value: Double, unit: MeasurementUnit): String =
    stringResource(R.string.measurement_value, MeasurementFormat.format(value), stringResource(unit.symbolRes))

@get:StringRes
val BloodTestField.labelRes: Int
    get() = when (this) {
        BloodTestField.TOTAL_CHOLESTEROL -> R.string.field_total_cholesterol
        BloodTestField.LDL_CHOLESTEROL -> R.string.field_ldl
        BloodTestField.HDL_CHOLESTEROL -> R.string.field_hdl
        BloodTestField.TRIGLYCERIDES -> R.string.field_triglycerides
        BloodTestField.FASTING_GLUCOSE -> R.string.field_fasting_glucose
        BloodTestField.POST_MEAL_GLUCOSE -> R.string.field_post_meal_glucose
        BloodTestField.HBA1C -> R.string.field_hba1c
    }

@get:StringRes
val BloodTestField.shortLabelRes: Int
    get() = when (this) {
        BloodTestField.TOTAL_CHOLESTEROL -> R.string.short_total_cholesterol
        BloodTestField.LDL_CHOLESTEROL -> R.string.short_ldl
        BloodTestField.HDL_CHOLESTEROL -> R.string.short_hdl
        BloodTestField.TRIGLYCERIDES -> R.string.short_triglycerides
        BloodTestField.FASTING_GLUCOSE -> R.string.short_fasting_glucose
        BloodTestField.POST_MEAL_GLUCOSE -> R.string.short_post_meal_glucose
        BloodTestField.HBA1C -> R.string.short_hba1c
    }

@get:StringRes
val BloodTestField.referenceRes: Int
    get() = when (this) {
        BloodTestField.TOTAL_CHOLESTEROL -> R.string.ref_total_cholesterol
        BloodTestField.LDL_CHOLESTEROL -> R.string.ref_ldl
        BloodTestField.HDL_CHOLESTEROL -> R.string.ref_hdl
        BloodTestField.TRIGLYCERIDES -> R.string.ref_triglycerides
        BloodTestField.FASTING_GLUCOSE -> R.string.ref_fasting_glucose
        BloodTestField.POST_MEAL_GLUCOSE -> R.string.ref_post_meal_glucose
        BloodTestField.HBA1C -> R.string.ref_hba1c
    }

@get:StringRes
val BloodTestGroup.titleRes: Int
    get() = when (this) {
        BloodTestGroup.CHOLESTEROL_AND_LIPIDS -> R.string.group_lipids
        BloodTestGroup.BLOOD_GLUCOSE -> R.string.group_glucose
        BloodTestGroup.LONG_TERM_GLUCOSE_CONTROL -> R.string.group_long_term
    }

@get:StringRes
val HealthStatus.labelRes: Int
    get() = when (this) {
        HealthStatus.NORMAL -> R.string.status_normal
        HealthStatus.BORDERLINE -> R.string.status_borderline
        HealthStatus.HIGH -> R.string.status_high
        HealthStatus.LOW -> R.string.status_low
    }
