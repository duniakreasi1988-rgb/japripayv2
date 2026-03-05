package com.japri.pay.ui.activity

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import com.japri.pay.R
import com.japri.pay.databinding.ActivityInvoiceBinding
import com.japri.pay.libs.BaseActivity
import com.japri.pay.ui.fragment.invoice.InvoiceOrderFragment
import com.japri.pay.ui.fragment.invoice.InvoicePaymentFragment
import com.japri.pay.ui.fragment.invoice.InvoicePpobFragment
import com.japri.pay.ui.fragment.invoice.InvoiceTopUpFragment

class InvoiceActivity : BaseActivity() {
    private lateinit var binding: ActivityInvoiceBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInvoiceBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {

                }
            })
        val uri = intent?.data
        var type: String
        var category: String
        var invoice: String
        if(uri != null){
            invoice = uri.getQueryParameter("data").toString()
            type = "done"
        }else{
            invoice = intent.getStringExtra("data").toString()
            type = intent.getStringExtra("type").toString()
        }
        category = intent.getStringExtra("category").toString()
        if(category == "order"){
            loadFragment(InvoiceOrderFragment(),invoice)
        } else if(type == "payment"){
            loadFragment(InvoicePaymentFragment(),invoice)
        }else{
            when (category) {
                "ppob" -> {
                    loadFragment(InvoicePpobFragment(),invoice)
                }
                else -> {
                    loadFragment(InvoiceTopUpFragment(),invoice)
                }
            }
        }
    }
    fun loadFragment(fragment: Fragment,invoice:String) {
        val bundle = Bundle()
        bundle.putString("data", invoice)
        fragment.arguments = bundle
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
