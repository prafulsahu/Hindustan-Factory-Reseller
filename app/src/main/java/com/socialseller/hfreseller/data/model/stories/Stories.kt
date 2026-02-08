package com.socialseller.hfreseller.data.model.stories

import com.socialseller.hfreseller.data.model.productdetails.apiproductdetails.Thumbnail
import com.socialseller.hfreseller.data.model.productdetails.apiproductdetails.Variant
import com.socialseller.hfreseller.data.model.shorts.ShortsProduct

data class Stories(
    val data : List<StoriesData>
)
data class StoriesData(
    val ThumbialId: Any,
    val VideoId: Int,
    val createdAt: String,
    val id: Int,
    val products: List<StoriesProduct>,
    val thumbnail: Any,
    val updatedAt: String,
    val video: Video
)

data class StoriesProduct(
    val CategoryId: Int,
    val CollectionStaticId: Any,
    val StoryProduct: StoryProduct,
    val SubCategoryId: Any,
    val ThumbnailId: Int,
    val cod_enabled: Boolean,
    val createdAt: String,
    val description: String,
    val enquiry_enabled: Boolean,
    val id: Int,
    val is_active: Boolean,
    val name: String,
    val product_return: Boolean,
    val rating: Double,
    val return_days: Int,
    val shipping_value: String,
    val shipping_value_type: String,
    val show_price: Boolean,
    val thumbnail: Thumbnail,
    val updatedAt: String,
    val variants: List<Variant>,
    val yt_video_link: Any,
    val category: Category?
)

data class Category(
    val createdAt: String,
    val id: Int,
    val name: String,
    val slug: String,
    val thumbnail: Thumbnail?=null,
    val updatedAt: String
)

data class StoryProduct(
    val ProductId: Int,
    val StoryId: Int,
    val createdAt: String,
    val updatedAt: String
)

data class Video(
    val createdAt: String,
    val formats: Any,
    val height: Any,
    val id: Int,
    val name: String,
    val path: Any,
    val size: Any,
    val updatedAt: String,
    val url: String,
    val width: Any
)

data class Reel(
    val reelUrl: String, val products: List<ShortsProduct>
)
