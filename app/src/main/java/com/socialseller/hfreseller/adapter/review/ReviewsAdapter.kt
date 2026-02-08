package com.socialseller.hfreseller.adapter.review

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.review.ProductReview
import com.socialseller.hfreseller.databinding.ItemReviewBinding

class ReviewsAdapter(
    private val onHelpfulClicked: (ProductReview) -> Unit = {},
    private val onReportClicked: (ProductReview) -> Unit = {}
) : PagingDataAdapter<ProductReview, ReviewsAdapter.ReviewVH>(DiffCallback) {

    inner class ReviewVH(private val binding: ItemReviewBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(r: ProductReview) {
            binding.tvReviewerName.text = r.name
            binding.ratingBar.rating = r.rating.toFloat()
            binding.tvReviewTitle.text = r.title ?: ""
            binding.tvReviewBody.text = r.review ?: ""
            binding.tvReviewDate.text = formatRelativeTime(r.createdAt)
            binding.tvHelpful.text = "Helpful"

            // Avatar placeholder (if available in API)
            binding.ivAvatar.setImageResource(R.drawable.dummy_image)

            // Images (gallery)
            if (r.gallery.isNotEmpty()) {
                binding.rvReviewImages.visibility = View.VISIBLE
                binding.rvReviewImages.layoutManager =
                    LinearLayoutManager(binding.root.context, LinearLayoutManager.HORIZONTAL, false)
                binding.rvReviewImages.adapter = ReviewImagesAdapter(r.gallery.map { it.url })
            } else {
                binding.rvReviewImages.visibility = View.GONE
            }

            binding.tvHelpful.setOnClickListener { onHelpfulClicked(r) }
            binding.tvReport.setOnClickListener { onReportClicked(r) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewVH {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemReviewBinding.inflate(inflater, parent, false)
        return ReviewVH(binding)
    }

    override fun onBindViewHolder(holder: ReviewVH, position: Int) {
        getItem(position)?.let { holder.bind(it) }
    }

    object DiffCallback : DiffUtil.ItemCallback<ProductReview>() {
        override fun areItemsTheSame(oldItem: ProductReview, newItem: ProductReview) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: ProductReview, newItem: ProductReview) =
            oldItem == newItem
    }

    private fun formatRelativeTime(createdAt: String): String {
        // Simple placeholder: can parse ISO date from API if needed
        return createdAt.take(10)
    }
}
