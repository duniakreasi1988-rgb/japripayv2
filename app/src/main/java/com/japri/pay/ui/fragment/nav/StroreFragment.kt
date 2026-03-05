package com.japri.pay.ui.fragment.nav

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.google.android.material.tabs.TabLayout
import com.japri.pay.BuildConfig
import com.japri.pay.R
import com.japri.pay.api.getMember
import com.japri.pay.databinding.FragmentStroreBinding
import com.japri.pay.libs.imageProtect
import com.japri.pay.libs.isLogin
import com.japri.pay.libs.loadImage
import com.japri.pay.ui.activity.AuthActivity
import com.japri.pay.ui.activity.HomeActivity
import com.japri.pay.ui.activity.UpgradeActivity
import com.japri.pay.ui.fragment.store.AddProductFragment
import com.japri.pay.ui.fragment.store.BalanceStoreFragment
import com.japri.pay.ui.fragment.store.OrderStoreFragment
import kotlinx.coroutines.launch


class StroreFragment : Fragment() {
    private lateinit var binding : FragmentStroreBinding
    private lateinit var myContext: Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentStroreBinding.inflate(inflater, container, false)
        myContext = context ?: return binding.root
        binding.back.setOnClickListener {
            (requireActivity() as HomeActivity).navigateToHome()
        }
        if(myContext.isLogin()){
            binding.lnLogin.visibility = View.GONE
            lifecycleScope.launch {
                val user = getMember(myContext)
                val data = user.getJSONObject("data")
                if(data.getInt("type") == 0){
                    binding.lnUpgrade.visibility = View.VISIBLE
                    binding.btnUpgrade.setOnClickListener {
                        requireActivity().startActivity(Intent(myContext, UpgradeActivity::class.java))
                    }
                }else{
                    loadFragment(AddProductFragment())
                    binding.tabLayout.apply {
                        removeAllTabs()
                        addTab(newTab().setText("Produk"))
                        addTab(newTab().setText("Orderan"))
                        addTab(newTab().setText("Keuangan"))
                        tabMode = TabLayout.MODE_FIXED
                        addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                            override fun onTabSelected(tab: TabLayout.Tab?) {
                                when (tab?.position) {
                                    0 -> loadFragment(AddProductFragment())
                                    1 -> loadFragment(OrderStoreFragment())
                                    2 -> loadFragment(BalanceStoreFragment())
                                }
                            }
                            override fun onTabUnselected(tab: TabLayout.Tab?) {}
                            override fun onTabReselected(tab: TabLayout.Tab?) {}
                        })
                    }
                }
            }

        }else{
            binding.lnLogin.visibility = View.VISIBLE
            myContext.loadImage(imageProtect(),binding.imgProtected,false)
            binding.btnLogin.setOnClickListener {
                requireActivity().startActivity(Intent(myContext, AuthActivity::class.java))
            }
        }
        return binding.root
    }
    private fun loadFragment(fragment: Fragment) {
        childFragmentManager.beginTransaction()
            .replace(R.id.frame_store, fragment)
            .commit()
    }
}
