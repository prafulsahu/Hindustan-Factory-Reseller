package com.socialseller.hfreseller.adapter.searchproduct

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RatingBar
import android.widget.TextView
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.searchproduct.Product

class ProductPagingAdapter(
    private val onItemClick: (Product) -> Unit
) : PagingDataAdapter<Product, ProductPagingAdapter.ProductViewHolder>(DiffCallback) {

    companion object DiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Product, newItem: Product) =
            oldItem == newItem
    }

    inner class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageProduct: ImageView = view.findViewById(R.id.imageProduct)
        val textProductName: TextView = view.findViewById(R.id.textProductName)
        val textPrice: TextView = view.findViewById(R.id.textPrice)
        val textRating: TextView = view.findViewById(R.id.textRating)
        val ratingBar: RatingBar = view.findViewById(R.id.ratingBar)
        val layoutColors: LinearLayout = view.findViewById(R.id.layoutColors)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product_with_color, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val item = getItem(position) ?: return

        holder.textProductName.text = item.name
        holder.textPrice.text = "₹${item.variants?.firstOrNull()?.price ?: "0"}"

        // Rating
        val rating = item.rating?.toFloatOrNull() ?: 0f
        holder.ratingBar.rating = rating
        holder.textRating.text = "(${rating})"

        // Load product thumbnail
        Glide.with(holder.itemView.context)
            .load(item.thumbnail?.url)
            .placeholder(R.drawable.img_1)
            .into(holder.imageProduct)


        holder.itemView.setOnClickListener { onItemClick(item) }
    }
}
