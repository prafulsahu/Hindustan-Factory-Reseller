package com.socialseller.hfreseller.data.model.review

data class ProductReviewResponse(
    val data: List<ProductReview>,
    val meta: Meta,
    val summary: Summary
)

data class ProductReview(
    val id: Int,
    val rating: Int,
    val review: String?,
    val title: String?,
    val name: String,
    val ProductId: Int,
    val UserId: Int,
    val createdAt: String,
    val updatedAt: String,
    val gallery: List<GalleryItem>
)

data class GalleryItem(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String,
    val width: Int?,
    val height: Int?,
    val size: Double?,
    val formats: String?,
    val createdAt: String,
    val updatedAt: String,
    val Product_review_gallery: ProductReviewGallery?
)

data class ProductReviewGallery(
    val createdAt: String,
    val updatedAt: String,
    val ProductReviewId: Int,
    val MediumId: Int
)

data class Meta(
    val pagination: Pagination
)

data class Pagination(
    val page: Int,
    val pageSize: Int,
    val pageCount: Int,
    val total: Int
)

data class Summary(
    val ratings: Ratings?,
    val totalRatings: Int?,
    val totalReviews: Int?,
    val avgRating: String?
)

data class Ratings(
    val one: Int,
    val two: Int,
    val three: Int,
    val four: Int,
    val five: Int
)

