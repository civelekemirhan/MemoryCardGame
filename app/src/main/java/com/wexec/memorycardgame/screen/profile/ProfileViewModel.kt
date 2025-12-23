package com.wexec.memorycardgame.screen.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wexec.memorycardgame.common.datastore.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class ProfileUiState(
    val userName: String = "",
    val selectedAvatar: Int = 0
)

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val userPreferences = UserPreferences(application)

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadUserData()
    }

    private fun loadUserData() {
        viewModelScope.launch {
            val name = userPreferences.userName.first() ?: ""
            val avatar = userPreferences.userAvatar.first()
            _uiState.value = ProfileUiState(
                userName = name,
                selectedAvatar = avatar
            )
        }
    }

    fun updateUserName(name: String) {
        _uiState.value = _uiState.value.copy(userName = name)
    }

    fun selectAvatar(index: Int) {
        _uiState.value = _uiState.value.copy(selectedAvatar = index)
    }

    fun saveProfile(onComplete: () -> Unit) {
        viewModelScope.launch {
            userPreferences.saveUserData(
                _uiState.value.userName,
                _uiState.value.selectedAvatar
            )
            onComplete()
        }
    }
}

class ProfileViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}