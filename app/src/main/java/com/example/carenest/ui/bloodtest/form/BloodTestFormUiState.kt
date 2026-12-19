package com.example.carenest.ui.bloodtest.form

import com.example.carenest.domain.HealthEvaluator
import com.example.carenest.domain.MeasurementFormat
import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.BloodTestGroup
import com.example.carenest.domain.model.HealthStatus
import java.time.LocalDate

/**
 * Pages of the add/edit flow:
 * 1. Test date → 2. Blood glucose → (Save, or optionally) 3. Other tests.
 */
enum class FormStep(val number: Int) {
    DATE(1),
    GLUCOSE(2),
    OTHER(3);

    companion object {
        val COUNT = entries.size
    }
}

/** The page on which a field is entered. */
val BloodTestField.step: FormStep
    get() = if (group == BloodTestGroup.BLOOD_GLUCOSE) FormStep.GLUCOSE else FormStep.OTHER

enum class FieldError { INVALID_NUMBER, OUT_OF_RANGE }

enum class FormError { NO_VALUES, FUTURE_DATE, LOAD_FAILED, SAVE_FAILED }

data class BloodTestFormUiState(
    val testDate: LocalDate,
    /** Id of the record being edited, or null when adding a new record. */
    val editingId: Long? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    /** True once the record is stored; the screen then closes. */
    val isSaved: Boolean = false,
    val step: FormStep = FormStep.DATE,
    val inputs: Map<BloodTestField, String> = emptyMap(),
    val fieldErrors: Map<BloodTestField, FieldError> = emptyMap(),
    val formError: FormError? = null,
) {
    val isEditing: Boolean get() = editingId != null

    fun input(field: BloodTestField): String = inputs[field].orEmpty()

    /** Live status for the value currently typed, shown while the user fills the form. */
    fun liveStatus(field: BloodTestField): HealthStatus? {
        val value = MeasurementFormat.parse(input(field)) ?: return null
        if (value < field.minValid || value > field.maxValid) return null
        return HealthEvaluator.evaluate(field, value)
    }
}
