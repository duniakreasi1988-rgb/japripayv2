package com.japri.pay.ui.fragment.invoice

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.japri.pay.R
import com.japri.pay.api.getConfig
import com.japri.pay.databinding.FragmentInvoicePaymentBinding
import com.japri.pay.libs.formatIso
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.showToast
import com.japri.pay.ui.activity.HomeActivity
import kotlinx.coroutines.launch
import org.json.JSONObject


class InvoicePaymentFragment : Fragment() {
    private var invoice: String? = null
    private lateinit var myContext : Context
    private lateinit var binding: FragmentInvoicePaymentBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        invoice = arguments?.getString("data")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentInvoicePaymentBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        binding.back.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        val regex = invoice.toString().split("-")
        Log.d("dataIntent",invoice.toString())
        val data = JSONObject(invoice.toString())
        val invoiceCode = data.optString("invoice", "-")
        val status = data.getInt("status")
        if(regex[0] == "pra"){
            binding.title.text = "Bayar Transaksi"
        }else if(regex[0] == "order"){
            binding.title.text = "Bayar Pesanan"
        }else{
            binding.title.text = "Bayar TopUp"
        }
        if (status == 0) {
            binding.status.setTextColor(ContextCompat.getColor(myContext, R.color.orange))
            binding.status.text = "PENDING"
        } else {
            binding.status.setTextColor(ContextCompat.getColor(myContext, R.color.green))
            binding.status.text = "BERHASIL"
        }
        binding.produk.text = data.getString("product")
        binding.tanggal.text =data.getString("created_at")
        binding.amount.text = formatRupiah(data.getString("sale"))
        binding.admin.text = formatRupiah(data.getString("admin"))
        binding.uniq.text = formatRupiah(data.getString("uniq"))
        val totalValue = data.optString("total", data.optString("price", "0"))
        binding.total.text = formatRupiah(totalValue)
        binding.btnHome.setOnClickListener {
            startActivity(Intent(myContext, HomeActivity::class.java))
        }
        val qrisCode = data.optString("qrcode", "")
        if (qrisCode.isNotEmpty() && qrisCode != "null") {
            binding.payment.text = "Scan QRIS Dibawah Ini"
            binding.lnBank.visibility = View.GONE
            binding.qrcode.visibility = View.VISIBLE
            Glide.with(myContext).load(resolveQrImageSource(qrisCode)).into(binding.qrcode)
        } else {
            val bank = data.getJSONObject("bank")
            binding.payment.text = "Transfer ${bank.getString("bank_code")}"
            binding.lnBank.visibility = View.VISIBLE
            binding.qrcode.visibility = View.GONE
            binding.bank.text = bank.getString("bank_code")
            binding.noRek.text = bank.getString("number")
            binding.atasNama.text = bank.getString("bank_name")

            binding.noRek.setOnClickListener {
                copyToClipboard(bank.getString("number"), "Nomor Rekening Berhasil Disalin")
            }
        }

        binding.total.setOnClickListener {
            copyToClipboard(totalValue, "Total Pembayaran Berhasil Disalin")
        }

        binding.callCs.setOnClickListener {
            lifecycleScope.launch {
                val configs = getConfig().getJSONObject("data")
                val nomorWa = configs.getString("wa_cs")
                val pesan = "Halo admin, saya mau konfirmasi topup saldo.\nInvoice: *$invoiceCode*\nTotal: *${formatRupiah(totalValue)}*"
                val url = "https://wa.me/$nomorWa?text=${Uri.encode(pesan)}"

                try {
                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.data = url.toUri()
                    startActivity(intent)
                } catch (_: Exception) {
                    myContext.showToast("WhatsApp tidak ditemukan", false)
                }
            }
        }
        return binding.root
    }

    private fun resolveQrImageSource(rawQr: String): String {
        val value = rawQr.trim()
        return if (
            value.startsWith("http://", ignoreCase = true) ||
            value.startsWith("https://", ignoreCase = true) ||
            value.startsWith("data:image", ignoreCase = true)
        ) {
            value
        } else {
            val encoded = Uri.encode(value)
            "https://api.qrserver.com/v1/create-qr-code/?size=420x420&data=$encoded"
        }
    }

    private fun copyToClipboard(text: CharSequence, message: String) {
        val clipboard = myContext.getSystemService(Context.CLIPBOARD_SERVICE)
                as android.content.ClipboardManager
        val clip = android.content.ClipData.newPlainText("label", text)
        clipboard.setPrimaryClip(clip)
        myContext.showToast(message, true)
    }
}
