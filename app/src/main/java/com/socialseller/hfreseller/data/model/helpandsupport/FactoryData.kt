package com.socialseller.hfreseller.data.model.helpandsupport


data class FactoryData(
    val data : Factory
)

data class Factory(
    val id: Int,
    val name: String,
    val tagline: String,
    val whatsapp_number: String,
    val calling_number: String,
    val email: String,
    val about_us: String,
    val address: String,
    val instagram: String,
    val facebook: String,
    val youtube: String,
    val createdAt: String,
    val updatedAt: String,
    val logo_dark: Logo,
    val logo_light: Logo,
    val favicon: Logo,
)

data class Logo(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String,
    val width: Int?,
    val height: Int?,
    val size: Int?,
    val formats: Any?,
    val createdAt: String,
    val updatedAt: String
)

