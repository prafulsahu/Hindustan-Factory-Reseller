package com.socialseller.hfreseller.data.viewmodel.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.socialseller.hfreseller.data.model.review.CreateReviewRequest
import com.socialseller.hfreseller.data.model.review.CreateReviewResponse
import com.socialseller.hfreseller.data.model.review.ProductReview
import com.socialseller.hfreseller.data.model.review.Summary
import com.socialseller.hfreseller.data.repository.review.ProductReviewRepository
import com.socialseller.hfreseller.uistate.UiState
import com.socialseller.hfreseller.utility.OneTimeEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductReviewViewModel @Inject constructor(
    private val repository: ProductReviewRepository
) : ViewModel() {

    fun getProductReviews(productId: Int): Flow<PagingData<ProductReview>> {
        return repository.getProductReviews(productId).cachedIn(viewModelScope)
    }

    val summaryFlow: StateFlow<Summary?> = repository.summaryFlow

    private val _addReview = MutableStateFlow(OneTimeEvent(UiState<CreateReviewResponse>()))
    val addReview: StateFlow<OneTimeEvent<UiState<CreateReviewResponse>>> = _addReview

    fun addReview(createReviewRequest: CreateReviewRequest) {
        viewModelScope.launch {
            _addReview.value = OneTimeEvent(UiState(isLoading = true))

            val result = repository.addReview(createReviewRequest)
            _addReview.value =
                OneTimeEvent(
                    result.fold(
                        onSuccess = { UiState(data = it) },
                        onFailure = { UiState(error = it.message ?: "Unknown error") }
                    )
                )

        }
    }
}