package com.socialseller.hfreseller.data.model.product

data class ProductResponse(
    val data: List<Product>
)

data class ProductResponses(
    val data: ProductData
)

data class ProductData(
    val Product: List<Product>
)

data class Product(
    val id: Int,
    val name: String,
    val description: String?,
    val is_active: Boolean,
    val cod_enabled: Boolean,
    val product_return: Boolean,
    val return_days: Int?,
    val shipping_value: String?,
    val enquiry_enabled: Boolean,
    val show_price: Boolean,
    val booking_price: String?,
    val shipping_value_type: String?,
    val yt_video_link: String?,
    val rating: Double?,
    val shipping_area: String?,
    val createdAt: String,
    val updatedAt: String,
    val CategoryId: Int?,
    val SubCategoryId: Int?,
    val ThumbnailId: Int?,
    val variants: List<Variant>,
    val thumbnail: Media?,
    val category: Category?,
    val gallery: List<Gallery>
)

data class Variant(
    val id: Int,
    val name: String,
    val price: String?,
    val premium_price: String?,
    val strike_price: String?,
    val booking_price: String?,
    val quantity: Int?,
    val is_active: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val ProductId: Int?,
    val PrimaryAttributeId: Int?,
    val SecondaryAttributeId: Int?,
    val ThumbnailId: Int?,
    val thumbnail: Media?,
    val gallery: List<Media>,
    val primary_attribute: PrimaryAttribute?,
    val secondary_attribute: SecondaryAttribute?,
)

data class Media(
    val id: Int,
    val name: String?,
    val path: String?,
    val url: String?,
    val width: Int?,
    val height: Int?,
    val size: String?,
    val formats: String?,
    val createdAt: String,
    val updatedAt: String
)

data class Category(
    val id: Int,
    val name: String,
    val createdAt: String,
    val updatedAt: String,
    val ThumbnailId: Int?
)

data class Gallery(
    val id: Int,
    val name: String?,
    val path: String?,
    val url: String?,
    val width: Int?,
    val height: Int?,
    val size: String?,
    val formats: String?,
    val createdAt: String,
    val updatedAt: String,
    val Product_gallery: ProductGallery?
)

data class ProductGallery(
    val createdAt: String,
    val updatedAt: String,
    val ProductId: Int,
    val MediaId: Int
)

data class PrimaryAttribute(
    val id: Int,
    val value: String,
    val hex_code: String,
    val createdAt: String,
    val attributeId: Int,
    val attribute: Attribute
)

data class SecondaryAttribute(
    val id: Int,
    val value: List<String>,
)

data class Attribute(
    val id: Int,
    val name: String,
)

