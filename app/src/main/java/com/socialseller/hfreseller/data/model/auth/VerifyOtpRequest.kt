package com.socialseller.hfreseller.data.model.auth

data class VerifyOtpRequest(val phone: String, val otp: String)

data class RegisterRequest(
    val email: String,
    val name: String,
    val username: String,
    val phone:String
)

data class RegisterResponse(
    val message : String,
    val data : RegisterRequest
)

