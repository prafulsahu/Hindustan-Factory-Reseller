package com.socialseller.hfreseller.data.model.productdetails

import com.socialseller.hfreseller.data.model.product.PrimaryAttribute
import com.socialseller.hfreseller.data.model.product.SecondaryAttribute

data class Variant(
    val id: Int,
    val name : String?,
    val imageUrl: String?,
    val stock: Int?,
    val price :String?,
    val cutPrice :String?,
    val primaryAttribute: PrimaryAttribute?,
    val secondaryAttribute: SecondaryAttribute?
)

