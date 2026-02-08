package com.socialseller.hfreseller.adapter.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.roomdatabase.entity.CartItems
import com.socialseller.hfreseller.databinding.ItemCartBinding

class CartAdapter(
    private var items: MutableList<CartItems>,
    private val onCartUpdated: (List<CartItems>) -> Unit,
    private var onItemRemoved: (CartItems) -> Unit,
    private var onQuantityChanged: (CartItems) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    inner class CartViewHolder(val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CartItems) {
            binding.tvProductName.text = item.productName
            binding.tvVariantName.text = "Variant : ${item.variantName}"
            binding.tvSize.text = "Size : ${item.selectedSize}"
            binding.tvProductPrice.text = "₹${item.sellingPrice} (+₹${item.shippingValue} shipping charge)"
            binding.tvQuantity.text = item.quantity.toString()

            Glide.with(binding.imgProduct.context)
                .load(item.imageUrl)
                .placeholder(R.drawable.img)
                .into(binding.imgProduct)

            binding.btnIncrease.setOnClickListener {
                item.quantity++
                notifyItemChanged(adapterPosition)
                onQuantityChanged(item) // ✅ update DB
                onCartUpdated(items)
            }

            binding.btnDecrease.setOnClickListener {
                if (item.quantity > 1) {
                    item.quantity--
                    notifyItemChanged(adapterPosition)
                    onQuantityChanged(item) // ✅ update DB
                    onCartUpdated(items)
                }
            }

            binding.btnRemove.setOnClickListener {
                val removedItem = items[adapterPosition]
                items.removeAt(adapterPosition)
                notifyItemRemoved(adapterPosition)
                onItemRemoved(removedItem) // Remove from Room DB
                onCartUpdated(items)       // Update summary UI
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun setItems(newItems: MutableList<CartItems>) {
        this.items = newItems
        notifyDataSetChanged()
    }
}
