package com.wexec.memorycardgame.screen.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wexec.memorycardgame.common.datastore.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MenuUiState(
    val userName: String = "",
    val userAvatar: Int = 0,
    val soundEnabled: Boolean = true
)

class MenuViewModel(private val userPreferences: UserPreferences) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    init {
        loadUserData()
    }

    private fun loadUserData() {
        viewModelScope.launch {
            userPreferences.userName.collect { name ->
                _uiState.value = _uiState.value.copy(userName = name ?: "Oyuncu")
            }
        }
        viewModelScope.launch {
            userPreferences.userAvatar.collect { avatar ->
                _uiState.value = _uiState.value.copy(userAvatar = avatar)
            }
        }
        viewModelScope.launch {
            userPreferences.soundEnabled.collect { enabled ->
                _uiState.value = _uiState.value.copy(soundEnabled = enabled)
            }
        }
    }

    fun toggleSound() {
        viewModelScope.launch {
            val newState = !_uiState.value.soundEnabled
            userPreferences.toggleSound(newState)
        }
    }
}

class MenuViewModelFactory(private val userPreferences: UserPreferences) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MenuViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MenuViewModel(userPreferences) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}