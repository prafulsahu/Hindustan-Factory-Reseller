package com.socialseller.hfreseller.data.roomdatabase.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.socialseller.hfreseller.data.roomdatabase.entity.CartItems
import kotlinx.coroutines.flow.Flow

@Dao
interface  CartDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CartItems)

    @Update
    suspend fun update(item: CartItems)

    @Delete
    suspend fun delete(item: CartItems)

    @Query("SELECT * FROM cart_items")
    fun getAllCartItems(): Flow<List<CartItems>>

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // 👇 Check if item already exists by variantId
    @Query("SELECT * FROM cart_items WHERE variantId = :variantId LIMIT 1")
    suspend fun getItemByVariantId(variantId: Int): CartItems?
}