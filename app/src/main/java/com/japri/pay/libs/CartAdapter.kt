package com.japri.pay.libs

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.japri.pay.R

import com.japri.pay.databinding.ItemCartProductBinding
import com.japri.pay.shoppingCart.CartProduct
import java.text.NumberFormat
import java.util.Locale

class CartAdapter(
    private val listener: OnCartAction
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    private val items = mutableListOf<CartProduct>()

    interface OnCartAction {
        fun onQtyChange(item: CartProduct, newQty: Int)
        fun onDelete(item: CartProduct)
        fun onChecked(item: CartProduct, isChecked: Boolean)
    }

    inner class CartViewHolder(
        val binding: ItemCartProductBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = items[position]

        with(holder.binding) {

            tvProductName.text = item.name
            tvProductPrice.text = formatRupiah(item.price.toString())
            tvQuantity.text = item.qty.toString()
            Glide.with(imgProduct.context)
                .load(item.images)
                .into(imgProduct)


            checkbox.setOnCheckedChangeListener(null)
            checkbox.isChecked = true

            checkbox.setOnCheckedChangeListener { _, isChecked ->
                listener.onChecked(item, isChecked)
            }

            btnPlus.setOnClickListener {
                listener.onQtyChange(item, item.qty + 1)
            }

            btnMinus.setOnClickListener {
                val newQty = item.qty - 1
                if (newQty > 0) {
                    listener.onQtyChange(item, newQty)
                } else {
                    listener.onDelete(item)
                }
            }

            btnDelete.setOnClickListener {
                listener.onDelete(item)
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun setData(data: List<CartProduct>) {
        items.clear()
        items.addAll(data)
        notifyDataSetChanged()
    }

    private fun formatRupiah(amount: Long): String {
        val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        return format.format(amount)
    }
}
