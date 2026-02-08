package com.socialseller.hfreseller.data.viewmodel.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.hfreseller.data.model.address.Address
import com.socialseller.hfreseller.data.model.cart.AddToCartResponse
import com.socialseller.hfreseller.data.model.myorder.MyOrderResponse
import com.socialseller.hfreseller.data.model.order.Consumer
import com.socialseller.hfreseller.data.model.order.OrderRequest
import com.socialseller.hfreseller.data.model.order.OrderResponse
import com.socialseller.hfreseller.data.model.orderedproductdetails.OrderProductDetailsResponse
import com.socialseller.hfreseller.data.repository.order.OrderRepository
import com.socialseller.hfreseller.uistate.UiState
import com.socialseller.hfreseller.utility.OneTimeEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _orderState = MutableStateFlow(OneTimeEvent(UiState<OrderResponse>()))
    val orderState: StateFlow<OneTimeEvent<UiState<OrderResponse>>> = _orderState

    private val _emptyCartState = MutableStateFlow(OneTimeEvent(UiState<AddToCartResponse>()))
    val emptyCartState: StateFlow<OneTimeEvent<UiState<AddToCartResponse>>> = _emptyCartState

    private val _myOrderState = MutableStateFlow(UiState<MyOrderResponse>())
    val myOrderState: StateFlow<UiState<MyOrderResponse>> = _myOrderState

    private val _orderDetailsState =
        MutableStateFlow(OneTimeEvent(UiState<OrderProductDetailsResponse>()))
    val orderDetailsState: StateFlow<OneTimeEvent<UiState<OrderProductDetailsResponse>>> =
        _orderDetailsState


    var orderRequest: OrderRequest? = null

    var selectedAddress: Address? = null
        private set

    fun setOrder(order: OrderRequest) {
        orderRequest = order
    }

    fun setAddress(address: Address) {
        selectedAddress = address
    }

    fun buildFinalOrder(): OrderRequest? {
        val order = orderRequest
        val address = selectedAddress

        if (order != null && address != null) {
            return order.copy(
                consumer = Consumer(
                    name = address.name!!,
                    email = address.email!!,
                    phone = address.phone!!,
                    isResellerOrder = false
                ),
                AddressId = address.id
            )
        }
        return null
    }

    fun placeOrder(orderRequest: OrderRequest) {
        viewModelScope.launch {
            _orderState.value = OneTimeEvent(UiState(isLoading = true))
            val result = orderRepository.placeOrder(orderRequest)
            _orderState.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") }
                )
            )

        }
    }

    fun emptyCart() {
        viewModelScope.launch {
            _emptyCartState.value = OneTimeEvent(UiState(isLoading = true))
            val result = orderRepository.emptyCart()
            _emptyCartState.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") }
                )

            )
        }
    }

    fun getMyOrders(orderStatus: String? = null) {
        viewModelScope.launch {
            _myOrderState.value = UiState(isLoading = true)
            val result = orderRepository.getMyOrders(orderStatus)
            _myOrderState.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "Unknown error") }
            )
        }
    }

    fun getOrderDetails(orderId: Int) {
        viewModelScope.launch {
            _orderDetailsState.value = OneTimeEvent(UiState(isLoading = true))
            val result = orderRepository.getOrderDetails(orderId)
            _orderDetailsState.value = OneTimeEvent(
                result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "Unknown error") }
            ))
        }
    }

}