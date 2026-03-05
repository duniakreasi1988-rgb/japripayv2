package com.japri.pay.ui.fragment.japri

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.japri.pay.R
import com.japri.pay.api.getCategory
import com.japri.pay.api.getConfig
import com.japri.pay.api.getMember
import com.japri.pay.databinding.FragmentHomeJapriBinding
import com.japri.pay.databinding.ItemCategoryBinding
import com.japri.pay.databinding.ItemNewsBinding
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.collapse
import com.japri.pay.libs.expand
import com.japri.pay.libs.formatIso
import com.japri.pay.libs.formatRupiah
import com.japri.pay.libs.getCodeMember
import com.japri.pay.libs.imageProtect
import com.japri.pay.libs.loadImage
import com.japri.pay.libs.rotateArrow
import com.japri.pay.ui.activity.PascabayarActivity
import com.japri.pay.ui.activity.PrabayarActivity
import com.japri.pay.ui.activity.TopBarActivity
import com.japri.pay.ui.functions.SliderHomeJapri
import kotlinx.coroutines.launch
import java.net.URI


class HomeJapriFragment : Fragment() {
    private lateinit var binding: FragmentHomeJapriBinding
    private var isExpanded = false
    var isShowBalance = false
    var isLoadings = false
    private lateinit var categoryAdapter : BaseAdapter<ItemCategoryBinding>
    private lateinit var newsAdapter : BaseAdapter<ItemNewsBinding>
    private lateinit var sliderHomeJapri: SliderHomeJapri
    private lateinit var context: Context
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeJapriBinding.inflate(inflater, container, false)
        context = requireContext()

        binding.header.setOnClickListener {
            toggleAccordion()
        }
        sliderHomeJapri = SliderHomeJapri(
            context,
            binding.viewPager,
            this
        )
        sliderHomeJapri.init()
        lifecycleScope.launch {
            val data = getMember(context)
            val member = data.getJSONObject("data")
            binding.name.text = member.getString("name")
            if(member.getString("foto")== "null"){
                context.loadImage(
                    imageProtect(),
                    binding.profileImage
                )
            }else{
                Glide
                    .with(context)
                    .load(member.getString("foto"))
                    .into(binding.profileImage)
            }
        }
        binding.show.setOnClickListener {
            isShowBalance = !isShowBalance
            if(isShowBalance){
                lifecycleScope.launch {
                    val data = getMember(context)
                    val member = data.getJSONObject("data")
                    binding.balance.text = formatRupiah(member.getString("sososo"))
                    binding.show.setImageResource(R.drawable.ic_show)
                }
            }else{
                binding.balance.text = "********"
                binding.show.setImageResource(R.drawable.ic_hide)
            }
        }
        binding.lnTopup.setOnClickListener {
            val intent = Intent(context, TopBarActivity::class.java)
            intent.putExtra("type", "topup")
            startActivity(intent)
        }
        binding.lnCard.setOnClickListener {
            val intent = Intent(context, TopBarActivity::class.java)
            intent.putExtra("type", "card")
            startActivity(intent)
        }
        binding.lnTransfer.setOnClickListener {
            val intent = Intent(context, TopBarActivity::class.java)
            intent.putExtra("type", "transfer")
            startActivity(intent)
        }
        binding.lnKeluarga.setOnClickListener {
            val intent = Intent(context, TopBarActivity::class.java)
            intent.putExtra("type", "keluarga")
            startActivity(intent)
        }
        binding.lnPascaPln.setOnClickListener {
            val intent = Intent(context, PascabayarActivity::class.java)
            intent.putExtra("type", "PLN PASCABAYAR")
            startActivity(intent)
        }
        binding.lnPascaPdam.setOnClickListener {
            val intent = Intent(context, PascabayarActivity::class.java)
            intent.putExtra("type", "PDAM")
            startActivity(intent)
        }
        binding.lnPascaBpjs.setOnClickListener {
            val intent = Intent(context, PascabayarActivity::class.java)
            intent.putExtra("type", "BPJS KESEHATAN")
            startActivity(intent)
        }
        binding.lnPascaInternet.setOnClickListener {
            val intent = Intent(context, PascabayarActivity::class.java)
            intent.putExtra("type", "INTERNET PASCABAYAR")
            startActivity(intent)
        }
        binding.lnPascaPbb.setOnClickListener {
            val intent = Intent(context, PascabayarActivity::class.java)
            intent.putExtra("type", "PBB")
            startActivity(intent)
        }
        binding.lnPascaGas.setOnClickListener {
            val intent = Intent(context, PascabayarActivity::class.java)
            intent.putExtra("type", "GAS NEGARA")
            startActivity(intent)
        }
        binding.lnPascaHp.setOnClickListener {
            val intent = Intent(context, PascabayarActivity::class.java)
            intent.putExtra("type", "HP PASCABAYAR")
            startActivity(intent)
        }
        binding.lnPascaTagihan.setOnClickListener {
            val intent = Intent(context, PascabayarActivity::class.java)
            intent.putExtra("type", "MULTIFINANCE")
            startActivity(intent)
        }
        newsAdapter = BaseAdapter(
            items = listOf(),
            inflate = ItemNewsBinding::inflate,
            bind = {binding,item->
                val fullUrl = item.getString("url")
                val uri = URI(fullUrl)
                context.loadImage(
                    item.getString("thumbnail"),
                    binding.image,
                    true)
                binding.date.text = item.getString("created_at")
                binding.title.text = item.getString("title")
                binding.description.text = item.getString("category_name")
                binding.url.text = uri.host
            }
        )
        newsAdapter.onItemClick ={item, viewHolder ->
            val url = item.getString("url")+"?reff="+context.getCodeMember()
            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        }

        isLoadings = true
        binding.listShimmerNews.apply {
            layoutManager = LinearLayoutManager(
                context,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            showShimmerAdapter()
        }
        lifecycleScope.launch {
            val cont = getConfig().getJSONObject("data")
            val linkNews = cont.optString("link_news", "")
            val data = getCategory(linkNews)
            val items = data.getJSONArray("data")
            newsAdapter.updateDataFromJsonArray(items)
        }
        isLoadings = false
        binding.listShimmerNews.visibility = GONE
        binding.listNews.apply {
            layoutManager = LinearLayoutManager(
                context,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = newsAdapter
        }
        binding.lnPulsa.setOnClickListener {
            val intent = Intent(context, PrabayarActivity::class.java)
            intent.putExtra("type", "pulsa")
            startActivity(intent)
        }
        binding.lnData.setOnClickListener {
            val intent = Intent(context, PrabayarActivity::class.java)
            intent.putExtra("type", "data")
            startActivity(intent)
        }
        binding.lnTokenPln.setOnClickListener {
            val intent = Intent(context, PrabayarActivity::class.java)
            intent.putExtra("type", "token")
            startActivity(intent)
        }
        binding.lnMoney.setOnClickListener {
            val intent = Intent(context, PrabayarActivity::class.java)
            intent.putExtra("type", "money")
            startActivity(intent)
        }
        return binding.root
    }
    private fun toggleAccordion() {
        if (isExpanded) {
            collapse(binding.contentLayout)
            rotateArrow(binding.arrowIcon, 180f, 0f)
        } else {
            expand(binding.contentLayout)
            rotateArrow(binding.arrowIcon, 0f, 180f)
        }
        isExpanded = !isExpanded
    }
    override fun onStop() {
        sliderHomeJapri.stopAutoSlide()
        super.onStop()
    }
}