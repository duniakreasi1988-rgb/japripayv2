@file:Suppress("DEPRECATION")

package com.japri.pay.libs

import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.japri.pay.R
import com.japri.pay.databinding.ToastBinding

fun Context.showToast(message: String,isSuccess: Boolean) {
    val binding = ToastBinding.inflate(LayoutInflater.from(this))
    binding.message.text = message
    if (isSuccess) {
        binding.icon.setImageResource(R.drawable.ic_success)
        binding.content.background = ContextCompat.getDrawable(this, R.drawable.toast_success)
    } else {
        binding.icon.setImageResource(R.drawable.ic_error)
        binding.content.background = ContextCompat.getDrawable(this, R.drawable.toast_error)
    }

    Toast(this).apply {
        duration = Toast.LENGTH_LONG
        view = binding.root
        setGravity(Gravity.TOP, 0, 100)
        show()
    }
}