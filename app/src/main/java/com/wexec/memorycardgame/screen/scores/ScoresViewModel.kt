package com.wexec.memorycardgame.screen.scores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wexec.memorycardgame.repository.GameRepository
import com.wexec.memorycardgame.room.GameScore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ScoresUiState(
    val singleScores: List<GameScore> = emptyList(),
    val duoScores: List<GameScore> = emptyList(),
    val recentGames: List<GameScore> = emptyList(),
    val selectedTab: Int = 0
)

class ScoresViewModel(private val repository: GameRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ScoresUiState())
    val uiState: StateFlow<ScoresUiState> = _uiState.asStateFlow()

    init {
        loadScores()
    }

    private fun loadScores() {

        viewModelScope.launch {
            repository.getTopSingleScores().collect { scores ->
                _uiState.value = _uiState.value.copy(singleScores = scores)
            }
        }

        viewModelScope.launch {
            repository.getDuoScores().collect { scores ->
                _uiState.value = _uiState.value.copy(duoScores = scores)
            }
        }

        viewModelScope.launch {
            repository.getRecentGames().collect { scores ->
                _uiState.value = _uiState.value.copy(recentGames = scores)
            }
        }
    }

    fun selectTab(index: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = index)
    }

    fun deleteScore(score: GameScore) {
        viewModelScope.launch {
            repository.deleteScore(score)
        }
    }

    fun clearAllScores() {
        viewModelScope.launch {
            repository.clearAllScores()
        }
    }
}

class ScoresViewModelFactory(private val repository: GameRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ScoresViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ScoresViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}