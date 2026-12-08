package com.example.gymquest.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymquest.data.Exercise
import com.example.gymquest.data.ExerciseRepository
import com.example.gymquest.data.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExerciseDetailViewModel(
    private val id: Int,
    private val repository: ExerciseRepository = ExerciseRepository(),
) : ViewModel() {
    private val _state = MutableStateFlow<UiState<Exercise>>(UiState.Loading)
    val state: StateFlow<UiState<Exercise>> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = try {
                UiState.Success(repository.getExercise(id))
            } catch (e: Exception) {
                UiState.Error(e.message ?: "Erreur réseau")
            }
        }
    }
}
