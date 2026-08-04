package com.example.ui.viewmodels

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainViewModel : ViewModel() {
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun setAuthenticated(value: Boolean) {
        _isAuthenticated.update { value }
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

    fun showMessage(message: String) {
        _userMessage.update { message }
    }

    fun clearUserMessage() {
        _userMessage.update { null }
    }
}
