package com.socialseller.hfreseller.data.model.auth

data class VerifyOtpResponse(
    val data: VerifyOtpData
)

data class VerifyOtpData(
    val jwt: String,
    val user: User
)

data class User(
    val id: Int,
    val name: String?,
    val email: String?,
    val phone: String,
    val avatar : Avatar?,
    val AvatarId : Int,
    val isPremium : Boolean,
    val subscription : Subscription?,
    val ResellerId : Int?,
    val uuid : String
)

data class Subscription(
    val id : Int,
    val PlanId : Int
)

data class Avatar(
    val id: Int,
    val url: String
)
