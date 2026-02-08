package com.socialseller.hfreseller.data.repository.order

import android.util.Log
import com.socialseller.hfreseller.data.model.cart.AddToCartResponse
import com.socialseller.hfreseller.data.model.myorder.MyOrderResponse
import com.socialseller.hfreseller.data.model.order.OrderRequest
import com.socialseller.hfreseller.data.model.order.OrderResponse
import com.socialseller.hfreseller.data.model.orderedproductdetails.OrderProductDetailsResponse
import com.socialseller.hfreseller.networklayer.ApiService
import com.socialseller.hfreseller.utility.PreferenceManager
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class OrderRepository @Inject constructor(
    private val api: ApiService,
    private val prefs: PreferenceManager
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

    suspend fun placeOrder(orderRequest: OrderRequest): Result<OrderResponse> {
        return safeApiCall { api.placeOrder(orderRequest) }
    }
    suspend fun emptyCart(): Result<AddToCartResponse> {
        return safeApiCall { api.emptyCart() }
    }

    suspend fun getMyOrders(orderStatus:String? = null) : Result<MyOrderResponse>{
        return safeApiCall {api.getMyOrders(orderStatus)}
    }

    suspend fun getOrderDetails(orderId: Int) : Result<OrderProductDetailsResponse>{
        return safeApiCall {api.getOrderDetails(orderId)}
    }

}