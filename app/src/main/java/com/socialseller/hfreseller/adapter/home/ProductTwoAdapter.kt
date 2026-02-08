package com.socialseller.hfreseller.adapter.home


import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.Product
import com.socialseller.hfreseller.data.model.ProductVariant
import com.socialseller.hfreseller.databinding.ItemProductWithColorTwoBinding
import androidx.core.graphics.toColorInt

class ProductTwoAdapter(
    private val products: List<Product>,
    private val onItemClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductTwoAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(val binding: ItemProductWithColorTwoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            var selectedIndex: Int? = null

            // Base product info
            binding.textProductName.text = product.name
            binding.textPrice.text = "₹${product.price}"
            binding.textRating.text = "(${product.rating})"
            binding.imageFavorite.setImageResource(
                if (product.isFavorite) R.drawable.favorite_filled else R.drawable.favorite_24px
            )

            if (product.rating.equals("null", true)) {
                binding.ratingBar.rating = 0f
                binding.textRating.text = "(0)"
            }else{
                binding.textRating.text = "(${product.rating})"
                binding.ratingBar.rating = product.rating.toFloat()
            }

            binding.root.setOnClickListener { onItemClick(product) }

            // Set initial imageThumbnail
//            binding.imageProduct.setImageResource(product.imageThumbnail)
            Glide.with(binding.root.context).load(product.imageThumbnail).into(binding.imageProduct)

            // Handle variants
            if (product.variants.isNullOrEmpty()) {
                // No variants → hide color options
                binding.colorScrollView.visibility = View.GONE
            } else {
                binding.colorScrollView.visibility = View.VISIBLE
                binding.layoutColors.removeAllViews()

                product.variants.forEachIndexed { index, variant ->
                    val context = binding.root.context

                    val wrapper = FrameLayout(context).apply {
                        layoutParams = LinearLayout.LayoutParams(48, 48).apply {
                            marginEnd = 12
                        }
                        background = ContextCompat.getDrawable(
                            context,
                            if (index == selectedIndex) R.drawable.bg_color_selected
                            else R.drawable.bg_color_unselected
                        )
                    }

                    val colorView = View(context).apply {
                        layoutParams = FrameLayout.LayoutParams(36, 36, Gravity.CENTER)
                        background = getColorDrawableFromHex(context, variant.colorHexCode)
                        setOnClickListener {
                            selectedIndex = index
                            Glide.with(binding.root.context).load(variant.imageResId).into(binding.imageProduct)
                            refreshColorSelection(binding.layoutColors, product.variants, selectedIndex)
                        }
                    }

                    wrapper.addView(colorView)
                    binding.layoutColors.addView(wrapper)
                }
            }
        }

        fun getColorDrawableFromHex(context: Context, hex: String?): Drawable {
            Log.d("Product Adapter two", "getColorDrawableFromHex: $hex")
            val drawable = ContextCompat.getDrawable(context, R.drawable.circle_color_shape)!!.mutate()
            try {
                DrawableCompat.setTint(drawable, hex!!.toColorInt())
            } catch (e: Exception) {
                Log.d("Product Adapter two", "getColorDrawableFromHex: ${e.message}")
                DrawableCompat.setTint(drawable, Color.GRAY) // fallback color if hex invalid
            }
            return drawable
        }

        private fun refreshColorSelection(container: LinearLayout, variants: List<ProductVariant>, selectedIndex: Int?) {
            for (i in 0 until container.childCount) {
                val frame = container.getChildAt(i) as FrameLayout
                frame.background = ContextCompat.getDrawable(
                    frame.context,
                    if (i == selectedIndex) R.drawable.bg_color_selected
                    else R.drawable.bg_color_unselected
                )
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductWithColorTwoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount() = products.size
}


