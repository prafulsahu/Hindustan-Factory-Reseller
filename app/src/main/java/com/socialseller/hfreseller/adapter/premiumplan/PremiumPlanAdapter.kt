package com.socialseller.hfreseller.adapter.premiumplan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.premiumplan.Plans
import com.socialseller.hfreseller.utility.PreferenceManager
import javax.inject.Inject

class PremiumPlanAdapter @Inject constructor(
    private val preferenceManager: PreferenceManager
) : RecyclerView.Adapter<PremiumPlanAdapter.PlanViewHolder>() {

    private var plans: List<Plans> = emptyList()
    private var onPlanSelected: ((Plans) -> Unit)? = null

    fun submitList(plans: List<Plans>, onPlanSelected: (Plans) -> Unit) {
        this.plans = plans
        this.onPlanSelected = onPlanSelected
        notifyDataSetChanged()
    }

    inner class PlanViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        val tvValidity: TextView = itemView.findViewById(R.id.tvValidity)
        val tvCreatedAt: TextView = itemView.findViewById(R.id.tvCreatedAt)
        val imgSelected: ImageView = itemView.findViewById(R.id.imgSelected)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlanViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_premium_plan, parent, false)
        return PlanViewHolder(view)
    }

    override fun onBindViewHolder(holder: PlanViewHolder, position: Int) {
        val plan = plans[position]
        val context = holder.itemView.context

        holder.tvName.text = plan.name
        holder.tvPrice.text = "₹${plan.price}"
        holder.tvValidity.text = "Validity: ${plan.validity} days"
        holder.tvCreatedAt.text = "Created: ${plan.createdAt.substring(0, 10)}"

        // ✅ Highlight if selected
        val isSelected = plan.id == preferenceManager.planId
        holder.imgSelected.visibility = if (isSelected) View.VISIBLE else View.GONE
        holder.itemView.setBackgroundColor(
            ContextCompat.getColor(
                context,
                if (isSelected) R.color.grey_f9 else android.R.color.transparent
            )
        )

        holder.itemView.setOnClickListener {
            preferenceManager.planId = plan.id  // ✅ Save selected plan ID
            onPlanSelected?.invoke(plan)
            notifyDataSetChanged()
        }
    }

    override fun getItemCount(): Int = plans.size
}