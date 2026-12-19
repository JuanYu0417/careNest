package com.example.carenest.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.carenest.data.GlucoseEntry
import com.example.carenest.data.GlucoseRepository
import com.example.carenest.data.glucoseDataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: GlucoseRepository) : ViewModel() {

    /** Saved results for the screen, newest first. If reading fails, show an empty list. */
    val history: StateFlow<List<GlucoseEntry>> = repository.entries
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Saves the value with the current date and time. */
    fun save(value: Double) {
        viewModelScope.launch { repository.save(value) }
    }

    fun clearAll() {
        viewModelScope.launch { repository.clear() }
    }

    companion object {
        /** Tells viewModel() how to create this ViewModel: it needs the app's DataStore. */
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY]!!
                HomeViewModel(GlucoseRepository(app.glucoseDataStore))
            }
        }
    }
}
