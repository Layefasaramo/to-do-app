// viewmodel/RegisterViewModel.kt

package com.example.myapplication.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.data.api.AuthApi
import com.example.todo.data.api.RegisterRequest
import com.example.myapplication.data.repository.TokenRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    object Success : RegisterState()
    data class Error(val message: String) : RegisterState()
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authApi: AuthApi,
    private val tokenRepository: TokenRepository
) : ViewModel() {

    // MutableStateFlow for the registration state.
    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState: StateFlow<RegisterState> = _registerState

    // State for the text fields.
    val name = mutableStateOf("")
    val email = mutableStateOf("")
    val password = mutableStateOf("")
    val confirmPassword = mutableStateOf("")

    fun register() {
        // Validate input fields before making the API call.
        if (name.value.isBlank() || email.value.isBlank() || password.value.isBlank() || confirmPassword.value.isBlank()) {
            _registerState.value = RegisterState.Error("All fields must be filled.")
            return
        }
        if (password.value != confirmPassword.value) {
            _registerState.value = RegisterState.Error("Passwords do not match.")
            return
        }

        _registerState.value = RegisterState.Loading

        viewModelScope.launch {
            try {
                val registerRequest = RegisterRequest(
                    name = name.value,
                    email = email.value,
                    password = password.value
                )
                // Assuming you have a register function in your AuthApi
                val response = authApi.register(registerRequest)
                if (response.isSuccessful && response.body() != null) {
                    val authResponse = response.body()!!
                    tokenRepository.saveAuthToken(authResponse.token)
                    tokenRepository.saveUserName(authResponse.userName) // Assuming the API returns the user's name
                    _registerState.value = RegisterState.Success
                } else {
                    _registerState.value = RegisterState.Error("Registration failed.")
                }
            } catch (e: Exception) {
                _registerState.value = RegisterState.Error("Network error: ${e.message}")
            }
        }
    }

    // Resets the state after a successful registration to prevent
    // unwanted navigation upon recomposition.
    fun resetState() {
        _registerState.value = RegisterState.Idle
        name.value = ""
        email.value = ""
        password.value = ""
        confirmPassword.value = ""
    }
}
