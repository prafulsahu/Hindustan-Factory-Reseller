package com.socialseller.hfreseller.data.model.order

data class OrderRequest(
    val payment_mode: String,
    val variants: List<VariantRequest>,
    val consumer: Consumer,
    val AddressId: Int,
    val ResellerId: Int
)

data class VariantRequest(
    val VariantId: Int,
    val quantity: Int,
    val selectedSize: String
)

data class Consumer(
    val name: String,
    val email: String,
    val phone: String,
    val isResellerOrder: Boolean
)

