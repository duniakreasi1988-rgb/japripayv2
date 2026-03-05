package com.japri.pay.api


import android.content.Context
import com.japri.pay.BuildConfig
import com.japri.pay.libs.getCodeMember
import com.japri.pay.libs.md5
import org.json.JSONObject

suspend fun showSliderOpening(): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "slider/opening",
        method = "GET",
        headers = header
    )
    return result
}

suspend fun sliderHome(): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "slider/home",
        method = "GET",
        headers = header
    )
    return result
}

suspend fun sliderHomeJapri(): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "slider/japri",
        method = "GET",
        headers = header
    )
    return result
}

suspend fun getConfig(): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "config",
        method = "GET",
        headers = header
    )
    return result
}

suspend fun getMember(context: Context): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "members/" + context.getCodeMember(),
        method = "GET",
        headers = header,

        )
    return result
}

suspend fun showMember(code: String): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "members/${code}",
        method = "GET",
        headers = header,

        )
    return result
}

suspend fun getTransaction(): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "orders",
        method = "GET",
        headers = header
    )
    return result
}

suspend fun getUpline(code: String): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "members/upline/$code",
        method = "GET",
        headers = header,
    )
    return result
}
suspend fun getSeller(code: String): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "members/" + code,
        method = "GET",
        headers = header,

        )
    return result
}

suspend fun authUser(phone: String, password: String): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("phone", phone)
    post.put("password", password)
    val result = callApiDynamic(
        url = "members/login",
        method = "POST",
        jsonBody = post,
        headers = header,

        )
    return result
}

suspend fun logout(context: Context): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    val code = context.getCodeMember().trim()
    post.put("reff", code)
    post.put("phone", code)
    val result = callApiDynamic(
        url = "members/logout",
        method = "POST",
        jsonBody = post,
        headers = header,

        )
    return result
}


suspend fun registerUser(
    name: String, phone: String, password: String, upline: String
): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("name", name)
    post.put("phone", phone)
    post.put("password", password)
    post.put("upline", upline)
    val result = callApiDynamic(
        url = "members",
        method = "POST",
        jsonBody = post,
        headers = header,

        )
    return result
}

suspend fun sendOtp(
    phone: String
): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("phone", phone)
    post.put("code", (1000..9999).random())
    val result = callApiDynamic(
        url = "otp",
        method = "POST",
        jsonBody = post,
        headers = header,

        )
    return result
}

suspend fun validationOtp(
    phone: String, code: String
): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("phone", phone)
    post.put("code", code)
    val result = callApiDynamic(
        url = "otp/validation",
        method = "POST",
        jsonBody = post,
        headers = header,

        )
    return result
}

suspend fun updatePassword(
    password: String, code: String
): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("password", md5(password))
    val result = callApiDynamic(
        url = "members/$code",
        method = "PUT",
        jsonBody = post,
        headers = header,

        )
    return result
}

suspend fun updateName(
    name: String, code: String
): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("name", name)
    val result = callApiDynamic(
        url = "members/$code",
        method = "PUT",
        jsonBody = post,
        headers = header,

        )
    return result
}

suspend fun updateMigrasi(
    code: String
): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("migrasi", 1)
    val result = callApiDynamic(
        url = "members/$code",
        method = "PUT",
        jsonBody = post,
        headers = header,
    )
    return result
}

suspend fun updateAddress(
    address: String,
    kodepos: String,
    provinsi: String,
    kabupaten: String,
    kecamatan: String,
    kelurahan: String,
    code: String
): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("address", address)
    post.put("provinsi", provinsi)
    post.put("kodepos", kodepos)
    post.put("kabupaten", kabupaten)
    post.put("kecamatan", kecamatan)
    post.put("kelurahan", kelurahan)
    val result = callApiDynamic(
        url = "members/$code",
        method = "PUT",
        jsonBody = post,
        headers = header,

        )
    return result
}

suspend fun updateImage(
    image: String, code: String
): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("foto", image)
    val result = callApiDynamic(
        url = "members/$code",
        method = "PUT",
        jsonBody = post,
        headers = header,

        )
    return result
}

suspend fun cekTransaction(): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "members",
        method = "GET",
        headers = header,

        )
    return result
}



suspend fun getCategory(url: String): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = getUrl(url = url)
    return result
}

suspend fun getBank(): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "bank",
        method = "GET",
        headers = header,

        )
    return result
}

suspend fun topUp(code: String, amount: String, members: String): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("code", code)
    post.put("amount", amount)
    post.put("members", members)
    val result = callApiDynamic(
        url = "transaction/topup",
        method = "POST",
        jsonBody = post,
        headers = header,

        )
    return result
}

suspend fun transferBalance(
    receiver: String, amount: String, context: Context
): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("amount", amount)
    post.put("receiver", receiver)
    post.put("sender", context.getCodeMember())
    val result = callApiDynamic(
        url = "transaction/transfer",
        method = "POST",
        jsonBody = post,
        headers = header,

        )
    return result
}

suspend fun updateToken(
    token: String, device: String, context: Context
): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("token", token)
    post.put("device", device)
    val result = callApiDynamic(
        url = "members/" + context.getCodeMember(),
        method = "PUT",
        jsonBody = post,
        headers = header,

        )
    return result
}

suspend fun cekDevice(device: String): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("device", device)
    val result = callApiDynamic(
        url = "members/device",
        method = "POST",
        headers = header,
        jsonBody = post
    )
    return result
}

suspend fun lastTrxPrabayar(category: String): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("category", category)
    val result = callApiDynamic(
        url = "transaction/category",
        method = "POST",
        headers = header,
        jsonBody = post
    )
    return result
}

suspend fun trxPrabayar(
    productCode: String,
    customer: String,
    category: String,
    bankCode: String,
    admin: String,
    uniqueCode: String,
    total: String,
    context: Context
): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("product", productCode)
    post.put("customer", customer)
    post.put("category", category)
    post.put("admin", admin)
    post.put("uniqueCode", uniqueCode)
    post.put("total", total)
    post.put("bank", bankCode)
    post.put("members", context.getCodeMember())
    val result = callApiDynamic(
        url = "transaction/prepaid",
        method = "POST",
        headers = header,
        jsonBody = post
    )
    return result
}

suspend fun listWallet(): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "pulsa/emoney",
        method = "GET",
        headers = header,
    )
    return result
}

suspend fun listPrabayar(type: String, operator: String): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("type", type)
    post.put("operator", operator)
    val result = callApiDynamic(
        url = "pulsa/filter",
        method = "POST",
        headers = header,
        jsonBody = post
    )
    return result
}

suspend fun laporanTransaction(type: String, members: String? = null): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("typeTrx", type)
    if (!members.isNullOrBlank()) {
        post.put("members", members)
    }
    val result = callApiDynamic(
        url = "transaction/report",
        method = "POST",
        headers = header,
        jsonBody = post
    )
    return result
}

suspend fun cekPasca(code: String, phone: String): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject()
    post.put("code", code)
    post.put("phone", phone)
    val result = callApiDynamic(
        url = "transaction/cek-tagihan",
        method = "POST",
        headers = header,
        jsonBody = post
    )
    return result
}

suspend fun getPascabayar(type: String): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "pasca/brand/${type}",
        method = "GET",
        headers = header,
    )
    return result
}

suspend fun cekShippingCost(post: JSONObject): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "kurir",
        method = "POST",
        headers = header,
        jsonBody = post
    )
    return result
}

suspend fun getOrders(context: Context): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "orders?members=${context.getCodeMember()}&page=1&limit=50",
        method = "GET",
        headers = header
    )
    return result
}

suspend fun getStoreOrders(context: Context): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "orders?seller=${context.getCodeMember()}&page=1&limit=100",
        method = "GET",
        headers = header
    )
    return result
}

suspend fun createOrder(post: JSONObject): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "orders",
        method = "POST",
        headers = header,
        jsonBody = post
    )
    return result
}

suspend fun updateOrderStatus(
    invoice: String,
    status: Int,
    resi: String? = null,
    kurir: String? = null,
    kurirCode: String? = null
): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val post = JSONObject().apply {
        put("status", status)
        put("pay", 1)
        if (!resi.isNullOrBlank()) put("resi", resi)
        if (!kurir.isNullOrBlank()) put("kurir", kurir)
        if (!kurirCode.isNullOrBlank()) put("kurir_code", kurirCode)
    }
    val result = callApiDynamic(
        url = "orders/$invoice/status",
        method = "PUT",
        headers = header,
        jsonBody = post
    )
    return result
}

suspend fun getOrderTracking(invoice: String): JSONObject {
    val header = HashMap<String, String>()
    header["x-mobile-secret"] = BuildConfig.MOBILE_APP_SECRET
    val result = callApiDynamic(
        url = "orders/$invoice/tracking",
        method = "GET",
        headers = header
    )
    return result
}

