package com.japri.pay.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import com.japri.pay.R
import com.japri.pay.databinding.ActivityJapriAppBinding
import com.japri.pay.libs.BaseActivity
import com.japri.pay.ui.fragment.japri.HomeJapriFragment
import com.japri.pay.ui.fragment.japri.LaporanFragment
import com.japri.pay.ui.fragment.nav.ProfilFragment
import com.japri.pay.ui.fragment.nav.StroreFragment

class JapriAppActivity : BaseActivity() {
    private lateinit var binding : ActivityJapriAppBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJapriAppBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(false)
        setView(binding.root)
        loadFragment(HomeJapriFragment())
        binding.bottomNavigation.isItemActiveIndicatorEnabled = false
        binding.bottomNavigation.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(ProfilFragment())
                    lightMode(false)
                    true
                }

                R.id.nav_store -> {
                    loadFragment(StroreFragment())
                    lightMode(false)
                    true
                }
                R.id.nav_pesanan -> {
                    lightMode(false)
                    loadFragment(LaporanFragment())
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