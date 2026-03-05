package com.japri.pay.ui.activity

import android.content.ContentResolver
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.firebase.messaging.FirebaseMessaging
import com.japri.pay.R
import com.japri.pay.api.updateToken
import com.japri.pay.databinding.ActivityHomeBinding
import com.japri.pay.libs.BaseActivity
import com.japri.pay.libs.getDeviceId
import com.japri.pay.libs.isLogin
import com.japri.pay.ui.fragment.nav.HomeFragment
import com.japri.pay.ui.fragment.nav.PesananFragment
import com.japri.pay.ui.fragment.nav.ProfilFragment
import com.japri.pay.ui.fragment.nav.StroreFragment
import kotlinx.coroutines.launch
import kotlin.text.replace

class HomeActivity : BaseActivity() {
    private lateinit var binding: ActivityHomeBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        lightMode(false)
        setContentView(binding.root)
        setView(binding.root)

        loadFragment(HomeFragment())
        binding.bottomNavigation.isItemActiveIndicatorEnabled = false
        binding.bottomNavigation.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    lightMode(false)
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(ProfilFragment())
                    lightMode(false)
                    true
                }
                R.id.nav_shop -> {
                    val intent = Intent(this, VideoActivity::class.java)
                    startActivity(intent)
                    true
                }
                R.id.nav_store -> {
                    loadFragment(StroreFragment())
                    lightMode(false)
                    true
                }
                R.id.nav_pesanan -> {
                    lightMode(false)
                    loadFragment(PesananFragment())
                    true
                }
                else -> false
            }
        }

        onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {

                }
            })
        if(isLogin()){
            FirebaseMessaging.getInstance().getToken().addOnCompleteListener {
                if (it.isSuccessful) {
                    Log.d("tokenFcm", it.result)
                    val deviceId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        getDeviceId(contentResolver)
                    } else {
                        TODO("VERSION.SDK_INT < UPSIDE_DOWN_CAKE")
                    }
                    lifecycleScope.launch {
                        updateToken(it.result,deviceId,this@HomeActivity)
                    }
                }
            }
        }
    }
    fun navigateToHome(){
        binding.bottomNavigation.selectedItemId = R.id.nav_home
        binding.bottomNavigation.isItemActiveIndicatorEnabled = false
    }
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}