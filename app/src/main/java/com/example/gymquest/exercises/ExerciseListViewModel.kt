package com.example.gymquest.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymquest.data.Exercise
import com.example.gymquest.data.ExerciseRepository
import com.example.gymquest.data.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExerciseListViewModel(
    private val repository: ExerciseRepository = ExerciseRepository(),
) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<Exercise>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Exercise>>> = _state.asStateFlow()

    private val _category = MutableStateFlow<Int?>(null)
    val category: StateFlow<Int?> = _category.asStateFlow()

    private var loadJob: Job? = null

    init {
        refresh()
    }

    fun selectCategory(id: Int?) {
        if (_category.value == id) return
        _category.value = id
        refresh()
    }

    fun refresh() {
        loadJob?.cancel()
        _state.value = UiState.Loading
        loadJob = viewModelScope.launch {
            _state.value = try {
                UiState.Success(repository.getExercises(_category.value))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error(e.message ?: "Erreur réseau")
            }
        }
    }
}
