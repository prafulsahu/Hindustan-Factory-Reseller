package com.socialseller.hfreseller.data.model.resellerproduct

data class ResellerProductResponse(
    val data: List<ProductData>,
    val resellers: Resellers,
    val meta: Meta
)

data class ProductData(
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
    val shipping_value_type: String?,
    val yt_video_link: String?,
    val rating: Double?,
    val createdAt: String?,
    val updatedAt: String?,
    val deletedAt: String?,
    val CollectionStaticId: Int?,
    val CategoryId: Int?,
    val SubCategoryId: Int?,
    val ThumbnailId: Int?,
    val ratings: Any?,
    val thumbnail: Thumbnail?,
    val variants: List<Variant>?
)

data class Thumbnail(
    val id: Int,
    val name: String,
    val path: String?,
    val url: String?,
    val width: Int?,
    val height: Int?,
    val size: Int?,
    val formats: Any?,
    val createdAt: String?,
    val updatedAt: String?
)

data class Variant(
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
    val total_quantity: Int?,
    val add_quantity: Int?,
    val createdAt: String?,
    val updatedAt: String?,
    val deletedAt: String?,
    val ProductId: Int?,
    val PrimaryAttributeId: Int?,
    val SecondaryAttributeId: Int?,
    val ThumbnailId: Int?,
    val thumbnail: Thumbnail?,
    val users: List<User>?,
    val booking_products: BookingProduct?,
    val imported_product: ImportedProduct?,
    val primary_attribute: PrimaryAttribute?,
    val secondary_attribute: SecondaryAttribute?,
    val order_count: Int?,
    val return_count: Int?,
    val revenue: Int?,
    val profit: Int?,
    val product_quantity: Int?
)

data class User(
    val id: Int,
    val ImportedProduct: ImportedProductDetail?
)

data class ImportedProductDetail(
    val reselling_price: Int?
)

data class BookingProduct(
    val UserId: Int?,
    val VariantId: Int?,
    val productQuantity: Int?,
    val createdAt: String?,
    val bookStatus: String?,
    val expireDate: String?
)

data class ImportedProduct(
    val UserId: Int?,
    val VariantId: Int?,
    val quantity: Int?,
    val reseller_price:Int?,
    val reseller_strike_price:Int?,
    val createdAt: String?
)

data class PrimaryAttribute(
    val id: Int,
    val value: String?,
    val hex_code: String?,
    val AttributeId: Int?,
    val createdAt: String?,
    val updatedAt: String?,
    val attribute: Attribute?
)

data class SecondaryAttribute(
    val id: Int,
    val value: List<String>?,
    val hex_code: String?,
    val AttributeId: Int?,
    val createdAt: String?,
    val updatedAt: String?,
    val attribute: Attribute?
)

data class Attribute(
    val id: Int,
    val name: String?,
    val createdAt: String?,
    val updatedAt: String?
)

data class Resellers(
    val count: Int,
    val rows: List<ResellerRow>
)

data class ResellerRow(
    val id: Int,
    val reseller: Reseller?
)

data class Reseller(
    val id: Int,
    val total_products: Int?,
    val total_orders: Int?,
    val createdAt: String?,
    val updatedAt: String?,
    val UserId: Int?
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

