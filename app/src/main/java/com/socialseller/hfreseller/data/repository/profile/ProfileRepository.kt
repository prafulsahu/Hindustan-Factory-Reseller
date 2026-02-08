package com.socialseller.hfreseller.data.repository.profile

import android.util.Log
import com.socialseller.hfreseller.data.model.courses.VideoResponse
import com.socialseller.hfreseller.data.model.helpandsupport.FactoryData
import com.socialseller.hfreseller.data.model.premiumplan.PremiumCheckOut
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlan
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlanRequest
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlanVerifyRequest
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlanVerifyResponse
import com.socialseller.hfreseller.data.model.profile.AddMoneyRequest
import com.socialseller.hfreseller.data.model.profile.AddMoneyResponse
import com.socialseller.hfreseller.data.model.profile.BankDetailsResponse
import com.socialseller.hfreseller.data.model.profile.BankTransferRequest
import com.socialseller.hfreseller.data.model.profile.BankTransferResponse
import com.socialseller.hfreseller.data.model.profile.FileUploadResponse
import com.socialseller.hfreseller.data.model.profile.UPITransferRequest
import com.socialseller.hfreseller.data.model.services.ServicesResponse
import com.socialseller.hfreseller.data.model.user.UpdateUserRequest
import com.socialseller.hfreseller.networklayer.ApiService
import okhttp3.MultipartBody
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val apiService: ApiService
) {
    private inline fun <T> safeApiCall(apiCall: () -> Response<T>): Result<T> {
        return try {
            val response = apiCall()
            Log.d("Banner images", "safeApiCall: $response")
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) }
                    ?: Result.failure(Exception("Empty response"))
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Something went wrong"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Log.d("Banner images", "error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun getPlans(): Result<PremiumPlan> {
        return safeApiCall { apiService.getPlans() }
    }

    suspend fun planCheckOut(premiumPlanRequest: PremiumPlanRequest): Result<PremiumCheckOut> {
        return safeApiCall { apiService.planCheckOut(premiumPlanRequest)}
    }

    suspend fun planVerify(premiumPlanVerifyRequest: PremiumPlanVerifyRequest): Result<PremiumPlanVerifyResponse> {
        return safeApiCall { apiService.planVerify(premiumPlanVerifyRequest)}

    }

    suspend fun getTutorial(): Result<VideoResponse>{
        return safeApiCall { apiService.getTutorial() }
    }
    suspend fun getBankDetails() : Result<BankDetailsResponse>{
        return safeApiCall { apiService.getBankDetails() }
    }

    suspend fun requestWithdrawalUpi(request: UPITransferRequest) : Result<BankTransferResponse>{
        return safeApiCall { apiService.requestWithdrawalUpi(request) }
    }

    suspend fun requestWithdrawalBank(request: BankTransferRequest) : Result<BankTransferResponse>{
        return safeApiCall { apiService.requestWithdrawalBank(request) }
    }

    suspend fun uploadFile(filePart: MultipartBody.Part): Result<List<FileUploadResponse>> {
        return safeApiCall { apiService.uploadFile(filePart) }
    }

    suspend fun addMoney(request: AddMoneyRequest) : Result<AddMoneyResponse>{
        return safeApiCall { apiService.addMoney(request) }
    }

    suspend fun globalBrand() : Result<FactoryData>{
        return safeApiCall { apiService.globalBrand() }
    }

    suspend fun getAllServices() : Result<ServicesResponse>{
        return safeApiCall { apiService.getAllServices() }
    }

    suspend fun updateUser(id:String,updateUserRequest: UpdateUserRequest): Result<UpdateUserRequest>{
        return safeApiCall { apiService.updateUser(id,updateUserRequest) }
    }

}