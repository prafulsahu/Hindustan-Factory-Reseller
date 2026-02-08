package com.socialseller.hfreseller.data.model.aboutme

data class AboutMeResponse(
    val data: UserData
)
data class UserData(
    val id: Int,
    val username: String,
    val name: String,
    val email: String,
    val confirmed: Boolean,
    val phone: String,
    val country_code: String,
    val wallet_balance: Int,
    val profit_balance: Int,
    val FCM_app_token: String?,
    val FCM_web_token: String?,
    val isPremium: Boolean,
    val otp: String?,
    val otp_expiration: String?,
    val uuid: String,
    val gstNumber:String?,
    val ReferenceId: Int?,
    val isFirstImported: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val CartId: Int?,
    val RoleId: Int,
    val AvatarId: Int?,
    val ResellerId: Int?,
    val addresses: List<Address>,
    val avatar: Avatar?,
)

data class Address(
    val id: Int,
    val name: String,
    val houseNumber: String,
    val email: String,
    val addressLine1: String,
    val countryCode: String,
    val phone: String,
    val pincode: String,
    val city: String,
    val state: String,
    val country: String,
    val addressLine2: String?,
    val area: String?,
    val createdAt: String,
    val updatedAt: String,
    val UserId: Int
)

data class Avatar(
    val id:Int?,
    val url:String?
)
