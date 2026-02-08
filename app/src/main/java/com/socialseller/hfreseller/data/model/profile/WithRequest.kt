package com.socialseller.hfreseller.data.model.profile

// WithRequest.kt

// BankTransferRequest class to represent a bank transfer request
data class BankTransferRequest(
    val amount: Double,
    val method: String = "BANK_TRANSFER",
    val account_details: BankAccountDetails
)

// UPITransferRequest class to represent a UPI transfer request
data class UPITransferRequest(
    val amount: Double,
    val method: String = "UPI",
    val account_details: UPIAccountDetails
)

// BankAccountDetails class to hold bank account details
data class BankAccountDetails(
    val accountNumber: String,
    val ifsc: String,
    val bankName: String,
    val holderName: String
)

// UPIAccountDetails class to hold UPI account details
data class UPIAccountDetails(
    val upiId: String,
    val holderName: String
)

data class BankTransferResponse(
    val status: String,
    val message: String,
)
