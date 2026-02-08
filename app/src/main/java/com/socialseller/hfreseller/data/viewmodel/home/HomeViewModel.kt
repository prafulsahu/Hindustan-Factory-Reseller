package com.socialseller.hfreseller.data.viewmodel.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import com.socialseller.hfreseller.data.repository.home.HomeRepository
import com.socialseller.hfreseller.uistate.UiState
import com.socialseller.hfreseller.utility.OneTimeEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HomeRepository
) : ViewModel() {
    private val _bannerState = MutableStateFlow(UiState<BannerResponse>())
    val bannerState: StateFlow<UiState<BannerResponse>> = _bannerState

    private val _collection = MutableStateFlow(UiState<CollectionResponse>())
    val collection: StateFlow<UiState<CollectionResponse>> = _collection

    private val _trendingProduct = MutableStateFlow(UiState<ProductResponse>())
    val trendingProduct: StateFlow<UiState<ProductResponse>> = _trendingProduct

    private val _randomProduct = MutableStateFlow(UiState<ProductResponse>())
    val randomProduct: StateFlow<UiState<ProductResponse>> = _randomProduct

    private val _productDetails = MutableStateFlow(UiState<ProductDetailResponse>())
    val productDetails: StateFlow<UiState<ProductDetailResponse>> = _productDetails

    private val _wishList = MutableStateFlow(UiState<ProductResponse>())
    val wishList: StateFlow<UiState<ProductResponse>> = _wishList

    private val _addToCart = MutableStateFlow(UiState<AddToCartResponse>())
    val addToCart: StateFlow<UiState<AddToCartResponse>> = _addToCart

    private val _removeFromCart = MutableStateFlow(UiState<AddToCartResponse>())
    val removeFromCart: StateFlow<UiState<AddToCartResponse>> = _removeFromCart


    private val _userAddress = MutableStateFlow(UiState<UserAddressResponse>())
    val userAddress: StateFlow<UiState<UserAddressResponse>> = _userAddress

    private val _addAddressUser = MutableStateFlow(UiState<AddAddressResponse>())
    val addAddressUser: StateFlow<UiState<AddAddressResponse>> = _addAddressUser


    fun getBanners() {
        Log.d("Banner images", "getBanners: Banner images")
        viewModelScope.launch {
            _bannerState.value = UiState(isLoading = true)
            val result = repository.getBanner()
            _bannerState.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "Unknown error") }
            )
        }
    }

    private val _categories = MutableStateFlow(UiState<CategoryResponse>())
    val categories: StateFlow<UiState<CategoryResponse>> = _categories
    fun getCategories() {
        viewModelScope.launch {
            _categories.value = UiState(isLoading = true)
            val result = repository.getCategories()
            _categories.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "Unknown error") }
            )
        }


    }

    fun getCollections() {
        viewModelScope.launch {
            _collection.value = UiState(isLoading = true)
            val result = repository.getCollections()
            _collection.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "Unknown error") }
            )
        }
    }

    fun getTrendingProduct(id: Int) {
        viewModelScope.launch {
            _trendingProduct.value = UiState(isLoading = true)
            val result = repository.getTrendingProduct(id)
            _trendingProduct.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "Unknown error") }
            )

        }
    }

    fun randomProducts(productNumber: Int) {
        viewModelScope.launch {
            _randomProduct.value = UiState(isLoading = true)
            val result = repository.randomProducts(productNumber)
            _randomProduct.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "Unknown error") }
            )
        }
    }
    private val _getResellerProducts = MutableStateFlow(UiState<ResellerProductResponse>())
    val getResellerProducts: StateFlow<UiState<ResellerProductResponse>> = _getResellerProducts

    fun getResellerProducts(id: String) {
        viewModelScope.launch {
            _getResellerProducts.value = UiState(isLoading = true)
            val result = repository.getResellerProducts(id)
            _getResellerProducts.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "Unknown error") }
            )
        }
    }
//    For the category products
    private val _categoryProducts = MutableStateFlow(UiState<ProductResponses>())
    val categoryProducts: StateFlow<UiState<ProductResponses>> = _categoryProducts
    fun categoryProducts(categoryId: Int) {
        viewModelScope.launch {
            _categoryProducts.value = UiState(isLoading = true)
            val result = repository.categoryProducts(categoryId)
            _categoryProducts.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "Unknown error") }
            )
        }
    }
// For the subcategory products
    private val _subcategoryProducts = MutableStateFlow(UiState<SubcategoryResponse>())
    val subcategoryProducts: StateFlow<UiState<SubcategoryResponse>> = _subcategoryProducts
    fun subcategoryProducts(subcategoryId: Int) {
        viewModelScope.launch {
            _subcategoryProducts.value = UiState(isLoading = true)
            val result = repository.subcategoryProducts(subcategoryId)
            _subcategoryProducts.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "Unknown error") }
            )
        }
    }

    fun productDetails(productId: Int,rid:Int) {
        viewModelScope.launch {
            _productDetails.value = UiState(isLoading = true)
            val result = repository.productDetails(productId,rid)
            _productDetails.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "Unknown error") }
            )
        }
    }

    fun getWishListProduct(selectedProductsRequest: SelectedProductsRequest) {
        viewModelScope.launch {
            _wishList.value = UiState(isLoading = true)
            val result = repository.getWishListProduct(selectedProductsRequest)
            _wishList.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "Unknown error") }
            )
        }
    }

    fun addToCart(addToCartRequest: AddToCartRequest) {
        viewModelScope.launch {
            _addToCart.value = UiState(isLoading = true)
            val result = repository.addToCart(addToCartRequest)
            _addToCart.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "Unknown error") }
            )
        }
    }

    fun removeFromCart(variantId: Int) {
        viewModelScope.launch {
            _removeFromCart.value = UiState(isLoading = true)
            val result = repository.removeFromCart(variantId)
            _removeFromCart.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "Unknown error") }
            )
        }
    }

    fun getUserAddress() {
        viewModelScope.launch {
            _userAddress.value = UiState(isLoading = true)
            val result = repository.getUserAddress()
            _userAddress.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "Unknown error") }
            )
        }

    }

    fun addUserAddress(addAddressRequest: AddAddressRequest) {
        viewModelScope.launch {
            _addAddressUser.value = UiState(isLoading = true)
            val result = repository.addUserAddress(addAddressRequest)
            _addAddressUser.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "Unknown error") }
            )
        }
    }

    fun resetAddAddressState() {
        _addAddressUser.value = UiState() // empty/default
    }

    private val _deleteAddressUser = MutableStateFlow(OneTimeEvent(UiState<AddAddressResponse>()))
    val deleteAddressUser: StateFlow<OneTimeEvent<UiState<AddAddressResponse>>> = _deleteAddressUser

    fun deleteAddressUser(deleteAddressId: Int) {
        viewModelScope.launch {
            _deleteAddressUser.value = OneTimeEvent(UiState(isLoading = true))
            val result = repository.deleteUserAddressById(deleteAddressId)
            _deleteAddressUser.value =
                OneTimeEvent(
                    result.fold(
                        onSuccess = { UiState(data = it) },
                        onFailure = { UiState(error = it.message ?: "Unknown error") }
                    )
                )


        }
    }

}