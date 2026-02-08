package com.socialseller.hfreseller.adapter.profile

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.profile.TabItem
import com.socialseller.hfreseller.databinding.ItemTabBinding

class TabAdapter(
    private val tabs: List<TabItem>,
    private val onTabClick: (Int) -> Unit
) : RecyclerView.Adapter<TabAdapter.TabViewHolder>() {

    inner class TabViewHolder(val binding: ItemTabBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(tab: TabItem, position: Int) {
            binding.tvTab.text = tab.title

            // Apply active/inactive style
            if (tab.isSelected) {
                binding.tvTab.setBackgroundResource(R.drawable.button_filled)
                binding.tvTab.setTextColor(Color.WHITE)
            } else {
                binding.tvTab.background = null
                binding.tvTab.setTextColor(Color.parseColor("#666666"))
            }

            binding.tvTab.setOnClickListener {
                onTabClick(position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TabViewHolder {
        val binding = ItemTabBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TabViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TabViewHolder, position: Int) {
        holder.bind(tabs[position], position)
    }

    override fun getItemCount() = tabs.size
}
