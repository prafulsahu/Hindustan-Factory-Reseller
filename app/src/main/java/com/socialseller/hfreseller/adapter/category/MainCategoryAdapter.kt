package com.socialseller.hfreseller.adapter.category

import android.graphics.Color
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.category.MainCategory

class MainCategoryAdapter(
    private val categories: List<MainCategory>,
    private val onItemClick: (MainCategory) -> Unit
) : RecyclerView.Adapter<MainCategoryAdapter.ViewHolder>() {

    private var selectedPosition = 0

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon = view.findViewById<ImageView>(R.id.imgCategoryIcon)
        val name = view.findViewById<TextView>(R.id.tvCategoryName)
        val horizontalDivider = view.findViewById<View>(R.id.horizontalDivider)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_main_category, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = categories[position]

        Glide.with(holder.itemView.context)
            .load(item.icon)
            .into(holder.icon)

        holder.name.text = item.name
        val layoutParams = holder.horizontalDivider.layoutParams
        if (position == selectedPosition) {
            // Selected state
            holder.itemView.setBackgroundColor(Color.WHITE)
            holder.name.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.app_color))
            holder.horizontalDivider.setBackgroundColor(ContextCompat.getColor(holder.itemView.context, R.color.app_color))

            // Set height (thickness) to 2dp
            layoutParams.height = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                2f,
                holder.itemView.context.resources.displayMetrics
            ).toInt()
        } else {
            // Normal state
            holder.itemView.setBackgroundColor(Color.TRANSPARENT)
            holder.name.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.gray_600)) // Gray
            holder.horizontalDivider.setBackgroundColor(ContextCompat.getColor(holder.itemView.context, R.color.gray_600)) // Gray

            // Set height (thickness) to 1dp
            layoutParams.height = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                1f,
                holder.itemView.context.resources.displayMetrics
            ).toInt()
        }

        holder.horizontalDivider.layoutParams = layoutParams

        holder.itemView.setOnClickListener {
            selectedPosition = position
            notifyDataSetChanged()
            onItemClick(item)
        }
    }

    override fun getItemCount() = categories.size
}
