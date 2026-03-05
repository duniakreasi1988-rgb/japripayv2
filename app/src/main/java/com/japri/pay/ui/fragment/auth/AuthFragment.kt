package com.japri.pay.ui.fragment.auth

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.japri.pay.R
import com.japri.pay.api.authUser
import com.japri.pay.api.getConfig
import com.japri.pay.databinding.FragmentAuthBinding
import com.japri.pay.libs.md5
import com.japri.pay.libs.saveSession
import com.japri.pay.libs.setRequiredLabel
import com.japri.pay.libs.showToast
import com.japri.pay.ui.activity.AuthActivity
import com.japri.pay.ui.activity.HomeActivity
import com.japri.pay.ui.activity.WebsiteActivity
import kotlinx.coroutines.launch
import kotlin.random.Random


class AuthFragment : Fragment() {
    private lateinit var binding: FragmentAuthBinding
    var isPasswordVisible = false
    private lateinit var myContext: Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAuthBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        binding.labelPhone.setRequiredLabel("Nomor HP")
        binding.labelPassword.setRequiredLabel("Password")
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
        binding.numberOne.text = Random.nextInt(1, 10).toString()
        binding.numberTwo.text = Random.nextInt(1, 10).toString()
        binding.submit.setOnClickListener {
            if (validation()) {
                submitUrl()
            }
        }
        binding.register.setOnClickListener {
            (requireActivity() as AuthActivity).navigateToRegister()
        }
        binding.forgot.setOnClickListener {
            (requireActivity() as AuthActivity).navigateToForgot()
        }
        binding.back.setOnClickListener {
            requireActivity().finish()
        }
        binding.lnBack.setOnClickListener {
            requireActivity().finish()
        }
        return binding.root
    }
    fun validation(): Boolean {
        val phone = binding.phone.text.toString()
        val password = binding.password.text.toString()
        val answer = binding.answer.text.toString()
        if (phone.isEmpty()) {
            myContext.showToast("Nomor HP tidak boleh kosong", false)
            return false
        }
        if (password.isEmpty()) {
            myContext.showToast("Password tidak boleh kosong", false)
            return false
        }
        if (answer.isEmpty()) {
            myContext.showToast("Jawaban tidak boleh kosong", false)
            return false

        }
        val sum = binding.numberOne.text.toString().toInt() +
                binding.numberTwo.text.toString().toInt()
        if (binding.answer.text.toString().toInt() != sum) {
            myContext.showToast("Jumlah yang anda masukan salah", false)
            return false

        }
        return true
    }

    @SuppressLint("SetTextI18n")
    fun submitUrl() {
        lifecycleScope.launch {
            val ctx = context ?: return@launch
            binding.submit.apply {
                isEnabled = false
                setBackgroundResource(R.drawable.btn_pink)
                text = "Loading...."
                setTextColor(ContextCompat.getColor(context, R.color.red))
            }
            try {
                val phones = binding.ccp.selectedCountryCode + binding.phone.text.toString().trim()
                val password = md5(binding.password.text.toString().trim())
                val response = authUser(phones, password)

                if (response.optBoolean("success", false)) {
                    val data = response.optJSONObject("data") ?: run {
                        ctx.showToast("Data login tidak valid", false)
                        return@launch
                    }

                    val reff = data.optString("reff", "").trim()
                    if (reff.isBlank() || reff == "null") {
                        ctx.showToast("Kode member tidak valid", false)
                        return@launch
                    }

                    ctx.saveSession(reff)
                    ctx.showToast(response.optString("message", "Berhasil login"), true)

                    val migrasi = data.optInt("migrasi", 1)
                    if (migrasi == 0) {
                        val conf = getConfig()
                        val confData = conf.optJSONObject("data")
                        val linkMigrasi = confData?.optString("link_migrasi", "") ?: ""
                        if (linkMigrasi.isNotBlank()) {
                            val url = linkMigrasi + reff
                            val intent = Intent(myContext, WebsiteActivity::class.java)
                            intent.putExtra("url", url)
                            intent.putExtra("title", "Migrasi Versi")
                            startActivity(intent)
                            return@launch
                        }
                    }

                    startActivity(Intent(ctx, HomeActivity::class.java))
                    requireActivity().finish()
                } else {
                    val message = response.optString("message", "Login gagal")
                    ctx.showToast(message, false)
                }
            } catch (_: Exception) {
                ctx.showToast("Terjadi kendala saat login", false)
            } finally {
                binding.submit.apply {
                    isEnabled = true
                    setBackgroundResource(R.drawable.btn_gradient)
                    text = "Login"
                    setTextColor(ContextCompat.getColor(context, R.color.white))
                }
            }
        }
    }

}
