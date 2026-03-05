package com.japri.pay.ui.fragment.nav

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.japri.pay.BuildConfig
import com.japri.pay.R
import com.japri.pay.api.getConfig
import com.japri.pay.api.getMember
import com.japri.pay.api.getUpline
import com.japri.pay.api.logout
import com.japri.pay.databinding.FragmentProfilBinding
import com.japri.pay.libs.BiometricHelper
import com.japri.pay.libs.CacheUtils
import com.japri.pay.libs.CacheUtils.humanize
import com.japri.pay.libs.clearSession
import com.japri.pay.libs.getCodeMember
import com.japri.pay.libs.isLogin
import com.japri.pay.libs.loadImage
import com.japri.pay.libs.showToast
import com.japri.pay.ui.activity.AuthActivity
import com.japri.pay.ui.activity.BantuanActivity
import com.japri.pay.ui.activity.CommingSoonActivity
import com.japri.pay.ui.activity.EditProfilActivity
import com.japri.pay.ui.activity.HomeActivity
import com.japri.pay.ui.activity.WebsiteActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject


class ProfilFragment : Fragment() {
    private lateinit var binding: FragmentProfilBinding
    private var json = JSONObject()
    private lateinit var myContext : Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfilBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        lifecycleScope.launch {
            myContext = context ?: return@launch
            val conf = getConfig()
            json = conf.getJSONObject("data")
        }
        if (myContext.isLogin()) {
            binding.lnBiometrik.visibility = View.VISIBLE
            binding.btnLogin.visibility = View.GONE
            binding.btnLogout.visibility = View.VISIBLE
            binding.btnLogout.setOnClickListener {
                lifecycleScope.launch {
                    val res = logout(myContext)
                    if(res.getBoolean("success")){
                        myContext.clearSession()
                        myContext.showToast("Berhasil Logout", true)
                        (requireActivity() as HomeActivity).navigateToHome()
                    } else {
                        myContext.showToast(
                            res.optString("message", "Gagal logout"),
                            false
                        )
                    }

                }

            }
            loadData()
        } else {
            binding.btnLogout.visibility = View.GONE
            binding.btnLogin.visibility = View.VISIBLE
            binding.btnLogin.setOnClickListener {
                startActivity(Intent(context, AuthActivity::class.java))
            }
            binding.editProfil.setOnClickListener {
                myContext.showToast(
                    "Silahkan login terlebih dahulu",
                    false
                )
            }
            binding.keuangan.setOnClickListener {
                myContext.showToast("Silahkan login terlebih dahulu", false)
            }
            binding.callSponsor.setOnClickListener {
                myContext.showToast("Silahkan login terlebih dahulu", false)
            }
        }
        binding.pusatBantuan.setOnClickListener {
            startActivity(Intent(myContext, BantuanActivity::class.java))
        }
        binding.kebijakanPrivasi.setOnClickListener {
            val intent = Intent(myContext, WebsiteActivity::class.java)
            intent.putExtra("url", json.getString("privacy"))
            intent.putExtra("title", "Kebijakan Privasi")
            startActivity(intent)
        }
        binding.term.setOnClickListener {
            val intent = Intent(myContext, WebsiteActivity::class.java)
            intent.putExtra("url", json.getString("term"))
            intent.putExtra("title", "Syarat & Ketentuan")
            startActivity(intent)
        }
        biomatricState()
        return binding.root
    }
    @SuppressLint("SetTextI18n")
    fun loadData() {

        lifecycleScope.launch {
            myContext = context ?: return@launch
            val data = getMember(myContext)
            Log.d("dataMembers",data.toString())
            val member = data.getJSONObject("data")
            binding.name.text = member.getString("name")
            binding.uid.text = "UID : " + member.getString("reff")
            if (member.getString("foto") == "null") {
                myContext.loadImage(
                    "https://res.cloudinary.com/deckgrsgn/image/upload/v1765830242/user-icon-icon_1076610-59410_lh9cxv.png",
                    binding.profileImage
                )
            } else {
                Glide.with(myContext).load(member.getString("foto"))
                    .into(binding.profileImage)
            }
            binding.biometrik.setOnClickListener {
                // 1) device harus support biometrik
                if (!BiometricHelper.isAvailable(myContext)) {
                    myContext.showToast("Perangkat tidak mendukung biometrik / belum diaktifkan di sistem", false)
                    return@setOnClickListener
                }

                // 2) kalau SUDAH diaktifkan → nonaktifkan
                if (BiometricHelper.isEnabled(myContext)) {
                    BiometricHelper.disableBiometric(myContext)
                    myContext.showToast("Biometrik Dinonaktifkan", true)
                    biomatricState() // refresh icon
                    return@setOnClickListener
                }

                // 3) kalau BELUM diaktifkan → aktifkan (butuh codeMember dari sesi login normalmu)
                BiometricHelper.enableBiometric(
                    activity = requireActivity(),
                    codeMember = myContext.getCodeMember(),
                    onSuccess = {
                        myContext.showToast("Biometrik Diaktifkan", true)
                        biomatricState()
                    },
                    onError = {
                        myContext.showToast(it, false)
                    }
                )
            }
            binding.updateAddress.visibility = View.GONE
            val upllibe = getUpline(member.getString("upline"))
            if(upllibe.getBoolean("success")){
                val up = upllibe.getJSONObject("data")
                binding.callSponsor.setOnClickListener {
                    val pesan = "Halo Upline, saya butuh bantuan untuk aplikasi japripay"
                    val intent = Intent(Intent.ACTION_VIEW,
                        "https://wa.me/${up.getString("phone")}?text=${Uri.encode(pesan)}".toUri())
                    startActivity(intent)
                }
            }
            Log.d("cekUpline",upllibe.toString())

            binding.updateAddress.setOnClickListener {
                val intent = Intent(myContext, EditProfilActivity::class.java)
                intent.putExtra("type", "address")
                startActivity(intent)
            }

        }
        binding.editProfil.setOnClickListener {
            val intent = Intent(myContext, EditProfilActivity::class.java)
            activityLauncher.launch(intent)
        }
        binding.keuangan.setOnClickListener {
            val intent = Intent(myContext, CommingSoonActivity::class.java)
            activityLauncher.launch(intent)
        }

        lifecycleScope.launch {
            val stat = withContext(Dispatchers.IO) { CacheUtils.getCacheStat(myContext) }
            binding.hapusChace.text = "Hapus Chace : ${humanize(stat.bytes)}"
        }
        binding.hapusChace.setOnClickListener {
            clearNow(myContext)
        }
    }
    private fun refreshCacheSize(context: Context) {
        lifecycleScope.launch {
            val stat = withContext(Dispatchers.IO) { CacheUtils.getCacheStat(context) }
            binding.hapusChace.text = "Hapus Chace : ${humanize(stat.bytes)}"
        }
    }
    private fun clearNow(context: Context) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) { CacheUtils.clearCache(context) }
            refreshCacheSize(context)
        }
    }
    fun biomatricState() {
        if (BiometricHelper.isEnabled(myContext)) {
            binding.state.setImageResource(R.drawable.state_on)
        } else {
            binding.state.setImageResource(R.drawable.state_off)
        }
    }

    private val activityLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            loadData()
        }
    }
}
