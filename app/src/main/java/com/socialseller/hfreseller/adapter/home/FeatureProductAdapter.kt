package com.socialseller.hfreseller.adapter.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.FeatureBrand
import com.socialseller.hfreseller.databinding.ItemFeatureProductBinding

class FeatureProductAdapter (
    private val brands: List<FeatureBrand>
) : RecyclerView.Adapter<FeatureProductAdapter.BrandViewHolder>() {

    inner class BrandViewHolder(val binding: ItemFeatureProductBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(featureBrand: FeatureBrand) {
            binding.brandName.text = featureBrand.name
//            binding.brandImage.setImageResource(featureBrand.imageResId)
            Glide.with(binding.root).load(featureBrand.imageResId).placeholder(R.drawable.img).into(binding.brandImage)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BrandViewHolder {
        val binding = ItemFeatureProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BrandViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BrandViewHolder, position: Int) {
        holder.bind(brands[position])
    }

//    override fun getItemCount() = brands.size

    override fun getItemCount(): Int {
        return if (brands.size > 8) 8 else brands.size
    }
}