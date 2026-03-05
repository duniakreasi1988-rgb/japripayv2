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
import com.japri.pay.api.getConfig
import com.japri.pay.api.loadProduct
import com.japri.pay.databinding.FragmentAddProductBinding
import com.japri.pay.databinding.ItemStoreProductBinding
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.getCodeMember
import com.japri.pay.libs.loadImage
import com.japri.pay.libs.showToast
import com.japri.pay.ui.activity.AddProductActivity
import com.japri.pay.ui.activity.ProductActivity
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class AddProductFragment : Fragment() {
    private lateinit var binding: FragmentAddProductBinding
    private lateinit var myContext: Context
    private lateinit var adapter: BaseAdapter<ItemStoreProductBinding>
    private lateinit var mySellerId: String
    private var activeTab = 0
    private var allProducts = JSONArray()
    private var waCs = ""
    private var productLink = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentAddProductBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        mySellerId = myContext.getCodeMember()

        setupTabs()
        setupActions()
        setupList()
        loadProducts()

        return binding.root
    }

    private fun setupTabs() {
        binding.tabLayout.apply {
            removeAllTabs()
            addTab(newTab().setText("Semua"))
            addTab(newTab().setText("Aktif"))
            addTab(newTab().setText("Nonaktif"))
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

    private fun setupActions() {
        binding.btnAddProduct.setOnClickListener {
            openAddProductForm()
        }
    }

    private fun setupList() {
        adapter = BaseAdapter(
            items = mutableListOf(),
            inflate = ItemStoreProductBinding::inflate,
            bind = { bind, item ->
                bind.txtName.text = item.optString("name", "Produk")
                val sold = item.optString("jumlah_terjual", "0")
                val category = item.optString("a_kategory", "-")
                bind.txtMeta.text = "Terjual ${sold}x - $category"
                bind.txtOmzet.text = formatRupiah(item.optString("amount", "0"))

                val status = item.optString("status", "0")
                when (status) {
                    "1" -> {
                        bind.txtStatus.text = "Aktif"
                        bind.txtStatus.setTextColor(ContextCompat.getColor(myContext, R.color.orange))
                    }
                    else -> {
                        bind.txtStatus.text = "Nonaktif"
                        bind.txtStatus.setTextColor(ContextCompat.getColor(myContext, R.color.red))
                    }
                }

                val image = item.optString("photo1", "")
                if (image.isNotBlank()) {
                    myContext.loadImage(image, bind.imgProduct, isCircleTop = false, isCircle = true)
                } else {
                    bind.imgProduct.setImageResource(R.drawable.ic_placeholder)
                }

            }
        )

        binding.listProductStore.apply {
            adapter = this@AddProductFragment.adapter
            layoutManager = LinearLayoutManager(myContext)
        }

        adapter.onItemClick = { item, _ ->
            val codeProduk = item.optString("code_produk", "")
            if (codeProduk.isNotBlank()) {
                startActivity(Intent(myContext, ProductActivity::class.java).apply {
                    putExtra("id", codeProduk)
                })
            }
        }
    }

    private fun loadProducts() {
        lifecycleScope.launch {
            showLoading(true)
            val config = getConfig()
            val configData = config.optJSONObject("data") ?: JSONObject()
            waCs = configData.optString("wa_cs", "")
            productLink = configData.optString("link_product", "")

            if (productLink.isBlank()) {
                allProducts = JSONArray()
                adapter.updateDataFromJsonArray(JSONArray())
                binding.emptyState.visibility = View.VISIBLE
                myContext.showToast("Link produk belum tersedia", false)
                showLoading(false)
                return@launch
            }

            val activeResponse = loadProduct(
                url = "$productLink?page=get_produkbyreff",
                params = mapOf("mreff" to mySellerId, "status" to "1")
            )
            val inactiveResponse = loadProduct(
                url = "$productLink?page=get_produkbyreff",
                params = mapOf("mreff" to mySellerId, "status" to "2")
            )

            allProducts = JSONArray().apply {
                val active = activeResponse.optJSONArray("data") ?: JSONArray()
                val inactive = inactiveResponse.optJSONArray("data") ?: JSONArray()
                for (i in 0 until active.length()) {
                    active.optJSONObject(i)?.let { put(it) }
                }
                for (i in 0 until inactive.length()) {
                    inactive.optJSONObject(i)?.let { put(it) }
                }
            }
            updateSummary(allProducts)
            filterByTab(activeTab)
            showLoading(false)
        }
    }

    private fun filterByTab(tab: Int) {
        val filtered = JSONArray()
        for (i in 0 until allProducts.length()) {
            val item = allProducts.optJSONObject(i) ?: continue
            when (tab) {
                0 -> filtered.put(item)
                1 -> if (item.optString("status", "0") == "1") filtered.put(item)
                2 -> if (item.optString("status", "0") != "1") filtered.put(item)
            }
        }
        adapter.updateDataFromJsonArray(filtered)
        binding.emptyState.visibility = if (filtered.length() == 0) View.VISIBLE else View.GONE
    }

    private fun updateSummary(products: JSONArray) {
        var active = 0
        var inactive = 0
        for (i in 0 until products.length()) {
            val item = products.optJSONObject(i) ?: continue
            if (item.optString("status", "0") == "1") active++ else inactive++
        }
        binding.txtSku.text = products.length().toString()
        binding.txtQty.text = active.toString()
        binding.txtOmzet.text = inactive.toString()
    }

    private fun openAddProductForm() {
        if (productLink.isBlank()) {
            myContext.showToast("Link produk belum tersedia", false)
            return
        }

        val intent = Intent(myContext, AddProductActivity::class.java).apply {
            putExtra("seller_id", mySellerId)
            putExtra("product_link", productLink)
            putExtra("wa_cs", waCs)
        }
        startActivity(intent)
    }

    private fun showLoading(isLoading: Boolean) {
        binding.loading.visibility = if (isLoading) View.VISIBLE else View.GONE
        if (isLoading) binding.emptyState.visibility = View.GONE
    }
}
