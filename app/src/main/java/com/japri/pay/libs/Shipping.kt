package com.japri.pay.libs


import com.japri.pay.shoppingCart.CartSeller
import org.json.JSONArray
import org.json.JSONObject

const val Shipping = "jne,tiki,ninja,jnt,wahana,pos"

data class ShippingItem(
    val name: String,
    val description: String,
    val length: Int,
    val width: Int,
    val height: Int,
    val weight: Int,
    val quantity: Int,
    val value: Int
)

fun buildShippingPayloadJson(
    seller: CartSeller,
    originPostalCode: Int,
    destinationPostalCode: Int
): JSONObject {

    val itemsArray = JSONArray()

    seller.products.forEach { cart ->
        val item = JSONObject().apply {
            put("name", cart.name)
            put("description", cart.name)
            put("length", 10)
            put("width", 10)
            put("height", 1)
            put("weight", 1000)
            put("quantity", cart.qty)
            put("value", cart.price)
        }
        itemsArray.put(item)
    }
    return JSONObject().apply {
        put("origin_postal_code", originPostalCode)
        put("destination_postal_code", destinationPostalCode)
        put("couriers",Shipping)
        put("items", itemsArray)
    }
}