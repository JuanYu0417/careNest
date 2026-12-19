package com.example.carenest.ui.healthinfo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.carenest.CareNestApplication
import com.example.carenest.data.HealthInfoRepository
import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.HealthInfoResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Loads MedlinePlus articles about the blood test the user picks. */
class HealthInfoViewModel(
    private val repository: HealthInfoRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HealthInfoUiState())
    val uiState: StateFlow<HealthInfoUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load(DEFAULT_FIELD)
    }

    fun onFieldSelected(field: BloodTestField) {
        if (field != _uiState.value.selectedField) load(field)
    }

    /** Called by the "Try Again" button. */
    fun onRetry() = load(_uiState.value.selectedField)

    private fun load(field: BloodTestField) {
        // If the user picks another test quickly, stop the old request.
        loadJob?.cancel()
        _uiState.update { it.copy(selectedField = field, topics = HealthTopicsState.Loading) }
        loadJob = viewModelScope.launch {
            val topics = when (val result = repository.getHealthTopics(field)) {
                is HealthInfoResult.Success ->
                    if (result.topics.isEmpty()) HealthTopicsState.Empty
                    else HealthTopicsState.Success(result.topics)

                is HealthInfoResult.Failure -> HealthTopicsState.Error(result.error)
            }
            _uiState.update { it.copy(topics = topics) }
        }
    }

    companion object {
        /** Glucose is what most users track first. */
        val DEFAULT_FIELD = BloodTestField.FASTING_GLUCOSE

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CareNestApplication
                HealthInfoViewModel(app.container.healthInfoRepository)
            }
        }
    }
}
