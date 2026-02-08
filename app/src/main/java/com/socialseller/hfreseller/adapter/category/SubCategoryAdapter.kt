package com.socialseller.hfreseller.adapter.category

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.category.SubCategory

class SubCategoryAdapter(private val list: List<SubCategory>,
    private val onItemClicked: (SubCategory) -> Unit
) :
    RecyclerView.Adapter<SubCategoryAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val img = view.findViewById<ImageView>(R.id.imgSubCategory)
        val name = view.findViewById<TextView>(R.id.tvSubCategoryName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_sub_category, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
//        holder.img.setImageResource(item.image)
        Glide.with(holder.itemView.context)
            .load(item.image)
            .into(holder.img)
        holder.name.text = item.name

        holder.itemView.setOnClickListener {
            onItemClicked(item)
        }
    }

    override fun getItemCount() = list.size
}
