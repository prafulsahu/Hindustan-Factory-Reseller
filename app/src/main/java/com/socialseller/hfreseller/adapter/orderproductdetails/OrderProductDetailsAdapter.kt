package com.socialseller.hfreseller.adapter.orderproductdetails

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.orderedproductdetails.OrderVariant
import com.socialseller.hfreseller.databinding.OrderProductDetailsItemBinding

class OrderProductDetailsAdapter(
    private val orderVariants: List<OrderVariant>
) : RecyclerView.Adapter<OrderProductDetailsAdapter.OrderProductDetailsViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderProductDetailsViewHolder {
        val binding = OrderProductDetailsItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return OrderProductDetailsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderProductDetailsViewHolder, position: Int) {
        val item = orderVariants[position]

        with(holder.binding) {
            // Product Name
            tvProductName.text = item.variant.product.name

            // Variant
            tvVariant.text = "Variant: ${item.variant.name}"

            // Quantity
            tvQuantity.text = "Quantity: ${item.quantity} Item"

            // Price
            tvPrice.text = "₹${item.variant.reselling_price}"

            // Selected Size
            tvSize.text = "Selected Size: ${item.selectedSize}"

            // Product Image (ThumbnailId → URL mapping)
            Glide.with(imgProduct.context)
                .load(R.drawable.image_1) // your backend URL
                .placeholder(R.drawable.image_1)
                .into(imgProduct)
        }
    }

    override fun getItemCount(): Int = orderVariants.size

    class OrderProductDetailsViewHolder(val binding: OrderProductDetailsItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    private fun getImageUrl(thumbnailId: Int): String {
        return "https://yourserver.com/images/$thumbnailId" // 🔹 Replace with actual API path
    }
}