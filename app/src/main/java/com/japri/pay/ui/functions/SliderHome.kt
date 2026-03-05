package com.japri.pay.ui.functions

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.MarginPageTransformer
import androidx.viewpager2.widget.ViewPager2
import com.japri.pay.adapter.SliderHomeAdapter
import com.japri.pay.api.sliderHome
import com.japri.pay.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

class SliderHome(
    context: Context,
    viewPager2: ViewPager2,
    private val lifecycleOwner: LifecycleOwner
) {
    private val myContext = context
    private val viewPager = viewPager2
    val sliderItems = mutableListOf<Map<String, String>>()
    var isLoading = false
    private var runnable: Runnable? = null
    private var currentPage = 1
    private val handler = Handler(Looper.getMainLooper())
    private var sliderAdapter: SliderHomeAdapter? = null

    fun init(){
        lifecycleOwner.lifecycleScope.launch {
            try {
                val response = sliderHome()
                val data = response.getJSONArray("data")
                Log.d("listSayuran", data.toString())
                val sliderItemsHome = mutableListOf<Map<String, String>>()
                for (i in 0 until data.length()) {
                    val item = data.getJSONObject(i)
                    sliderItemsHome.add(
                        mapOf(
                            "image" to item.getString("images"),
                            "link" to item.getString("title")
                        )
                    )
                }
                if (sliderItemsHome.size < 2) return@launch
                sliderItems.add(sliderItemsHome.last())
                sliderItems.addAll(sliderItemsHome)
                sliderItems.add(sliderItemsHome.first())
                isLoading = false
                sliderAdapter = SliderHomeAdapter(sliderItems, myContext)
                viewPager.apply {
                    adapter = sliderAdapter
                    offscreenPageLimit = 2
                    setPageTransformer(MarginPageTransformer(5))
                    setCurrentItem(1, false)
                    registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                        override fun onPageSelected(position: Int) {
                            currentPage = position
                        }

                        override fun onPageScrollStateChanged(state: Int) {
                            if (state == ViewPager2.SCROLL_STATE_IDLE) {
                                when (currentPage) {
                                    sliderItems.size - 1 -> setCurrentItem(1, false)
                                    0 -> setCurrentItem(sliderItems.size - 2, false)
                                }
                            }
                        }
                    })
                }
                startAutoSlide()
            }catch (e: Exception){
                Log.d("listSayuran", e.toString())
            }
        }
    }
    fun startAutoSlide() {
        runnable = object : Runnable {
            override fun run() {
                val count = sliderAdapter?.itemCount ?: 0
                if (count == 0) return
                currentPage = if (currentPage < count - 1) currentPage + 1 else 0
                viewPager.setCurrentItem(currentPage, true)
                handler.postDelayed(this, 3500)
            }
        }
        handler.postDelayed(runnable!!, 3500)
    }
    fun stopAutoSlide(){
        runnable?.let {
            handler.removeCallbacks(it)
        }
    }
}