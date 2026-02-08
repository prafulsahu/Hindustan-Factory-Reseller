package com.socialseller.hfreseller.data.viewmodel.searchproduct

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.socialseller.hfreseller.data.repository.searchproduct.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import com.socialseller.hfreseller.data.model.searchproduct.Product
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class ProductViewModel @Inject constructor(
    private val repository: ProductRepository
) : ViewModel() {


    fun search(query: String): Flow<PagingData<Product>> {
        return repository.getSearchResults(query).flow.cachedIn(viewModelScope)
    }
}
