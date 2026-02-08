package com.socialseller.hfreseller.data.model.cart.mycart

data class CartResponse(
    val cart: Cart,
    val totalPrice: Int
)

data class Cart(
    val id: Int,
    val totalPrice: Int,
    val createdAt: String,
    val updatedAt: String,
    val UserId: Int,
    val Variants: List<Variant>
)

data class Variant(
    val id: Int,
    val name: String,
    val price: String,
    val thumbnail: Thumbnail?,
    val product: Product,
    val CartVariant: CartVariant
)

data class Thumbnail(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String?,
    val width: Int?,
    val height: Int?,
    val size: Int?,
    val formats: String?,
    val createdAt: String,
    val updatedAt: String
)

data class Product(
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
    val rating: Int,
    val createdAt: String,
    val updatedAt: String,
    val deletedAt: String?,
    val CollectionStaticId: Int?,
    val CategoryId: Int,
    val SubCategoryId: Int,
    val ThumbnailId: Int,
    val thumbnail: Thumbnail?
)

data class CartVariant(
    val quantity: Int,
    val selectedSize: String,
    val createdAt: String,
    val updatedAt: String,
    val CartId: Int,
    val VariantId: Int
)

