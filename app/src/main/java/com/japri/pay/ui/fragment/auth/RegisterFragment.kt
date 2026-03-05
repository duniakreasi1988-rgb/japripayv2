package com.japri.pay.ui.fragment.auth

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.japri.pay.R
import com.japri.pay.api.registerUser
import com.japri.pay.databinding.FragmentRegisterBinding
import com.japri.pay.libs.md5
import com.japri.pay.libs.setRequiredLabel
import com.japri.pay.libs.showToast
import com.japri.pay.ui.activity.AuthActivity
import kotlinx.coroutines.launch


class RegisterFragment : Fragment() {
    private lateinit var binding: FragmentRegisterBinding
    var isPasswordVisible = false
    private lateinit var myContext : Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentRegisterBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        binding.login.setOnClickListener {
            (requireActivity() as AuthActivity).navigateToLogin()
        }
        binding.back.setOnClickListener {
            if (requireActivity().supportFragmentManager.backStackEntryCount > 0) {
                requireActivity().supportFragmentManager.popBackStack()
            } else {
                requireActivity().finish()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (requireActivity().supportFragmentManager.backStackEntryCount > 0) {
                        requireActivity().supportFragmentManager.popBackStack()
                    } else {
                        requireActivity().finish()
                    }
                }
            })
        binding.labelPhone.setRequiredLabel("Nomor HP")
        binding.labelName.setRequiredLabel("Nama Lengkap")
        binding.labelPassword.setRequiredLabel("Password")
        binding.labelUpline.setRequiredLabel("Kode Referral")
        binding.toggle.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {

                binding.password.transformationMethod = null
                binding.toggle.setImageResource(R.drawable.ic_hide)
            } else {
                binding.password.transformationMethod = PasswordTransformationMethod()
                binding.toggle.setImageResource(R.drawable.ic_hide)
            }
            binding.password.setSelection(binding.password.text.length)
        }
        binding.submit.setOnClickListener {
            if(validation()){
                submitUrl()
            }
        }
        return binding.root
    }
    @SuppressLint("SetTextI18n")
    fun submitUrl(){
        lifecycleScope.launch {
            myContext = context ?: return@launch
            binding.submit.apply {
                isEnabled = false
                setBackgroundResource(R.drawable.btn_pink)
                text = "Loading...."
                setTextColor(ContextCompat.getColor(context, R.color.red))
            }
            val phones = binding.ccp.selectedCountryCode + binding.phone.text.toString().trim()
            val password = md5(binding.password.text.toString().trim())
            val response = registerUser(
                binding.name.text.toString().trim(),
                phones,
                password,
                binding.upline.text.toString().trim()
            )
            if(response.getBoolean("success")){
                myContext.showToast(response.getString("message"),true)
                (requireActivity() as AuthActivity).navigateToLogin()
            }else{
                myContext.showToast(response.getString("message").toString(),false)
            }

            binding.submit.apply {
                isEnabled = true
                setBackgroundResource(R.drawable.btn_gradient)
                text = "Register"
                setTextColor(ContextCompat.getColor(context, R.color.white))
            }
        }
    }
    fun validation(): Boolean {
        val phone = binding.phone.text.toString()
        val password = binding.password.text.toString()
        val name = binding.name.text.toString()
        val upline = binding.upline.text.toString()
        if (phone.isEmpty()){
            myContext.showToast("Nomor HP tidak boleh kosong",false)
            return false
        }
        if (password.isEmpty()){
            myContext.showToast("Password tidak boleh kosong",false)
            return false
        }
        if (name.isEmpty()){
            myContext.showToast("Nama Lengkap boleh kosong",false)
            return false
        }
        if (upline.isEmpty()){
            myContext.showToast("Kode Referral tidak boleh kosong",false)
            return false
        }
        return true
    }
}