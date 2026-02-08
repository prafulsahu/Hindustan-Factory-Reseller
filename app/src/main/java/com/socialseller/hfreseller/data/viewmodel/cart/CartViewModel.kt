package com.socialseller.hfreseller.data.viewmodel.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.hfreseller.data.repository.cart.CartRepository
import com.socialseller.hfreseller.data.roomdatabase.entity.CartItems
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val repo: CartRepository
) : ViewModel() {

    val cartItems = repo.getCartItems()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun addToCart(item: CartItems) = viewModelScope.launch {
        repo.addItem(item)
    }

    fun addOrUpdateCart(item: CartItems) = viewModelScope.launch {
        val existingItem = repo.getItemByVariantId(item.variantId)

        if (existingItem != null) {
            // If already in cart → increase quantity instead of adding duplicate
            val updated = existingItem.copy(quantity = existingItem.quantity + item.quantity)
            repo.updateItem(updated)
        } else {
            // New item → add to cart
            repo.addItem(item)
        }
    }

    fun tryAddToCart(item: CartItems, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val existingItem = repo.getItemByVariantId(item.variantId)

            if (existingItem != null) {
                // Already exists
                onResult(false)
            } else {
                repo.addItem(item)
                onResult(true)
            }
        }
    }

    fun updateCart(item: CartItems) = viewModelScope.launch {
        repo.updateItem(item)
    }

    fun removeFromCart(item: CartItems) = viewModelScope.launch {
        repo.deleteItem(item)
    }

    fun clearCart() = viewModelScope.launch {
        repo.clearCart()
    }
}