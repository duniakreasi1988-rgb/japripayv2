package com.japri.pay.ui.activity

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.japri.pay.api.getOrderTracking
import com.japri.pay.R
import com.japri.pay.databinding.ActivityTrackingBinding
import com.japri.pay.libs.BaseActivity
import com.japri.pay.libs.loadImage
import com.japri.pay.libs.showToast
import java.net.URLEncoder
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class TrackingActivity : BaseActivity() {
    private lateinit var binding: ActivityTrackingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrackingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)

        val resi = intent.getStringExtra("resi").orEmpty().trim()
        val courier = intent.getStringExtra("kurir").orEmpty().trim()
        val code = intent.getStringExtra("code").orEmpty().trim().lowercase()
        val image = intent.getStringExtra("image").orEmpty().trim()
        val invoice = intent.getStringExtra("invoice").orEmpty().trim()
        val status = intent.getIntExtra("status", if (resi.isBlank()) 1 else 2)

        binding.back.setOnClickListener { finish() }
        binding.invoice.text = if (invoice.isNotBlank()) invoice else "-"
        binding.courierName.text = if (courier.isNotBlank()) courier else "Kurir belum tersedia"
        binding.resi.text = if (resi.isNotBlank()) resi else "-"
        binding.productImage.setImageResource(R.drawable.ic_placeholder)
        if (image.isNotBlank()) {
            loadImage(image, binding.productImage, isCircleTop = false, isCircle = true)
        }

        setCourierImage(code)
        applyStatus(status)
        binding.lastUpdate.text = "Update terakhir: -"
        binding.historyText.text = "Riwayat pengiriman belum tersedia."

        binding.btnCopy.setOnClickListener {
            if (resi.isBlank()) {
                showToast("Nomor resi belum tersedia", false)
                return@setOnClickListener
            }
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("resi", resi))
            showToast("Nomor resi disalin", true)
        }

        binding.btnTrack.setOnClickListener {
            if (resi.isBlank()) {
                showToast("Nomor resi belum tersedia", false)
                return@setOnClickListener
            }
            openTrackingBrowser(courier, resi)
        }

        if (invoice.isNotBlank()) {
            loadTrackingFromBackend(invoice)
        }
    }

    private fun setCourierImage(code: String) {
        val courierImage = when (code) {
            "jne" -> R.drawable.jne
            "tiki" -> R.drawable.tiki
            "ninja" -> R.drawable.ninja
            "pos", "posindonesia" -> R.drawable.pos
            "wahana" -> R.drawable.wahana
            else -> R.drawable.jnt
        }
        binding.courierImage.setImageResource(courierImage)
    }

    private fun applyStatus(status: Int) {
        val inactive = getColor(R.color.gray)
        val active = getColor(R.color.blue)
        val warning = getColor(R.color.orange)
        val danger = getColor(R.color.red)

        binding.stepPacked.setTextColor(inactive)
        binding.stepShipped.setTextColor(inactive)
        binding.stepDone.setTextColor(inactive)

        when (status) {
            1 -> {
                binding.statusBadge.text = "Dikemas"
                binding.statusBadge.setTextColor(warning)
                binding.stepPacked.setTextColor(active)
            }
            2 -> {
                binding.statusBadge.text = "Dikirim"
                binding.statusBadge.setTextColor(active)
                binding.stepPacked.setTextColor(active)
                binding.stepShipped.setTextColor(active)
            }
            3 -> {
                binding.statusBadge.text = "Selesai"
                binding.statusBadge.setTextColor(getColor(R.color.green))
                binding.stepPacked.setTextColor(active)
                binding.stepShipped.setTextColor(active)
                binding.stepDone.setTextColor(getColor(R.color.green))
            }
            4 -> {
                binding.statusBadge.text = "Pengembalian"
                binding.statusBadge.setTextColor(danger)
                binding.note.text = "Pengiriman masuk proses pengembalian."
            }
            5 -> {
                binding.statusBadge.text = "Dibatalkan"
                binding.statusBadge.setTextColor(danger)
                binding.note.text = "Pesanan dibatalkan."
            }
            else -> {
                binding.statusBadge.text = "Diproses"
                binding.statusBadge.setTextColor(warning)
                binding.stepPacked.setTextColor(active)
            }
        }
    }

    private fun loadTrackingFromBackend(invoice: String) {
        lifecycleScope.launch {
            binding.loadingTracking.visibility = android.view.View.VISIBLE
            runCatching { getOrderTracking(invoice) }
                .onSuccess { response ->
                    if (!response.optBoolean("success", false)) {
                        binding.historyText.text = "Riwayat pengiriman belum tersedia."
                        return@onSuccess
                    }
                    val data = response.optJSONObject("data") ?: JSONObject()
                    bindTrackingResult(data)
                }
                .onFailure {
                    binding.historyText.text = "Gagal memuat tracking. Coba lagi nanti."
                }
            binding.loadingTracking.visibility = android.view.View.GONE
        }
    }

    private fun bindTrackingResult(data: JSONObject) {
        val lastStatus = data.optString("last_status", "").trim()
        val lastDescription = data.optString("last_description", "").trim()
        val lastUpdate = data.optString("last_update", "").trim()
        if (lastStatus.isNotBlank()) {
            binding.statusBadge.text = lastStatus
            val color = when {
                lastStatus.contains("selesai", true) -> R.color.green
                lastStatus.contains("batal", true) || lastStatus.contains("kembali", true) -> R.color.red
                lastStatus.contains("kirim", true) -> R.color.blue
                else -> R.color.orange
            }
            binding.statusBadge.setTextColor(ContextCompat.getColor(this, color))
        }
        binding.lastUpdate.text = "Update terakhir: ${if (lastUpdate.isNotBlank()) lastUpdate else "-"}"

        val history = data.optJSONArray("history") ?: JSONArray()
        if (history.length() == 0) {
            binding.historyText.text = if (lastDescription.isNotBlank()) {
                lastDescription
            } else {
                "Riwayat pengiriman belum tersedia."
            }
            return
        }
        binding.historyText.text = buildHistoryText(history)
    }

    private fun buildHistoryText(history: JSONArray): String {
        val lines = mutableListOf<String>()
        for (i in 0 until history.length()) {
            val item = history.optJSONObject(i) ?: continue
            val status = item.optString("status", "-")
            val description = item.optString("description", "-")
            val updatedAt = item.optString("updated_at", "-")
            lines.add("• $status\n  $description\n  $updatedAt")
        }
        return if (lines.isEmpty()) "Riwayat pengiriman belum tersedia." else lines.joinToString("\n\n")
    }

    private fun openTrackingBrowser(courier: String, resi: String) {
        val query = URLEncoder.encode("cek resi $courier $resi", "UTF-8")
        val uri = Uri.parse("https://www.google.com/search?q=$query")
        startActivity(Intent(Intent.ACTION_VIEW, uri))
    }
}
