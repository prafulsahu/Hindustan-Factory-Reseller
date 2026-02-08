package com.socialseller.hfreseller.data.repository.cart

import com.socialseller.hfreseller.data.roomdatabase.dao.CartDao
import com.socialseller.hfreseller.data.roomdatabase.entity.CartItems
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CartRepository @Inject constructor(private val cartDao: CartDao) {
    fun getCartItems(): Flow<List<CartItems>> = cartDao.getAllCartItems()
    suspend fun addItem(item: CartItems) = cartDao.insert(item)
    suspend fun updateItem(item: CartItems) = cartDao.update(item)
    suspend fun deleteItem(item: CartItems) = cartDao.delete(item)
    suspend fun clearCart() = cartDao.clearCart()

    // new
    suspend fun getItemByVariantId(variantId: Int): CartItems? =
        cartDao.getItemByVariantId(variantId)
}