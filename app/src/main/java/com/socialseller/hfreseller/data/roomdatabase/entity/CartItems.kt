package com.socialseller.hfreseller.data.roomdatabase.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "cart_items")
data class CartItems(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,   // local unique id
    val productName: String,            // product variant id
    val variantId: Int,
    val variantName: String,
    var quantity: Int,             // number of items
    val shippingValue: Int,
    val sellingPrice: Int,      // price of one unit
    val note: String? = null,      // optional note for item
    val selectedSize: String? = null, // selected size (e.g., "M", "L")
    val imageUrl : String? = null
)