package com.japri.pay.ui.fragment.profile

import android.content.Context
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.japri.pay.R
import com.japri.pay.api.updatePassword
import com.japri.pay.databinding.FragmentPasswordBinding
import com.japri.pay.libs.getCodeMember
import com.japri.pay.libs.setRequiredLabel
import com.japri.pay.libs.showToast
import kotlinx.coroutines.launch


class PasswordFragment : Fragment() {
    private lateinit var binding: FragmentPasswordBinding
    var isPasswordVisible = false
    var isPasswordVisibleRepeat = false
    private lateinit var myContext : Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPasswordBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        binding.labelPassword.setRequiredLabel("Password Baru")
        binding.labelPasswordRepeat.setRequiredLabel("Ulangi Password")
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
        binding.toggleRepeat.setOnClickListener {
            isPasswordVisibleRepeat = !isPasswordVisibleRepeat
            if (isPasswordVisibleRepeat) {

                binding.passwordRepeat.transformationMethod = null
                binding.toggleRepeat.setImageResource(R.drawable.ic_hide)
            } else {
                binding.passwordRepeat.transformationMethod = PasswordTransformationMethod()
                binding.toggleRepeat.setImageResource(R.drawable.ic_hide)
            }
            binding.password.setSelection(binding.password.text.length)
        }
        binding.submit.setOnClickListener {
            val password = binding.password.text.toString()
            val passwordRepeat = binding.passwordRepeat.text.toString()

            if(password.contains(" ")) {
                myContext.showToast("Password tidak boleh mengandung spasi",false)
                return@setOnClickListener
            }
            if (password.length < 6) {
                myContext.showToast("Password minimal 6 karakter",false)
                return@setOnClickListener
            }
            if (password != passwordRepeat) {
                myContext.showToast("Password tidak sama",false)
                return@setOnClickListener
            }
            lifecycleScope.launch {
                myContext = context ?: return@launch
                val response = updatePassword(password,myContext.getCodeMember())
                if(response.getBoolean("success")){
                    myContext.showToast("Password berhasil diperbarui",true)
                }else{
                    myContext.showToast("Password gagal diperbarui",false)
                }
                binding.password.setText("")
                binding.passwordRepeat.setText("")
            }
        }
        return binding.root
    }

}