package com.socialseller.hfreseller.data.repository.review

import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.socialseller.hfreseller.data.model.review.CreateReviewRequest
import com.socialseller.hfreseller.data.model.review.CreateReviewResponse
import com.socialseller.hfreseller.data.model.review.ProductReview
import com.socialseller.hfreseller.data.model.review.Summary
import com.socialseller.hfreseller.data.pagingsource.review.ProductReviewPagingSource
import com.socialseller.hfreseller.networklayer.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductReviewRepository @Inject constructor(
    private val apiService: ApiService
) {

    private val _summaryFlow = MutableStateFlow<Summary?>(null)
    val summaryFlow: StateFlow<Summary?> = _summaryFlow
    fun getProductReviews(productId: Int): Flow<PagingData<ProductReview>> {
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { ProductReviewPagingSource(apiService, productId){summary ->
                _summaryFlow.value = summary

            } }
        ).flow
    }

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

    suspend fun addReview(createReviewRequest: CreateReviewRequest) : Result<CreateReviewResponse>{
        return safeApiCall {apiService.addReview(createReviewRequest)}
    }
}