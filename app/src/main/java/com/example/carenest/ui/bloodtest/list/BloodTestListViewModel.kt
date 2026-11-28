package com.example.carenest.ui.bloodtest.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.carenest.CareNestApplication
import com.example.carenest.data.BloodTestRepository
import com.example.carenest.domain.model.BloodTestRecord
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BloodTestListUiState(
    val isLoading: Boolean = true,
    val records: List<BloodTestRecord> = emptyList(),
)

sealed interface BloodTestListEvent {
    data object RecordDeleted : BloodTestListEvent
}

class BloodTestListViewModel(
    private val repository: BloodTestRepository,
) : ViewModel() {

    val uiState: StateFlow<BloodTestListUiState> = repository.observeRecords()
        .map { BloodTestListUiState(isLoading = false, records = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BloodTestListUiState())

    private val _events = Channel<BloodTestListEvent>(Channel.BUFFERED)
    val events: Flow<BloodTestListEvent> = _events.receiveAsFlow()

    fun onDeleteRecord(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
            _events.send(BloodTestListEvent.RecordDeleted)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CareNestApplication
                BloodTestListViewModel(app.container.bloodTestRepository)
            }
        }
    }
}
