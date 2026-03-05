package com.japri.pay.shoppingCart

data class CartProduct(
    val seller_id: String,
    val name: String,
    val images:String,
    val price: Int,
    val qty: Int,
    val total: Int,
    val product_id : Int,
)

