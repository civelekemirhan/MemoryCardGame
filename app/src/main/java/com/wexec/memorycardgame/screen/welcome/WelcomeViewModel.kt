package com.wexec.memorycardgame.screen.welcome

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wexec.memorycardgame.common.datastore.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WelcomeUiState(
    val userName: String = "",
    val selectedAvatar: Int = 0,
    val isLoading: Boolean = true,
    val shouldShowWelcome: Boolean = true
)

class WelcomeViewModel(application: Application) : AndroidViewModel(application) {
    private val userPreferences = UserPreferences(application)

    private val _uiState = MutableStateFlow(WelcomeUiState())
    val uiState: StateFlow<WelcomeUiState> = _uiState.asStateFlow()

    init {
        checkFirstTime()
    }

    private fun checkFirstTime() {
        viewModelScope.launch {
            userPreferences.isFirstTime.collect { isFirst ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    shouldShowWelcome = isFirst
                )
            }
        }
    }

    fun updateUserName(name: String) {
        _uiState.value = _uiState.value.copy(userName = name)
    }

    fun selectAvatar(index: Int) {
        _uiState.value = _uiState.value.copy(selectedAvatar = index)
    }

    fun saveUserData(onComplete: () -> Unit) {
        viewModelScope.launch {
            userPreferences.saveUserData(
                _uiState.value.userName,
                _uiState.value.selectedAvatar
            )
            onComplete()
        }
    }
}

class WelcomeViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WelcomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WelcomeViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}