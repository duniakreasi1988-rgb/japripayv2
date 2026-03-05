package com.japri.pay.ui.activity

import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.japri.pay.R
import com.japri.pay.api.laporanTransaction
import com.japri.pay.databinding.ActivityBonusBinding
import com.japri.pay.databinding.ItemBonusTodayBinding
import com.japri.pay.libs.BaseActivity
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.formatIso
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.getCodeMember
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BonusActivity : BaseActivity() {
    private lateinit var binding: ActivityBonusBinding
    private lateinit var bonusAdapter: BaseAdapter<ItemBonusTodayBinding>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBonusBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)

        binding.back.setOnClickListener { finish() }

        bonusAdapter = BaseAdapter(
            items = mutableListOf(),
            inflate = ItemBonusTodayBinding::inflate,
            bind = { itemBinding, item ->
                val amount = parseAmount(item)
                val status = item.optInt("status", 0)
                itemBinding.txtProduct.text = item.optString("product", "Bonus")
                itemBinding.txtAmount.text = formatRupiah(amount.toString())
                itemBinding.txtDate.text = formatIso(item.optString("created_at", ""))

                when (status) {
                    0 -> {
                        itemBinding.txtStatus.text = "Pending"
                        itemBinding.txtStatus.setTextColor(ContextCompat.getColor(this, R.color.orange))
                    }
                    1 -> {
                        itemBinding.txtStatus.text = "Available"
                        itemBinding.txtStatus.setTextColor(ContextCompat.getColor(this, R.color.green))
                    }
                    3 -> {
                        itemBinding.txtStatus.text = "Claimed"
                        itemBinding.txtStatus.setTextColor(ContextCompat.getColor(this, R.color.blue))
                    }
                    else -> {
                        itemBinding.txtStatus.text = "Lainnya"
                        itemBinding.txtStatus.setTextColor(ContextCompat.getColor(this, R.color.gray))
                    }
                }
            }
        )

        binding.listTodayBonus.apply {
            adapter = bonusAdapter
            layoutManager = LinearLayoutManager(this@BonusActivity)
        }

        loadBonusData()
    }

    private fun loadBonusData() {
        lifecycleScope.launch {
            val response = laporanTransaction("6", getCodeMember())
            if (!response.optBoolean("success", false)) {
                showSummary(0, 0, 0, 0)
                bonusAdapter.updateDataFromJsonArray(JSONArray())
                binding.txtTodayEmpty.visibility = android.view.View.VISIBLE
                return@launch
            }

            val allData = response.optJSONArray("data") ?: JSONArray()
            var total = 0
            var available = 0
            var claimed = 0
            var pending = 0
            val todayList = JSONArray()
            val today = currentDate()

            for (i in 0 until allData.length()) {
                val item = allData.optJSONObject(i) ?: continue
                val amount = parseAmount(item)
                val status = item.optInt("status", 0)
                total += amount
                when (status) {
                    0 -> pending += amount
                    1 -> available += amount
                    3 -> claimed += amount
                }
                val createdAt = item.optString("created_at", "")
                if (createdAt.startsWith(today)) {
                    todayList.put(item)
                }
            }

            showSummary(total, available, claimed, pending)
            bonusAdapter.updateDataFromJsonArray(todayList)
            binding.txtTodayEmpty.visibility =
                if (todayList.length() == 0) android.view.View.VISIBLE else android.view.View.GONE
        }
    }

    private fun showSummary(total: Int, available: Int, claimed: Int, pending: Int) {
        binding.txtTotalBonus.text = formatRupiah(total.toString())
        binding.txtAvailableBonus.text = formatRupiah(available.toString())
        binding.txtClaimedBonus.text = formatRupiah(claimed.toString())
        binding.txtPendingBonus.text = formatRupiah(pending.toString())
    }

    private fun parseAmount(item: JSONObject): Int {
        return item.optInt("price", item.optInt("sale", 0))
    }

    private fun currentDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
}
