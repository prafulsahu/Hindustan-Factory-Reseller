package com.socialseller.hfreseller.data.model.booking

data class BookingRequest(
    val UserId : Int,
    val productId:Int,
    val productQuantity: Int,
    val booking_price : Int,
    val VariantId:Int,
    val numberOfDays : Int,
    val selectedSize:String
)

data class BookingResponse(
    val success: Boolean,
    val booking: Booking
)

data class Booking(
    val bookingCancellation: Boolean,
    val id: Int,
    val UserId: Int,
    val productId: Int,
    val bookStatus: String,
    val bookingDate: String,
    val bookingTime: String,
    val expireDate: String,
    val productQuantity: Int,
    val currentQuantity: Int,
    val amountPerDay: Int,
    val totalAmount: Int,
    val VariantId: Int,
    val updatedAt: String,
    val createdAt: String,
    val bookingCancellationDateTime: String?
)
