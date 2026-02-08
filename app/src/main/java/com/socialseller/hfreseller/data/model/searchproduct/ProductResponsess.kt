package com.socialseller.hfreseller.data.model.searchproduct

data class ProductResponsess(
    val data: List<Product>,
    val meta: Meta
)

data class Product(
    val id: Int,
    val name: String,
    val description: String?,
    val rating: String?,
    val thumbnail: Thumbnail?,
    val variants: List<Variant>?
)

data class Thumbnail(
    val url: String?
)

data class Variant(
    val id: Int,
    val name: String?,
    val price: String?,
    val thumbnail: Thumbnail?
)

data class Meta(val pagination: Pagination)
data class Pagination(
    val page: Int,
    val pageSize: Int,
    val pageCount: Int,
    val total: Int
)

