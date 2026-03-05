package com.japri.pay.ui.activity

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.google.android.material.tabs.TabLayout
import com.japri.pay.R
import com.japri.pay.databinding.ActivityEditProfilBinding
import com.japri.pay.libs.BaseActivity
import com.japri.pay.ui.fragment.profile.EditProfilFragment
import com.japri.pay.ui.fragment.profile.ListAlamatFragment
import com.japri.pay.ui.fragment.profile.PasswordFragment

class EditProfilActivity : BaseActivity() {
    private lateinit var binding: ActivityEditProfilBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfilBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(true)
        setView(binding.root)
        binding.lnBack.setOnClickListener { it: View? ->
            setResult(RESULT_OK)
            finish()
        }
        binding.tabLayout.apply {
            addTab(newTab().setText("Profil"))
            addTab(newTab().setText("Alamat"))
            addTab(newTab().setText("Password"))

            loadFragment(EditProfilFragment())
            addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab?) {
                    when (tab?.position) {
                        0 -> loadFragment(EditProfilFragment())
                        1 -> loadFragment(ListAlamatFragment())
                        2 -> loadFragment(PasswordFragment())
                    }
                }

                override fun onTabUnselected(tab: TabLayout.Tab?) {}
                override fun onTabReselected(tab: TabLayout.Tab?) {}
            })
        }
        val type = intent.getStringExtra("type")
        if(type == "address"){
            binding.tabLayout.getTabAt(1)?.select()
            loadFragment(ListAlamatFragment())
        }
    }
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}