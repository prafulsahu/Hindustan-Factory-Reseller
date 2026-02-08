package com.socialseller.hfreseller.data.repository.reseller

import android.util.Log
import com.socialseller.hfreseller.data.model.aboutme.AboutMeResponse
import com.socialseller.hfreseller.data.model.check.CheckProductRequest
import com.socialseller.hfreseller.data.model.check.CheckProductResponse
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlan
import com.socialseller.hfreseller.data.model.reseller.ResellerDataResponse
import com.socialseller.hfreseller.data.viewmodel.reseller.JoinReseller
import com.socialseller.hfreseller.data.viewmodel.reseller.ResellerId
import javax.inject.Inject
import javax.inject.Singleton
import com.socialseller.hfreseller.networklayer.ApiService
import org.json.JSONObject
import retrofit2.Response


@Singleton
class ResellerRepository @Inject constructor(
    private val apiService: ApiService
) {

    private inline fun <T> safeApiCall(apiCall: () -> Response<T>): Result<T> {
        return try {
            val response = apiCall()
            Log.d("ResellerRepository", "safeApiCall: ${response.body()}")
            Log.d("ResellerRepository", "error: ${response.errorBody()?.string()}")
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) }
                    ?: Result.failure(Exception("Empty response"))
            } else {
                val errorBody = response.errorBody()?.string()
                val message = try {
                    JSONObject(errorBody ?: "").getString("message")
                } catch (e: Exception) {
                    errorBody ?: "Something went wrong"
                }
                Log.d("ResellerRepository", "error: $message")
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Log.d("ResellerRepository", "error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun getResellerWithUid(rid: String): Result<ResellerDataResponse> {
        return safeApiCall { apiService.getResellerWithUid(rid) }
    }

    suspend fun joinResellerData(rid: ResellerId): Result<JoinReseller> {
        return safeApiCall { apiService.joinResellerData(rid) }
    }

    suspend fun aboutMe(): Result<AboutMeResponse> {
        return safeApiCall { apiService.aboutMe() }
    }

    suspend fun checkProduct(checkProductRequest: CheckProductRequest): Result<CheckProductResponse> {
        return safeApiCall { apiService.checkProduct(checkProductRequest) }
    }

}