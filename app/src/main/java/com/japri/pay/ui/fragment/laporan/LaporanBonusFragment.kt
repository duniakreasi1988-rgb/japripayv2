package com.japri.pay.ui.fragment.laporan

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.japri.pay.R
import com.japri.pay.api.laporanTransaction
import com.japri.pay.databinding.FragmentLaporanBonusBinding
import com.japri.pay.databinding.ItemLaporanBinding
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.formatIso
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.getCodeMember
import kotlinx.coroutines.launch

class LaporanBonusFragment : Fragment() {
    private lateinit var binding: FragmentLaporanBonusBinding
    private lateinit var baseAdapter: BaseAdapter<ItemLaporanBinding>
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLaporanBonusBinding.inflate(inflater, container, false)
        val context = requireContext()
        baseAdapter = BaseAdapter(
            items = mutableListOf(),
            inflate = ItemLaporanBinding::inflate,
            bind = {bind, item ->

                bind.produk.text = item.getString("product")
                bind.tanggal.text = formatIso(item.getString("created_at"))
                if(item.getInt("status") == 1){
                    bind.status.text = "Berhasil"
                    bind.status.setTextColor(context.getColor(R.color.green))
                }else if(item.getInt("status") == 2){
                    bind.status.text = "Gagal"
                    bind.status.setTextColor(context.getColor(R.color.red))
                }else{
                    bind.status.text = "Pending"
                    bind.status.setTextColor(context.getColor(R.color.gray))
                }
                val amount = item.optString("price", item.optString("sale", "0"))
                bind.price.text = formatRupiah(amount)
            }
        )
        binding.listLaporan.apply {
            adapter = baseAdapter
            layoutManager = LinearLayoutManager(context)
        }
        binding.shimmerRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            showShimmerAdapter()
            visibility = View.VISIBLE
        }
        lifecycleScope.launch {
            val response = laporanTransaction("6", requireContext().getCodeMember())
            if(response.getBoolean("success")){
                val data = response.getJSONArray("data")
                Log.d("listLaporan",data.toString())
                baseAdapter.updateDataFromJsonArray(data)
                binding.shimmerRecyclerView.visibility = View.GONE
                binding.listLaporan.visibility = View.VISIBLE
            }
        }
        return binding.root
    }

}
