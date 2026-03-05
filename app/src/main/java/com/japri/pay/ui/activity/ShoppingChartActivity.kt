package com.japri.pay.ui.activity


import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.japri.pay.databinding.ActivityShoppingChartBinding
import com.japri.pay.libs.BaseActivity
import com.japri.pay.libs.CartAdapter
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.getCodeMember
import com.japri.pay.shoppingCart.CartProduct
import com.japri.pay.shoppingCart.deleteProduct
import com.japri.pay.shoppingCart.getCartProducts
import com.japri.pay.shoppingCart.listCart
import com.japri.pay.shoppingCart.updateQty
import kotlinx.coroutines.launch
import kotlin.times

class ShoppingChartActivity : BaseActivity() {

    private lateinit var binding: ActivityShoppingChartBinding
    private lateinit var cartAdapter: CartAdapter
    private val checkedItems = mutableSetOf<Int>()
    private var cartProducts = mutableListOf<CartProduct>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityShoppingChartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lightMode(true)
        setView(binding.root)

        setupRecyclerView()
        reloadCart()

        binding.back.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        reloadCart()
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(object : CartAdapter.OnCartAction {
            override fun onQtyChange(item: CartProduct, newQty: Int) {
                lifecycleScope.launch {
                    updateQty(this@ShoppingChartActivity, item, newQty)

                    val index = cartProducts.indexOfFirst { it.product_id == item.product_id }
                    if (index != -1) {
                        val updated = item.copy(
                            qty = newQty,
                            total = item.price * newQty
                        )
                        cartProducts[index] = updated
                        cartAdapter.setData(cartProducts)
                        updateTotal()
                    }
                }
            }
            override fun onDelete(item: CartProduct) {
                lifecycleScope.launch {
                    deleteProduct(this@ShoppingChartActivity, item)

                    cartProducts.removeAll { it.product_id == item.product_id }
                    checkedItems.remove(item.product_id)

                    cartAdapter.setData(cartProducts)
                    updateTotal()
                    toggleEmpty()
                }
            }
            override fun onChecked(item: CartProduct, isChecked: Boolean) {
                if (isChecked) {
                    checkedItems.add(item.product_id)
                } else {
                    checkedItems.remove(item.product_id)
                }
                updateTotal()
            }
        })

        binding.listCart.apply {
            adapter = cartAdapter
            layoutManager = LinearLayoutManager(this@ShoppingChartActivity)
            setHasFixedSize(true)
        }
        binding.buy.setOnClickListener {
            val intent = Intent(this, CheckOutActivity::class.java)
            startActivity(intent)
        }
    }

    private fun reloadCart() {
        lifecycleScope.launch {
            cartProducts = getCartProducts(this@ShoppingChartActivity, getCodeMember()).toMutableList()
            checkedItems.clear()
            cartProducts.forEach {
                checkedItems.add(it.product_id) // default checked
            }

            cartAdapter.setData(cartProducts)
            toggleEmpty()
            updateTotal()
        }
    }
    private fun updateTotal() {
        val total = cartProducts
            .filter { checkedItems.contains(it.product_id) }
            .sumOf { it.total.toLong() }

        binding.total.text = formatRupiah(total.toString())
    }
    private fun toggleEmpty() {
        binding.lnKosong.visibility = if (cartProducts.isEmpty()) View.VISIBLE else View.GONE
    }


}
