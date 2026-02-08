package com.socialseller.hfreseller.adapter.review

import android.content.res.Resources
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.R

class ReviewImagesAdapter(private val images: List<String>) : RecyclerView.Adapter<ReviewImagesAdapter.ImgVH>() {

    val Int.dp
        get() = (this * Resources.getSystem().displayMetrics.density).toInt()
    inner class ImgVH(val iv: ImageView) : RecyclerView.ViewHolder(iv)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImgVH {


        val iv = ImageView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(120.dp, 72.dp) // extension to convert dp
            scaleType = ImageView.ScaleType.CENTER_CROP
            setPadding(6.dp, 6.dp, 6.dp, 6.dp)
        }
        return ImgVH(iv)
    }
    override fun onBindViewHolder(holder: ImgVH, position: Int) {
        Glide.with(holder.iv).load(images[position]).placeholder(R.drawable.dummy_image).into(holder.iv)
    }
    override fun getItemCount() = images.size


}
