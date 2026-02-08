package com.socialseller.hfreseller.data.model.premiumplan

import com.google.gson.annotations.SerializedName


data class PremiumPlan(
   val data : List<Plans>
)

data class Plans(
    val id: Int,
    val name: String,
    val validity: Int,
    val price: String,
    val description: String,
    @SerializedName("premium_pricing")
    val premiumPricing: Boolean,
    @SerializedName("cod_allowed")
    val codAllowed: Boolean,
    @SerializedName("prepaid_allowed")
    val prepaidAllowed: Boolean,
    @SerializedName("is_active")
    val isActive: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val subscriptions: String
)

