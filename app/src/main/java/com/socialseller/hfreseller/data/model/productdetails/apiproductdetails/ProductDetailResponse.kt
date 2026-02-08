package com.socialseller.hfreseller.data.model.productdetails.apiproductdetails

import com.socialseller.hfreseller.data.model.product.PrimaryAttribute
import com.socialseller.hfreseller.data.model.product.SecondaryAttribute

data class ProductDetailResponse(
    val data: ProductData
)

data class ProductData(
    val product: Product,
    val randomProducts: List<Product>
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
    val shipping_value_type: String?,
    val yt_video_link: String?,
    val rating: Double?,
    val createdAt: String,
    val updatedAt: String,
    val deletedAt: String?,
    val CollectionStaticId: Int?,
    val CategoryId: Int?,
    val SubCategoryId: Int?,
    val ThumbnailId: Int?,
    val ratings: Any?, // could be null or object depending on API
    val variants: List<Variant>,
    val category: Category?,
    val thumbnail: Thumbnail?,
    val tags: List<Tag>?,
    val gallery: List<Gallery>?,
    val sub_category: SubCategory?,
    val collections: List<Any>?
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
    val add_quantity: String?,
    val createdAt: String,
    val updatedAt: String,
    val deletedAt: String?,
    val ProductId: Int?,
    val ThumbnailId: Int?,
    val thumbnail: Thumbnail?,
    val gallery: List<Gallery>,
    val bulk_pricings: List<Any>,
    val primary_attribute : PrimaryAttribute?,
    val imported_product: ImportedProduct?,
    val secondary_attribute : SecondaryAttribute?,
    val booking_products : BookingProducts?
)
data class ImportedProduct(
    val UserId: Int?,
    val VariantId: Int?,
    val quantity: Int?,
    val reseller_price:Int?,
    val reseller_strike_price:Int?,
    val createdAt: String?
)
data class BookingProducts(
    val  UserId: Int,
    val VariantId: Int,
    val bookStatus: String,
    val expireDate: String,
    val createdAt:String,
    val productQuantity: Int
)

data class Thumbnail(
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

data class SubCategory(
    val id: Int,
    val name: String,
    val createdAt: String,
    val updatedAt: String,
    val CategoryId: Int?,
    val ThumbnailId: Int?
)

data class Tag(
    val id: Int,
    val name: String,
    val createdAt: String,
    val updatedAt: String,
    val ProductTag: ProductTag
)

data class ProductTag(
    val createdAt: String,
    val updatedAt: String,
    val TagId: Int,
    val ProductId: Int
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

