package com.socialseller.hfreseller.adapter.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.data.model.FeatureBrand
import com.socialseller.hfreseller.databinding.ItemFeatureBrandBinding

class FeatureBrandAdapter(
    private val brands: List<FeatureBrand>,
    private val onItemClick: (FeatureBrand) -> Unit
) : RecyclerView.Adapter<FeatureBrandAdapter.BrandViewHolder>() {

    inner class BrandViewHolder(val binding: ItemFeatureBrandBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(featureBrand: FeatureBrand) {

            binding.root.setOnClickListener {
                onItemClick(featureBrand)
            }

            binding.brandName.text = featureBrand.name
//            binding.brandImage.setImageResource(featureBrand.imageResId)
            Glide.with(binding.root).load(featureBrand.imageResId).into(binding.brandImage)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BrandViewHolder {
        val binding = ItemFeatureBrandBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BrandViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BrandViewHolder, position: Int) {
        holder.bind(brands[position])
    }

    override fun getItemCount(): Int {
        return if (brands.size > 8) 8 else brands.size
    }
}

