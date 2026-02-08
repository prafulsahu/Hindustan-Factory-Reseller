package com.socialseller.hfreseller.data.model.check

data class CheckProductRequest(
    val productId:Int,
    val resellerId:Int
)
data class CheckProductResponse(
    val message:String
)
