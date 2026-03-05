package com.japri.pay.ui.fragment.topbar

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.japri.pay.R
import com.japri.pay.api.getBank
import com.japri.pay.api.getConfig
import com.japri.pay.api.getMember
import com.japri.pay.api.topUp
import com.japri.pay.databinding.FragmentTopUpBinding
import com.japri.pay.databinding.ItemBankBinding
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.getCodeMember
import com.japri.pay.libs.loadImage
import com.japri.pay.libs.showToast
import com.japri.pay.ui.activity.InvoiceActivity
import kotlinx.coroutines.launch


class TopUpFragment : Fragment() {
    private lateinit var binding: FragmentTopUpBinding
    private var isShowBalance = false
    private var isUpdating = false
    var code: String = ""
    var automatic: Int = 0
    var bankName: String = ""
    var norek: String = ""
    var namaRek: String = ""
    private lateinit var myContext: Context
    private lateinit var bankAdapter : BaseAdapter<ItemBankBinding>
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentTopUpBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        binding.lnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val configs = getConfig().getJSONObject("data")
            val minimal = "Minimal topup sebesar ${formatRupiah(configs.getString("min_topup"))}"
            binding.minimal.text = minimal
            val maksimal = "Maksimal topup sebesar ${formatRupiah(configs.getString("max_topup"))}"
            binding.maksimal.text = maksimal
        }
        binding.delete.setOnClickListener {
            binding.amount.setText("")
            binding.delete.visibility = GONE
        }
        binding.show.setOnClickListener {
            isShowBalance = !isShowBalance
            if(isShowBalance){
                lifecycleScope.launch {
                    myContext = context ?: return@launch
                    val data = getMember(myContext)
                    val member = data.getJSONObject("data")
                    binding.balance.text = formatRupiah(member.getString("sososo"))
                    binding.show.setImageResource(R.drawable.ic_show)
                }
            }else{
                binding.balance.text = "********"
                binding.show.setImageResource(R.drawable.ic_hide)
            }
        }
        binding.amount.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }
            @SuppressLint("SetTextI18n")
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!isUpdating) {
                    isUpdating = true
                    val cleanString = s.toString().replace("Rp. ", "").replace(".", "")
                    if(cleanString.isEmpty()){
                        binding.amount.setText("Rp. 0")
                        val cursorPosition = binding.amount.selectionStart
                        val newCursorPosition = "Rp. 0".length - (cleanString.length - cursorPosition)
                        binding.amount.setSelection(newCursorPosition.coerceAtMost("Rp. 0".length))
                        isUpdating = false
                    }else{
                        val formatted = formatRupiah(cleanString)
                        val cursorPosition = binding.amount.selectionStart
                        val newCursorPosition = formatted.length - (cleanString.length - cursorPosition)
                        binding.amount.setText(formatted)
                        binding.amount.setSelection(newCursorPosition.coerceAtMost(formatted.length))
                        binding.delete.visibility = if (s.isNullOrEmpty()) GONE else VISIBLE
                        isUpdating = false
                    }
                }
            }
            override fun afterTextChanged(s: Editable?) {

            }
        })
        binding.lnSelect.setOnClickListener {
            binding.lnSelect.visibility = GONE
            binding.listBank.visibility = VISIBLE
        }
        bankAdapter = BaseAdapter(
            items = mutableListOf(),
            inflate = ItemBankBinding::inflate,
            bind = { holder, item ->
                holder.bank.text = item.getString("bank_code")
                if (item.getInt("otomatis") == 1) {
                    holder.otomatis.text = "Otomatis"
                } else {
                    holder.otomatis.text = "Manual"
                }
                myContext.loadImage(
                    item.getString("icon"),
                    holder.icon
                )
            },
            filterPredicate = null
        )
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val bank = getBank().getJSONArray("data")
            bankAdapter.updateDataFromJsonArray(bank)
            binding.listBank.apply {
                adapter = bankAdapter
                layoutManager = LinearLayoutManager(myContext)
            }
        }
        bankAdapter.onItemClick = { item, holder ->
            code = item.getString("bank_id")
            automatic = item.getInt("otomatis")
            bankName = item.getString("bank_code")
            norek = item.getString("bank_name")
            namaRek = item.getString("number")
            binding.listBank.visibility = GONE
            binding.lnSelect.visibility = VISIBLE
            val otomatis: String = if(item.getInt("otomatis") == 1){
                "Otomatis"
            }else{
                "Manual"
            }
            binding.jenis.text = item.getString("bank_code")
            binding.otomatis.text = otomatis
            requireContext().loadImage(
                item.getString("icon"),
                binding.icon,
                false
            )
        }
        binding.submit.setOnClickListener {
            if(code == ""){
                requireContext().showToast("Silahkan Pilih Metode Pembayaran",false)
                return@setOnClickListener
            }
            if(binding.amount.text.isNullOrEmpty()){
                requireContext().showToast("Silahkan Masukan Jumlah Topup",false)
                return@setOnClickListener
            }
            val amount = binding.amount.text.toString().replace("Rp. ", "").replace(".", "")
            lifecycleScope.launch {
                myContext = context ?: return@launch
                val configs = getConfig().getJSONObject("data")
                val minimal = configs.getString("min_topup")
                val maksimal = configs.getString("max_topup")
                if(amount.toInt() < minimal.toInt()){
                    myContext.showToast("Jumlah minimal topup sebesar $minimal",false)
                    return@launch
                }
                if(amount.toInt() > maksimal.toInt()){
                    myContext.showToast("Jumlah maksimal topup sebesar $maksimal",false)
                    return@launch
                }
                binding.submit.apply {
                    isEnabled = false
                    setBackgroundResource(R.drawable.btn_pink)
                    text = "Loading...."
                    setTextColor(ContextCompat.getColor(myContext, R.color.red))
                }
                val response = topUp(
                    code,
                    amount,
                    myContext.getCodeMember()
                )
                Log.d("responseTopUp",response.toString())
                if(response.getBoolean("success")){
                    val data = response.getString("data")
                    val intent = Intent(
                        requireContext(),
                        InvoiceActivity::class.java
                    )
                    intent.putExtra("type","payment")
                    intent.putExtra("data",data)
                    intent.putExtra("category","topup")
                    startActivity(intent)
                }else{
                    myContext.showToast(response.getString("message"),false)
                }
                binding.submit.apply {
                    isEnabled = true
                    setBackgroundResource(R.drawable.btn_gradient)
                    text = "Submit"
                    setTextColor(ContextCompat.getColor(context, R.color.white))
                }
            }
        }
        return binding.root
    }

}