package com.japri.pay.ui.fragment.laporan

import android.content.Intent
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
import com.japri.pay.databinding.FragmentLaporanPrabayarBinding
import com.japri.pay.databinding.ItemLaporanBinding
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.formatIso
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.getCodeMember
import com.japri.pay.ui.activity.InvoiceActivity
import kotlinx.coroutines.launch


class LaporanPrabayarFragment : Fragment() {
    private lateinit var binding: FragmentLaporanPrabayarBinding
    private lateinit var baseAdapter: BaseAdapter<ItemLaporanBinding>
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLaporanPrabayarBinding.inflate(inflater, container, false)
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
                bind.price.text =   formatRupiah(item.getString("price"))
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
            val response = laporanTransaction("1", requireContext().getCodeMember())
            Log.d("listLaporan",response.toString())
            val data = response.getJSONArray("data")

            baseAdapter.updateDataFromJsonArray(data)
            binding.shimmerRecyclerView.visibility = View.GONE
            binding.listLaporan.visibility = View.VISIBLE
        }
        baseAdapter.onItemClick = {json,bind->
            val intent = Intent(
                requireContext(),
                InvoiceActivity::class.java
            )
            intent.putExtra("invoice",json.toString())
            intent.putExtra("category","ppob")
            intent.putExtra("type","done")
            startActivity(intent)
        }
        return binding.root
    }

}
