package com.socialseller.hfreseller.adapter.stories

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.text.HtmlCompat
import androidx.navigation.NavController
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.exoplayer2.ui.PlayerView
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.stories.Reel
import com.socialseller.hfreseller.ui.shorts.ShortsFragmentDirections

class ReelsAdapter(
    private val list: List<Reel>,
    private val navController: NavController,
    private val onAttachPlayer: (PlayerView, Int) -> Unit
) : RecyclerView.Adapter<ReelsAdapter.ReelViewHolder>() {

    inner class ReelViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val playerView: PlayerView = itemView.findViewById(R.id.playerView)
        val productCard: View = itemView.findViewById(R.id.productCard)
        val cardHeader: View = itemView.findViewById(R.id.cardHeader)
        val detailsLayout: View = itemView.findViewById(R.id.detailsLayout)
        val productName: TextView = itemView.findViewById(R.id.txtProductName)
        val description: TextView = itemView.findViewById(R.id.txtDescription)
        val viewButton: Button = itemView.findViewById(R.id.btnViewProduct)
        val thumbnail: ImageView = itemView.findViewById(R.id.imgThumbnail)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReelViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reel, parent, false)
        return ReelViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReelViewHolder, position: Int) {
        val reel = list[position]
        val product = reel.products.firstOrNull()

        // Bind product info
        holder.productName.text = product?.name ?: "Product"
        holder.description.text = HtmlCompat.fromHtml(
            product?.description ?: "No description",
            HtmlCompat.FROM_HTML_MODE_LEGACY
        )
        product?.thumbnail?.url?.let {
            Glide.with(holder.itemView).load(it).into(holder.thumbnail)
        }

        // Attach shared player
        onAttachPlayer(holder.playerView, position)

        // Expand/collapse animation
        holder.cardHeader.setOnClickListener {
            val isExpanded = holder.detailsLayout.visibility == View.VISIBLE
            if (isExpanded) {
                collapseCard(holder)
            } else {
                expandCard(holder)
            }
        }

        // Toast product ID
        holder.viewButton.setOnClickListener {
            product?.let {
                val action = ShortsFragmentDirections
                    .actionShortsFragmentToProductDetailsFragment(it.id)
                navController.navigate(action)
            }
        }
    }

    private fun expandCard(holder: ReelViewHolder) {
        holder.detailsLayout.visibility = View.VISIBLE
        holder.productCard.animate()
            .translationY(0f)
            .setDuration(300)
            .start()
    }

    private fun collapseCard(holder: ReelViewHolder) {
        holder.detailsLayout.visibility = View.GONE
        holder.productCard.animate()
            .translationY(-80f)
            .setDuration(300)
            .start()
    }

    override fun getItemCount(): Int = list.size
}
