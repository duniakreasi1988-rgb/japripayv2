package com.japri.pay.ui.fragment.invoice

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.japri.pay.R
import com.japri.pay.databinding.FragmentInvoicePpobBinding
import com.japri.pay.libs.formatIso
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.getBitmapFromView
import com.japri.pay.libs.openPdfFile
import com.japri.pay.libs.saveBitmapAsPdf
import com.japri.pay.libs.saveBitmapToCache
import com.japri.pay.libs.shareImage
import com.japri.pay.libs.showToast
import com.japri.pay.ui.activity.HomeActivity
import org.json.JSONObject


class InvoicePpobFragment : Fragment() {
    private var invoice: String? = null
    private lateinit var myContext : Context
    private lateinit var binding: FragmentInvoicePpobBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            invoice = it.getString("data")
        }
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentInvoicePpobBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        binding.btnHome.setOnClickListener {
            startActivity(Intent(myContext, HomeActivity::class.java))
        }
        binding.btnHomeTwo.setOnClickListener {
            startActivity(Intent(myContext, HomeActivity::class.java))
        }
        val data = JSONObject(invoice.toString())
        Log.d("dataInvoice",data.toString())
        val parts = data.getString("invoice").split("-")
        val idTrx = parts.getOrNull(2) ?: parts.getOrNull(1) ?: ""
        when (data.getInt("status")) {
            0 -> {
                binding.status.setTextColor(ContextCompat.getColor(myContext, R.color.orange))
                binding.status.text = "Pending"
                binding.lnSerial.visibility = View.GONE
            }
            1 -> {
                binding.lnSerial.visibility = View.VISIBLE
                binding.status.setTextColor(ContextCompat.getColor(myContext, R.color.green))
                binding.status.text = "Berhasil"
                binding.serial.text = data.getString("sn")
                binding.lnButton.visibility = View.VISIBLE
                binding.btnHomeTwo.visibility = View.GONE
                binding.share.setOnClickListener {
                    binding.lnButton.visibility = View.INVISIBLE
                    binding.root.post {
                        val bitmap = getBitmapFromView(binding.root)
                        val uri = myContext.saveBitmapToCache(bitmap)
                        myContext.shareImage(uri)
                        binding.lnButton.visibility = View.VISIBLE
                    }

                }

                binding.download.setOnClickListener {
                    binding.lnButton.visibility = View.INVISIBLE
                    binding.root.post {
                        val bitmap = getBitmapFromView(binding.root)
                        val file = myContext.saveBitmapAsPdf(bitmap, idTrx)
                        myContext.openPdfFile(file)
                        binding.lnButton.visibility = View.VISIBLE
                    }
                }
            }
            2 -> {
                binding.status.setTextColor(ContextCompat.getColor(myContext, R.color.red))
                binding.status.text = "Gagal"
                binding.lnSerial.visibility = View.GONE
            }
        }
        val bank = data.getString("bank")
        if(bank == "null"){
            binding.bank.text = "Japri Pay"
        }else{
            val bankData = data.getJSONObject("bank")
            binding.bank.text =bankData.getString("bank_code")
        }
        binding.invoice.text = "#$idTrx"
        binding.customer.text = data.getString("customers")

        binding.produk.text = data.getString("product")
        binding.tanggal.text = data.getString("created_at")
        binding.harga.text = formatRupiah(data.getString("sale"))
        binding.admin.text = formatRupiah(data.getString("admin"))
        binding.total.text = formatRupiah(data.getString("price"))

        when (data.getString("category")) {
            "Pulsa", "Data" -> binding.icon.setImageResource(R.drawable.ic_pulsa)
            "PLN" -> binding.icon.setImageResource(R.drawable.ic_pln)
            "E-Money" -> binding.icon.setImageResource(R.drawable.emoney)
        }

        binding.serial.setOnClickListener {
            copyToClipboard(data.getString("total"))
        }
        return binding.root
    }
    private fun copyToClipboard(text: CharSequence) {
        val clipboard = myContext.getSystemService(Context.CLIPBOARD_SERVICE)
                as ClipboardManager
        val clip = ClipData.newPlainText("label", text)
        clipboard.setPrimaryClip(clip)
        myContext.showToast("Serial Nomor Berhasil Disalin", true)
    }
}