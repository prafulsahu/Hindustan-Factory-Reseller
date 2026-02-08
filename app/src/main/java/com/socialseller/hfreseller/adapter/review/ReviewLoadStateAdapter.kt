package com.socialseller.hfreseller.adapter.review

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.paging.LoadState
import androidx.paging.LoadStateAdapter
import androidx.recyclerview.widget.RecyclerView
import com.socialseller.hfreseller.R

class ReviewLoadStateAdapter(
    private val retry: () -> Unit
) : LoadStateAdapter<ReviewLoadStateAdapter.LoadStateViewHolder>() {

    inner class LoadStateViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val progressBar = view.findViewById<View>(R.id.progressBar)
        private val tvError = view.findViewById<View>(R.id.tvError)
        private val btnRetry = view.findViewById<View>(R.id.btnRetry)

        init {
            btnRetry.setOnClickListener { retry() }
        }

        fun bind(loadState: LoadState) {
            when (loadState) {
                is LoadState.Loading -> {
                    progressBar.isVisible = true
                    tvError.isVisible = false
                    btnRetry.isVisible = false
                }
                is LoadState.Error -> {
                    progressBar.isVisible = false
                    tvError.isVisible = true
                    btnRetry.isVisible = true
                }
                else -> {
                    progressBar.isVisible = false
                    tvError.isVisible = false
                    btnRetry.isVisible = false
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, loadState: LoadState): LoadStateViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.review_load_state_item, parent, false)
        return LoadStateViewHolder(view)
    }

    override fun onBindViewHolder(holder: LoadStateViewHolder, loadState: LoadState) {
        holder.bind(loadState)
    }
}