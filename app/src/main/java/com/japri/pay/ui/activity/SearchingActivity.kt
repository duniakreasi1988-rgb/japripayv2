package com.japri.pay.ui.activity

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.japri.pay.R
import com.japri.pay.databinding.ActivitySearchingBinding
import com.japri.pay.libs.BaseActivity
import com.japri.pay.ui.functions.SearchProduct.loadNextPageSearch
import com.japri.pay.ui.functions.SearchProduct.searchProduct
import kotlinx.coroutines.launch

class SearchingActivity : BaseActivity() {
    private lateinit var binding: ActivitySearchingBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        binding.back.setOnClickListener {
            val resultIntent = Intent()
            resultIntent.putExtra("cart_updated", true)
            setResult(RESULT_OK, resultIntent)
            finish()
        }
        onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val resultIntent = Intent()
                    resultIntent.putExtra("cart_updated", true)
                    setResult(RESULT_OK, resultIntent)
                    finish()
                }
            })
        binding.search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val q = s?.toString() ?: ""

            }
            override fun afterTextChanged(s: Editable?) {

            }
        })
        binding.listProduct.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0) {
                    val lm = rv.layoutManager as GridLayoutManager
                    val visible = lm.childCount
                    val total = lm.itemCount
                    val first = lm.findFirstVisibleItemPosition()
                    if (visible + first >= total - 4) {
                        lifecycleScope.launch {
                            loadNextPageSearch(
                                binding.shimmerRecyclerView,
                                binding.listProduct,
                                lnKosong = binding.lnKosong,
                                query = binding.search.text.toString()
                            )
                        }
                    }
                }
            }
        })
    }
    private val launcher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val updated = result.data?.getBooleanExtra("cart_updated", false) ?: false
                if (updated) {
                    lifecycleScope.launch {

                    }
                }
            }
        }
}