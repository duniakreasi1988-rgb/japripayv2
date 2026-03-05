package com.japri.pay.ui.activity

import android.os.Bundle
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.japri.pay.api.getConfig
import com.japri.pay.databinding.ActivityBantuanBinding
import com.japri.pay.libs.BaseActivity
import kotlinx.coroutines.launch

class BantuanActivity : BaseActivity() {
    private lateinit var binding: ActivityBantuanBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBantuanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lightMode(false)
        setView(binding.root)
        binding.lnBack.setOnClickListener {
            finish()
        }
        lifecycleScope.launch {
            val config = getConfig().getJSONObject("data")
            binding.cs.setOnClickListener {
                openWA(config.getString("wa_cs"))

            }
            binding.group.setOnClickListener {
                openUrl(config.getString("group_wa"))
            }
            binding.chanel.setOnClickListener {
                openUrl(config.getString("chanel"))
            }
        }
    }
    fun openWA(url: String?) {
        if (url == null) return
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW,
            "https://wa.me/$url".toUri())
        startActivity(intent)
    }
    fun openUrl(url: String?) {
        if (url == null) return
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW,
            url.toUri())
        startActivity(intent)
    }
}