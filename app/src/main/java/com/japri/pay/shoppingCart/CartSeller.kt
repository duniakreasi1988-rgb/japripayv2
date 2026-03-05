package com.japri.pay.shoppingCart

data class CartSeller(
    val invoice: String,
    val name: String,
    val address: String,
    val postcode: String,
    val courier: String,
    val shipping_cost: Int,
    val seller_id: String,
    val cart_product: List<CartProduct> = emptyList()
) {
    // helper biar enak
    val products get() = cart_product
}

fun CartSeller.subTotalProduct(): Int {
    return cart_product.sumOf { it.total }
}
fun CartSeller.totalWithShipping(): Int {
    return subTotalProduct() + shipping_cost
}
fun Cart.subtotal(): Int {
    return cart_seller.sumOf { it.subTotalProduct()  }
}
fun Cart.totalShipping(): Int {
    return cart_seller.sumOf { it.shipping_cost }
}
fun Cart.grandTotal(): Int {
    return cart_seller.sumOf { it.subTotalProduct() + it.shipping_cost }
}
