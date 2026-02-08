package com.socialseller.hfreseller.data

import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.youmaylike.ProductYouMayLike

object FeatureBrandData {

//    val brandList = listOf(
//        FeatureBrand("Nike", R.drawable.image_1),
//        FeatureBrand("Adidas", R.drawable.image_2),
//        FeatureBrand("Puma", R.drawable.image_3),
//        FeatureBrand("Reebok", R.drawable.image_4),
//        FeatureBrand("Levis", R.drawable.image_1)
//    )

//    val productList = listOf(
//        FeatureBrand("Laptop", R.drawable.image_1),
//        FeatureBrand("Headphone", R.drawable.image_2),
//        FeatureBrand("Smartwatch", R.drawable.image_3),
//        FeatureBrand("Tele Vision", R.drawable.image_4),
//        FeatureBrand("Mobile", R.drawable.image_1)
//    )

    val images = listOf(
        R.drawable.store_one,
        R.drawable.store_two,
        R.drawable.store_three,
        R.drawable.store_four,
    )

    fun getProducts(): List<ProductYouMayLike> {
        return listOf(
            ProductYouMayLike(
                id = 1,
                name = "T-Shirt Sailing",
                brand = "Mango Boy",
                price = 1000.0,
                rating = 0f,
                totalReviews = 0,
                imageUrl = "https://picsum.photos/400/400?random=1",
                isNew = true
            ),
            ProductYouMayLike(
                id = 2,
                name = "Casual Shirt",
                brand = "H&M",
                price = 1500.0,
                rating = 4.5f,
                totalReviews = 12,
                imageUrl = "https://picsum.photos/400/400?random=2",
                isNew = false
            )
        )
    }
}
