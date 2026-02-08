package com.socialseller.hfreseller.adapter.myorder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.myorder.OrderData
import com.socialseller.hfreseller.databinding.MyOrderItemBinding
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class MyOrdersAdapter(
    private val orders: List<OrderData>,
    private val onItemClick: (OrderData) -> Unit
) : RecyclerView.Adapter<MyOrdersAdapter.MyOrderViewHolder>() {

    inner class MyOrderViewHolder(val binding: MyOrderItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyOrderViewHolder {
        val binding = MyOrderItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MyOrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyOrderViewHolder, position: Int) {
        val order = orders[position]
        val variant = order.orderVariants.firstOrNull()

        with(holder.binding) {
            tvOrderId.text = "#${order.slug}"
            tvDate.text = formatOrderDate(order.createdAt) // format date as needed
            tvProductName.text = variant?.variant?.product?.name ?: ""
            tvVariant.text = "Variant: ${variant?.variant?.name ?: ""}"
            tvQuantity.text = "Quantity: ${variant?.quantity ?: 0} Item"
            tvPrice.text = "₹${variant?.price ?: order.price}"
            tvPaymentMode.text = order.payment_mode

            root.setOnClickListener { onItemClick(order) }


            Glide.with(imgProduct.context)
                .load(variant?.variant?.product?.thumbnail?.url)
                .placeholder(R.drawable.ic_launcher_background)
                .into(imgProduct)
        }
    }

    override fun getItemCount() = orders.size

    fun formatOrderDate(isoDate: String): String {
        return try {
            // Parse ISO8601 UTC format
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            parser.timeZone = TimeZone.getTimeZone("UTC")

            val date = parser.parse(isoDate)

            // Format into desired output
            val formatter = SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault())
            formatter.timeZone = TimeZone.getDefault() // convert to local time
            formatter.format(date!!)
        } catch (e: Exception) {
            isoDate // fallback (return original if parsing fails)
        }
    }
}
