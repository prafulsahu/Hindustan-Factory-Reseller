package com.socialseller.hfreseller.data.model.address


data class UserAddressResponse(
    val data: List<Address>
)

data class AddAddressResponse(
    val message : String,
    val data : Address
)
data class Address(
    val id: Int,
    val name: String?,          // New field
    val houseNumber: String,
    val email: String?,         // New field
    val addressLine1: String,
    val countryCode: String?,   // New field
    val phone: String?,         // New field
    val pincode: String,
    val city: String,
    val state: String,
    val country: String,
    val addressLine2: String?,
    val area: String?,
    val createdAt: String,
    val updatedAt: String,
    val UserId: Int?            // Changed from StoreUserId → UserId
)

data class AddAddressRequest(
    val houseNumber: String,
    val email: String?,
    val name: String,
    val addressLine1: String,
    val pincode: String,
    val city: String,
    val state: String,
    val country: String,
    val addressLine2: String?,
    val area: String?,
    val phone: String,
    val countryCode: String
)
