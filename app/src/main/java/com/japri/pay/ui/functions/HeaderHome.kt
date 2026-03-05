package com.japri.pay.ui.functions

import android.content.Context
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.japri.pay.databinding.HeaderHomeBinding
import androidx.lifecycle.LifecycleOwner
import com.japri.pay.shoppingCart.CartViewModel

class HeaderHome(
    root: View
) {
    private val binding = HeaderHomeBinding.bind(root)

    fun initHeader(
        lifecycleOwner: LifecycleOwner,
        context: Context,
        cartVM: CartViewModel,
        invoice: String,
        onSearchClicked: () -> Unit,
        onCartClicked: () -> Unit
    ) {

        binding.search.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                onSearchClicked()
                binding.search.clearFocus()
            }
        }

        binding.search.setOnClickListener {
            onSearchClicked()
            binding.search.clearFocus()
        }

        binding.shoppingCart.setOnClickListener {
            onCartClicked()
        }
        lifecycleOwner.lifecycleScope.launchWhenStarted {
            cartVM.observeCart(context, invoice)
            cartVM.cartCount.collect { count ->
                if (count > 0) {
                    binding.countCart.visibility = View.VISIBLE
                    binding.countMessage.visibility = View.VISIBLE
                    binding.countCart.text = count.toString()
                    binding.countMessage.background = null
                } else {
                    binding.countCart.visibility = View.GONE
                    binding.countMessage.visibility = View.GONE
                }
            }
        }
    }
    fun updateCart(lifecycleOwner: LifecycleOwner, context: Context, cartVM: CartViewModel, invoice: String){
        lifecycleOwner.lifecycleScope.launchWhenStarted {
            cartVM.observeCart(context, invoice)
            cartVM.cartCount.collect { count ->
                if (count > 0) {
                    binding.countCart.visibility = View.VISIBLE
                    binding.countMessage.visibility = View.VISIBLE
                    binding.countCart.text = count.toString()
                    binding.countMessage.background = null
                } else {
                    binding.countCart.visibility = View.GONE
                    binding.countMessage.visibility = View.GONE
                }
            }
        }
    }
}

