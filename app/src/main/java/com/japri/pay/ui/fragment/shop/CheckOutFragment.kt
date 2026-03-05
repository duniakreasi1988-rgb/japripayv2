package com.japri.pay.ui.fragment.shop

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.japri.pay.R
import com.japri.pay.api.showMember
import com.japri.pay.databinding.FragmentCheckOutBinding
import com.japri.pay.databinding.ItemVariantBinding
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.loadImage
import com.japri.pay.shoppingCart.CartProduct
import com.japri.pay.shoppingCart.CartSeller
import com.japri.pay.shoppingCart.insertProduct
import com.japri.pay.shoppingCart.insertSeller
import com.japri.pay.ui.activity.CheckOutActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject


@Suppress("UNCHECKED_CAST")
class CheckOutFragment : BottomSheetDialogFragment() {
    companion object {
        private const val DEFAULT_MAKASSAR_POSTCODE = "90111"
    }
    private var product: String? = null
    private var type: String? = null
    private var category: String? = null
    private var invoice: String? = null
    private lateinit var binding: FragmentCheckOutBinding
    private var qty = 1

    var onItemClick: (() -> Unit)? = null
    private lateinit var myContext: Context
    private lateinit var cartSeller: CartSeller
    private lateinit var cartProduct: CartProduct
    private lateinit var variantAdapter: BaseAdapter<ItemVariantBinding>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        product = arguments?.getString("product")
        type = arguments?.getString("type")
        category = arguments?.getString("category")
        invoice = arguments?.getString("invoice")
    }
    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCheckOutBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        variantAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemVariantBinding::inflate,
            bind = { binding, item ->
                binding.text.text = item.getString("variant_name")
            }
        )

        variantAdapter.updateBackground = { bind, isSelected ->
            if(isSelected){
                bind.text.setTextColor(
                    ContextCompat.getColor(
                        myContext,
                        R.color.blue
                    )
                )
                bind.text.setBackgroundResource(R.drawable.bg_outline)
            }else{
                bind.text.setTextColor(
                    ContextCompat.getColor(
                        myContext,
                        R.color.gray
                    )
                )
                bind.text.setBackgroundResource(R.drawable.bg_card)
            }
        }
        val data = JSONObject(product.toString())
        lifecycleScope.launch {
            val store = showMember(data.getString("members"))
            val user = store.getJSONObject("data")
            val isDigitalProduct = category.equals("productRegular", ignoreCase = true)
            val sellerPostcode = user.optString("kodepos")
                .takeIf { it.isNotBlank() && it != "0" && it.lowercase() != "null" }
                ?: DEFAULT_MAKASSAR_POSTCODE
            cartSeller = CartSeller(
                invoice = invoice.toString(),
                name = user.getString("name"),
                address = user.getString("address"),
                postcode = sellerPostcode,
                courier = if (isDigitalProduct) "DIGITAL_PRODUCT" else "",
                shipping_cost = 0,
                seller_id = user.getString("reff")
            )

            binding.storeName.text = user.getString("name")
            if (type == "pay") {
                binding.submit.text = "Beli Sekarang"
            } else {
                binding.submit.text = "Masukan Keranjang"
            }
            val image = data.getString("photo1")
            binding.name.text = data.getString("name")
            myContext.loadImage(
                image,
                binding.images,
                isCircleTop = false,
                isCircle = true
            )
            if (data.getInt("discount") > 0) {
                val minPrices =
                    data.getInt("amount") - ((data.getInt("amount") * data.getInt(
                        "discount"
                    )) / 100)
                binding.price.text =
                    formatRupiah(minPrices.toString())
            } else {
                binding.price.text = formatRupiah(data.getString("amount"))
            }

            binding.qty.text = qty.toString()
            enableMinus()
            binding.minus.setOnClickListener {

                if (qty > 1) {
                    qty--
                    binding.qty.text = qty.toString()
                    enableMinus()
                }
            }
            binding.plus.setOnClickListener {
                qty++
                binding.qty.text = qty.toString()
                enableMinus()
            }

            binding.submit.setOnClickListener {
                cartProduct = CartProduct(
                    seller_id = data.getString("members"),
                    name = data.getString("name"),
                    images = data.getString("photo1"),
                    price = data.getInt("amount"),
                    qty = qty,
                    total = data.getInt("amount") * qty,
                    product_id = data.getInt("id")
                )
                lifecycleScope.launch(Dispatchers.IO) {
                    insertSeller(myContext, cartSeller, invoice.toString(), user.getString("reff"))
                    insertProduct(
                        myContext,
                        cartProduct,
                        invoice.toString(),
                        data.getString("members"),
                        data.getInt("id")
                    )
                    withContext(Dispatchers.Main) {
                        onItemClick?.invoke()
                        dismiss()
                        if (type == "pay") {
                            startActivity(Intent(requireContext(), CheckOutActivity::class.java))
                        }
                    }
                }
            }
        }
        return binding.root
    }
    fun enableMinus() {
        if (qty == 1) {
            binding.minus.isEnabled = false
            binding.minus.setTextColor(ContextCompat.getColor(myContext, R.color.gray))
        } else {
            binding.minus.isEnabled = true
            binding.minus.setTextColor(ContextCompat.getColor(myContext, R.color.red))
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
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
