package com.socialseller.hfreseller.data.model.myorder

data class MyOrderResponse(
    val data: List<OrderData>,
    val meta: Meta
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

data class OrderData(
    val id: Int,
    val slug: String,
    val payment_order_id: String,
    val payment_id: String?,
    val payment_signature: String?,
    val price: String?,
    val payment_mode: String,
    val isPaid: Boolean,
    val consumer_name: String,
    val consumer_email: String,
    val consumer_phone: String,
    val is_reseller_order: Boolean,
    val buyer: String?,
    val createdAt: String,
    val updatedAt: String,
    val AddressId: Int,
    val UserId: Int,
    val ResellerId: Int,
    val orderVariants: List<OrderVariant>
)

data class OrderVariant(
    val id: Int,
    val quantity: Int,
    val price: Int,
    val selling_price: String?,
    val status: String,
    val is_cod_paid: Boolean?,
    val note: String?,
    val selectedSize: String,
    val createdAt: String,
    val updatedAt: String,
    val variantId: Int,
    val orderId: Int,
    val ShipRocketOrderItemId: String?,
    val CustomCourierId: String?,
    val variant: Variant
)

data class Variant(
    val id: Int,
    val name: String,
    val price: String,
    val premium_price: String?,
    val strike_price: String,
    val user_strike_price: String,
    val margin_price: String?,
    val quantity: Int,
    val isActive: Boolean,
    val resellingPrice: String,
    val totalQuantity: Int?,
    val addQuantity: Int?,
    val createdAt: String,
    val updatedAt: String,
    val deletedAt: String?,
    val productId: Int,
    val primaryAttributeId: Int,
    val secondaryAttributeId: Int,
    val thumbnailId: Int,
    val product: Product
)

data class Product(
    val id: Int,
    val name: String,
    val description: String,
    val isActive: Boolean,
    val codEnabled: Boolean,
    val productReturn: Boolean,
    val returnDays: Int,
    val shippingValue: String,
    val enquiryEnabled: Boolean,
    val showPrice: Boolean,
    val shippingValueType: String,
    val ytVideoLink: String,
    val rating: Double,
    val createdAt: String,
    val updatedAt: String,
    val deletedAt: String?,
    val collectionStaticId: String?,
    val categoryId: Int,
    val subCategoryId: Int,
    val thumbnailId: Int,
    val thumbnail: Thumbnail,
    val gallery: List<GalleryItem>
)

data class Thumbnail(
    val url: String
)

data class GalleryItem(
    val url: String,
    val productGallery: ProductGallery
)

data class ProductGallery(
    val createdAt: String,
    val updatedAt: String,
    val productId: Int,
    val mediaId: Int
)
