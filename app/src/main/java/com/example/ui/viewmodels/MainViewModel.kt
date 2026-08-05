package com.example.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserAccountEntity
import com.example.data.repository.MedicalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(private val repository: MedicalRepository) : ViewModel() {
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _currentUser = MutableStateFlow<UserAccountEntity?>(null)
    val currentUser: StateFlow<UserAccountEntity?> = _currentUser.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _mustChangePassword = MutableStateFlow(false)
    val mustChangePassword: StateFlow<Boolean> = _mustChangePassword.asStateFlow()

    fun login(username: String, passwordHash: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUserByUsername(username)
            if (user != null && user.passwordHash == passwordHash) {
                _currentUser.value = user
                if (user.isFirstLogin) {
                    _mustChangePassword.value = true
                } else {
                    _isAuthenticated.value = true
                }
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _isAuthenticated.value = false
        _selectedTab.value = 0
    }

    fun setAuthenticated(value: Boolean) {
        _isAuthenticated.update { value }
    }

    fun changePassword(newPassword: String, onResult: (String) -> Unit) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updatedUser = user.copy(passwordHash = newPassword, isFirstLogin = false)
            repository.updateUserAccount(updatedUser)
            _currentUser.value = updatedUser
            if (_mustChangePassword.value) {
                _mustChangePassword.value = false
                _isAuthenticated.value = true
            }
            onResult("تم تغيير كلمة المرور بنجاح")
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        _isDarkMode.update { enabled }
    }

    fun selectTab(index: Int) {
        _selectedTab.update { index }
        _searchQuery.update { "" } // Clear search when changing tabs
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.update { query }
    }

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing = _isSyncing.asStateFlow()

    init {
        viewModelScope.launch {
            _isSyncing.value = true
            repository.ensureInitialData()
            _isSyncing.value = false
        }
    }

    fun syncData() {
        viewModelScope.launch {
            _isSyncing.value = true
            repository.syncWithFirestore()
            _isSyncing.value = false
        }
    }

    fun showMessage(message: String) {
        _userMessage.update { message }
    }

    fun clearUserMessage() {
        _userMessage.update { null }
    }
}
