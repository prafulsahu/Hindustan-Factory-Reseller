package com.socialseller.hfreseller.data.model.premiumplan

data class PremiumCheckOut(
    val data : CheckOutData,
    val key : String
)

data class CheckOutData(
    val amount: Int,
    val amountDue: Int,
    val amountPaid: Int,
    val attempts: Int,
    val createdAt: Long,
    val currency: String,
    val entity: String,
    val id: String,
    val notes: List<String>,
    val offerId: String?,
    val receipt: String,
    val status: String
)

data class PremiumPlanRequest(
    val plan_id: Int
)

data class PremiumPlanVerifyRequest(
    val razorpay_signature: String,
    val razorpay_payment_id: String,
    val razorpay_order_id : String
)

data class PremiumPlanVerifyResponse(
    val is_paid: Boolean,
    val payment_id: String,
    val status : String
)

