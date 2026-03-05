package com.japri.pay.ui.functions

import android.content.Context
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.japri.pay.R
import com.japri.pay.api.showSliderOpening
import com.japri.pay.databinding.ItemSliderOpeningBinding
import com.japri.pay.databinding.ToastBinding
import com.japri.pay.libs.BaseAdapter
import com.japri.pay.libs.loadImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Suppress("DEPRECATION")
class SliderOpening(
    context: Context,
    viewPager: ViewPager2,
    linearLayout: LinearLayout,
    private val lifecycleOwner: LifecycleOwner
) {
    private lateinit var dots: Array<ImageView?>
    private lateinit var baseAdapter: BaseAdapter<ItemSliderOpeningBinding>
    private var sliderJob: Job? = null
    private var isSliderRunning = true
    private var myContext = context
    private var viewPagers = viewPager
    private var linearLayouts = linearLayout
    fun init(context: Context) {
        baseAdapter = BaseAdapter(
            items = mutableListOf(),
            inflate = ItemSliderOpeningBinding::inflate,
            bind = { binding, item ->
                binding.title.text = item.getString("title")
                binding.subTitle.text = item.getString("description")
                myContext.loadImage(
                    item.getString("images"),
                    binding.images,
                    isCircleTop = false,
                    isCircle = false
                )
            }
        )
        loadData(context)

    }

    fun loadData(context: Context) {
        lifecycleOwner.lifecycleScope.launch {
            val response = showSliderOpening()
            if (response.getBoolean("success")) {
                val data = response.getJSONArray("data")
                Log.d("resposneApi", data.toString())
                baseAdapter.updateDataFromJsonArray(data)
                viewPagers.adapter = baseAdapter
                setupDotsIndicator(data.length())
                setCurrentDot(0)
                viewPagers.registerOnPageChangeCallback(
                    object : ViewPager2.OnPageChangeCallback() {
                        override fun onPageSelected(position: Int) {
                            setCurrentDot(position)
                        }
                    }
                )
                startAutoSlide()
            }else{
                showToast(context ,response.getString("message"), false)
            }
        }
    }

    private fun setupDotsIndicator(count: Int) {
        dots = arrayOfNulls(count)
        linearLayouts.removeAllViews()

        for (i in 0 until count) {
            dots[i] = ImageView(myContext).apply {
                setImageDrawable(
                    ContextCompat.getDrawable(
                        myContext,
                        R.drawable.dot_inactive
                    )
                )
                val params = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(8, 0, 8, 0)
                layoutParams = params
            }
            linearLayouts.addView(dots[i])
        }
    }

    private fun setCurrentDot(index: Int) {
        for (i in dots.indices) {
            dots[i]?.setImageDrawable(
                ContextCompat.getDrawable(
                    myContext,
                    if (i == index) R.drawable.dot_active else R.drawable.dot_inactive
                )
            )
        }
    }

    private fun startAutoSlide() {
        sliderJob?.cancel() // cancel jika sebelumnya ada
        sliderJob = lifecycleOwner.lifecycleScope.launch {
            while (isSliderRunning) {
                delay(5000L)
                val count = baseAdapter.itemCount
                val nextItem = (viewPagers.currentItem + 1) % count
                withContext(Dispatchers.Main) {
                    viewPagers.setCurrentItem(nextItem, true)
                }
            }
        }
    }
    fun stopAutoSlide() {
        isSliderRunning = false
        sliderJob?.cancel()
    }
    fun showToast(context: Context, message: String,isSuccess: Boolean) {
        val binding = ToastBinding.inflate(LayoutInflater.from(context))
        binding.message.text = message
        if (isSuccess) {
            binding.icon.setImageResource(R.drawable.ic_success)
            binding.content.background = ContextCompat.getDrawable(context, R.drawable.toast_success)
        } else {
            binding.icon.setImageResource(R.drawable.ic_error)
            binding.content.background = ContextCompat.getDrawable(context, R.drawable.toast_error)
        }

        Toast(context).apply {
            duration = Toast.LENGTH_LONG
            view = binding.root
            setGravity(Gravity.TOP, 0, 100)
            show()
        }
    }
}