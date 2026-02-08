package com.socialseller.hfreseller.data.model.global

data class GlobalDataResponse(
    val data : GlobalData
)

data class GlobalData(
    val id: Int,
    val subscription_price: Int,
    val cod_enabled: Boolean,
    val cod_prepaid: String,
    val cod_prepaid_type: String,
    val shipping_value: Int,
    val shipping_value_type: String,
    val razorpay_key: String,
    val razorpay_secret: String,
    val withdraw_limit: Int,
    val razorpayX_account_number: String,
    val shiprocket_username: String,
    val shiprocket_password: String,
    val is_shiprocket_enabled: Boolean,
    val shiprocket_token: String,
    val selected_payment_gateway: String,
    val selected_shipment: String,
    val bulk_pricing: Boolean,
    val cashfree_client_secret: String,
    val cashfree_client_id: String,
    val phonepe_merchant_id: String,
    val phonepe_merchant_key: String,
    val phonepe_key_index: String,
    val firebase_auth: FirebaseAuthConfig,
    val firebase_topic: String,
    val user_verification_method: String,
    val return_request: Boolean,
    val return_request_period: Int,
    val store_type: String,
    val personal_id: String,
    val theme_color: String,
    val createdAt: String,
    val updatedAt: String
)

data class FirebaseAuthConfig(
    val apiKey: String,
    val authDomain: String,
    val projectId: String,
    val storageBucket: String,
    val messagingSenderId: String,
    val appId: String
)
