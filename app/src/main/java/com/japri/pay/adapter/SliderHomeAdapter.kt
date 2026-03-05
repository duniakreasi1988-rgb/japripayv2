package com.japri.pay.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.japri.pay.databinding.ItemSliderHomeBinding
import com.japri.pay.libs.loadImage
import com.japri.pay.ui.activity.SayuranActivity

class SliderHomeAdapter(private val items: List<Map<String, String>>,
                           private val context: Context
) :
    RecyclerView.Adapter<SliderHomeAdapter.SliderViewHolder>() {
    inner class SliderViewHolder(private val binding: ItemSliderHomeBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Map<String, String>) {
            context.loadImage(
                item["image"].toString(),
                binding.image,
                isCircle = true
            )

            binding.image.setOnClickListener {
                val category = item["link"]
                val intent = Intent(context, SayuranActivity::class.java)
                intent.putExtra("category", category)
                context.startActivity(intent)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SliderViewHolder {
        val binding = ItemSliderHomeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SliderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SliderViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}