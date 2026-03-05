package com.japri.pay.ui.activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.japri.pay.R
import com.japri.pay.databinding.ActivityTopBarBinding
import com.japri.pay.libs.BaseActivity
import com.japri.pay.ui.fragment.topbar.CardFragment
import com.japri.pay.ui.fragment.topbar.KeluargaFragment
import com.japri.pay.ui.fragment.topbar.TopUpFragment
import com.japri.pay.ui.fragment.topbar.TransferFragment
import kotlin.text.replace

class TopBarActivity : BaseActivity() {
    private lateinit var binding: ActivityTopBarBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTopBarBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setView(binding.root)
        val type = intent.getStringExtra("type").toString()
        when (type) {
            "topup"->{
                lightMode(true)
                loadFragment(TopUpFragment())
            }
            "transfer"->{
                lightMode(true)
                loadFragment(TransferFragment())
            }
            "card"->{
                lightMode(false)
                loadFragment(CardFragment())
            }
            "keluarga"->{
                lightMode(true)
                loadFragment(KeluargaFragment())
            }
        }
    }
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}