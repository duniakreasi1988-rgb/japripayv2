package com.japri.pay.ui.fragment.topbar

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.japri.pay.BuildConfig
import com.japri.pay.api.getMember
import com.japri.pay.databinding.FragmentCardBinding
import com.japri.pay.libs.encrypt
import com.japri.pay.libs.imageProfile
import com.japri.pay.libs.loadImage
import com.japri.pay.libs.showToast
import kotlinx.coroutines.launch

class CardFragment : Fragment() {
    private lateinit var binding: FragmentCardBinding
    private lateinit var myContext: Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCardBinding.inflate(inflater, container, false)
        binding.title.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val data = getMember(myContext)
            val member = data.getJSONObject("data")
            binding.name.text = member.getString("name")
            binding.phone.text = member.getString("phone")
            val urlReff = BuildConfig.HOST_URL + "reff/" + member.getString("reff")
            binding.referral.text = urlReff
            if(member.getString("foto") == "null"){
                myContext.loadImage(
                    imageProfile(),
                    binding.profileImage
                )
            }else{
                Glide
                    .with(myContext)
                    .load(member.getString("foto"))
                    .into(binding.profileImage)
            }
            binding.lnReferral.setOnClickListener {
                copyToClipboard(urlReff)
            }
            val qrData = member.getString("phone")+"#"+member.getString("name")+"#"+member.getString("reff")
            val ecncryptData = encrypt(qrData, "AesJapri2025")
            val urlQr =
                "https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=$ecncryptData"
            myContext.loadImage(urlQr,binding.qrcode)
        }
        return binding.root
    }
    fun copyToClipboard(text: CharSequence){
        val clipboard = myContext.getSystemService(Context.CLIPBOARD_SERVICE)
                as ClipboardManager
        val clip = ClipData.newPlainText("label",text)
        clipboard.setPrimaryClip(clip)
        myContext.showToast("Link Referral Berhasil Disalin",true)
    }
}