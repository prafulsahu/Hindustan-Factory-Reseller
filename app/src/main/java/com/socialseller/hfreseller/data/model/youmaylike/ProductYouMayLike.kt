package com.socialseller.hfreseller.data.model.youmaylike

data class ProductYouMayLike(
    val id: Int,
    val name: String,
    val brand: String,
    val price: Double,
    val rating: Float,
    val totalReviews: Int,
    val imageUrl: String,
    val isNew: Boolean,
    var isFavorite: Boolean = false
)

