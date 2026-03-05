package com.japri.pay.ui.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.ContactsContract
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.japri.pay.R
import com.japri.pay.api.getBank
import com.japri.pay.api.getMember
import com.japri.pay.api.lastTrxPrabayar
import com.japri.pay.api.trxPrabayar
import com.japri.pay.databinding.ActivityPrabayarBinding
import com.japri.pay.databinding.DetailPrabayarBinding
import com.japri.pay.databinding.ItemBankBinding
import com.japri.pay.databinding.ItemLastTrxBinding
import com.japri.pay.libs.BaseActivity
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.BottomDialogUtil
import com.japri.pay.libs.ConfigPrabayar
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.getOperator
import com.japri.pay.libs.loadImage
import com.japri.pay.libs.showToast
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.ceil
import kotlin.random.Random
import kotlin.toString

class PrabayarActivity : BaseActivity() {
    private var operator = ""
    private var type = ""
    private var balances = 0
    private var harga = 0
    private var isBalances = false
    private var bankCode = ""
    private var bankName = ""
    private var codeTrx = 0
    private var admins = 0
    private var totals = 0
    private var bankArray = JSONArray()
    private lateinit var confPrabayar: ConfigPrabayar
    private lateinit var bottomDialogUtil: BottomDialogUtil<DetailPrabayarBinding>
    private lateinit var lastAdapter: BaseAdapter<ItemLastTrxBinding>
    private lateinit var bankAdapter: BaseAdapter<ItemBankBinding>
    private lateinit var binding: ActivityPrabayarBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPrabayarBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setView(binding.root)
        lightMode(false)
        binding.back.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        type = intent.getStringExtra("type").toString()
        lastAdapter = BaseAdapter(
            items = mutableListOf(),
            inflate = ItemLastTrxBinding::inflate,
            bind = {bind,item->
                bind.customer.text = item.getString("customer")
            },
        )
        binding.lastTransaction.apply {
            adapter = lastAdapter
            layoutManager = LinearLayoutManager(
                this@PrabayarActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
        }
        lifecycleScope.launch {
            val last = lastTrxPrabayar(type)
            if(last.getBoolean("success")){
                val items = last.getJSONArray("data")
                lastAdapter.updateDataFromJsonArray(items)
            }
        }
        lastAdapter.onItemClick = { json, holder ->
            loadData(json.getString("customer"))
        }
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    finish()
                }
            })
        confPrabayar = ConfigPrabayar(
            this,
            binding,
            this
        )
        setupView()
        binding.loadContact.setOnClickListener {
            val intent =
                Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
            contactLauncher.launch(intent)
        }
        lifecycleScope.launch {
            val user = getMember(this@PrabayarActivity)
            val member = user.getJSONObject("data")
            balances = member.getInt("sososo")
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
                loadImage(
                    item.getString("icon"),
                    holder.icon
                )
            },
            filterPredicate = null
        )
        confPrabayar.getAdapter().onItemClick = { json, holder ->
            bottomDialogUtil = BottomDialogUtil(
                context = this@PrabayarActivity,
                bindingInflater = DetailPrabayarBinding::inflate,
                setupBinding = {
                    provider.text = confPrabayar.getOPerator()
                    customer.text = binding.phone.text.toString().trim()
                    produk.text = json.getString("name")
                    price.text = formatRupiah(json.getString("sale"))
                    keterangan.text = json.getString("desc")
                    kategori.text = json.getString("kategori")
                    harga = json.getInt("sale")
                    balance.text = formatRupiah(balances.toString())
                    if(admins > 0){
                        lnAdmins.visibility = View.VISIBLE
                        admin.text = formatRupiah(admins.toString())
                    }else{
                        lnAdmins.visibility = View.GONE
                    }
                    if(codeTrx > 0){
                        lnAdmins.visibility = View.VISIBLE
                        uniq.text = codeTrx.toString()
                    }else{
                        lnAdmins.visibility = View.GONE
                    }
                    if(bankCode !== "JPay"){
                        lnTotal.visibility = View.VISIBLE
                        totals = harga + admins + codeTrx
                        total.text = formatRupiah(totals.toString())
                    }else{
                        lnTotal.visibility = View.GONE
                    }
                    isBalance.setOnClickListener {
                        toggleBank(isBalance, method, icon,lnAdmins)
                    }

                    lifecycleScope.launch {
                        val bank = getBank().getJSONArray("data")
                        val filteredList = mutableListOf<JSONObject>()

                        for (i in 0 until bank.length()) {
                            val item = bank.getJSONObject(i)
                            val status = item.optInt("status")
                            val otomatis = item.optInt("otomatis")
                            if (status == 1 && otomatis == 1) {
                                filteredList.add(item)
                            }
                        }
                        for (item in filteredList) {
                            bankArray.put(item)
                        }
                        bankAdapter.updateDataFromJsonArray(bankArray)
                        listBank.apply {
                            adapter = bankAdapter
                            layoutManager = LinearLayoutManager(this@PrabayarActivity)
                        }
                    }

                    lnSelect.setOnClickListener {
                        lnSelect.visibility = View.GONE
                        listBank.visibility = View.VISIBLE
                    }
                    bankAdapter.onItemClick = { item, holder ->
                        if(isBalances){
                            toggleBank(isBalance, method, icon,lnAdmin)
                        }
                        bankCode = item.getString("bank_id")
                        bankName = item.getString("bank_name")
                        method.text = item.getString("bank_code")
                        loadImage(

                            item.getString("icon"), icon
                        )
                        lnSelect.visibility = View.VISIBLE
                        listBank.visibility = View.GONE
                        lnAdmins.visibility = View.VISIBLE
                        codeTrx = Random.nextInt(200, 500)
                        if (item.getString("bank_name") == "QR Dinamis") {
                            admins = ceil(harga * 1.0 / 100).toInt()
                        } else {
                            admins = item.getInt("admin")
                        }
                        totals = harga + admins + codeTrx
                        admin.text = formatRupiah(admins.toString())
                        uniq.text = codeTrx.toString()
                        total.text = formatRupiah(totals.toString())
                        bankArray = JSONArray()
                    }
                    submit.setOnClickListener {
                        lifecycleScope.launch {
                            if (bankCode.isEmpty()) {
                                showToast("Pilih Metode Pembayaran", false)
                                return@launch
                            }
                            if(bankCode != "JPay" && bankCode != "brick" && bankCode != "duitku" && totals < 10000){
                                showToast(
                                    "Untuk nominal dibawah 10.000 silahkan pergunakan Qris atau Japripay untuk metode pembayaran nya",
                                    false)
                                return@launch
                            }
                            submit.apply {
                                isEnabled = false
                                setBackgroundResource(R.drawable.btn_pink)
                                text = "Loading...."
                                setTextColor(ContextCompat.getColor(this@PrabayarActivity, R.color.red))
                            }
                            val response = trxPrabayar(
                                productCode=json.getString("code"),
                                customer= binding.phone.text.toString().trim(),
                                category=type,
                                bankCode = bankCode,
                                admin = admins.toString(),
                                uniqueCode = codeTrx.toString(),
                                total = totals.toString(),
                                context = this@PrabayarActivity
                            )
                            Log.d("responsePrabayar",response.toString())

                            if(response.getBoolean("success")){
                                showToast(response.getString("message"), false)
                            } else {
                                bottomDialogUtil.dismiss()
                                val intent = Intent(
                                    this@PrabayarActivity,
                                    InvoiceActivity::class.java
                                )
                                if(bankCode != "brick" && bankCode != "duitku"){
                                    intent.putExtra("type","done")
                                }else{
                                    intent.putExtra("type","payment")
                                }
                                intent.putExtra("data",response.getString("data"))
                                intent.putExtra("category","ppob")
                                startActivity(intent)
                            }
                            submit.apply {
                                isEnabled = true
                                setBackgroundResource(R.drawable.btn_gradient)
                                text = "Submit"
                                setTextColor(ContextCompat.getColor(this@PrabayarActivity, R.color.white))
                            }
                        }
                    }
                },
                bindingAction = {

                }
            )
            bottomDialogUtil.show()
        }
    }
    fun toggleBank(isBalance: ImageView, method: TextView, icon: ImageView,lnAdmins: LinearLayout){
        isBalances = !isBalances
        if (isBalances) {
            if (balances < harga) {
                showToast("Saldo anda tidak mencukupi", false)
                return@toggleBank
            } else {
                isBalance.setImageResource(R.drawable.selected)
                method.text = "Pilih Metode Pembayaran"
                icon.setImageResource(R.drawable.ic_bank)
                bankCode = "JPay"
                bankName = "JapriPay"
                admins = 0
                codeTrx = 0
                totals = harga
                lnAdmins.visibility = View.GONE
            }
        } else {
            isBalance.setImageResource(R.drawable.unselect)
        }
    }

    private val contactLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val contactUri = result.data?.data ?: return@registerForActivityResult
                val cursor = contentResolver.query(contactUri, null, null,
                    null, null)
                if (cursor?.moveToFirst() == true) {
                    val phoneIndex =
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    val rawNumber = cursor.getString(phoneIndex)
                    var number = rawNumber.replace(Regex("[^\\d]"), "")
                    if (number.startsWith("62")) {
                        number = number.replaceFirst("62", "0")
                    }
                    loadData(number)
                }
                cursor?.close()
            }
        }

    fun loadData(number: String) {
        binding.phone.setText(number)
        when (type) {
            "pulsa" -> {
                operator = getOperator(number,binding.operator)
            }

            "data" -> {
                operator = getOperator(number,binding.operator)
            }
            "token" -> {
                operator = "PLN"
            }
            "money" -> {
                operator = ""
            }
        }
        confPrabayar.setOprator(operator)
    }

    fun setupView() {
        when (type) {
            "pulsa" -> {
                confPrabayar.confPulsa()
            }

            "data" -> {
                confPrabayar.confData()
            }

            "token" -> {
                confPrabayar.confToken()
            }

            "money" -> {
                confPrabayar.confEmoney()
            }
        }
    }
}