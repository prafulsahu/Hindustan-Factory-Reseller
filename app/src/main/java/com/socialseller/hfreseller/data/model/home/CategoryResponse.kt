package com.socialseller.hfreseller.data.model.home

data class CategoryResponse(
    val data: List<Category>,
    val meta: Meta
)

data class Category(
    val id: Int,
    val name: String,
    val createdAt: String,
    val updatedAt: String,
    val ThumbnailId: Int,
    val products: String,
    val sub_categories: String,
    val thumbnail: Thumbnail,
    val subCategories: List<SubCategory>
)

data class SubCategory(
    val id: Int,
    val name: String,
    val products: String,
    val thumbnail: Thumbnail
)

data class Thumbnail(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String,
    val width: Int?,
    val height: Int?,
    val size: Double?,
    val formats: String?,
    val createdAt: String,
    val updatedAt: String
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



