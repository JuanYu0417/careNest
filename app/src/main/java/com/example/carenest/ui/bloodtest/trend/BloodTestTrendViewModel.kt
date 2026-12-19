package com.example.carenest.ui.bloodtest.trend

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.carenest.CareNestApplication
import com.example.carenest.data.BloodTestRepository
import com.example.carenest.domain.FieldTrend
import com.example.carenest.domain.TrendAnalyzer
import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.BloodTestRecord
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BloodTestTrendUiState(
    val isLoading: Boolean = true,
    /** True when the saved records could not be read. */
    val loadFailed: Boolean = false,
    /** Tests with at least one measurement; only these can be selected. */
    val availableFields: List<BloodTestField> = emptyList(),
    val selectedField: BloodTestField? = null,
    val trend: FieldTrend? = null,
)

class BloodTestTrendViewModel(
    private val repository: BloodTestRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BloodTestTrendUiState())
    val uiState: StateFlow<BloodTestTrendUiState> = _uiState.asStateFlow()

    private var records: List<BloodTestRecord> = emptyList()
    private var selectedField: BloodTestField? = null
    private var loadJob: Job? = null

    init {
        loadRecords()
    }

    /** Starts listening to the database. Also used by the "Try Again" button. */
    fun loadRecords() {
        loadJob?.cancel()
        _uiState.update { it.copy(isLoading = true, loadFailed = false) }
        loadJob = viewModelScope.launch {
            try {
                repository.observeRecords().collect { newRecords ->
                    records = newRecords
                    updateState()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, loadFailed = true) }
            }
        }
    }

    fun onFieldSelected(field: BloodTestField) {
        selectedField = field
        updateState()
    }

    /** Recalculates the trend for the selected test from the current records. */
    private fun updateState() {
        val available = TrendAnalyzer.measuredFields(records)
        // If the chosen test has no data (e.g. after deleting records), show the first one that has.
        val selected = selectedField?.takeIf { it in available } ?: available.firstOrNull()
        _uiState.value = BloodTestTrendUiState(
            isLoading = false,
            availableFields = available,
            selectedField = selected,
            trend = selected?.let { TrendAnalyzer.trendFor(it, records) },
        )
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CareNestApplication
                BloodTestTrendViewModel(app.container.bloodTestRepository)
            }
        }
    }
}
