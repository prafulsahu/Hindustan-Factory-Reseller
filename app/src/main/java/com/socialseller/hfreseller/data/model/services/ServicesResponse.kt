package com.socialseller.hfreseller.data.model.services

data class ServicesResponse(
    val success: Boolean,
    val services: List<Service>
)
data class Service(
    val id: Int,
    val name: String,
    val description: String,
    val thumbnail: Thumbnail,
)
data class Thumbnail(
    val url: String,
)
