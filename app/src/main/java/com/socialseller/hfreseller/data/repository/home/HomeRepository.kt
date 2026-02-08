package com.socialseller.hfreseller.data.repository.home

import android.util.Log
import com.socialseller.hfreseller.data.model.address.AddAddressRequest
import com.socialseller.hfreseller.data.model.address.AddAddressResponse
import com.socialseller.hfreseller.data.model.address.UserAddressResponse
import com.socialseller.hfreseller.data.model.cart.AddToCartRequest
import com.socialseller.hfreseller.data.model.cart.AddToCartResponse
import com.socialseller.hfreseller.data.model.home.BannerResponse
import com.socialseller.hfreseller.data.model.home.CategoryResponse
import com.socialseller.hfreseller.data.model.home.CollectionResponse
import com.socialseller.hfreseller.data.model.product.ProductResponse
import com.socialseller.hfreseller.data.model.product.ProductResponses
import com.socialseller.hfreseller.data.model.productdetails.apiproductdetails.ProductDetailResponse
import com.socialseller.hfreseller.data.model.resellerproduct.ResellerProductResponse
import com.socialseller.hfreseller.data.model.subcategory.SubcategoryResponse
import com.socialseller.hfreseller.data.model.wishlist.SelectedProductsRequest
import com.socialseller.hfreseller.networklayer.ApiService
import com.socialseller.hfreseller.utility.PreferenceManager
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeRepository @Inject constructor(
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

    suspend fun getBanner(): Result<BannerResponse> {
        return safeApiCall { api.getBanners() }
    }

    suspend fun getCategories(): Result<CategoryResponse> {
        return safeApiCall { api.getCategories() }

    }

    suspend fun getCollections(): Result<CollectionResponse> {
        return safeApiCall { api.getCollections() }
    }

    suspend fun getTrendingProduct(id: Int): Result<ProductResponse> {
        return safeApiCall {
            val response = api.trendingProduct(id)
            Log.d("Trending product", "getTrendingProduct: ${response.body()}")
            response

        }
    }

    suspend fun randomProducts(productNumber: Int): Result<ProductResponse> {
        return safeApiCall {
            val response = api.randomProducts(productNumber)
            Log.d("random product", "randomProducts: $response")
            Log.d("random product", "randomProducts: ${response.body()}")
            response
        }
    }

    suspend fun getResellerProducts(id: String): Result<ResellerProductResponse> {
        return safeApiCall {
            val response = api.getResellerProducts(id)
            Log.d("random reseller product", "randomProducts: $response")
            Log.d("random reseller product", "randomProducts: ${response.body()}")
            response
        }
    }

    suspend fun categoryProducts(categoryId: Int): Result<ProductResponses> {
        return safeApiCall { api.categoryProducts(categoryId) }
    }

    suspend fun subcategoryProducts(subcategoryId: Int): Result<SubcategoryResponse> {
        return safeApiCall { api.subcategoryProducts(subcategoryId) }
    }

    suspend fun productDetails(productId: Int, rid: Int): Result<ProductDetailResponse> {
        return safeApiCall {
            val response = api.productDetails(productId, rid)
            Log.d("product details ", "randomProducts: $response")
            Log.d("product details ", "randomProducts: ${response.body()}")
            response
        }
    }

    suspend fun getWishListProduct(selectedProductsRequest: SelectedProductsRequest): Result<ProductResponse> {
        return safeApiCall { api.getWishListProduct(selectedProductsRequest) }
    }

    suspend fun addToCart(addToCartRequest: AddToCartRequest): Result<AddToCartResponse> {
        return safeApiCall { api.addToCart(addToCartRequest) }

    }

    suspend fun removeFromCart(variantId: Int): Result<AddToCartResponse> {
        return safeApiCall { api.removeFromCart(variantId) }
    }

    suspend fun getUserAddress(): Result<UserAddressResponse> {
        return safeApiCall { api.getUserAddress() }

    }

    suspend fun addUserAddress(addAddressRequest: AddAddressRequest): Result<AddAddressResponse> {
        return safeApiCall { api.addUserAddress(addAddressRequest) }
    }

    suspend fun deleteUserAddressById(deleteAddressId: Int): Result<AddAddressResponse> {
        return safeApiCall { api.deleteUserAddressById(deleteAddressId) }
    }


}