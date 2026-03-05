package com.japri.pay.ui.functions

import android.content.Context
import android.content.Intent
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StrikethroughSpan
import android.util.Log
import android.view.View
import android.widget.RelativeLayout
import androidx.activity.result.ActivityResultLauncher
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.japri.pay.api.getConfig
import com.japri.pay.api.loadProduct
import com.japri.pay.databinding.ItemProductBinding
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.loadImage
import com.japri.pay.ui.activity.ProductActivity
import com.mikelau.shimmerrecyclerviewx.ShimmerRecyclerViewX
import kotlinx.coroutines.launch
import org.json.JSONArray

object SearchProduct {
    var currentPage: Int = 1
    var isLastPage: Boolean = false
    var isLoading: Boolean = false
    private lateinit var adapter : BaseAdapter<ItemProductBinding>

    fun Context.searchProduct(
        shimmer: ShimmerRecyclerViewX,
        list: RecyclerView,
        lifecycleOwner: LifecycleOwner,
        launcher: ActivityResultLauncher<Intent>,
        query: String,
        lnKosong: RelativeLayout
    ) {
        adapter = createAdapter(launcher)
        lifecycleOwner.lifecycleScope.launch {
            loadProducts(shimmer, list, currentPage,query,lnKosong, append = false)
        }
    }
    suspend fun Context.loadNextPageSearch(
        shimmer: ShimmerRecyclerViewX,
        list: RecyclerView,
        lnKosong: RelativeLayout,
        query: String,
    ) {

        if (isLoading || isLastPage) return
        currentPage++
        loadProducts(shimmer, list, currentPage,query,lnKosong, append = false)
    }

    private fun Context.createAdapter(
        launcher: ActivityResultLauncher<Intent>
    ): BaseAdapter<ItemProductBinding> {
        return BaseAdapter(
            items = listOf(),
            inflate = ItemProductBinding::inflate,
            bind = { binding, item ->
                val discount = item.optInt("diskon", 0)
                val minPrice = item.optInt("amount", 0)

                if (discount <= 0) {
                    binding.discount.visibility = View.GONE
                    binding.normalPrice.visibility = View.GONE
                    binding.price.text = formatRupiah(minPrice.toString())
                } else {
                    binding.discount.visibility = View.VISIBLE
                    binding.normalPrice.visibility = View.VISIBLE
                    val finalPrice = minPrice - ((minPrice * discount) / 100)
                    binding.discount.text = "$discount%"
                    val strike = SpannableString(formatRupiah(minPrice.toString())).apply {
                        setSpan(StrikethroughSpan(), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    }
                    binding.normalPrice.text = strike
                    binding.price.text = formatRupiah(finalPrice.toString())
                }
                val ratting = "0.0"
                binding.ratting.text = ratting
                binding.title.text = item.optString("name", "")
                val kab =  item.optString("kabupaten", "")
                if(kab != "null"){
                    val kabupaten = item.optString("kabupaten", "")
                        .replace("KABUPATEN ", "", true)
                        .replace("KOTA ", "", true)
                        .lowercase()
                        .split(" ")
                        .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                        .trim()
                    binding.kabupaten.text = kabupaten
                }else{
                    binding.kabupaten.visibility = View.GONE
                }
                loadImage(item.getString("photo1"),  binding.images, true)
                binding.stok.text = item.optString("a_kategory", "")
            },
            filterPredicate = null
        ).also { adp ->
            adp.onItemClick = { json, _ ->
                val intent = Intent(this, ProductActivity::class.java)
                intent.putExtra("id", json.getString("id"))
                val apiOrder = json.optInt("api_result_order", -1)
                val isDigitalResult = apiOrder in 1..13
                intent.putExtra("is_digital_result", isDigitalResult)
                if (isDigitalResult) intent.putExtra("category", "productRegular")
                safeLaunch(launcher, intent)
            }
        }
    }
    private fun prepareFirstPageUI(shimmer: ShimmerRecyclerViewX, list: RecyclerView, lnKosong: RelativeLayout?) {
        shimmer.apply {
            layoutManager = GridLayoutManager(context, 2)
            showShimmerAdapter()
            visibility = View.VISIBLE
        }
        list.visibility = View.GONE
        lnKosong?.visibility = View.GONE
    }

    private fun bindList(list: RecyclerView, adapter: RecyclerView.Adapter<*>) {
        if (list.layoutManager == null) list.layoutManager = GridLayoutManager(list.context, 2)
        if (list.adapter == null) list.adapter = adapter
    }
    private suspend fun loadProducts(
        shimmer: ShimmerRecyclerViewX, list: RecyclerView,
        page: Int, query: String, lnKosong: RelativeLayout?, append: Boolean
    ) {
        if (query.isBlank()) {
            if (page == 1) {
                adapter.updateDataFromJsonArray(JSONArray())
                lnKosong?.visibility = View.VISIBLE
                list.visibility = View.GONE
                shimmer.visibility = View.GONE
            }
            isLastPage = true
            return
        }
        if (!append) prepareFirstPageUI(shimmer, list, lnKosong)
        isLoading = true
        try {
            val conf = getConfig()
            val data = conf.getJSONObject("data")
            val linkProduct = data.optString("link_product", "")
            val params = mapOf("page" to page.toString(),"qr" to query)
            val url = "$linkProduct?page=get_produk"

            val response = loadProduct(url, params)
            val items = response.getJSONArray("data")
            val startOrder = if (append) adapter.items.size + 1 else 1
            val orderedItems = attachApiOrder(items, startOrder)
            Log.d("cekReqProduk",items.toString())
            bindList(list, adapter)
            if (append) {
                adapter.addDataFromJsonArray(orderedItems)
            } else {
                adapter.updateDataFromJsonArray(orderedItems)
            }
            list.visibility = View.VISIBLE
            lnKosong?.visibility = if (items.length() == 0) View.VISIBLE else View.GONE
            if (items.length() < 10) isLastPage = true
        } finally {
            isLoading = false
            shimmer.visibility = View.GONE
        }
    }
    private fun Context.safeLaunch(launcher: ActivityResultLauncher<Intent>, intent: Intent) {
        try { launcher.launch(intent) } catch (_: IllegalStateException) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(intent)
        }
    }

    private fun attachApiOrder(items: JSONArray, startOrder: Int): JSONArray {
        val result = JSONArray()
        for (i in 0 until items.length()) {
            val item = items.optJSONObject(i) ?: continue
            item.put("api_result_order", startOrder + i)
            result.put(item)
        }
        return result
    }
}
