package com.socialseller.hfreseller.uistate

import com.socialseller.hfreseller.data.model.auth.SendOtpResponse
import com.socialseller.hfreseller.data.model.auth.VerifyOtpResponse

data class AuthUiState(
    val isLoading: Boolean = false,
    val sendOtpResponse: SendOtpResponse? = null,
    val verifyOtpResponse: VerifyOtpResponse? = null,
    val error: String? = null
)
