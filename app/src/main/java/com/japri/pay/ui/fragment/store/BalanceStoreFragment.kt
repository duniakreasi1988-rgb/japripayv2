package com.japri.pay.ui.fragment.store

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.japri.pay.R
import com.japri.pay.api.getStoreOrders
import com.japri.pay.databinding.FragmentBalanceStoreBinding
import com.japri.pay.databinding.ItemFinanceStoreBinding
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.getCodeMember
import com.japri.pay.libs.loadImage
import com.japri.pay.ui.activity.InvoiceActivity
import com.japri.pay.ui.activity.TrackingActivity
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class BalanceStoreFragment : Fragment() {
    private lateinit var binding: FragmentBalanceStoreBinding
    private lateinit var myContext: Context
    private lateinit var adapter: BaseAdapter<ItemFinanceStoreBinding>
    private lateinit var mySellerId: String
    private var activeTab = 0
    private var cachedOrders = JSONArray()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentBalanceStoreBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        mySellerId = myContext.getCodeMember()

        setupTabs()
        setupList()
        loadData()

        return binding.root
    }

    private fun setupTabs() {
        binding.tabLayout.apply {
            removeAllTabs()
            addTab(newTab().setText("Semua"))
            addTab(newTab().setText("Diproses"))
            addTab(newTab().setText("Cair"))
            addTab(newTab().setText("Koreksi"))
            tabMode = TabLayout.MODE_SCROLLABLE
            addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab?) {
                    activeTab = tab?.position ?: 0
                    filterByTab(activeTab)
                }
                override fun onTabUnselected(tab: TabLayout.Tab?) {}
                override fun onTabReselected(tab: TabLayout.Tab?) {}
            })
        }
    }

    private fun setupList() {
        adapter = BaseAdapter(
            items = mutableListOf(),
            inflate = ItemFinanceStoreBinding::inflate,
            bind = { bind, order ->
                val sellerCart = findSellerCart(order, mySellerId)
                val firstProduct = sellerCart?.optJSONArray("products")?.optJSONObject(0)
                val orderValue = calculateSellerAmount(sellerCart)

                bind.txtInvoice.text = "Invoice: ${order.optString("invoice", "-")}"
                bind.txtDate.text = formatDate(order.optString("created_at", "-"))
                bind.txtProduct.text = firstProduct?.optString("product_name", "Produk") ?: "Produk"
                bind.txtDetail.text = buildProductDetail(sellerCart)
                bind.txtAmount.text = formatRupiah(orderValue.toString())

                val image = firstProduct?.optString("images", "") ?: ""
                if (image.isNotBlank()) {
                    myContext.loadImage(image, bind.imgProduct, isCircleTop = false, isCircle = true)
                } else {
                    bind.imgProduct.setImageResource(R.drawable.ic_placeholder)
                }

                val pay = order.optInt("pay", 0)
                val status = order.optInt("status", 0)
                when {
                    pay == 0 -> {
                        bind.txtStatus.text = "Belum Dibayar"
                        bind.txtStatus.setTextColor(ContextCompat.getColor(myContext, R.color.red))
                    }
                    pay == 1 && (status == 1 || status == 2) -> {
                        bind.txtStatus.text = "Diproses"
                        bind.txtStatus.setTextColor(ContextCompat.getColor(myContext, R.color.orange))
                    }
                    pay == 1 && status == 3 -> {
                        bind.txtStatus.text = "Cair"
                        bind.txtStatus.setTextColor(ContextCompat.getColor(myContext, R.color.green))
                    }
                    pay == 1 && (status == 4 || status == 5) -> {
                        bind.txtStatus.text = "Koreksi"
                        bind.txtStatus.setTextColor(ContextCompat.getColor(myContext, R.color.red))
                    }
                    else -> {
                        bind.txtStatus.text = "-"
                        bind.txtStatus.setTextColor(ContextCompat.getColor(myContext, R.color.gray))
                    }
                }
            }
        )

        binding.listFinance.apply {
            adapter = this@BalanceStoreFragment.adapter
            layoutManager = LinearLayoutManager(myContext)
        }

        adapter.onItemClick = { order, _ ->
            val pay = order.optInt("pay", 0)
            val status = order.optInt("status", 0)
            if (pay == 1 && (status == 2 || status == 3)) {
                val sellerCart = findSellerCart(order, mySellerId)
                val image = sellerCart?.optJSONArray("products")?.optJSONObject(0)?.optString("images", "") ?: ""
                startActivity(Intent(myContext, TrackingActivity::class.java).apply {
                    putExtra("resi", order.optString("resi"))
                    putExtra("kurir", order.optString("kurir"))
                    putExtra("code", order.optString("kurir_code"))
                    putExtra("image", image)
                    putExtra("status", status)
                    putExtra("invoice", order.optString("invoice"))
                })
            } else {
                startActivity(Intent(myContext, InvoiceActivity::class.java).apply {
                    putExtra("type", if (pay == 1) "done" else "payment")
                    putExtra("category", "order")
                    putExtra("data", order.toString())
                })
            }
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            showLoading(true)
            val response = getStoreOrders(myContext)
            if (!response.optBoolean("success", false)) {
                cachedOrders = JSONArray()
                adapter.updateDataFromJsonArray(JSONArray())
                showLoading(false)
                binding.emptyState.visibility = View.VISIBLE
                return@launch
            }
            cachedOrders = response.optJSONArray("data") ?: JSONArray()
            calculateSummary(cachedOrders)
            filterByTab(activeTab)
            showLoading(false)
        }
    }

    private fun filterByTab(tab: Int) {
        val filtered = JSONArray()
        for (i in 0 until cachedOrders.length()) {
            val item = cachedOrders.optJSONObject(i) ?: continue
            if (findSellerCart(item, mySellerId) == null) continue
            val pay = item.optInt("pay", 0)
            val status = item.optInt("status", 0)
            when (tab) {
                0 -> filtered.put(item)
                1 -> if (pay == 1 && (status == 1 || status == 2)) filtered.put(item)
                2 -> if (pay == 1 && status == 3) filtered.put(item)
                3 -> if ((pay == 0) || (pay == 1 && (status == 4 || status == 5))) filtered.put(item)
            }
        }
        adapter.updateDataFromJsonArray(filtered)
        binding.emptyState.visibility = if (filtered.length() == 0) View.VISIBLE else View.GONE
    }

    private fun calculateSummary(orders: JSONArray) {
        var processed = 0
        var settled = 0
        var total = 0
        for (i in 0 until orders.length()) {
            val item = orders.optJSONObject(i) ?: continue
            val sellerCart = findSellerCart(item, mySellerId) ?: continue
            val amount = calculateSellerAmount(sellerCart)
            val pay = item.optInt("pay", 0)
            val status = item.optInt("status", 0)
            if (pay == 1 && (status == 1 || status == 2)) processed += amount
            if (pay == 1 && status == 3) settled += amount
            if (pay == 1) total += amount
        }
        binding.txtDiproses.text = formatRupiah(processed.toString())
        binding.txtCair.text = formatRupiah(settled.toString())
        binding.txtOmzet.text = formatRupiah(total.toString())
    }

    private fun findSellerCart(order: JSONObject, sellerId: String): JSONObject? {
        val carts = order.optJSONObject("shopping_cart")?.optJSONArray("cart") ?: return null
        for (i in 0 until carts.length()) {
            val item = carts.optJSONObject(i) ?: continue
            if (item.optString("seller_id") == sellerId) return item
        }
        return null
    }

    private fun calculateSellerAmount(sellerCart: JSONObject?): Int {
        if (sellerCart == null) return 0
        val products = sellerCart.optJSONArray("products") ?: JSONArray()
        var subtotal = 0
        for (i in 0 until products.length()) {
            val product = products.optJSONObject(i) ?: continue
            subtotal += product.optInt("total", 0).takeIf { it > 0 }
                ?: product.optString("total").toIntOrNull()
                ?: 0
        }
        val shipping = sellerCart.optInt("shipping_cost", 0).takeIf { it > 0 }
            ?: sellerCart.optString("shipping_cost").toIntOrNull()
            ?: 0
        return subtotal + shipping
    }

    private fun buildProductDetail(sellerCart: JSONObject?): String {
        if (sellerCart == null) return "-"
        val products = sellerCart.optJSONArray("products") ?: JSONArray()
        var qty = 0
        for (i in 0 until products.length()) {
            val product = products.optJSONObject(i) ?: continue
            qty += product.optInt("qty", 0).takeIf { it > 0 }
                ?: product.optString("qty").toIntOrNull()
                ?: 0
        }
        return "Qty $qty • ${products.length()} item"
    }

    private fun formatDate(raw: String): String {
        if (raw.isBlank()) return "-"
        return raw.replace("T", " ").replace("Z", "")
    }

    private fun showLoading(isLoading: Boolean) {
        binding.loading.visibility = if (isLoading) View.VISIBLE else View.GONE
        if (isLoading) {
            binding.emptyState.visibility = View.GONE
        }
    }
}