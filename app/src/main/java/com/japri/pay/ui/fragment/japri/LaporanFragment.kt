package com.japri.pay.ui.fragment.japri

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.tabs.TabLayout
import com.japri.pay.R
import com.japri.pay.databinding.FragmentLaporanBinding
import com.japri.pay.ui.fragment.laporan.LaporanBonusFragment
import com.japri.pay.ui.fragment.laporan.LaporanPascaFragment
import com.japri.pay.ui.fragment.laporan.LaporanPrabayarFragment
import com.japri.pay.ui.fragment.laporan.LaporanTopupFragment


class LaporanFragment : Fragment() {
    private lateinit var binding: FragmentLaporanBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentLaporanBinding.inflate(inflater, container, false)
        loadFragment(LaporanPrabayarFragment())
        binding.tabLayout.apply {
            addTab(newTab().setText("Prabayar"))
            addTab(newTab().setText("Pasca"))
            addTab(newTab().setText("TopUp"))
            addTab(newTab().setText("Bonus"))

            addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab?) {
                    when (tab?.position) {
                        0 -> loadFragment(LaporanPrabayarFragment())
                        1 -> loadFragment(LaporanPascaFragment())
                        2 -> loadFragment(LaporanTopupFragment())
                        3 -> loadFragment(LaporanBonusFragment())
                    }
                }

                override fun onTabUnselected(tab: TabLayout.Tab?) {}
                override fun onTabReselected(tab: TabLayout.Tab?) {}
            })
        }
        return binding.root
    }
    private fun loadFragment(fragment: Fragment) {
        childFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

}
