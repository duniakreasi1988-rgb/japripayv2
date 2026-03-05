package com.japri.pay.ui.functions

import android.content.Context
import android.content.Intent
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StrikethroughSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import androidx.activity.result.ActivityResultLauncher
import androidx.core.widget.NestedScrollView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.japri.pay.api.getConfig
import com.japri.pay.api.loadProduct
import com.japri.pay.databinding.ItemProductBinding
import com.japri.pay.databinding.ProdukJapriBinding
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.loadImage
import com.japri.pay.ui.activity.ProductActivity
import com.mikelau.shimmerrecyclerviewx.ShimmerRecyclerViewX
import kotlinx.coroutines.launch
import org.json.JSONArray


class ProductRegular(root: View,scrollView : NestedScrollView) {
    private val binding = ProdukJapriBinding.bind(root)

    var currentPage: Int = 1
    var isLastPage: Boolean = false
    var isLoading: Boolean = false
    var scrollViews = scrollView
    private var canLoadMore = true

    private lateinit var adapter : BaseAdapter<ItemProductBinding>
    fun init(
        launcher: ActivityResultLauncher<Intent>,
        context: Context,
        lifecycleOwner: LifecycleOwner
    ) {
        adapter = createAdapter(launcher, context)

        // SET SEKALI SAJA
        binding.listRegular.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = this@ProductRegular.adapter
            isNestedScrollingEnabled = false // WAJIB
        }

        lifecycleOwner.lifecycleScope.launch {
            loadData(
                binding.shimmerRegular,
                binding.listRegular,
                currentPage,
                append = false
            )
        }

        setupScrollPagination(lifecycleOwner)
    }
    private fun setupScrollPagination(lifecycleOwner: LifecycleOwner) {
        scrollViews.setOnScrollChangeListener { v, _, scrollY, _, oldScrollY ->
            if (scrollY <= oldScrollY) return@setOnScrollChangeListener

            val scrollView = v as NestedScrollView
            val child = scrollView.getChildAt(0) ?: return@setOnScrollChangeListener

            val diff = child.bottom - (scrollView.height + scrollY)

            if (diff <= 300 && canLoadMore && !isLoading && !isLastPage) {
                canLoadMore = false // 🔒 LOCK
                lifecycleOwner.lifecycleScope.launch {
                    loadNextJapri(binding.shimmerRegular, binding.listRegular)
                }
            }
        }
    }


    private fun createAdapter(
        launcher: ActivityResultLauncher<Intent>,
        context: Context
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
                context.loadImage(item.getString("photo1"),  binding.images, true)
                binding.stok.text = item.optString("a_kategory", "")
            },
            filterPredicate = null
        ).also { adp ->
            adp.onItemClick = { json, _ ->
                val intent = Intent(context, ProductActivity::class.java)
                intent.putExtra("id", json.getString("code_produk"))
                val apiOrder = json.optInt("api_result_order", -1)
                val isDigitalResult = apiOrder in 1..13
                intent.putExtra("is_digital_result", isDigitalResult)
                safeLaunch(launcher, intent,context)
            }
        }
    }
    private fun safeLaunch(launcher: ActivityResultLauncher<Intent>, intent: Intent,context: Context) {
        try { launcher.launch(intent) } catch (_: IllegalStateException) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); context.startActivity(intent)
        }
    }
    private fun prepareFirstPageUI(
        shimmer: ShimmerRecyclerViewX,
        list: RecyclerView,
        lnKosong: RelativeLayout?
    ) {
        shimmer.apply {
            showShimmerAdapter()
            visibility = View.VISIBLE
        }
        list.visibility = View.GONE
        lnKosong?.visibility = View.GONE
    }
    suspend fun loadNextJapri(
        shimmer: ShimmerRecyclerViewX,
        list: RecyclerView
    ) {
        if (isLoading || isLastPage) return
        currentPage++
        Log.d("cekPage",currentPage.toString())
        loadData(shimmer, list, currentPage, append = true)
    }

    private suspend fun loadData(
        shimmer: ShimmerRecyclerViewX,
        list: RecyclerView,
        pages: Int,
        append: Boolean
    ) {
        if (!append) prepareFirstPageUI(shimmer, list, null)

        isLoading = true
        Log.d("cekRequest",pages.toString())
        try {
            val conf = getConfig()
            val data = conf.getJSONObject("data")
            val linkProduct = data.optString("link_product", "")
            val params = mapOf("page" to pages.toString())
            val url = "$linkProduct?page=get_produk"

            val response = loadProduct(url, params)
            val items = response.getJSONArray("data")
            val startOrder = if (append) adapter.items.size + 1 else 1
            val orderedItems = attachApiOrder(items, startOrder)
            Log.d("cekReqProduk","append = ${append}")

            if (append) {
                adapter.addDataFromJsonArray(orderedItems)
            } else {
                adapter.updateDataFromJsonArray(orderedItems)
            }

            if (items.length() < 10) isLastPage = true

        } finally {
            isLoading = false
            canLoadMore = true

            if (!append) {
                shimmer.visibility = View.GONE
                list.visibility = View.VISIBLE
            }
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
