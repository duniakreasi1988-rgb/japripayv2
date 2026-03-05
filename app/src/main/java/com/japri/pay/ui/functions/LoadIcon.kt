package com.japri.pay.ui.functions

import android.content.Context
import android.content.Intent
import android.view.View
import androidx.core.net.toUri
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.japri.pay.api.cekTransaction
import com.japri.pay.api.getConfig
import com.japri.pay.databinding.IconHomeBinding
import com.japri.pay.libs.getCodeMember
import com.japri.pay.libs.isLogin
import com.japri.pay.libs.loadImage
import com.japri.pay.libs.showToast
import com.japri.pay.ui.activity.AuthActivity
import com.japri.pay.ui.activity.CommingSoonActivity
import com.japri.pay.ui.activity.JapriAppActivity
import kotlinx.coroutines.launch

class LoadIcon(root: View,private val lifecycleOwner: LifecycleOwner) {
    private val binding = IconHomeBinding.bind(root)
    fun initIcon(context: Context){
        val isLoggedIn = context.isLogin()
        context.loadImage(
            "https://res.cloudinary.com/deckgrsgn/image/upload/v1765861834/lawyer_fazded.png",
            binding.imgLaw,
        )
        context.loadImage(
            "https://res.cloudinary.com/deckgrsgn/image/upload/v1765861833/pulsa_n58wj1.png",
            binding.imgPulsa,
        )
        context.loadImage(
            "https://res.cloudinary.com/deckgrsgn/image/upload/v1765861832/jekma_l9qyqw.png",
            binding.imgJeck,
        )
        context.loadImage(
            "https://res.cloudinary.com/deckgrsgn/image/upload/v1765861835/villa_ozgdye.png",
            binding.imgMall,
        )
        context.loadImage(
            "https://res.cloudinary.com/deckgrsgn/image/upload/v1765861834/edu_whri2u.png",
            binding.imgEducation,
        )
        binding.lnPulsa.setOnClickListener {
            openActivity(isLoggedIn,context,JapriAppActivity::class.java) {

            }
        }
        binding.lnVoucher.setOnClickListener {
            lifecycleOwner.lifecycleScope.launch {
                val data = getConfig().getJSONObject("data")
                var url: String
                if (isLoggedIn) {
                    url = data.getString("advokat")+"?reff="+context.getCodeMember()
                } else {
                    url = data.getString("advokat")
                }
                val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
        }
        binding.lnOjeg.setOnClickListener {
            openActivity(isLoggedIn,context,CommingSoonActivity::class.java) {
            }
        }
        binding.lnJapriMall.setOnClickListener {
            lifecycleOwner.lifecycleScope.launch {
                val data = getConfig().getJSONObject("data")
                var url: String
                if (isLoggedIn) {
                    url = data.getString("vila")+"?reff="+context.getCodeMember()
                } else {
                    url = data.getString("vila")
                }
                val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
        }
        binding.lnLainnya.setOnClickListener {
            lifecycleOwner.lifecycleScope.launch {
                val data = getConfig().getJSONObject("data")
                if (isLoggedIn) {
                    val json = cekTransaction()
                    if(json.getBoolean("success")){
                        val url = data.getString("education")+"?reff="+context.getCodeMember()
                        val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    }else{
                        context.showToast(json.getString("message"),false)
                    }
                } else {
                    context.showToast("Silahkan login terlebih dahulu",false)
                }

            }
        }

    }
    fun openActivity(isLoggedIn:Boolean, context: Context, cls: Class<*>, intentConfig: (Intent.() -> Unit)? = null) {
        val intent = Intent(context, if (isLoggedIn) cls else AuthActivity::class.java)
        intentConfig?.invoke(intent)
        context.startActivity(intent)
    }

}