package com.socialseller.hfreseller.data.model.cart

data class AddToCartRequest(
    val VariantId : Int,
    val quantity : Int,
    val selectedSize : String
)

data class AddToCartResponse(
    val message : String
)


