package com.socialseller.hfreseller.data.model.review

data class Review(
    val id: String,
    val authorName: String,
    val authorAvatarUrl: String?,
    val rating: Float,
    val title: String?,
    val body: String,
    val createdAt: Long, // epoch millis
    val helpfulCount: Int,
    val images: List<String> = emptyList()
)

