package com.socialseller.hfreseller.adapter.category

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.data.model.FeatureBrand
import com.socialseller.hfreseller.databinding.ItemCategoryTextBinding

class CategoryAdapterTwo(
    private val brands: List<FeatureBrand>,
    private val onItemClick: (FeatureBrand) -> Unit
) : RecyclerView.Adapter<CategoryAdapterTwo.BrandViewHolder>() {

    inner class BrandViewHolder(val binding: ItemCategoryTextBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(featureBrand: FeatureBrand) {
            binding.categoryText.text = featureBrand.name

            Glide.with(binding.root).load(featureBrand.imageResId).into(binding.categoryImage)
            binding.root.setOnClickListener {
                onItemClick(featureBrand)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BrandViewHolder {
        val binding = ItemCategoryTextBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BrandViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BrandViewHolder, position: Int) {
        holder.bind(brands[position])
    }

    override fun getItemCount() = brands.size
}