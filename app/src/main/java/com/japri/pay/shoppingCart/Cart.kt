package com.japri.pay.shoppingCart

data class Cart(
    val cart_id: Int,
    val invoice: String,
    val members: String,
    val price: Int = 0,
    val shipping: Int = 0,
    val total: Long = 0,
    val cart_seller: List<CartSeller> = emptyList()
)
