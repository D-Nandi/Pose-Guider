package com.poseguider.app.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poseguider.app.domain.model.PoseGuide
import com.poseguider.app.domain.repository.PoseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LibraryUiState(
    val selectedCategory: String = "solo",
    val poses: List<PoseGuide> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val repository: PoseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        loadPosesByCategory("solo")
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
        loadPosesByCategory(category)
    }

    fun getFirstPoseForCategory(category: String, onResult: (PoseGuide?) -> Unit) {
        viewModelScope.launch {
            val list = repository.getPoseGuidesByCategory(category).firstOrNull()
            onResult(list?.firstOrNull())
        }
    }

    private fun loadPosesByCategory(category: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.getPoseGuidesByCategory(category).collect { poses ->
                _uiState.update { it.copy(poses = poses, isLoading = false) }
            }
        }
    }
}
