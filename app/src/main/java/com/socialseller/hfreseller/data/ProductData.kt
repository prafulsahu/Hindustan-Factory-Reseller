package com.socialseller.hfreseller.data

import com.socialseller.hfreseller.data.model.Product
import com.socialseller.hfreseller.data.model.ProductVariant

object ProductData {

    val products = listOf(
        Product(
            id = 1,
            name = "Nike Air Force 1 '07 LV8",
            price = 90.0,
            rating = "5.0",
            imageThumbnail = "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg",
            totalReviews = "250k+",
            isFavorite = false,
            variants = listOf(
                ProductVariant("Yellow", "#00FF00", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg"),
                ProductVariant("Purple", "#000000", "https://mtt-s3.s3.ap-south-1.amazonaws.com/1721284097289l-c773-olive-dennis-lingo-original-imag72hfzzwfhax6.jpg"),
                ProductVariant("Red", "#0000af", "https://mtt-s3.s3.ap-south-1.amazonaws.com/1721284097289l-c773-olive-dennis-lingo-original-imag72hfzzwfhax6.jpg"),
                ProductVariant("Brown", "#00af00", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg")
            )
        ),
        Product(
            id = 2,
            name = "Gucci Blue Bag",
            price = 90.0,
            rating = "5.0",
            imageThumbnail = "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg",
            totalReviews = "250k+",
            isFavorite = true,
            variants = listOf(
                ProductVariant("Yellow", "#00FF00", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg"),
                ProductVariant("Purple", "#000000", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg"),
                ProductVariant("Red", "#0000af", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg")
            )
        )
    )


    val productsTrending = listOf(
        Product(
            id = 1,
            name = "Nike Air Force 1 '07 LV8",
            price = 90.0,
            rating = "5.0",
            imageThumbnail = "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg",
            totalReviews = "250k+",
            isFavorite = false,
            variants = listOf(
                ProductVariant("Yellow", "#00FF00", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg"),
                ProductVariant("Purple", "#000000", "https://mtt-s3.s3.ap-south-1.amazonaws.com/1721284097289l-c773-olive-dennis-lingo-original-imag72hfzzwfhax6.jpg"),
                ProductVariant("Red", "#0000af", "https://mtt-s3.s3.ap-south-1.amazonaws.com/1721284097289l-c773-olive-dennis-lingo-original-imag72hfzzwfhax6.jpg"),
                ProductVariant("Brown", "#00af00", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg")
            )
        ),
        Product(
            id = 2,
            name = "Gucci Blue Bag",
            price = 90.0,
            rating = "5.0",
            imageThumbnail = "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg",
            totalReviews = "250k+",
            isFavorite = true,
            variants = listOf(
                ProductVariant("Yellow", "#00FF00", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg"),
                ProductVariant("Purple", "#000000", "https://mtt-s3.s3.ap-south-1.amazonaws.com/1721284097289l-c773-olive-dennis-lingo-original-imag72hfzzwfhax6.jpg"),
                ProductVariant("Red", "#0000af", "https://mtt-s3.s3.ap-south-1.amazonaws.com/1721284097289l-c773-olive-dennis-lingo-original-imag72hfzzwfhax6.jpg"),
                ProductVariant("Brown", "#00af00", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg")
            )
        ),
        Product(
            id = 2,
            name = "Gucci Blue Bag",
            price = 90.0,
            rating = "5.0",
            imageThumbnail = "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg",
            totalReviews = "250k+",
            isFavorite = true,
            variants = listOf(
                ProductVariant("Yellow", "#00FF00", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg"),
                ProductVariant("Purple", "#000000", "https://mtt-s3.s3.ap-south-1.amazonaws.com/1721284097289l-c773-olive-dennis-lingo-original-imag72hfzzwfhax6.jpg"),
                ProductVariant("Red", "#0000af", "https://mtt-s3.s3.ap-south-1.amazonaws.com/1721284097289l-c773-olive-dennis-lingo-original-imag72hfzzwfhax6.jpg"),
                ProductVariant("Brown", "#00af00", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg")
            )
        ),
        Product(
            id = 2,
            name = "Gucci Blue Bag",
            price = 90.0,
            rating = "5.0",
            imageThumbnail = "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg",
            totalReviews = "250k+",
            isFavorite = true,
            variants = listOf(
                ProductVariant("Yellow", "#00FF00", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg"),
                ProductVariant("Purple", "#000000", "https://mtt-s3.s3.ap-south-1.amazonaws.com/1721284097289l-c773-olive-dennis-lingo-original-imag72hfzzwfhax6.jpg"),
                ProductVariant("Red", "#0000af", "https://mtt-s3.s3.ap-south-1.amazonaws.com/1721284097289l-c773-olive-dennis-lingo-original-imag72hfzzwfhax6.jpg"),
                ProductVariant("Brown", "#00af00", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg")
            )
        )
    )


    val productsDealsForYou = listOf(
        Product(
            id = 1,
            name = "Nike Air Force 1 '07 LV8",
            price = 90.0,
            rating = "5.0",
            imageThumbnail = "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg",
            totalReviews = "250k+",
            isFavorite = false,
            variants = listOf(
                ProductVariant("Yellow", "#00FF00", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg"),
                ProductVariant("Purple", "#000000", "https://mtt-s3.s3.ap-south-1.amazonaws.com/1721284097289l-c773-olive-dennis-lingo-original-imag72hfzzwfhax6.jpg"),
                ProductVariant("Red", "#0000af", "https://mtt-s3.s3.ap-south-1.amazonaws.com/1721284097289l-c773-olive-dennis-lingo-original-imag72hfzzwfhax6.jpg"),
                ProductVariant("Brown", "#00af00", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg")
            )
        ),
        Product(
            id = 2,
            name = "Gucci Blue Bag",
            price = 90.0,
            rating = "5.0",
            imageThumbnail = "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg",
            totalReviews = "250k+",
            isFavorite = true,
            variants = listOf(
                ProductVariant("Yellow", "#00FF00", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg"),
                ProductVariant("Purple", "#000000", "https://mtt-s3.s3.ap-south-1.amazonaws.com/1721284097289l-c773-olive-dennis-lingo-original-imag72hfzzwfhax6.jpg"),
                ProductVariant("Red", "#0000af", "https://mtt-s3.s3.ap-south-1.amazonaws.com/1721284097289l-c773-olive-dennis-lingo-original-imag72hfzzwfhax6.jpg"),
                ProductVariant("Brown", "#00af00", "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg")
            )
        ),
        Product(
            id = 2,
            name = "Gucci Blue Bag",
            price = 90.0,
            rating = "5.0",
            imageThumbnail = "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg",
            totalReviews = "250k+",
            isFavorite = true,
            variants = listOf(

            )
        ),
        Product(
            id = 2,
            name = "Gucci Blue Bag",
            price = 90.0,
            rating = "5.0",
            imageThumbnail = "https://mtt-s3.s3.ap-south-1.amazonaws.com/17212833717364_6c6c6c34-aadb-4294-b7c5-95784455cc9d_1080x.jpg",
            totalReviews = "250k+",
            isFavorite = true,
            variants = listOf(

            )
        )
    )
//    val variants = listOf(
//        Variant(1, R.drawable.image_1, 30),
//        Variant(2, R.drawable.image_2, 30),
//        Variant(3, R.drawable.image_3, 30),
//        Variant(4, R.drawable.image_4, 30)
//    )

}
