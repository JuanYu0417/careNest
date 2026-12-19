package com.example.carenest.ui.healthinfo

import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.HealthInfoError
import com.example.carenest.domain.model.HealthTopic

/** State of the request for the currently selected test. */
sealed interface HealthTopicsState {
    data object Loading : HealthTopicsState
    data class Success(val topics: List<HealthTopic>) : HealthTopicsState
    data object Empty : HealthTopicsState
    data class Error(val error: HealthInfoError) : HealthTopicsState
}

data class HealthInfoUiState(
    val selectedField: BloodTestField = HealthInfoViewModel.DEFAULT_FIELD,
    val topics: HealthTopicsState = HealthTopicsState.Loading,
)
