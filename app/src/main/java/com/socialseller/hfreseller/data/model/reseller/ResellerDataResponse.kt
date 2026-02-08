package com.socialseller.hfreseller.data.model.reseller

data class ResellerDataResponse(
    val data: UserData,
    val global: GlobalData
)

data class UserData(
    val id: Int,
    val username: String,
    val name: String,
    val email: String,
    val password: String,
    val confirmed: Boolean,
    val phone: String,
    val country_code: String,
    val wallet_balance: Int,
    val profit_balance: Int,
    val password_reset_token: String?,
    val FCM_app_token: String?,
    val FCM_web_token: String?,
    val isPremium: Boolean,
    val otp: String?,
    val otp_expiration: String?,
    val uuid: String,
    val ReferenceId: String?,
    val isFirstImported: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val CartId: Int?,
    val RoleId: Int,
    val AvatarId: Int?,
    val ResellerId: Int?,
    val reseller: Reseller?,
    val accountDetails: String?
)

data class Reseller(
    val id: Int,
    val total_products: Int,
    val total_orders: Int,
    val createdAt: String,
    val updatedAt: String,
    val UserId: Int
)

data class GlobalData(
    val id: Int,
    val name: String,
    val tagline: String,
    val whatsapp_number: String,
    val calling_number: String,
    val email: String,
    val about_us: String?,
    val address: String,
    val instagarm: String,
    val facebook: String,
    val youtube: String,
    val store_address: String,
    val createdAt: String,
    val updatedAt: String,
    val UserId: Int,
    val LogoIdDark: Int,
    val LogoIdLight: Int,
    val FavIconId: Int,
    val HomeScreenLogoId: Int?
)

