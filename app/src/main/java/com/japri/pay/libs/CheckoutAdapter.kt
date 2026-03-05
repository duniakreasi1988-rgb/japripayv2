package com.japri.pay.libs

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.japri.pay.databinding.ItemCheckoutSellerBinding
import com.japri.pay.shoppingCart.CartSeller

class CheckoutAdapter(
    private val onCourierClick: (CartSeller) -> Unit, context: Context
) : RecyclerView.Adapter<CheckoutAdapter.SellerVH>() {

    private var sellers = emptyList<CartSeller>()
    val myContext = context
    inner class SellerVH(val binding: ItemCheckoutSellerBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SellerVH {
        val binding = ItemCheckoutSellerBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SellerVH(binding)
    }

    override fun onBindViewHolder(holder: SellerVH, position: Int) {
        val seller = sellers[position]
        val isDigitalSeller = seller.courier.equals("DIGITAL_PRODUCT", ignoreCase = true)

        with(holder.binding) {
            tvShopName.text = seller.name
            tvCourier.text = if (isDigitalSeller) {
                "Produk Digital"
            } else {
                seller.courier.takeIf { it.isNotBlank() } ?: "Pilih Kurir"
            }
            tvShipping.text = if (isDigitalSeller) "Tidak perlu ongkir" else formatRupiah(seller.shipping_cost.toString())

            btnCourier.setOnClickListener {
                if (!isDigitalSeller) onCourierClick(seller)
            }
            btnCourier.visibility = if (isDigitalSeller) android.view.View.GONE else android.view.View.VISIBLE

            rvProducts.layoutManager = LinearLayoutManager(
                rvProducts.context,
                LinearLayoutManager.VERTICAL,
                false
            )

            rvProducts.adapter = CheckoutProductAdapter(seller.products,myContext)
        }
    }

    override fun getItemCount() = sellers.size

    fun submit(list: List<CartSeller>) {
        sellers = list
        notifyDataSetChanged()
    }
}

