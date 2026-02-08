package com.socialseller.hfreseller.data.pagingsource.review

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.socialseller.hfreseller.data.model.review.ProductReview
import com.socialseller.hfreseller.data.model.review.Summary
import com.socialseller.hfreseller.networklayer.ApiService

class ProductReviewPagingSource(
    private val apiService: ApiService,
    private val productId: Int,
    private val onSummaryLoaded: (Summary?) -> Unit // callback
) : PagingSource<Int, ProductReview>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ProductReview> {
        return try {
            val currentPage = params.key ?: 1
            val response = apiService.getRatingAndReview(productId, currentPage, params.loadSize)

            if (response.isSuccessful) {
                val body = response.body()
                val reviews = body?.data ?: emptyList()

                // send summary only when first page is loaded
                if (currentPage == 1) {
                    onSummaryLoaded(body?.summary)
                }

                val pagination = body?.meta?.pagination
                val totalPages = pagination?.pageCount ?: 1

                LoadResult.Page(
                    data = reviews,
                    prevKey = if (currentPage == 1) null else currentPage - 1,
                    nextKey = if (currentPage < totalPages)  currentPage + 1 else null
                )
            } else {
                LoadResult.Error(Exception("API Error ${response.code()}"))
            }
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, ProductReview>): Int? {
        return state.anchorPosition?.let { position ->
            state.closestPageToPosition(position)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(position)?.nextKey?.minus(1)
        }
    }
}