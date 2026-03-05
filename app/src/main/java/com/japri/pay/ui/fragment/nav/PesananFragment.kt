package com.japri.pay.ui.fragment.nav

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
import com.japri.pay.api.getOrders
import com.japri.pay.databinding.FragmentPesananBinding
import com.japri.pay.databinding.ListTransactionBinding
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.imageProtect
import com.japri.pay.libs.isLogin
import com.japri.pay.libs.loadImage
import com.japri.pay.ui.activity.AuthActivity
import com.japri.pay.ui.activity.HomeActivity
import com.japri.pay.ui.activity.InvoiceActivity
import com.japri.pay.ui.activity.TrackingActivity
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class PesananFragment : Fragment() {
    private lateinit var binding: FragmentPesananBinding
    private lateinit var myContext: Context
    private lateinit var baseAdapter: BaseAdapter<ListTransactionBinding>
    private var cachedTransaction: JSONArray = JSONArray()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentPesananBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root

        binding.back.setOnClickListener { (requireActivity() as HomeActivity).navigateToHome() }

        setupAdapter()
        binding.listReport.apply {
            adapter = baseAdapter
            layoutManager = LinearLayoutManager(myContext)
        }

        if (myContext.isLogin()) {
            binding.lnLogin.visibility = View.GONE
            setupTabs()
            loadData()
        } else {
            binding.lnLogin.visibility = View.VISIBLE
            myContext.loadImage(imageProtect(), binding.imgProtected)
            binding.btnLogin.setOnClickListener {
                requireActivity().startActivity(Intent(myContext, AuthActivity::class.java))
            }
        }

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        if (::binding.isInitialized && ::myContext.isInitialized && myContext.isLogin()) {
            loadData()
        }
    }

    private fun setupAdapter() {
        baseAdapter = BaseAdapter(
            items = mutableListOf(),
            inflate = ListTransactionBinding::inflate,
            bind = { bind, json ->
                val cart = json.optJSONObject("shopping_cart")
                    ?.optJSONArray("cart")
                    ?.optJSONObject(0)
                val firstProduct = cart?.optJSONArray("products")?.optJSONObject(0)

                bind.seller.text = cart?.optString("seller", "Toko") ?: "Toko"
                val image = firstProduct?.optString("images", "") ?: ""
                if (image.isNotBlank()) {
                    myContext.loadImage(image, bind.images, isCircleTop = false, isCircle = true)
                } else {
                    bind.images.setImageResource(R.drawable.ic_placeholder)
                }
                bind.name.text = firstProduct?.optString("product_name", "Produk") ?: "Produk"
                bind.variant.text = firstProduct?.optString("variant_name", "-") ?: "-"
                bind.qty.text = "x${firstProduct?.optString("qty", "1") ?: "1"}"
                bind.price.text = formatRupiah(firstProduct?.optString("total", "0") ?: "0")

                val pay = json.optInt("pay", 0)
                val status = json.optInt("status", 0)
                bind.lnResi.visibility = View.GONE
                when {
                    pay == 0 && status == 0 -> {
                        bind.status.setTextColor(ContextCompat.getColor(myContext, R.color.red))
                        bind.status.text = "Belum Dibayar"
                    }
                    pay == 1 && status == 1 -> {
                        bind.status.setTextColor(ContextCompat.getColor(myContext, R.color.gray))
                        bind.status.text = "Dikemas"
                    }
                    pay == 1 && status == 2 -> {
                        bind.status.setTextColor(ContextCompat.getColor(myContext, R.color.gray))
                        bind.status.text = "Dikirim"
                        bind.lnResi.visibility = View.VISIBLE
                        bind.resi.text = json.optString("resi", "-")
                    }
                    pay == 1 && status == 3 -> {
                        bind.status.setTextColor(ContextCompat.getColor(myContext, R.color.blue))
                        bind.status.text = "Selesai"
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

        baseAdapter.onItemClick = { json, _ ->
            val pay = json.optInt("pay", 0)
            val status = json.optInt("status", 0)
            if (pay == 0 || (pay == 1 && status == 1)) {
                startActivity(Intent(myContext, InvoiceActivity::class.java).apply {
                    putExtra("type", if (pay == 0) "payment" else "done")
                    putExtra("category", "order")
                    putExtra("data", json.toString())
                })
            } else if (pay == 1 && (status == 2 || status == 3)) {
                val cart = json.optJSONObject("shopping_cart")
                    ?.optJSONArray("cart")
                    ?.optJSONObject(0)
                val firstProduct = cart?.optJSONArray("products")?.optJSONObject(0)
                startActivity(Intent(myContext, TrackingActivity::class.java).apply {
                    putExtra("resi", json.optString("resi"))
                    putExtra("kurir", json.optString("kurir"))
                    putExtra("code", json.optString("kurir_code"))
                    putExtra("image", firstProduct?.optString("images", "") ?: "")
                    putExtra("status", status)
                    putExtra("invoice", json.optString("invoice"))
                })
            }
        }
    }

    private fun setupTabs() {
        binding.tabLayout.apply {
            removeAllTabs()
            addTab(newTab().setText("Belum Bayar"))
            addTab(newTab().setText("Dikemas"))
            addTab(newTab().setText("Dikirim"))
            addTab(newTab().setText("Selesai"))
            addTab(newTab().setText("Pengembalian"))
            addTab(newTab().setText("Dibatalkan"))
            tabMode = TabLayout.MODE_SCROLLABLE
            addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab?) {
                    filterByTab(tab?.position ?: 0)
                }
                override fun onTabUnselected(tab: TabLayout.Tab?) {}
                override fun onTabReselected(tab: TabLayout.Tab?) {}
            })
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            val response = getOrders(myContext)
            if (!response.optBoolean("success", false)) {
                baseAdapter.updateDataFromJsonArray(JSONArray())
                return@launch
            }
            cachedTransaction = response.optJSONArray("data") ?: JSONArray()
            filterByTab(binding.tabLayout.selectedTabPosition)
        }
    }

    private fun filterByTab(position: Int) {
        val filtered = JSONArray()
        for (i in 0 until cachedTransaction.length()) {
            val item = cachedTransaction.getJSONObject(i)
            val pay = item.optInt("pay", 0)
            val status = item.optInt("status", 0)
            when (position) {
                0 -> if (pay == 0 && status == 0) filtered.put(item)
                1 -> if (pay == 1 && status == 1) filtered.put(item)
                2 -> if (pay == 1 && status == 2) filtered.put(item)
                3 -> if (pay == 1 && status == 3) filtered.put(item)
                4 -> if (pay == 1 && status == 4) filtered.put(item)
                5 -> if (pay == 1 && status == 5) filtered.put(item)
            }
        }
        baseAdapter.updateDataFromJsonArray(filtered)
    }
}
