// viewmodel/LoginViewModel.kt

package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.data.api.AuthApi
import com.example.myapplication.data.repository.TokenRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val token: String) : LoginState()
    data class Error(val message: String) : LoginState()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authApi: AuthApi,
    private val tokenRepository: TokenRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    fun login(email: String, password: String) {
        _loginState.value = LoginState.Loading

        viewModelScope.launch {
            try {
                val response = authApi.getAllUsers()
                if (response.isSuccessful) {
                    val users = response.body() ?: emptyList()
                    val matchedUser = users.find { it.email.equals(email.trim(), ignoreCase = true) }

                    if (matchedUser != null) {
                        val token = "dummy_token_for_${matchedUser.first_name}"
                        tokenRepository.saveAuthToken(token)
                        // Corrected: Safely handle a potential null value for first_name
                        val userName = matchedUser.first_name ?: ""
                        tokenRepository.saveUserName(userName)
                        _loginState.value = LoginState.Success(token)
                    } else {
                        _loginState.value = LoginState.Error("Invalid email or password.")
                    }
                } else {
                    _loginState.value = LoginState.Error("Server error: ${response.code()}")
                }
            } catch (e: Exception) {
                _loginState.value = LoginState.Error("Network error: ${e.message}")
            }
        }
    }

    fun resetState() {
        _loginState.value = LoginState.Idle
    }
}
