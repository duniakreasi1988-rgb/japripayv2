package com.japri.pay

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.japri.pay.databinding.ActivityMainBinding
import com.japri.pay.libs.BaseActivity
import com.japri.pay.libs.arePermissionsGranted
import com.japri.pay.libs.isFirstInstall
import com.japri.pay.libs.loadImage
import com.japri.pay.libs.requestAllPermissions
import com.japri.pay.libs.setFirstInstall
import com.japri.pay.libs.showToast
import com.japri.pay.ui.activity.HomeActivity
import com.japri.pay.ui.functions.SliderOpening

class MainActivity : BaseActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var sliderOpening : SliderOpening
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        lightMode(true)
        setContentView(binding.root)
        setView(binding.root)
        sliderOpening = SliderOpening(
            this,
            binding.viewPager,
            binding.dotsIndicator,
            this)
        if(arePermissionsGranted(this)){
            cekSession()
        }else{
            requestAllPermissions(this)
        }
    }
    fun cekSession(){
        if(!isFirstInstall()){
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }
        loadImage(
            "https://res.cloudinary.com/deckgrsgn/image/upload/v1765487232/Desain_tanpa_judul__1_-removebg-preview_cl76vu.png",
            binding.imageIso)
        loadImage(
            "https://res.cloudinary.com/deckgrsgn/image/upload/v1765487231/Desain_tanpa_judul__2_-removebg-preview_tqhzzj.png",
            binding.kominfo
        )
        sliderOpening.init(this@MainActivity)
        binding.start.setOnClickListener {
            sliderOpening.stopAutoSlide()
            setFirstInstall(false)
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
    }
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001) {
            if (arePermissionsGranted(this)) {
                cekSession()
            } else {
                showToast(
                    "Mohon izinkan semua akses",
                    false
                )
            }
        }
    }
}