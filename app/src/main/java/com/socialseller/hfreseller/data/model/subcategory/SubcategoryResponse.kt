package com.socialseller.hfreseller.data.model.subcategory

import com.socialseller.hfreseller.data.model.product.PrimaryAttribute
import com.socialseller.hfreseller.data.model.product.SecondaryAttribute

data class SubcategoryResponse(
    val data: SubcategoryData?
)

data class SubcategoryData(
    val id: Int?,
    val name: String?,
    val products: List<SubcategoryProduct>?
)

data class SubcategoryProduct(
    val id: Int?,
    val name: String?,
    val description: String?,
    val rating: Int?,
    val thumbnail: SubcategoryThumbnail?,
    val variants: List<SubcategoryVariant>?
)

data class SubcategoryThumbnail(
    val id: Int?,
    val url: String?
)

data class SubcategoryVariant(
    val id: Int?,
    val name: String?,
    val price: String?,
    val strike_price: String?,
    val thumbnail: SubcategoryThumbnail?,
    val primary_attribute: PrimaryAttribute?,
    val secondary_attribute: SecondaryAttribute?,
)

