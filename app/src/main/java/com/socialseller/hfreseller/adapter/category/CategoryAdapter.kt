package com.socialseller.hfreseller.adapter.category


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.data.model.FeatureBrand
import com.socialseller.hfreseller.databinding.ItemWomenCategoryBinding

class CategoryAdapter(
    private val brands: List<FeatureBrand>
) : RecyclerView.Adapter<CategoryAdapter.BrandViewHolder>() {

    inner class BrandViewHolder(val binding: ItemWomenCategoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(featureBrand: FeatureBrand) {
            binding.categoryText.text = featureBrand.name
//            binding.categoryImage.setImageResource(featureBrand.imageResId)
            Glide.with(binding.root).load(featureBrand.imageResId).into(binding.categoryImage)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BrandViewHolder {
        val binding = ItemWomenCategoryBinding.inflate(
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

