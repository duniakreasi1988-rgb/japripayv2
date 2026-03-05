package com.japri.pay.ui.activity

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StrikethroughSpan
import android.util.Log
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.japri.pay.R
import com.japri.pay.api.getConfig
import com.japri.pay.api.getSeller
import com.japri.pay.api.loadProduct
import com.japri.pay.databinding.ActivityProductBinding
import com.japri.pay.databinding.ItemImageBinding
import com.japri.pay.databinding.ItemLainnyaBinding
import com.japri.pay.databinding.ItemReviewBinding
import com.japri.pay.databinding.ItemVariantBinding
import com.japri.pay.libs.BaseActivity
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.getCodeMember
import com.japri.pay.libs.isLogin
import com.japri.pay.libs.loadImage
import com.japri.pay.shoppingCart.Cart
import com.japri.pay.shoppingCart.CartViewModel
import com.japri.pay.shoppingCart.createNewCart
import com.japri.pay.ui.fragment.shop.CheckOutFragment
import kotlinx.coroutines.launch

class ProductActivity : BaseActivity() {
    private lateinit var binding: ActivityProductBinding
    var isLight = false
    var isLike = false
    private lateinit var start: Array<ImageView?>
    private lateinit var imageAdapter : BaseAdapter<ItemImageBinding>
    private lateinit var variantAdapter : BaseAdapter<ItemVariantBinding>
    private lateinit var reviewAdapter : BaseAdapter<ItemReviewBinding>
    private lateinit var anotherAdapter : BaseAdapter<ItemLainnyaBinding>
    private var cart: Cart? = null
    private val cartVM: CartViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.main)
        lightMode(false)
        binding.back.setOnClickListener {
            val resultIntent = Intent()
            resultIntent.putExtra("cart_updated", true)
            setResult(RESULT_OK, resultIntent)
            finish()
        }
        anotherAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemLainnyaBinding::inflate,
            bind = { binding, item ->
                val discount = item.optInt("discount_percent", 0)
                val minPrice = item.optInt("min_price", 0)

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

                binding.ratting.text = item.optString("avg_rating", "0")
                binding.title.text = item.optString("name", "")
                val kabupaten = item.optString("kabupaten", "")
                    .replace("KABUPATEN ", "", true)
                    .replace("KOTA ", "", true)
                    .lowercase()
                    .split(" ")
                    .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                    .trim()
                binding.kabupaten.text = kabupaten

                loadImage(item.getString("thumbnail"),  binding.images, true)
                binding.stok.text = item.optString("category", "")
            },
            filterPredicate = null
        ).also { adp ->
            adp.onItemClick = { json, _ ->
                val intent = Intent(this, ProductActivity::class.java)
                intent.putExtra("id", json.getString("id"))
                launcher.launch(intent)
            }
        }
        binding.search.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                val intent = Intent(this, SearchingActivity::class.java)
                launcher.launch(intent)
            }
            binding.search.clearFocus()
        }
        binding.search.setOnClickListener {
            val intent = Intent(this, SearchingActivity::class.java)
            launcher.launch(intent)
            binding.search.clearFocus()
        }
        imageAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemImageBinding::inflate,
            bind = { binding, item ->
                loadImage(
                    item.getString("url"),
                    binding.images,
                    true)
            }
        )
        variantAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemVariantBinding::inflate,
            bind = { binding, item ->
                binding.text.text = item.getString("variant_name")
            }
        )
        reviewAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemReviewBinding::inflate,
            bind = { binding, item ->
                binding.name.text = item.getString("user")
                binding.text.text = item.getString("comment")
                loadImage(
                    item.getString("image"),
                    binding.image,
                    true)
                start = arrayOfNulls(item.getInt("rating"))
                binding.start.removeAllViews()
                for (i in 0 until item.getInt("rating")) {
                    start[i] = ImageView(this).apply {
                        setImageDrawable(
                            ContextCompat.getDrawable(
                                this@ProductActivity,
                                R.drawable.star
                            )
                        )
                        val params = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                        params.setMargins(8, 0, 8, 0)
                        layoutParams = params
                    }
                    binding.start.addView(start[i])
                }
            }
        )
        lifecycleScope.launch {
            val isDigitalFromResult = intent.getBooleanExtra("is_digital_result", false)
            val productId = intent.getStringExtra("id").toString()
            val data = getConfig().getJSONObject("data")
            val linkProduct = data.optString("link_product", "")
            val params = mapOf(
                "kode_produk" to productId
            )
            val url = "$linkProduct?page=detail_produk"
            val response = loadProduct(url, params)
            val product = response.getJSONArray("data")
            val row = product.getJSONObject(0)
            val productCategory = if (isDigitalFromResult) "productRegular" else "umum"

            binding.listAnother.apply {
                adapter = anotherAdapter
                layoutManager = LinearLayoutManager(
                    this@ProductActivity,
                    LinearLayoutManager.HORIZONTAL,
                    false
                )
            }

            val kabupaten = row.optString("kabupaten", "")
                ?.replace("KABUPATEN ", "", ignoreCase = true)?.replace("KOTA ", "", ignoreCase = true)
                ?.lowercase()?.split(" ")?.joinToString(" ") { part -> part.replaceFirstChar { ch -> ch.uppercase() } }
                ?.trim()
                ?: "Lokasi tidak tersedia"

            binding.storeLocation.text = kabupaten
            binding.lnChat.setOnClickListener {
            }
            binding.listReview.apply {
                adapter = reviewAdapter
                layoutManager = LinearLayoutManager(
                    this@ProductActivity,
                    LinearLayoutManager.VERTICAL,
                    false
                )
            }
            if(row.getInt("diskon") > 0){
                val normalPrices = row.getInt("amount") - ((row.getInt("amount") * row.getInt("diskon")) / 100)
                binding.harga.text = formatRupiah(normalPrices.toString())
            }else{
                binding.harga.text = formatRupiah(row.getInt("amount").toString())
            }
            binding.title.text = row.getString("name")
            binding.images.visibility = VISIBLE
            loadImage(
                row.getString("photo1"),
                binding.images,
                true)
            if(isLogin()){
                binding.share.setOnClickListener {
                    val url = "https://japrime.id/shopping/index.php?card=${row.getString("links")}/${getCodeMember()}"
                    val intent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, url)
                        type = "text/plain"
                    }
                    startActivity(Intent.createChooser(intent, "Bagikan lewat"))
                }
                lifecycleScope.launch {
                    cart = createNewCart(this@ProductActivity, getCodeMember())
                    cartVM.observeCart(this@ProductActivity, cart!!.invoice)
                }
            }else{
                binding.share.visibility = GONE
            }
            binding.desc.text = row.getString("desc")
            val seller = row.getString("members").toString()
            lifecycleScope.launch {
                val member = getSeller(seller)
                Log.d("cekSeler", seller)
                val user = member.getJSONObject("data")
                binding.storeName.text = user.getString("name")
                if(user.getString("foto") != "null"){
                    loadImage(
                        user.getString("foto"),
                        binding.iconStore,
                        true)
                }
                binding.visit.setOnClickListener {
                    val intent = Intent(this@ProductActivity,StoreActivity::class.java)
                    intent.putExtra("code",user.getString("reff"))
                    intent.putExtra("name",user.getString("name"))
                    intent.putExtra("image",user.getString("foto"))
                    launcher.launch(intent)
                }
            }
            binding.ratting.text = "0.0"
            if(row.getInt("diskon") > 0){
                binding.discount.text = row.getString("diskon")+"%"
                val spannable = SpannableString(row.getString("amount"))
                spannable.setSpan(StrikethroughSpan(), 0, spannable.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                binding.normalPrice.text = spannable
            }else{
                binding.discount.visibility = GONE
                binding.normalPrice.visibility = GONE
            }

            binding.variant.text = row.getString("warna")

            binding.lnCart.setOnClickListener {
                if(isLogin()){
                    val dialog = CheckOutFragment()
                    dialog.onItemClick = { ->
                        lifecycleScope.launch {
                            updateCount()
                        }
                    }
                    val bundle = Bundle().apply {
                        putString("product", row.toString())
                        putString("type", "cart")
                        putString("invoice", cart?.invoice)
                        putString("category", productCategory)
                    }

                    dialog.arguments = bundle
                    dialog.show(supportFragmentManager, "CheckOutDialog")
                }else{
                    val intent = Intent(this@ProductActivity, AuthActivity::class.java)
                    launcher.launch(intent)
                }
            }
            binding.beliSekarang.setOnClickListener {
                if(isLogin()){
                    val dialog = CheckOutFragment()
                    dialog.onItemClick = { ->
                        lifecycleScope.launch {
                            updateCount()
                        }
                    }
                    val bundle = Bundle().apply {
                        putString("product", row.toString())
                        putString("type", "pay")
                        putString("invoice", cart?.invoice)
                        putString("category", productCategory)
                    }

                    dialog.arguments = bundle
                    dialog.show(supportFragmentManager, "CheckOutDialog")
                }else{
                    val intent = Intent(this@ProductActivity, AuthActivity::class.java)
                    launcher.launch(intent)
                }

            }
        }
        binding.scrollView.setOnScrollChangeListener { _, _, scrollY, _, _ ->
            val alpha = when {
                scrollY <= 0 -> 0f
                scrollY in 1..300 -> scrollY / 300f
                else -> 1f
            }

            binding.lnBack.setBackgroundColor(
                Color.argb((alpha * 255).toInt(), 255, 255, 255)
            )
            if (scrollY > 300 && !isLight) {
                isLight = true
                lightMode(true)
                binding.back.setImageResource(R.drawable.back_blue)
                binding.back.background = null
                binding.cart.setImageResource(R.drawable.cart_blue)
                binding.space.visibility = GONE
                binding.lnSearch.visibility = VISIBLE
            } else if (scrollY <= 300 && isLight) {
                binding.space.visibility = VISIBLE
                binding.lnSearch.visibility = GONE
                isLight = false
                lightMode(false)
                binding.back.setImageResource(R.drawable.back)
                binding.cart.setImageResource(R.drawable.shopping_cart)
                binding.back.background = ContextCompat.getDrawable(this,R.drawable.bg_back)
            }
        }
        binding.cart.setOnClickListener {
            val intent = Intent(this, ShoppingChartActivity::class.java)
            launcher.launch(intent)
        }
        binding.like.setOnClickListener {
            if (!isLike) {
                binding.like.setImageResource(R.drawable.love)
                isLike = true
            } else {
                binding.like.setImageResource(R.drawable.icon_outline)
                isLike = false
            }
        }


    }
    fun updateCount() {
        lifecycleScope.launchWhenStarted {
            cartVM.cartCount.collect { count ->
                if (count > 0) {
                    binding.countCart.visibility = View.VISIBLE
                    binding.countCart.text = count.toString()
                } else {
                    binding.countCart.visibility = View.GONE
                }
            }
        }

    }
    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            updateCount()
        }
    }

    private val launcher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val updated = result.data?.getBooleanExtra("cart_updated", false) ?: false
                if (updated) {
                    lifecycleScope.launch {
                        updateCount()
                    }
                }
            }
        }
}
