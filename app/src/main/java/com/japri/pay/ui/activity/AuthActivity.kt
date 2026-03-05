package com.japri.pay.ui.activity

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.japri.pay.R
import com.japri.pay.databinding.ActivityAuthBinding
import com.japri.pay.libs.BaseActivity
import com.japri.pay.ui.fragment.auth.AuthFragment
import com.japri.pay.ui.fragment.auth.ForgotFragment
import com.japri.pay.ui.fragment.auth.OtpFragment
import com.japri.pay.ui.fragment.auth.RegisterFragment
import kotlin.compareTo
import kotlin.text.replace

class AuthActivity : BaseActivity() {
    private lateinit var binding: ActivityAuthBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        if (savedInstanceState == null) {
            navigateFragment(AuthFragment(), addToBackStack = false)
        }
        onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (supportFragmentManager.backStackEntryCount > 0) {
                        supportFragmentManager.popBackStack()
                    } else {
                        finish()
                    }
                }
            })
    }
    fun navigateToRegister() {
        navigateFragment(RegisterFragment(), "register")
    }

    fun navigateToForgot() {
        navigateFragment(ForgotFragment(), "forgot")
    }

    fun navigateToLogin() {
        navigateFragment(AuthFragment(), "auth")
    }

    fun navigateToOtp(phone: String) {
        val otpFragment = OtpFragment().apply {
            arguments = Bundle().apply {
                putString("phone", phone)
            }
        }
        navigateFragment(otpFragment, "otp")
    }

    private fun navigateFragment(fragment: Fragment, backStackTag: String? = null, addToBackStack: Boolean = true) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .apply {
                if (addToBackStack && backStackTag != null) {
                    addToBackStack(backStackTag)
                }
            }
            .commit()
    }
}