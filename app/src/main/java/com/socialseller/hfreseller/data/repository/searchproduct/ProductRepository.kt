package com.socialseller.hfreseller.data.repository.searchproduct

import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.socialseller.hfreseller.data.model.searchproduct.Product
import com.socialseller.hfreseller.data.pagingsource.searchproduct.ProductPagingSource
import com.socialseller.hfreseller.networklayer.ApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val apiService: ApiService
) {
    fun getSearchResults(query: String): Pager<Int, Product> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { ProductPagingSource(apiService, query) }
        )
    }
}
