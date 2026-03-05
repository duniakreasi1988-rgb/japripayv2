package com.japri.pay.libs

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.japri.pay.R
import com.japri.pay.shoppingCart.CartProduct
import com.japri.pay.databinding.ItemCheckoutProductBinding

class CheckoutProductAdapter(
    private val items: List<CartProduct>, context: Context
) : RecyclerView.Adapter<CheckoutProductAdapter.VH>() {

    inner class VH(val binding: ItemCheckoutProductBinding)
        : RecyclerView.ViewHolder(binding.root)
    val myContext = context
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemCheckoutProductBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        with(holder.binding) {
            tvName.text = item.name
            tvQty.text = "x ${item.qty}"
            tvPrice.text = formatRupiah(item.price.toString())
            myContext.loadImage(item.images, imgProduct, isCircle = true)
        }
    }

    override fun getItemCount() = items.size
}
