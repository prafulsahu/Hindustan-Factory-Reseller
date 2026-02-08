package com.socialseller.hfreseller.data.model.profile

// BankDetailsResponse.kt

data class BankDetailsResponse(
    val data: BankDetails,
    val message: String
)

data class BankDetails(
    val id: Int,
    val qr: Int,
    val bank_name: String,
    val account_holder_name: String,
    val ifsc_code: String,
    val account_number: String,
    val createdAt: String,
    val updatedAt: String,
    val qr_image: QRImage
)

data class QRImage(
    val id: Int,
    val url: String
)

