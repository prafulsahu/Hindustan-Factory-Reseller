package com.socialseller.hfreseller.data.model.shorts

data class ShortsResponse(
    val data: List<ShortsData>
)

data class ShortsData(
    val id: Int,
    val VideoUrl: String,
    val ThumbnailId: Int?,
    val VideoId: Int?,
    val createdAt: String,
    val updatedAt: String,
    val thumbnail: ShortsThumbnail?,
    val products: List<ShortsProduct>
)

data class ShortsThumbnail(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String,
    val width: Int?,
    val height: Int?,
    val size: Any?,
    val formats: Any?,
    val createdAt: String,
    val updatedAt: String
)

data class ShortsProduct(
    val id: Int,
    val name: String,
    val description: String,
    val is_active: Boolean,
    val cod_enabled: Boolean,
    val product_return: Boolean,
    val return_days: Int,
    val shipping_value: String,
    val enquiry_enabled: Boolean,
    val show_price: Boolean,
    val shipping_value_type: String,
    val yt_video_link: String?,
    val rating: Double,
    val createdAt: String,
    val updatedAt: String,
    val deletedAt: String?,
    val CollectionStaticId: Any?,
    val CategoryId: Int,
    val SubCategoryId: Int?,
    val ThumbnailId: Int?,
    val StoryProduct: StoryProduct,
    val thumbnail: ShortsThumbnail?,
    val variants: List<ShortsVariant>
)

data class StoryProduct(
    val StoryId: Int,
    val ProductId: Int,
    val createdAt: String,
    val updatedAt: String
)

data class ShortsVariant(
    val id: Int,
    val name: String,
    val price: String?,
    val premium_price: String?,
    val strike_price: String?,
    val user_strike_price: String?,
    val margin_price: String?,
    val quantity: Int?,
    val is_active: Boolean,
    val reselling_price: String?,
    val total_quantity: Any?,
    val add_quantity: Any?,
    val createdAt: String,
    val updatedAt: String,
    val deletedAt: Any?,
    val ProductId: Int,
    val PrimaryAttributeId: Int?,
    val SecondaryAttributeId: Int?,
    val ThumbnailId: Int?
)
