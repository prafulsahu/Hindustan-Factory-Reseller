package com.socialseller.hfreseller.adapter.service

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.services.Service


class ServicesAdapter(
    private var services: List<Service>,
    private val onItemClick: (Service) -> Unit
) : RecyclerView.Adapter<ServicesAdapter.ServiceViewHolder>() {

    inner class ServiceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val thumbnailImage: ImageView = itemView.findViewById(R.id.thumbnail_image)
        private val nameText: TextView = itemView.findViewById(R.id.card_name)
        private val descriptionText: TextView = itemView.findViewById(R.id.card_description)

        fun bind(service: Service) {
            nameText.text = service.name
            descriptionText.text = service.description

            Glide.with(itemView.context)
                .load(service.thumbnail.url)
                .placeholder(R.drawable.img) // fallback image
                .error(R.drawable.img)
                .into(thumbnailImage)

            itemView.setOnClickListener { onItemClick(service) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServiceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_service, parent, false)
        return ServiceViewHolder(view)
    }

    override fun onBindViewHolder(holder: ServiceViewHolder, position: Int) {
        holder.bind(services[position])
    }

    override fun getItemCount(): Int = services.size

    fun updateList(newList: List<Service>) {
        services = newList
        notifyDataSetChanged()
    }
}