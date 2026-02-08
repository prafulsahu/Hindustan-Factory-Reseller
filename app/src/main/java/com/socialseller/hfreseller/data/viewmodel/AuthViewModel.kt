package com.socialseller.hfreseller.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.hfreseller.data.model.address.AddAddressResponse
import com.socialseller.hfreseller.data.model.auth.RegisterRequest
import com.socialseller.hfreseller.data.model.auth.RegisterResponse
import com.socialseller.hfreseller.data.repository.auth.AuthRepository
import com.socialseller.hfreseller.uistate.AuthUiState
import com.socialseller.hfreseller.uistate.UiState
import com.socialseller.hfreseller.utility.OneTimeEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    fun sendOtp(phone: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.sendOtp(phone)
            _uiState.value = result.fold(
                onSuccess = { AuthUiState(sendOtpResponse = it) },
                onFailure = { AuthUiState(error = it.message ?: "Unknown error") }
            )
        }
    }

    fun verifyOtp(phone: String, otp: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.verifyOtp(phone, otp)
            _uiState.value = result.fold(
                onSuccess = { AuthUiState(verifyOtpResponse = it) },
                onFailure = { AuthUiState(error = it.message ?: "Unknown error") }
            )
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }


    private val _register = MutableStateFlow(OneTimeEvent(UiState<RegisterResponse>()))
    val register: StateFlow<OneTimeEvent<UiState<RegisterResponse>>> = _register

    fun register(registerRequest: RegisterRequest) {
        viewModelScope.launch {
            _register.value = OneTimeEvent(UiState(isLoading = true))
            val result = repository.register(registerRequest)
            _register.value =
                OneTimeEvent(
                    result.fold(
                        onSuccess = { UiState(data = it) },
                        onFailure = { UiState(error = it.message ?: "Unknown error") }
                    )
                )


        }
    }


}