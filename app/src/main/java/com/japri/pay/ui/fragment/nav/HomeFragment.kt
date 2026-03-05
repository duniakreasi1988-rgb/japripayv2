package com.japri.pay.ui.fragment.nav

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import android.widget.LinearLayout
import android.widget.TextView
import com.japri.pay.R
import com.japri.pay.api.laporanTransaction
import com.japri.pay.databinding.FragmentHomeBinding
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.getCodeMember
import com.japri.pay.shoppingCart.Cart
import com.japri.pay.shoppingCart.CartViewModel
import com.japri.pay.shoppingCart.createNewCart
import com.japri.pay.ui.activity.BonusActivity
import com.japri.pay.ui.activity.SearchingActivity
import com.japri.pay.ui.activity.ShoppingChartActivity
import com.japri.pay.ui.functions.HeaderHome
import com.japri.pay.ui.functions.LoadIcon
import com.japri.pay.ui.functions.ProductGeneral
import com.japri.pay.ui.functions.ProductRegular
import com.japri.pay.ui.functions.SliderHome
import kotlinx.coroutines.launch


class HomeFragment : Fragment() {
    private lateinit var context: Context
    private lateinit var binding: FragmentHomeBinding
    private lateinit var sliderHome : SliderHome
    private lateinit var productRegular: ProductRegular
    private lateinit var productGeneral: ProductGeneral
    private val cartVM: CartViewModel by viewModels()
    private lateinit var headerHome: HeaderHome
    private var cart: Cart? = null
    private lateinit var loadIcon: LoadIcon
    private var poinLabel: TextView? = null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        context = requireContext()
        headerHome = HeaderHome(binding.root)
        productRegular = ProductRegular(binding.root,binding.scrollView)
        productGeneral = ProductGeneral(binding.root)
        lifecycleScope.launch {
            cart = createNewCart(context, context.getCodeMember())

            headerHome.initHeader(
                lifecycleOwner = this@HomeFragment,
                context = context,
                cartVM = cartVM,
                invoice = cart!!.invoice,
                onSearchClicked = {
                    openSearch()
                },
                onCartClicked = {
                    openCart()
                }
            )
        }
        loadIcon = LoadIcon(binding.root,this)
        sliderHome = SliderHome(context, binding.sayuran, this)
        sliderHome.init()
        productRegular.init(launcher,context,this)
        productGeneral.init(launcher,context,this)
        loadIcon.initIcon(context)

        poinLabel = binding.root.findViewById(R.id.label_poin)
        val lnPoin = binding.root.findViewById<LinearLayout>(R.id.ln_poin)
        lnPoin?.setOnClickListener {
            startActivity(Intent(requireContext(), BonusActivity::class.java))
        }

        refreshPoinSummary()
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        refreshPoinSummary()
    }

    private fun refreshPoinSummary() {
        lifecycleScope.launch {
            val response = laporanTransaction("6", context.getCodeMember())
            if (!response.optBoolean("success", false)) {
                poinLabel?.text = "Claim sekarang"
                return@launch
            }
            val data = response.optJSONArray("data")
            var available = 0
            for (i in 0 until (data?.length() ?: 0)) {
                val item = data?.optJSONObject(i) ?: continue
                if (item.optInt("status", 0) == 1) {
                    available += item.optInt("price", item.optInt("sale", 0))
                }
            }
            poinLabel?.text = if (available > 0) {
                "Available ${formatRupiah(available.toString())}"
            } else {
                "Claim sekarang"
            }
        }
    }
    private val launcher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val updated = result.data?.getBooleanExtra("cart_updated", false) ?: false
                if (updated) {
                    lifecycleScope.launch {
                        headerHome.updateCart(this@HomeFragment, context, cartVM, cart!!.invoice)
                    }
                }
            }
        }
    fun openSearch(){
        val intent = Intent(requireContext(), SearchingActivity::class.java)
        launcher.launch(intent)
    }
    fun openCart(){
        val intent = Intent(requireContext(), ShoppingChartActivity::class.java)
        launcher.launch(intent)
    }
}
