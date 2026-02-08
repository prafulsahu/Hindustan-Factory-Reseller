package com.socialseller.hfreseller.data.repository.walletandrazor

import android.util.Log
import com.socialseller.hfreseller.data.model.booking.BookingRequest
import com.socialseller.hfreseller.data.model.booking.BookingResponse
import com.socialseller.hfreseller.data.model.buy.BuyRequestRazorPay
import com.socialseller.hfreseller.data.model.buy.BuyResponseRazorPay
import com.socialseller.hfreseller.data.model.global.GlobalDataResponse
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlanVerifyRequest
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlanVerifyResponse
import com.socialseller.hfreseller.networklayer.ApiService
import org.json.JSONObject
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WalletAndRazorRepository @Inject constructor(
    private val apiService: ApiService
) {
    /** 🔹 Generic safe API wrapper */
    private inline fun <T> safeApiCall(apiCall: () -> Response<T>): Result<T> {
        return try {
            val response = apiCall()
            if (response.isSuccessful || response.code() == 304) {
                Log.d("ProductRepository", "safeApiCall: ${response.body()}")
                response.body()?.let { Result.success(it) }
                    ?: Result.failure(Exception("Empty response"))

            } else {
                val errorBody = response.errorBody()?.string()
                val message = try {
                    JSONObject(errorBody ?: "").getString("message")
                } catch (e: Exception) {
                    errorBody ?: "Something went wrong"
                }
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Log.d("ProductRepository", "Exception: ${e}")
            Result.failure(e)

        }
    }

    suspend fun payOnline(buyRequestRazorPay: BuyRequestRazorPay): Result<BuyResponseRazorPay> {
        return safeApiCall {
            val response = apiService.payOnline(buyRequestRazorPay)
            response
        }
    }

    suspend fun buyViaWallet(buyRequestRazorPay: BuyRequestRazorPay): Result<BuyResponseRazorPay> {
        return safeApiCall {
            val response = apiService.buyViaWallet(buyRequestRazorPay)
            response
        }
    }

    suspend fun getGlobalData(): Result<GlobalDataResponse> {
        return safeApiCall {
            val response = apiService.getGlobalData()
            response
        }
    }

    suspend fun buyOrderVerify(request: PremiumPlanVerifyRequest): Result<PremiumPlanVerifyResponse> {
        return safeApiCall {
            val response = apiService.buyOrderVerify(request)
            response
        }
    }

    suspend fun bookProduct(request: BookingRequest): Result<BookingResponse> {
        return safeApiCall {
            val response = apiService.bookProduct(request)
            response
        }
    }

}