package com.japri.pay.ui.fragment.invoice

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.japri.pay.R
import com.japri.pay.databinding.FragmentInvoiceOrderBinding
import com.japri.pay.libs.formatRupiah
import com.japri.pay.ui.activity.HomeActivity
import org.json.JSONArray
import org.json.JSONObject

class InvoiceOrderFragment : Fragment() {
    private var invoiceRaw: String? = null
    private lateinit var binding: FragmentInvoiceOrderBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        invoiceRaw = arguments?.getString("data")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentInvoiceOrderBinding.inflate(inflater, container, false)
        val myContext = context ?: return binding.root
        val data = JSONObject(invoiceRaw ?: "{}")

        val invoice = data.optString("invoice", "-")
        val status = data.optInt("status", 0)
        val createdAt = data.optString("created_at", "-")
        val subtotal = data.optString("sale", data.optString("subtotal", "0"))
        val shipping = data.optString("shipping", "0")
        val admin = data.optString("admin", "0")
        val total = data.optString("price", data.optString("total", "0"))
        val methodName = data.optString("method_name")
        val bank = data.optJSONObject("bank")

        binding.invoice.text = invoice
        binding.tanggal.text = createdAt
        binding.subtotal.text = formatRupiah(subtotal)
        binding.shipping.text = formatRupiah(shipping)
        binding.admin.text = formatRupiah(admin)
        binding.total.text = formatRupiah(total)
        binding.bank.text = when {
            methodName.isNotBlank() -> methodName
            bank != null -> bank.optString("bank_code", "Tidak diketahui")
            else -> "Tidak diketahui"
        }
        binding.itemSummary.text = buildItemSummary(data.optJSONObject("shopping_cart")?.optJSONArray("cart"))

        if (status == 1) {
            binding.status.text = "LUNAS"
            binding.status.setTextColor(ContextCompat.getColor(myContext, R.color.green))
        } else {
            binding.status.text = "MENUNGGU PEMBAYARAN"
            binding.status.setTextColor(ContextCompat.getColor(myContext, R.color.orange))
        }

        binding.back.setOnClickListener {
            requireActivity().finish()
        }
        binding.btnHome.setOnClickListener {
            startActivity(Intent(myContext, HomeActivity::class.java))
            requireActivity().finish()
        }

        return binding.root
    }

    private fun buildItemSummary(cartArray: JSONArray?): String {
        if (cartArray == null || cartArray.length() == 0) return "-"
        val lines = mutableListOf<String>()
        for (i in 0 until cartArray.length()) {
            val seller = cartArray.optJSONObject(i) ?: continue
            val sellerName = seller.optString("seller", "Toko")
            lines.add("${i + 1}. $sellerName")
            val products = seller.optJSONArray("products") ?: JSONArray()
            for (j in 0 until products.length()) {
                val product = products.optJSONObject(j) ?: continue
                val name = product.optString("product_name", "Produk")
                val qty = product.optInt("qty", 1)
                val total = formatRupiah(product.optString("total", "0"))
                lines.add("   - $name x$qty ($total)")
            }
        }
        return lines.joinToString("\n")
    }
}
