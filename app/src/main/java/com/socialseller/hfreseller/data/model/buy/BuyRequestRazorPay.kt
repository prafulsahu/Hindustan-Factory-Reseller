package com.socialseller.hfreseller.data.model.buy

data class BuyRequestRazorPay(
    val consumer: Consumer,
    val variants: List<Variant>,
    val payment_mode: String,
    val AddressId: Int,
    val UserId: Int
)

data class Consumer(
    val name: String,
    val phone: String,
    val email: String,
    val isResellerOrder: Boolean
)

data class Variant(
    val VariantId: Int,
    val quantity: String,
    val sellingPrice: String,
    val selectedSize:String
)

data class BuyResponseRazorPay(
    val data: ResponseRazorPay
)

data class ResponseRazorPay(
    val amount: Int,
    val amount_due: Int,
    val amount_paid: Int,
    val attempts: Int,
    val currency: String,
    val entity: String,
    val id: String,
    val receipt: String,
    val status: String,
    val order_id: Int
)
