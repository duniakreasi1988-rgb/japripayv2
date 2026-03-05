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
import com.japri.pay.api.updateOrderStatus
import com.japri.pay.databinding.DialogInputResiBinding
import com.japri.pay.databinding.FragmentOrderStoreBinding
import com.japri.pay.databinding.ListTransactionBinding
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.BottomDialogUtil
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.getCodeMember
import com.japri.pay.libs.loadImage
import com.japri.pay.libs.showToast
import com.japri.pay.ui.activity.InvoiceActivity
import com.japri.pay.ui.activity.TrackingActivity
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class OrderStoreFragment : Fragment() {
    private lateinit var binding: FragmentOrderStoreBinding
    private lateinit var myContext: Context
    private lateinit var adapter: BaseAdapter<ListTransactionBinding>
    private lateinit var resiDialog: BottomDialogUtil<DialogInputResiBinding>
    private var cachedOrders = JSONArray()
    private lateinit var mySellerId: String
    private var activeTabIndex = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentOrderStoreBinding.inflate(inflater, container, false)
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
            addTab(newTab().setText("Order Masuk"))
            addTab(newTab().setText("Masukan Resi"))
            addTab(newTab().setText("Pantau Pengiriman"))
            tabMode = TabLayout.MODE_SCROLLABLE
            addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab?) {
                    activeTabIndex = tab?.position ?: 0
                    filterByTab(activeTabIndex)
                }
                override fun onTabUnselected(tab: TabLayout.Tab?) {}
                override fun onTabReselected(tab: TabLayout.Tab?) {}
            })
        }
    }

    private fun setupList() {
        adapter = BaseAdapter(
            items = mutableListOf(),
            inflate = ListTransactionBinding::inflate,
            bind = { bind, order ->
                val sellerCart = findSellerCart(order, mySellerId)
                val product = sellerCart?.optJSONArray("products")?.optJSONObject(0)
                bind.seller.text = "Invoice: ${order.optString("invoice", "-")}"
                val image = product?.optString("images", "") ?: ""
                if (image.isNotBlank()) {
                    myContext.loadImage(image, bind.images, isCircleTop = false, isCircle = true)
                } else {
                    bind.images.setImageResource(R.drawable.ic_placeholder)
                }
                bind.name.text = product?.optString("product_name", "Produk") ?: "Produk"
                bind.variant.text = sellerCart?.optString("courier", "-") ?: "-"
                bind.qty.text = "x${product?.optString("qty", "1") ?: "1"}"
                bind.price.text = formatRupiah(product?.optString("total", "0") ?: "0")

                val pay = order.optInt("pay", 0)
                val status = order.optInt("status", 0)
                bind.lnResi.visibility = View.GONE
                when {
                    pay == 1 && status == 1 -> {
                        bind.status.setTextColor(ContextCompat.getColor(myContext, R.color.orange))
                        bind.status.text = "Order Masuk"
                    }
                    pay == 1 && status == 2 -> {
                        bind.status.setTextColor(ContextCompat.getColor(myContext, R.color.blue))
                        bind.status.text = "Dikirim"
                        bind.lnResi.visibility = View.VISIBLE
                        bind.resi.text = order.optString("resi", "-")
                    }
                    pay == 1 && status == 3 -> {
                        bind.status.setTextColor(ContextCompat.getColor(myContext, R.color.blue))
                        bind.status.text = "Selesai"
                        bind.lnResi.visibility = View.VISIBLE
                        bind.resi.text = order.optString("resi", "-")
                    }
                    pay == 1 && status == 4 -> {
                        bind.status.setTextColor(ContextCompat.getColor(myContext, R.color.red))
                        bind.status.text = "Pengembalian"
                    }
                    pay == 1 && status == 5 -> {
                        bind.status.setTextColor(ContextCompat.getColor(myContext, R.color.red))
                        bind.status.text = "Dibatalkan"
                    }
                }
            }
        )

        binding.listOrderStore.apply {
            adapter = this@OrderStoreFragment.adapter
            layoutManager = LinearLayoutManager(myContext)
        }

        adapter.onItemClick = { order, _ ->
            val pay = order.optInt("pay", 0)
            val status = order.optInt("status", 0)
            when {
                pay == 1 && status == 1 && activeTabIndex == 0 -> openInvoice(order)
                pay == 1 && status == 1 && activeTabIndex == 1 -> openResiBottomModal(order)
                pay == 1 && (status == 2 || status == 3) -> openTracking(order)
                else -> openInvoice(order)
            }
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            val response = getStoreOrders(myContext)
            if (!response.optBoolean("success", false)) {
                adapter.updateDataFromJsonArray(JSONArray())
                binding.emptyState.visibility = View.VISIBLE
                return@launch
            }
            cachedOrders = response.optJSONArray("data") ?: JSONArray()
            filterByTab(activeTabIndex)
        }
    }

    private fun filterByTab(position: Int) {
        val filtered = JSONArray()
        for (i in 0 until cachedOrders.length()) {
            val item = cachedOrders.optJSONObject(i) ?: continue
            val pay = item.optInt("pay", 0)
            val status = item.optInt("status", 0)
            when (position) {
                0 -> if (pay == 1 && status == 1) filtered.put(item) // order masuk
                1 -> if (pay == 1 && status == 1) filtered.put(item) // input resi
                2 -> if (pay == 1 && (status == 2 || status == 3)) filtered.put(item) // pantau
            }
        }
        adapter.updateDataFromJsonArray(filtered)
        binding.emptyState.visibility = if (filtered.length() == 0) View.VISIBLE else View.GONE
    }

    private fun openResiBottomModal(order: JSONObject) {
        val sellerCart = findSellerCart(order, mySellerId)
        val courier = sellerCart?.optString("courier", "-") ?: "-"
        resiDialog = BottomDialogUtil(
            context = myContext,
            bindingInflater = DialogInputResiBinding::inflate,
            setupBinding = {
                invoice.text = "Invoice: ${order.optString("invoice", "-")}"
                this.courier.text = "Kurir: $courier"
            },
            bindingAction = { dialog ->
                btnCancel.setOnClickListener { dialog.dismiss() }
                btnSubmit.setOnClickListener {
                    val resi = inputResi.text.toString().trim()
                    if (resi.isBlank()) {
                        myContext.showToast("Nomor resi wajib diisi", false)
                        return@setOnClickListener
                    }
                    lifecycleScope.launch {
                        val response = updateOrderStatus(
                            invoice = order.optString("invoice"),
                            status = 2,
                            resi = resi,
                            kurir = courier,
                            kurirCode = courier.lowercase().replace(" ", "")
                        )
                        myContext.showToast(
                            response.optString("message", "Status diperbarui"),
                            response.optBoolean("success", false)
                        )
                        dialog.dismiss()
                        loadData()
                    }
                }
            }
        )
        resiDialog.show()
    }

    private fun openInvoice(order: JSONObject) {
        startActivity(Intent(myContext, InvoiceActivity::class.java).apply {
            putExtra("type", if (order.optInt("pay", 0) == 1) "done" else "payment")
            putExtra("category", "order")
            putExtra("data", order.toString())
        })
    }

    private fun openTracking(order: JSONObject) {
        val sellerCart = findSellerCart(order, mySellerId)
        val image = sellerCart?.optJSONArray("products")?.optJSONObject(0)?.optString("images", "") ?: ""
        startActivity(Intent(myContext, TrackingActivity::class.java).apply {
            putExtra("resi", order.optString("resi"))
            putExtra("kurir", order.optString("kurir"))
            putExtra("code", order.optString("kurir_code"))
            putExtra("image", image)
            putExtra("status", order.optInt("status", 2))
            putExtra("invoice", order.optString("invoice"))
        })
    }

    private fun findSellerCart(order: JSONObject, sellerId: String): JSONObject? {
        val carts = order.optJSONObject("shopping_cart")?.optJSONArray("cart") ?: return null
        for (i in 0 until carts.length()) {
            val item = carts.optJSONObject(i) ?: continue
            if (item.optString("seller_id") == sellerId) return item
        }
        return carts.optJSONObject(0)
    }
}
