package com.socialseller.hfreseller.adapter.productdetails

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.productdetails.Variant
import com.socialseller.hfreseller.databinding.ItemVariantBinding

class VariantsAdapter(
    private val variants: List<Variant>,
    private val onVariantClick: (Variant) -> Unit
) : RecyclerView.Adapter<VariantsAdapter.VariantViewHolder>() {

    private var selectedPosition = RecyclerView.NO_POSITION

    inner class VariantViewHolder(val binding: ItemVariantBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(variant: Variant, position: Int) {
            // Load image (Glide or any other library)
            Glide.with(binding.imgVariant.context)
                .load(variant.imageUrl)
                .placeholder(R.drawable.dummy)
                .into(binding.imgVariant)
//            binding.imgVariant.setImageResource(variant.imageUrl)

            binding.tvVariantName.text = variant.name

            binding.tvStockCount.text = "${variant.stock} left"

            // Highlight selection
            binding.imgVariant.isSelected = (selectedPosition == position)

            binding.root.setOnClickListener {
                val oldPosition = selectedPosition
                selectedPosition = position

                notifyItemChanged(oldPosition) // unselect old
                notifyItemChanged(selectedPosition) // select new

                onVariantClick(variant) // callback
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VariantViewHolder {
        val binding = ItemVariantBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VariantViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VariantViewHolder, position: Int) {
        holder.bind(variants[position], position)
    }

    override fun getItemCount() = variants.size
}
