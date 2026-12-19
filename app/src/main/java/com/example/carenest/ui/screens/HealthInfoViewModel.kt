package com.example.carenest.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carenest.data.HealthArticle
import com.example.carenest.data.HealthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** The four states the Health Info screen can be in. */
enum class LoadState { LOADING, SUCCESS, NO_DATA, ERROR }

data class HealthInfoUiState(
    val loadState: LoadState = LoadState.LOADING,
    val articles: List<HealthArticle> = emptyList(),
)

class HealthInfoViewModel(
    private val repository: HealthRepository = HealthRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(HealthInfoUiState())
    val uiState: StateFlow<HealthInfoUiState> = _uiState

    init {
        loadArticles()
    }

    /** Called at start and by the Retry button. */
    fun loadArticles() {
        _uiState.value = HealthInfoUiState(loadState = LoadState.LOADING)
        viewModelScope.launch {
            _uiState.value = try {
                val articles = repository.getArticles()
                if (articles.isEmpty()) {
                    HealthInfoUiState(loadState = LoadState.NO_DATA)
                } else {
                    HealthInfoUiState(loadState = LoadState.SUCCESS, articles = articles)
                }
            } catch (e: CancellationException) {
                throw e // The screen was closed: let the coroutine stop normally.
            } catch (e: Exception) {
                // No internet, server error (HTTP 500...) or a broken response.
                HealthInfoUiState(loadState = LoadState.ERROR)
            }
        }
    }
}
