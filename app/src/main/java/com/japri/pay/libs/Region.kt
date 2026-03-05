package com.japri.pay.libs


import com.japri.pay.api.getRegion
import com.japri.pay.api.getUrl
import org.json.JSONArray
import org.json.JSONObject
const val urlProvince = "https://emsifa.github.io/api-wilayah-indonesia/api/provinces.json"
const val urlRegencies = "https://emsifa.github.io/api-wilayah-indonesia/api/regencies/"
const val  urlCity = "https://emsifa.github.io/api-wilayah-indonesia/api/districts/"
const val urlVillage = "https://emsifa.github.io/api-wilayah-indonesia/api/villages/"

suspend fun getProvince(): JSONArray {
    val result = getRegion(urlProvince)
    return result
}
suspend fun getRegencies(provinceId: String): JSONArray {
    val result = getRegion("$urlRegencies$provinceId.json")
    return result
}

suspend fun getCity(regenciesId: String): JSONArray {
    val result = getRegion("$urlCity$regenciesId.json")
    return result
}

suspend fun getVillage(cityId: String): JSONArray {
    val result = getRegion("$urlVillage$cityId.json")
    return result
}
suspend fun getPostalCode(location: String): JSONArray{
    val result = getUrl("https://kodepos.vercel.app/search?q=${location}")
    val data = result.getJSONArray("data")
    return data
}
data class Wilayah(
    val id: String,
    val name: String
) {
    override fun toString(): String = name
}
data class PostalCode(
    val code: String,
    val village : String,
    val district : String,
    val regency : String,
    val province : String
) {
    override fun toString(): String = code
}