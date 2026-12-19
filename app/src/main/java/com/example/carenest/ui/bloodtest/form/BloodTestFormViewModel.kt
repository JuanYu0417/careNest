package com.example.carenest.ui.bloodtest.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.carenest.CareNestApplication
import com.example.carenest.data.BloodTestRepository
import com.example.carenest.domain.MeasurementFormat
import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.BloodTestRecord
import com.example.carenest.ui.navigation.CareNestDestinations
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

class BloodTestFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: BloodTestRepository,
    private val today: () -> LocalDate = { LocalDate.now() },
) : ViewModel() {

    /** Navigation argument; a value ≤ 0 means "add a new record". */
    private val recordId: Long? =
        savedStateHandle.get<Long>(CareNestDestinations.ARG_RECORD_ID)?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(
        BloodTestFormUiState(testDate = today(), editingId = recordId, isLoading = recordId != null)
    )
    val uiState: StateFlow<BloodTestFormUiState> = _uiState.asStateFlow()

    init {
        if (recordId != null) loadRecord(recordId)
    }

    private fun loadRecord(id: Long) {
        viewModelScope.launch {
            val record = try {
                repository.getById(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Could not read the record: let the user enter it as a new one instead.
                _uiState.update { it.copy(isLoading = false, editingId = null, formError = FormError.LOAD_FAILED) }
                return@launch
            }
            _uiState.update { state ->
                if (record == null) {
                    // Record was deleted meanwhile: fall back to adding a new one.
                    state.copy(isLoading = false, editingId = null)
                } else {
                    state.copy(
                        isLoading = false,
                        testDate = record.testDate,
                        inputs = BloodTestField.entries.mapNotNull { field ->
                            record.valueOf(field)?.let { field to MeasurementFormat.format(it) }
                        }.toMap(),
                    )
                }
            }
        }
    }

    fun onDateSelected(date: LocalDate) = _uiState.update {
        it.copy(testDate = date, formError = null)
    }

    fun onValueChange(field: BloodTestField, raw: String) = _uiState.update {
        it.copy(
            inputs = it.inputs + (field to MeasurementFormat.sanitizeInput(raw)),
            fieldErrors = it.fieldErrors - field,
            formError = null,
        )
    }

    /** Page 1 → 2 (Next) and page 2 → 3 (Other Tests). The current page is validated first. */
    fun onNext() {
        val state = _uiState.value
        when (state.step) {
            FormStep.DATE ->
                if (state.testDate.isAfter(today())) {
                    _uiState.update { it.copy(formError = FormError.FUTURE_DATE) }
                } else {
                    goTo(FormStep.GLUCOSE)
                }

            FormStep.GLUCOSE -> {
                val errors = validate(state, BloodTestField.entries.filter { it.step == FormStep.GLUCOSE }).errors
                if (errors.isNotEmpty()) {
                    _uiState.update { it.copy(fieldErrors = errors) }
                } else {
                    goTo(FormStep.OTHER)
                }
            }

            FormStep.OTHER -> Unit // Last page: only Save is available.
        }
    }

    /** Goes to the previous page. Returns false on the first page so the caller can leave the flow. */
    fun onBack(): Boolean {
        val previous = when (_uiState.value.step) {
            FormStep.DATE -> return false
            FormStep.GLUCOSE -> FormStep.DATE
            FormStep.OTHER -> FormStep.GLUCOSE
        }
        goTo(previous)
        return true
    }

    /** Saves everything entered on all pages (available on pages 2 and 3). */
    fun onSave() {
        val state = _uiState.value
        if (state.isSaving || state.isSaved || state.isLoading) return

        val result = validate(state, BloodTestField.entries)
        when {
            state.testDate.isAfter(today()) ->
                _uiState.update { it.copy(step = FormStep.DATE, formError = FormError.FUTURE_DATE) }

            result.errors.isNotEmpty() -> _uiState.update {
                // Stay on this page if it has an error, otherwise show the page that does.
                val errorStep = result.errors.keys.map { f -> f.step }
                    .let { steps -> if (state.step in steps) state.step else steps.first() }
                it.copy(fieldErrors = result.errors, step = errorStep)
            }

            result.values.isEmpty() ->
                _uiState.update { it.copy(formError = FormError.NO_VALUES) }

            else -> {
                _uiState.update { it.copy(isSaving = true, formError = null) }
                viewModelScope.launch {
                    try {
                        repository.upsert(BloodTestRecord.from(state.editingId ?: 0L, state.testDate, result.values))
                        _uiState.update { it.copy(isSaving = false, isSaved = true) }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        // Keep everything the user typed so they can simply tap Save again.
                        _uiState.update { it.copy(isSaving = false, formError = FormError.SAVE_FAILED) }
                    }
                }
            }
        }
    }

    private fun goTo(step: FormStep) = _uiState.update { it.copy(step = step, formError = null) }

    private class ValidationResult(
        val values: Map<BloodTestField, Double>,
        val errors: Map<BloodTestField, FieldError>,
    )

    private fun validate(state: BloodTestFormUiState, fields: List<BloodTestField>): ValidationResult {
        val values = mutableMapOf<BloodTestField, Double>()
        val errors = mutableMapOf<BloodTestField, FieldError>()
        for (field in fields) {
            val text = state.input(field)
            if (text.isBlank()) continue
            val value = MeasurementFormat.parse(text)
            when {
                value == null -> errors[field] = FieldError.INVALID_NUMBER
                value < field.minValid || value > field.maxValid -> errors[field] = FieldError.OUT_OF_RANGE
                else -> values[field] = value
            }
        }
        return ValidationResult(values, errors)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CareNestApplication
                BloodTestFormViewModel(createSavedStateHandle(), app.container.bloodTestRepository)
            }
        }
    }
}
