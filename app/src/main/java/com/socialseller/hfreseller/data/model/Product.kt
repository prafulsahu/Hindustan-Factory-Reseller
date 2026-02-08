package com.socialseller.hfreseller.data.model

data class Product(
    val id: Int,
    val name: String,
    val price: Double?,
    val rating: String,
    val imageThumbnail: String,
    val totalReviews: String,
    val isFavorite: Boolean = false,
    val variants: List<ProductVariant>
)

data class ProductVariant(
    val colorName: String,
    val colorHexCode: String?,   // Drawable circle color
    val imageResId: String?    // Product image for this color
)

