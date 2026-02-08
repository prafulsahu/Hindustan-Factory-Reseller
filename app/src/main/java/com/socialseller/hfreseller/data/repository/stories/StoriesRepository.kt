package com.socialseller.hfreseller.data.repository.stories

import android.util.Log
import com.socialseller.hfreseller.data.model.shorts.ShortsResponse
import com.socialseller.hfreseller.networklayer.ApiService
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StoriesRepository @Inject constructor(
    private val apiService: ApiService
) {

    private inline fun <T> safeApiCall(apiCall: () -> Response<T>): Result<T> {
        return try {
            val response = apiCall()
            Log.d("StoriesRepository", "safeApiCall: $response")
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) }
                    ?: Result.failure(Exception("Empty response"))
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Something went wrong"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Log.d("StoriesRepository", "error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun getStories() : Result<ShortsResponse>{
        return safeApiCall {apiService.getStories()}
    }

}