package com.japri.pay.api

import android.util.Log
import com.japri.pay.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File


suspend fun callApiDynamic(
    url: String,
    method: String = "GET",
    jsonBody: JSONObject? = null,
    headers: Map<String, String> = emptyMap()
): JSONObject = withContext(Dispatchers.IO) {

    val client = OkHttpClient()
    val mediaType = "application/json; charset=utf-8".toMediaType()
    val body = when (method.uppercase()) {
        "POST", "PUT" -> jsonBody?.toString()?.toRequestBody(mediaType)
        else -> null
    }
    val baseUrl = BuildConfig.BASE_URL + url
    val builder = Request.Builder()
        .url(baseUrl)
    when (method.uppercase()) {
        "GET" -> builder.get()
        "POST" -> builder.post(body!!)
        "PUT" -> builder.put(body!!)
        else -> throw IllegalArgumentException("Unsupported method: $method")
    }
    headers.forEach { (key, value) ->
        builder.addHeader(key, value)
    }
    val request = builder.build()
    val response = client.newCall(request).execute()
    val responseString = response.body?.string() ?: "{}"
    Log.d("responseApi", responseString + " " + url)
    return@withContext JSONObject(responseString)
}

suspend fun loadProduct(
    url: String, params: Map<String, String>
): JSONObject = withContext(Dispatchers.IO) {
    val client = OkHttpClient()
    val mediaType = "application/x-www-form-urlencoded".toMediaType()
    val body = params.map { (key, value) -> "$key=$value" }
        .joinToString("&")
        .toRequestBody(mediaType)
    val request = Request.Builder()
        .url(url)
        .post(body)
        .addHeader("Content-Type", "application/x-www-form-urlencoded")
        .build()
    val response = client.newCall(request).execute()
    val responseString = response.body?.string() ?: "{}"
    Log.d("responseProduk", responseString)
    return@withContext JSONObject(responseString)
}

suspend fun getUrl(url: String): JSONObject = withContext(Dispatchers.IO) {
    val client = OkHttpClient()
    val request = Request.Builder()
        .url(url)
        .build()
    val response = client.newCall(request).execute()
    val responseString = response.body?.string() ?: "{}"
    Log.d("responseProduk", responseString)
    return@withContext JSONObject(responseString)
}

suspend fun getRegion(url: String): JSONArray = withContext(Dispatchers.IO) {
    val client = OkHttpClient()
    val request = Request.Builder()
        .url(url)
        .build()
    val response = client.newCall(request).execute()
    val responseString = response.body?.string() ?: "{}"
    Log.d("responseRegion", responseString)
    return@withContext JSONArray(responseString)
}

suspend fun uploadProductMedia(
    url: String,
    varName: String,
    file: File,
    mimeType: String
): JSONObject = withContext(Dispatchers.IO) {
    val client = OkHttpClient()
    val requestBody = MultipartBody.Builder()
        .setType(MultipartBody.FORM)
        .addFormDataPart("var", varName)
        .addFormDataPart(
            varName,
            file.name,
            file.asRequestBody(mimeType.toMediaTypeOrNull() ?: "application/octet-stream".toMediaType())
        )
        .build()

    val request = Request.Builder()
        .url(url)
        .post(requestBody)
        .build()

    val response = client.newCall(request).execute()
    val responseString = response.body?.string() ?: "{}"
    Log.d("uploadProductMedia", responseString)
    return@withContext JSONObject(responseString)
}

suspend fun getShippingRates(
    origin: String,
    destination: String
): JSONArray = withContext(Dispatchers.IO) {

    val jsonBody = JSONObject().apply {
        put("origin", origin)
        put("destination", destination)
        put("weight", 1)
    }.toString()

    val mediaType = "application/json".toMediaType()
    val requestBody = jsonBody.toRequestBody(mediaType)

    val client = OkHttpClient()

    val request = Request.Builder()
        .url("https://klikresi.com/api/rates")
        .method("GET", requestBody)
        .addHeader("x-api-key", "87bf171f-1bf9-423c-94d2-ce2b04e2258c")
        .addHeader("Content-Type", "application/json")
        .build()

    val response = client.newCall(request).execute()

    if (!response.isSuccessful) {
        Log.d("responseKurir", response.toString())
    }

    val responseString = response.body?.string()
        ?: throw Exception("Empty response")

    val json = JSONObject(responseString)
    val data = json.optJSONObject("data")
        ?: throw Exception("No data object")

    data.optJSONArray("pricing") ?: JSONArray()
}
