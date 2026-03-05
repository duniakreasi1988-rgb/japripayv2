package com.japri.pay.libs

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.viewbinding.ViewBinding
import com.japri.pay.R


class BottomDialogUtil<T : ViewBinding>(
    context: Context,
    private val bindingInflater: (LayoutInflater) -> T,
    private val setupBinding: T.() -> Unit,
    private val bindingAction: T.(Dialog) -> Unit
) : Dialog(context, R.style.CustomBottomDialogTheme) {

    private lateinit var binding: T

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = bindingInflater.invoke(LayoutInflater.from(context))
        setContentView(binding.root)
        binding.setupBinding()
        binding.bindingAction(this)
    }
    override fun onStart() {
        super.onStart()
        window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.BOTTOM)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            decorView.setPadding(0, 0, 0, 0)
        }
    }
}