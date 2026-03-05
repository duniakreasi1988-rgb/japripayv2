package com.japri.pay.libs

import android.annotation.SuppressLint
import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View.GONE
import android.view.View.VISIBLE
import android.widget.ArrayAdapter
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.japri.pay.R
import com.japri.pay.api.listPrabayar
import com.japri.pay.api.listWallet
import com.japri.pay.databinding.ActivityPrabayarBinding
import com.japri.pay.databinding.ItemPrabayarBinding
import kotlinx.coroutines.launch
import org.json.JSONArray

class ConfigPrabayar(lifecycleOwner: LifecycleOwner, binding: ActivityPrabayarBinding, context: Context) {
    private var oprator = ""
    private lateinit var prabayarAdapter : BaseAdapter<ItemPrabayarBinding>
    private var owner = lifecycleOwner
    private var bind = binding
    private var ctx = context
    @SuppressLint("SetTextI18n")
    fun confPulsa(){
        prabayarAdapter = BaseAdapter(
            items = mutableListOf(),
            inflate = ItemPrabayarBinding::inflate,
            bind = {binding,item->
                binding.name.text = item.getString("name")
                binding.price.text = formatRupiah(item.getString("sale"))
                binding.keterangan.visibility = GONE
            }
        )
        bind.listPrabayar.apply {
            layoutManager = GridLayoutManager(ctx, 2)
            adapter = prabayarAdapter
        }
        bind.title.text = "Pengisian Pulsa"
        bind.labelPhone.setRequiredLabel("Nomor HP")
        bind.phone.hint = "08123456789"
        bind.phone.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if(s.toString().length > 4){
                    bind.operator.visibility = VISIBLE
                    oprator = getOperator(s.toString(),bind.operator)
                    loadData("Pulsa")
                }else{
                    oprator = ""
                    bind.operator.visibility = GONE
                    loadData("Pulsa")
                }
            }
            override fun afterTextChanged(s: Editable?) {

            }
        })
        bind.lnOperator.visibility = GONE
    }
    @SuppressLint("SetTextI18n")
    fun confData(){
        prabayarAdapter = BaseAdapter(
            items = mutableListOf(),
            inflate = ItemPrabayarBinding::inflate,
            bind = {binding,item->
                binding.name.text = item.getString("name")
                binding.price.text = formatRupiah(item.getString("sale"))
                binding.keterangan.text = item.getString("desc")
            }
        )
        bind.listPrabayar.apply {
            layoutManager = LinearLayoutManager(
                ctx,
                LinearLayoutManager.VERTICAL,
                false
            )
            adapter = prabayarAdapter
        }
        bind.title.text = "Pengisian Paket Data"
        bind.labelPhone.setRequiredLabel("Nomor HP")
        bind.phone.hint = "08123456789"
        bind.phone.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if(s.toString().length > 4){
                    bind.operator.visibility = VISIBLE
                    oprator = getOperator(s.toString(),bind.operator)
                    loadData("Data")
                }else{
                    oprator = ""
                    bind.operator.visibility = GONE
                    loadData("Data")
                }
            }
            override fun afterTextChanged(s: Editable?) {

            }
        })
        bind.lnOperator.visibility = GONE
    }
    @SuppressLint("SetTextI18n")
    fun confToken(){
        prabayarAdapter = BaseAdapter(
            items = mutableListOf(),
            inflate = ItemPrabayarBinding::inflate,
            bind = {binding,item->
                binding.name.text = item.getString("name")
                binding.price.text = formatRupiah(item.getString("sale"))
                binding.keterangan.visibility = GONE
            }
        )
        bind.listPrabayar.apply {
            layoutManager = GridLayoutManager(ctx, 2)
            adapter = prabayarAdapter
        }
        bind.title.text = "Pengisian Token PLN"
        bind.labelPhone.setRequiredLabel("Nomor Pelanggan")
        bind.phone.hint = "123456789"
        oprator = "PLN"
        bind.lnOperator.visibility = GONE
        bind.phone.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if(s.toString().isNotEmpty()){
                    oprator = "PLN"
                    bind.operator.visibility = GONE
                    loadData("PLN")
                }
            }
            override fun afterTextChanged(s: Editable?) {

            }
        })
    }
    @SuppressLint("SetTextI18n")
    fun confEmoney(){
        prabayarAdapter = BaseAdapter(
            items = mutableListOf(),
            inflate = ItemPrabayarBinding::inflate,
            bind = {binding,item->
                binding.name.text = item.getString("name")
                binding.price.text = formatRupiah(item.getString("sale"))
                binding.keterangan.visibility = GONE
            }
        )
        bind.listPrabayar.apply {
            layoutManager = GridLayoutManager(ctx, 2)
            adapter = prabayarAdapter
        }
        bind.title.text = "TopUp E-Money"
        bind.labelPhone.setRequiredLabel("Nomor Pelanggan")
        bind.phone.hint = "08123456789"
        bind.lnOperator.visibility = VISIBLE
        bind.labelOperator.setRequiredLabel("Pilih Provider")
        owner.lifecycleScope.launch {
            val emoney = listWallet().getJSONArray("data")
            val brandSet = linkedSetOf<String>()
            for (i in 0 until emoney.length()) {
                val brand = emoney.getJSONObject(i).optString("brand").trim()
                if (brand.isNotEmpty()) brandSet.add(brand)
            }
            val brandList = brandSet.toList()
            val adapterEmoney = ArrayAdapter(
                ctx,
                R.layout.simple_spinner_item,
                brandList
            )

            bind.dropdownOperator.setAdapter(adapterEmoney)

            bind.dropdownOperator.threshold = 1
            bind.dropdownOperator.setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus && adapterEmoney.count > 0) {
                    bind.dropdownOperator.post { bind.dropdownOperator.showDropDown() }
                }
            }
            bind.dropdownOperator.setOnClickListener {
                if (adapterEmoney.count > 0) bind.dropdownOperator.showDropDown()
            }

            bind.dropdownOperator.setOnItemClickListener { _, _, position, _ ->
                oprator = adapterEmoney.getItem(position).orEmpty()
                loadData("E-Money")
            }

        }

    }
    fun loadData(type:String){
        if(oprator.isNotEmpty()){
            owner.lifecycleScope.launch {
                val data = listPrabayar(type,oprator)
                Log.d("loadDataPrabayar",data.toString())
                prabayarAdapter.updateDataFromJsonArray(data.getJSONArray("data"))
            }
        }else{
            prabayarAdapter.updateDataFromJsonArray(JSONArray())
        }
        bind.lnLastes.visibility = GONE
    }
    fun setOprator(oprator:String){
        this.oprator = oprator
    }
    fun getOPerator():String{
        return oprator
    }
    fun getAdapter():BaseAdapter<ItemPrabayarBinding> {
        return prabayarAdapter
    }

}