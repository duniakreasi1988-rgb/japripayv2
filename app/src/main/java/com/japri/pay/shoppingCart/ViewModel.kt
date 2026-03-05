package com.japri.pay.shoppingCart

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class CartViewModel : ViewModel() {
    val cartCount = MutableStateFlow(0)

    fun observeCart(context: Context, invoice: String) {
        viewModelScope.launch {
            while (true) {
                cartCount.value = countCArt(context, invoice)
                delay(1500)
            }
        }
    }
}
