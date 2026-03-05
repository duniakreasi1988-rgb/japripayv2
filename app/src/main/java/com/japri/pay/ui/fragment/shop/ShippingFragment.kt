package com.japri.pay.ui.fragment.shop

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.japri.pay.R
import com.japri.pay.api.cekShippingCost
import com.japri.pay.databinding.FragmentShippingBinding
import com.japri.pay.databinding.ItemKurirBinding
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.formatRupiah
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject


class ShippingFragment : BottomSheetDialogFragment() {
    private var invoice: String? = null
    private var sellerId: String? = null
    private var json: String? = null
    private lateinit var binding: FragmentShippingBinding
    var onItemClick: ((JSONObject) -> Unit)? = null
    private lateinit var shippingAdapter: BaseAdapter<ItemKurirBinding>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sellerId = arguments?.getString("seller_id")
        json = arguments?.getString("jason")
        invoice = arguments?.getString("invoice")
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentShippingBinding.inflate(inflater, container, false)
        shippingAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemKurirBinding::inflate,
            bind = { binding,json->
                binding.name.text = json.getString("courier_name")+" ("+json.getString("courier_service_name")+")"
                binding.price.text = formatRupiah(json.getString("price"))
                val description = json.getString("duration")
                binding.description.text = description
                loadImages(json,binding)
            }
        )
        lifecycleScope.launch {
            showLoading(true)
            runCatching {
                val response = cekShippingCost(JSONObject(json.toString()))
                Log.d("cekShipping", response.toString())
                response.optJSONArray("data") ?: JSONArray()
            }.onSuccess { data ->
                shippingAdapter.updateDataFromJsonArray(data)
                showLoading(false)
                if (data.length() == 0) {
                    binding.emptyState.visibility = View.VISIBLE
                    binding.emptyState.text = "Kurir tidak tersedia"
                } else {
                    binding.listShipping.visibility = View.VISIBLE
                    binding.emptyState.visibility = View.GONE
                }
            }.onFailure {
                showLoading(false)
                binding.listShipping.visibility = View.GONE
                binding.emptyState.visibility = View.VISIBLE
                binding.emptyState.text = "Gagal memuat kurir, coba lagi"
            }
        }
        binding.listShipping.apply {
            adapter = shippingAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
        shippingAdapter.onItemClick ={json, holder->
            json.put("invoice",invoice)
            json.put("seller_id",sellerId)
            onItemClick?.invoke(json)
            dismiss()
        }
        return binding.root
    }
    private fun showLoading(isLoading: Boolean) {
        binding.loadingState.visibility = if (isLoading) View.VISIBLE else View.GONE
    }
    fun loadImages(item: JSONObject, binding: ItemKurirBinding){
        if(item.getString("courier_code") == "jne"){
            binding.images.setImageResource(R.drawable.jne)
        }else if(item.getString("courier_code") == "tiki"){
            binding.images.setImageResource(R.drawable.tiki)
        }else if(item.getString("courier_code") == "ninja"){
            binding.images.setImageResource(R.drawable.ninja)
        }else if(item.getString("courier_code") == "pos"){
            binding.images.setImageResource(R.drawable.pos)
        }else if(item.getString("courier_code") == "wahana"){
            binding.images.setImageResource(R.drawable.wahana)
        }else{
            binding.images.setImageResource(R.drawable.jnt)
        }

    }
}
