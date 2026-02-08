package com.socialseller.hfreseller.data.model.review

import com.google.gson.annotations.SerializedName

data class CreateReviewRequest(
    val rating: Int,
    val review: String,
    val title: String,
    val name: String,
    val createdAt: String,
    val gallery: List<Int>,
    val ProductId: Int
)


data class CreateReviewResponse(
    val data: ReviewData
)

data class ReviewData(
    val id: Int,
    val rating: Int,
    val review: String,
    val title: String,
    val name: String,
    val createdAt: String,
    @SerializedName("ProductId") val productId: Int,
    @SerializedName("UserId") val userId: Int,
    val updatedAt: String
)

