package com.socialseller.hfreseller.data.pagingsource.searchproduct

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.socialseller.hfreseller.data.model.searchproduct.Product
import com.socialseller.hfreseller.networklayer.ApiService

class ProductPagingSource(
    private val apiService: ApiService,
    private val query: String
) : PagingSource<Int, Product>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        return try {
            val page = params.key ?: 1
            val response = apiService.searchProducts(page, params.loadSize, query)

            if (response.isSuccessful) {
                val body = response.body()
                val products = body?.data ?: emptyList()
                val pagination = body?.meta?.pagination
                LoadResult.Page(
                    data = products,
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (page < (pagination?.pageCount ?: 1)) page + 1 else null
                )
            }else {
                LoadResult.Error(Exception("API error: ${response.message()}"))
            }


        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Product>): Int? {
        return state.anchorPosition?.let { anchor ->
            val anchorPage = state.closestPageToPosition(anchor)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }
}
