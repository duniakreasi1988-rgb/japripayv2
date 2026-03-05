package com.japri.pay.ui.fragment.topbar

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.japri.pay.R
import com.japri.pay.api.getConfig
import com.japri.pay.api.getMember
import com.japri.pay.api.getUpline
import com.japri.pay.api.transferBalance
import com.japri.pay.databinding.FragmentTransferBinding
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.setRequiredLabel
import com.japri.pay.libs.showToast
import kotlinx.coroutines.launch


class TransferFragment : Fragment() {
    var enable = false
    var receiver = ""
    var balance = 0
    var minTransfer = 0
    private lateinit var  binding: FragmentTransferBinding
    private lateinit var myContext: Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentTransferBinding.inflate(layoutInflater,container,false)
        binding.lnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        myContext = context ?: return binding.root
        binding.labelReceiver.setRequiredLabel("Nomor Penerima")
        binding.labelAmount.setRequiredLabel("Jumlah Transfer")
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val conf = getConfig().getJSONObject("data")
            val user = getMember(myContext)
            val member = user.getJSONObject("data")
            minTransfer = conf.getInt("min_transfer")
            balance = member.getInt("sososo")
            if(member.getInt("kyc") == 0){
                binding.lnKyc.visibility = View.VISIBLE
                binding.lnNew.visibility = GONE
                enable = false
            }else{
                binding.lnKyc.visibility = GONE
                binding.lnNew.visibility = View.VISIBLE
                enable = true
            }
            val configs = getConfig().getJSONObject("data")
            binding.callCs.setOnClickListener {
                val nomorWa = configs.getString("wa_cs")
                val pesan = "Halo admin, saya mau melakukan KYC"
                val url = "https://wa.me/$nomorWa?text=${Uri.encode(pesan)}"
                try {
                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.data = url.toUri()
                    startActivity(intent)
                } catch (_: Exception) {
                    myContext.showToast("WhatsApp tidak ditemukan",false)
                }
            }
        }
        binding.receiver.setOnClickListener {
            val intent =
                Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
            contactLauncher.launch(intent)
        }
        binding.loadContact.setOnClickListener {
            val intent =
                Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
            contactLauncher.launch(intent)
        }
        binding.submit.setOnClickListener {
            if(receiver == ""){
                myContext.showToast("Nomor Penerima tidak boleh kosong",false)
                return@setOnClickListener
            }
            if(binding.amount.text.toString() == ""){
                myContext.showToast("Jumlah Transfer tidak boleh kosong",false)
                return@setOnClickListener
            }
            if(binding.amount.text.toString().toInt() > balance){
                myContext.showToast("Saldo tidak mencukupi",false)
                return@setOnClickListener
            }
            if(binding.amount.text.toString().toInt() < minTransfer){
                myContext.showToast("Jumlah minimal transfer sebesar ${formatRupiah(minTransfer.toString())}",false)
                return@setOnClickListener
            }
            lifecycleScope.launch {
                myContext = context ?: return@launch
                binding.submit.apply {
                    isEnabled = false
                    setBackgroundResource(R.drawable.btn_pink)
                    text = "Loading...."
                    setTextColor(ContextCompat.getColor(context, R.color.red))
                }
                val response = transferBalance(receiver,binding.amount.text.toString(),myContext)
                if(response.getBoolean("success")){
                    myContext.showToast("Transfer Berhasil",true)
                    binding.name.visibility = GONE
                    binding.receiver.text = ""
                    binding.amount.setText("")
                    receiver = ""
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
    private val contactLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val contactUri = result.data?.data ?: return@registerForActivityResult
                val cursor = requireActivity().contentResolver.query(contactUri, null, null,
                    null, null)
                if (cursor?.moveToFirst() == true) {
                    val phoneIndex =
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    val rawNumber = cursor.getString(phoneIndex)
                    var number = rawNumber.replace(Regex("\\D"), "")
                    if (number.startsWith("0")) {
                        number = number.replaceFirst("0", "62")
                    }
                    cekMembers(number)
                }
                cursor?.close()
            }
        }
    fun cekMembers(number: String){
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val response = getUpline(number)
            if(response.getBoolean("success")){
                val data = response.getJSONObject("data")
                receiver = data.getString("reff")
                binding.name.visibility = View.VISIBLE
                binding.name.text = data.getString("name")
                binding.receiver.text = number
            }else{
                binding.name.visibility = GONE
                myContext.showToast(response.getString("message"),false)
            }
        }
    }

}