package com.socialseller.hfreseller.data.model.category

data class MainCategory(
    val id : Int,
    val name: String,
    val icon: String,
    val subCategories: List<SubCategory>
)

data class SubCategory(
    val id : Int,
    val name: String,
    val image: String,
    val numberOfProducts: Int

)

