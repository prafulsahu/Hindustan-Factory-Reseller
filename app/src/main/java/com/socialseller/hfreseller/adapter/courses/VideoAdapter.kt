package com.socialseller.hfreseller.adapter.courses

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.courses.VideoItem

class VideoAdapter(
    private val context: Context,
    private val videos: List<VideoItem>
) : RecyclerView.Adapter<VideoAdapter.VideoViewHolder>() {

    inner class VideoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgThumbnail: ImageView = view.findViewById(R.id.imgThumbnail)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvDescription: TextView = view.findViewById(R.id.tvDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_video, parent, false)
        return VideoViewHolder(view)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        val video = videos[position]

        holder.tvTitle.text = video.title
        holder.tvDescription.text = video.description

        // Load thumbnail with Glide
        Glide.with(context)
            .load(video.thumbnailUrl)
            .centerCrop()
            .into(holder.imgThumbnail)

        // Click → open video link
        holder.itemView.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(video.videoUrl))
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = videos.size
}