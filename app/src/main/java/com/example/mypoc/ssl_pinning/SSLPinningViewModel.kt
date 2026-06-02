package com.example.mypoc.ssl_pinning

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SSLPinningViewModel() : ViewModel() {

    private val _uiState = MutableStateFlow(SSLPinningUiState())
    val uiState: StateFlow<SSLPinningUiState> = _uiState.asStateFlow()

    private val sslPinningTester = SSLPinningTester()

    fun onUrlChange(newUrl: String) {
        _uiState.update { it.copy(url = newUrl) }
    }

    fun testConnection() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, result = null, isError = false) }
            
            val result = sslPinningTester.testConnection(_uiState.value.url)
            
            result.onSuccess { message ->
                _uiState.update { 
                    it.copy(isLoading = false, result = message, isError = false) 
                }
            }.onFailure { exception ->
                _uiState.update { 
                    it.copy(isLoading = false, result = exception.toString(), isError = true) 
                }
            }
        }
    }
}
