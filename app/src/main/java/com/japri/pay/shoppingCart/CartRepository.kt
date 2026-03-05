package com.japri.pay.shoppingCart

import android.content.Context
import com.japri.pay.libs.getCodeMember

private fun dao(context: Context): CartDao = CartDatabase.getInstance(context).cartDao()

suspend fun createNewCart(context: Context, userId: String): Cart {
    val cartDao = dao(context)
    val existing = cartDao.findCartByMember(userId)
    if (existing != null) {
        return existing.toModel(emptyList())
    }

    val invoice = generateInvoiceNumber()
    cartDao.insertCart(
        CartEntity(
            invoice = invoice,
            members = userId
        )
    )

    val inserted = cartDao.findCartByMember(userId)
        ?: throw IllegalStateException("Cart gagal dibuat")
    return inserted.toModel(emptyList())
}

suspend fun insertSeller(
    context: Context,
    seller: CartSeller,
    invoice: String,
    sellerId: String
): CartSeller {
    val cartDao = dao(context)
    val existing = cartDao.findSeller(invoice, sellerId)
    if (existing != null) {
        val existingIsDigital = existing.courier.equals("DIGITAL_PRODUCT", ignoreCase = true)
        val incomingIsDigital = seller.courier.equals("DIGITAL_PRODUCT", ignoreCase = true)

        // If previously marked digital but now a physical product is added,
        // switch seller back to physical flow so courier selection is required.
        if (existingIsDigital && !incomingIsDigital) {
            cartDao.updateSellerShipping(invoice, sellerId, "", 0)
            return cartDao.findSeller(invoice, sellerId)?.toModel(emptyList())
                ?: existing.toModel(emptyList())
        }
        return existing.toModel(emptyList())
    }

    cartDao.insertSeller(
        CartSellerEntity(
            invoice = seller.invoice,
            name = seller.name,
            address = seller.address,
            postcode = seller.postcode,
            courier = seller.courier,
            shippingCost = seller.shipping_cost,
            sellerId = seller.seller_id
        )
    )

    return cartDao.findSeller(invoice, sellerId)?.toModel(emptyList())
        ?: throw IllegalStateException("Cart seller gagal dibuat")
}

suspend fun insertProduct(
    context: Context,
    product: CartProduct,
    invoice: String,
    sellerId: String,
    productId: Int
) {
    val cartDao = dao(context)
    val existing = cartDao.findProduct(invoice, sellerId, productId)

    if (existing != null) {
        val nextQty = existing.qty + product.qty
        cartDao.updateProductQtyTotal(
            invoice = invoice,
            sellerId = sellerId,
            productId = productId,
            qty = nextQty,
            total = existing.price * nextQty
        )
        return
    }

    cartDao.insertProduct(
        CartProductEntity(
            invoice = invoice,
            sellerId = sellerId,
            name = product.name,
            images = product.images,
            price = product.price,
            qty = product.qty,
            total = product.total,
            productId = product.product_id
        )
    )
}

suspend fun updateSellerShipping(
    context: Context,
    invoice: String,
    sellerId: String,
    courier: String,
    shippingCost: Int
) {
    dao(context).updateSellerShipping(invoice, sellerId, courier, shippingCost)
}

suspend fun countCArt(context: Context, invoice: String): Int {
    return dao(context).countProductByInvoice(invoice)
}

suspend fun listCart(context: Context): Cart {
    val memberId = context.getCodeMember()
    val cartDao = dao(context)
    val cart = cartDao.findCartByMember(memberId) ?: throw IllegalStateException("Cart tidak ditemukan")
    val sellers = cartDao.findSellersByInvoice(cart.invoice).mapNotNull { seller ->
        val products = cartDao.findProductsBySeller(cart.invoice, seller.sellerId).map { it.toModel() }
        if (products.isEmpty()) null else seller.toModel(products)
    }
    return cart.toModel(sellers)
}

suspend fun getCartProducts(context: Context, memberId: String): List<CartProduct> {
    val cartDao = dao(context)
    val cart = cartDao.findCartByMember(memberId) ?: return emptyList()
    val sellers = cartDao.findSellersByInvoice(cart.invoice)
    return sellers.flatMap { seller ->
        cartDao.findProductsBySeller(cart.invoice, seller.sellerId).map { it.toModel() }
    }
}

suspend fun updateQty(context: Context, item: CartProduct, newQty: Int) {
    val memberId = context.getCodeMember()
    val cart = dao(context).findCartByMember(memberId) ?: return
    dao(context).updateProductQtyTotalByInvoiceSeller(
        invoice = cart.invoice,
        sellerId = item.seller_id,
        productId = item.product_id,
        qty = newQty,
        total = item.price * newQty
    )
}

suspend fun deleteProduct(context: Context, item: CartProduct) {
    val cartDao = dao(context)
    val memberId = context.getCodeMember()
    val cart = cartDao.findCartByMember(memberId) ?: return
    cartDao.deleteProductByInvoiceSeller(
        invoice = cart.invoice,
        sellerId = item.seller_id,
        productId = item.product_id
    )
    cartDao.deleteSellerIfEmpty(
        invoice = cart.invoice,
        sellerId = item.seller_id
    )
}

suspend fun clearCart(context: Context, invoice: String) {
    val cartDao = dao(context)
    cartDao.clearProductsByInvoice(invoice)
    cartDao.clearSellersByInvoice(invoice)
    cartDao.clearCartByInvoice(invoice)
}

private fun CartEntity.toModel(sellers: List<CartSeller>): Cart {
    return Cart(
        cart_id = cartId,
        invoice = invoice,
        members = members,
        price = price,
        shipping = shipping,
        total = total,
        cart_seller = sellers
    )
}

private fun CartSellerEntity.toModel(products: List<CartProduct>): CartSeller {
    return CartSeller(
        invoice = invoice,
        name = name,
        address = address,
        postcode = postcode,
        courier = courier,
        shipping_cost = shippingCost,
        seller_id = sellerId,
        cart_product = products
    )
}

private fun CartProductEntity.toModel(): CartProduct {
    return CartProduct(
        seller_id = sellerId,
        name = name,
        images = images,
        price = price,
        qty = qty,
        total = total,
        product_id = productId
    )
}

fun generateInvoiceNumber(): String {
    val random = (100000..999999).random()
    return "Jmall-$random"
}
