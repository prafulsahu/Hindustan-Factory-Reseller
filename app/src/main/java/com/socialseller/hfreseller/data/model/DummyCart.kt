package com.socialseller.hfreseller.data.model

import com.socialseller.hfreseller.data.model.cart.CartItem

object DummyCart {
    fun getCartItems(): MutableList<CartItem> {
        return mutableListOf(
            CartItem(
                id = 1,
                name = "Men's Tie-Dye T-Shirt",
                brand = "Nike Sportswear",
                price = 199.0,
                tax = 4.0,
                imageUrl = "https://picsum.photos/200/200?random=1",
                quantity = 1
            ),
            CartItem(
                id = 2,
                name = "Men's T-Shirt",
                brand = "Nike Sportswear",
                price = 199.0,
                tax = 4.0,
                imageUrl = "https://picsum.photos/200/200?random=2",
                quantity = 1
            ),
            CartItem(
                id = 3,
                name = "Men's T-Shirt",
                brand = "Nike Sportswear",
                price = 199.0,
                tax = 4.0,
                imageUrl = "https://picsum.photos/200/200?random=2",
                quantity = 1
            ),
            CartItem(
                id = 4,
                name = "Men's T-Shirt",
                brand = "Nike Sportswear",
                price = 199.0,
                tax = 4.0,
                imageUrl = "https://picsum.photos/200/200?random=2",
                quantity = 1
            ),
            CartItem(
                id = 5,
                name = "Men's T-Shirt",
                brand = "Nike Sportswear",
                price = 199.0,
                tax = 4.0,
                imageUrl = "https://picsum.photos/200/200?random=2",
                quantity = 1
            )
        )
    }
}

