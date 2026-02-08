package com.socialseller.hfreseller.data.model.order

data class OrderResponse(

    val amount: Int,

    val amount_due: Int,

    val amountPaid: Int,

    val amount_paid: Int,

    val createdAt: Long,

    val currency: String,

    val entity: String,

    val id: String,

    val notes: List<String>,

    val offer_id: String?,

    val receipt: String,

    val status: String,

    val order_id: Int
)
