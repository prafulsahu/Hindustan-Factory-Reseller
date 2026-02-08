package com.socialseller.hfreseller.adapter.youmaylike

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.youmaylike.ProductYouMayLike
import com.socialseller.hfreseller.databinding.ItemYouMayLikeBinding

class ProductYouMayLikeAdapter(
    private val items: List<ProductYouMayLike>,
    private val onItemClick: (ProductYouMayLike) -> Unit
) : RecyclerView.Adapter<ProductYouMayLikeAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(val binding: ItemYouMayLikeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(product: ProductYouMayLike) {
            binding.tvProductName.text = product.name
            binding.tvBrand.text = product.brand
            binding.tvPrice.text = "₹${product.price}"
            binding.ratingBar.rating = product.rating
            binding.tvReviewCount.text = "(${product.totalReviews})"

            // Show/hide "NEW" badge
            binding.tvNewBadge.visibility = if (product.isNew) View.VISIBLE else View.GONE

            // Load image
            Glide.with(binding.imageProduct.context)
                .load(product.imageUrl)
                .placeholder(R.drawable.img)
                .into(binding.imageProduct)

            // Favorite
            binding.btnFavorite.setImageResource(
                if (product.isFavorite) R.drawable.favorite_filled
                else R.drawable.favorite_24px
            )

            binding.btnFavorite.setOnClickListener {
                product.isFavorite = !product.isFavorite
                notifyItemChanged(adapterPosition)
            }
            itemView.setOnClickListener { onItemClick(product) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemYouMayLikeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}
