package com.japri.pay.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.japri.pay.R
import com.japri.pay.api.createOrder
import com.japri.pay.api.getBank
import com.japri.pay.api.getMember
import com.japri.pay.databinding.ActivityCheckOutBinding
import com.japri.pay.databinding.DialogPaymentMethodBinding
import com.japri.pay.databinding.ItemBankBinding
import com.japri.pay.libs.BaseActivity
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.BottomDialogUtil
import com.japri.pay.libs.CheckoutAdapter
import com.japri.pay.libs.buildShippingPayloadJson
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.getCodeMember
import com.japri.pay.libs.loadImage
import com.japri.pay.libs.showToast
import com.japri.pay.shoppingCart.clearCart
import com.japri.pay.shoppingCart.grandTotal
import com.japri.pay.shoppingCart.listCart
import com.japri.pay.shoppingCart.subtotal
import com.japri.pay.shoppingCart.totalShipping
import com.japri.pay.shoppingCart.updateSellerShipping
import com.japri.pay.ui.activity.InvoiceActivity
import com.japri.pay.ui.fragment.shop.ShippingFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class CheckOutActivity : BaseActivity() {
    companion object {
        private const val DEFAULT_MAKASSAR_POSTCODE = 90111
    }
    lateinit var binding: ActivityCheckOutBinding
    lateinit var checkoutAdapter: CheckoutAdapter
    private lateinit var methodAdapter: BaseAdapter<ItemBankBinding>
    private lateinit var paymentDialog: BottomDialogUtil<DialogPaymentMethodBinding>
    private var paymentOptions = JSONArray()
    private var memberBalance = 0
    private var selectedPaymentCode = ""
    private var selectedPaymentMethod: JSONObject? = null
    var postCode = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckOutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        binding.back.setOnClickListener {
            finish()
        }
        binding.btnCart.setOnClickListener {
            startActivity(Intent(this@CheckOutActivity, ShoppingChartActivity::class.java))
        }
        lifecycleScope.launch {
            val data = getMember(this@CheckOutActivity)
            val member = data.getJSONObject("data")
            val address = (
                    member.getString("address") + " " +
                            member.getString("kelurahan") + " " +
                            member.getString("kecamatan") + " " +
                            member.getString("kabupaten") + " " +
                            member.getString("provinsi") + " " +
                            member.getString("kodepos")
                    ).toTitleCase()
            binding.alamat.text = address
            memberBalance = member.optInt("sososo", 0)
            postCode = member.getInt("kodepos")
            preparePaymentOptions()
        }
        binding.lnBank.setOnClickListener {
            if (paymentOptions.length() == 0) {
                showToast("Metode pembayaran belum tersedia", false)
                return@setOnClickListener
            }
            openPaymentMethodDialog()
        }
        checkoutAdapter = CheckoutAdapter(onCourierClick ={seller->
            if (seller.courier.equals("DIGITAL_PRODUCT", ignoreCase = true)) {
                showToast("Produk digital tidak membutuhkan kurir", false)
                return@CheckoutAdapter
            }
            val sellerPostcode = seller.postcode.toIntOrNull()
                ?.takeIf { it > 0 }
                ?: DEFAULT_MAKASSAR_POSTCODE
            val json = buildShippingPayloadJson(
                seller = seller,
                originPostalCode = sellerPostcode,
                destinationPostalCode = postCode
            )
            val dialog = ShippingFragment()
            dialog.onItemClick={json->
                lifecycleScope.launch(Dispatchers.IO) {
                    val courierName = "${json.optString("courier_name")} (${json.optString("courier_service_name")})"
                    val shippingPrice = json.optInt("price").takeIf { it > 0 }
                        ?: json.optString("price").toIntOrNull()
                        ?: 0
                    updateSellerShipping(
                        context = this@CheckOutActivity,
                        invoice = json.optString("invoice"),
                        sellerId = json.optString("seller_id"),
                        courier = courierName,
                        shippingCost = shippingPrice
                    )
                    launch(Dispatchers.Main) {
                        reloadCartSummary()
                    }
                }
            }
            val bundle = Bundle().apply {
                putString("invoice", seller.invoice)
                putString("seller_id", seller.seller_id)
                putString("jason", json.toString())
            }
            dialog.arguments = bundle
            dialog.show(supportFragmentManager, "ShippingDialog")

        },this@CheckOutActivity)
        binding.listCart.apply {
            adapter = checkoutAdapter
            layoutManager = LinearLayoutManager(this@CheckOutActivity)
        }
        binding.buy.setOnClickListener {
            lifecycleScope.launch {
                val cart = runCatching { listCart(this@CheckOutActivity) }.getOrNull()
                if (cart == null || cart.cart_seller.isEmpty()) {
                    showToast("Keranjang belanja kosong", false)
                    return@launch
                }
                if (cart.cart_seller.any {
                        !it.courier.equals("DIGITAL_PRODUCT", ignoreCase = true) &&
                                (it.courier.isBlank() || it.shipping_cost <= 0)
                    }) {
                    showToast("Silahkan pilih kurir untuk semua toko", false)
                    return@launch
                }
                if (selectedPaymentCode.isBlank()) {
                    showToast("Silahkan pilih metode pembayaran", false)
                    return@launch
                }

                val total = cart.grandTotal()
                if (selectedPaymentCode == "JPay" && memberBalance < total) {
                    showToast("Saldo tidak mencukupi untuk pembayaran", false)
                    return@launch
                }

                val payload = buildOrderPayloadJson(cart, total)
                val response = createOrder(payload)
                if (!response.optBoolean("success", false)) {
                    showToast(response.optString("message", "Gagal membuat pesanan"), false)
                    return@launch
                }

                val orderData = response.optJSONObject("data")
                if (orderData == null) {
                    showToast("Data pesanan tidak valid", false)
                    return@launch
                }
                clearCart(this@CheckOutActivity, cart.invoice)
                startActivity(
                    Intent(this@CheckOutActivity, InvoiceActivity::class.java).apply {
                        putExtra("type", if (orderData.optInt("pay", 0) == 1) "done" else "payment")
                        putExtra("category", "order")
                        putExtra("data", orderData.toString())
                    }
                )
                finish()
            }
        }
        lifecycleScope.launch { reloadCartSummary() }

    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            reloadCartSummary()
        }
    }

    private suspend fun preparePaymentOptions() {
        val options = JSONArray()
        val jpay = JSONObject().apply {
            put("bank_id", "JPay")
            put("bank_code", "Saldo JapriPay")
            put("bank_name", "Saldo tersedia ${formatRupiah(memberBalance.toString())}")
            put("otomatis", 1)
            put("status", 1)
            put("icon", "")
            put("isSelected", selectedPaymentCode == "JPay")
        }
        options.put(jpay)

        val bankResp = getBank()
        if (bankResp.optBoolean("success", false)) {
            val banks = bankResp.optJSONArray("data") ?: JSONArray()
            for (i in 0 until banks.length()) {
                val item = banks.getJSONObject(i)
                if (item.optInt("status", 1) == 1) {
                    item.put("isSelected", item.optString("bank_id") == selectedPaymentCode)
                    options.put(item)
                }
            }
        }
        paymentOptions = options
    }

    private fun openPaymentMethodDialog() {
        methodAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemBankBinding::inflate,
            bind = { holder, item ->
                holder.bank.text = item.optString("bank_code")
                if (item.optString("bank_id") == "JPay") {
                    holder.otomatis.text = item.optString("bank_name")
                    holder.icon.setImageResource(R.drawable.rupiah)
                } else {
                    holder.otomatis.text = if (item.optInt("otomatis", 0) == 1) "Otomatis" else "Manual"
                    val iconUrl = item.optString("icon")
                    if (iconUrl.isNotBlank()) {
                        loadImage(iconUrl, holder.icon)
                    } else {
                        holder.icon.setImageResource(R.drawable.ic_bank)
                    }
                }
                holder.selected.visibility =
                    if (item.optBoolean("isSelected", false)) android.view.View.VISIBLE
                    else android.view.View.INVISIBLE
            },
            filterPredicate = null
        )
        methodAdapter.updateDataFromJsonArray(paymentOptions)
        methodAdapter.onItemClick = { item, _ ->
            selectedPaymentCode = item.optString("bank_id")
            selectedPaymentMethod = item
            binding.jenis.text = item.optString("bank_code")
            if (item.optString("bank_id") == "JPay") {
                binding.iconBank.setImageResource(R.drawable.rupiah)
                binding.otomatis.visibility = android.view.View.VISIBLE
                binding.otomatis.text = item.optString("bank_name")
            } else {
                val iconUrl = item.optString("icon")
                if (iconUrl.isNotBlank()) {
                    loadImage(iconUrl, binding.iconBank)
                } else {
                    binding.iconBank.setImageResource(R.drawable.ic_bank)
                }
                binding.otomatis.visibility = android.view.View.VISIBLE
                binding.otomatis.text = if (item.optInt("otomatis", 0) == 1) "Otomatis" else "Manual"
            }
            paymentDialog.dismiss()
        }
        paymentDialog = BottomDialogUtil(
            context = this,
            bindingInflater = DialogPaymentMethodBinding::inflate,
            setupBinding = {
                listMethod.apply {
                    adapter = methodAdapter
                    layoutManager = LinearLayoutManager(this@CheckOutActivity)
                }
            },
            bindingAction = { dialog ->
                close.setOnClickListener { dialog.dismiss() }
            }
        )
        paymentDialog.show()
    }

    private fun buildOrderPayloadJson(cart: com.japri.pay.shoppingCart.Cart, total: Int): JSONObject {
        val payment = selectedPaymentMethod ?: JSONObject()
        val isDigitalOrder = cart.cart_seller.isNotEmpty() && cart.cart_seller.all {
            it.courier.equals("DIGITAL_PRODUCT", ignoreCase = true)
        }
        val shoppingCart = JSONObject().apply {
            val sellerArray = JSONArray()
            cart.cart_seller.forEach { seller ->
                val products = JSONArray()
                seller.cart_product.forEach { product ->
                    products.put(JSONObject().apply {
                        put("product_id", product.product_id)
                        put("product_name", product.name)
                        put("variant_name", "-")
                        put("images", product.images)
                        put("qty", product.qty)
                        put("price", product.price)
                        put("total", product.total)
                    })
                }
                sellerArray.put(JSONObject().apply {
                    put("seller", seller.name)
                    put("seller_id", seller.seller_id)
                    put("courier", if (isDigitalOrder) "DIGITAL_PRODUCT" else seller.courier)
                    put("shipping_cost", if (isDigitalOrder) 0 else seller.shipping_cost)
                    put("products", products)
                })
            }
            put("cart", sellerArray)
        }
        return JSONObject().apply {
            put("invoice", "order-${System.currentTimeMillis()}-${(100..999).random()}")
            put("members", this@CheckOutActivity.getCodeMember())
            put("pay", if (isDigitalOrder || selectedPaymentCode == "JPay") 1 else 0)
            put("status", if (isDigitalOrder) 3 else if (selectedPaymentCode == "JPay") 1 else 0)
            put("method_code", payment.optString("bank_id", selectedPaymentCode))
            put("method_name", payment.optString("bank_code", selectedPaymentCode))
            put("subtotal", cart.subtotal())
            put("shipping", if (isDigitalOrder) 0 else cart.totalShipping())
            put("admin", 0)
            put("total", total)
            put("shopping_cart", shoppingCart)
        }
    }

    private suspend fun reloadCartSummary() {
        val cart = runCatching { listCart(this@CheckOutActivity) }.getOrNull()
        if (cart == null || cart.cart_seller.isEmpty()) {
            checkoutAdapter.submit(emptyList())
            binding.subtotal.text = formatRupiah("0")
            binding.total.text = formatRupiah("0")
            binding.ongkir.text = formatRupiah("0")
            binding.jumlah.text = formatRupiah("0")
            showToast("Keranjang belanja kosong", false)
            return
        }
        checkoutAdapter.submit(cart.cart_seller)
        binding.subtotal.text = formatRupiah(cart.subtotal().toString())
        binding.total.text = formatRupiah(cart.grandTotal().toString())
        binding.ongkir.text = formatRupiah(cart.totalShipping().toString())
        binding.jumlah.text = formatRupiah(cart.grandTotal().toString())
    }
    fun String.toTitleCase(): String {
        return this.lowercase()
            .split(" ")
            .joinToString(" ") { word ->
                word.replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase() else it.toString()
                }
            }
    }

}
