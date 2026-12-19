package com.example.carenest.ui.bloodtest.trend

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.carenest.CareNestApplication
import com.example.carenest.data.BloodTestRepository
import com.example.carenest.domain.FieldTrend
import com.example.carenest.domain.TrendAnalyzer
import com.example.carenest.domain.model.BloodTestField
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class BloodTestTrendUiState(
    val isLoading: Boolean = true,
    /** Fields with at least one measurement; only these can be selected. */
    val availableFields: List<BloodTestField> = emptyList(),
    val selectedField: BloodTestField? = null,
    val trend: FieldTrend? = null,
)

class BloodTestTrendViewModel(
    repository: BloodTestRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    /** The user's choice survives rotation and process death. */
    private val selectedFieldName = savedStateHandle.getStateFlow<String?>(KEY_SELECTED_FIELD, null)

    val uiState: StateFlow<BloodTestTrendUiState> =
        combine(repository.observeRecords(), selectedFieldName) { records, selectedName ->
            val available = TrendAnalyzer.measuredFields(records)
            val requested = selectedName?.let { name -> BloodTestField.entries.find { it.name == name } }
            // Fall back to the first measured field if the choice has no data (e.g. after deleting records).
            val selected = requested?.takeIf { it in available } ?: available.firstOrNull()
            BloodTestTrendUiState(
                isLoading = false,
                availableFields = available,
                selectedField = selected,
                trend = selected?.let { TrendAnalyzer.trendFor(it, records) },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BloodTestTrendUiState())

    fun onFieldSelected(field: BloodTestField) {
        savedStateHandle[KEY_SELECTED_FIELD] = field.name
    }

    companion object {
        private const val KEY_SELECTED_FIELD = "selected_field"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CareNestApplication
                BloodTestTrendViewModel(app.container.bloodTestRepository, createSavedStateHandle())
            }
        }
    }
}
