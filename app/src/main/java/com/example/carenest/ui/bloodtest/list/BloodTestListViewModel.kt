package com.example.carenest.ui.bloodtest.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.carenest.CareNestApplication
import com.example.carenest.R
import com.example.carenest.data.BloodTestRepository
import com.example.carenest.domain.model.BloodTestRecord
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BloodTestListUiState(
    val isLoading: Boolean = true,
    /** True when the saved records could not be read. */
    val loadFailed: Boolean = false,
    val records: List<BloodTestRecord> = emptyList(),
    /** String resource id of a short message to show in a snackbar, or null. */
    val message: Int? = null,
)

class BloodTestListViewModel(
    private val repository: BloodTestRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BloodTestListUiState())
    val uiState: StateFlow<BloodTestListUiState> = _uiState.asStateFlow()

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
                // Room sends a new list every time the records change, so the screen updates by itself.
                repository.observeRecords().collect { records ->
                    _uiState.update { it.copy(isLoading = false, records = records) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, loadFailed = true) }
            }
        }
    }

    fun onDeleteRecord(id: Long) {
        viewModelScope.launch {
            val message = try {
                repository.delete(id)
                R.string.msg_record_deleted
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                R.string.error_delete_failed
            }
            _uiState.update { it.copy(message = message) }
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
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
