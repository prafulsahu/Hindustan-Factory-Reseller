package com.socialseller.hfreseller.data.model.cart

data class CartItem(
    val id: Int,
    val name: String,
    val brand: String,
    val price: Double,
    val tax: Double,
    val imageUrl: String,
    var quantity: Int
)
