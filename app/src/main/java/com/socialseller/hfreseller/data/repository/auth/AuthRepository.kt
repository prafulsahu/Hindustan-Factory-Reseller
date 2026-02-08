package com.socialseller.hfreseller.data.repository.auth

import android.util.Log
import com.socialseller.hfreseller.data.model.auth.RegisterRequest
import com.socialseller.hfreseller.data.model.auth.RegisterResponse
import com.socialseller.hfreseller.data.model.auth.SendOtpRequest
import com.socialseller.hfreseller.data.model.auth.SendOtpResponse
import com.socialseller.hfreseller.data.model.auth.VerifyOtpRequest
import com.socialseller.hfreseller.data.model.auth.VerifyOtpResponse
import com.socialseller.hfreseller.networklayer.ApiService
import com.socialseller.hfreseller.utility.PreferenceManager
import org.json.JSONObject
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: ApiService,
    private val prefs: PreferenceManager
){

    /** 🔹 Generic safe API wrapper */
    private inline fun <T> safeApiCall(apiCall: () -> Response<T>): Result<T> {
        return try {
            val response = apiCall()
            Log.d("sendOtp", "sendOtp: $response")
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) }
                    ?: Result.failure(Exception("Empty response"))
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Something went wrong"
                val errorMessage = try {
                    // Parse the JSON error
                    val json = JSONObject(errorMsg)
                    if (json.has("error")) {
                        json.getJSONObject("error").optString("message", "Something went wrong")
                    } else {
                        json.optString("message", "Something went wrong")
                    }
                } catch (e: Exception) {
                    "Something went wrong"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.d("sendOtp", "sendOtp catch: ${e.message}")
            Result.failure(e)
        }
    }

    /** 🔹 Send OTP */
    suspend fun sendOtp(phone: String): Result<SendOtpResponse> {
        return safeApiCall {
            val response = api.sendOtp(SendOtpRequest(phone))
            response
        }
    }

    /** 🔹 Verify OTP */
    suspend fun verifyOtp(phone: String, otp: String): Result<VerifyOtpResponse> {
        val result = safeApiCall { api.verifyOtp(VerifyOtpRequest(phone, otp)) }

        result.onSuccess { response ->
            // ✅ Save user info if OTP verified
            prefs.token = response.data.jwt
            prefs.resellerId = response.data.user.ResellerId?.toString()
            prefs.uuid = response.data.user.uuid
            prefs.email = response.data.user.email
            prefs.name = response.data.user.name
            prefs.userId = response.data.user.id
            prefs.mobileNumber = response.data.user.phone
            prefs.isPremium = response.data.user.isPremium
            prefs.avatar = response.data.user.avatar?.url
            prefs.planId = response.data.user.subscription?.PlanId ?: 0
        }

        return result
    }

    suspend fun register(registerRequest: RegisterRequest): Result<RegisterResponse> {
        return safeApiCall {
            val response = api.register(registerRequest)
            response
        }
    }



}