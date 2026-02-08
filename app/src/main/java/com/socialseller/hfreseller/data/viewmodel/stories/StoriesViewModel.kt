package com.socialseller.hfreseller.data.viewmodel.stories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.hfreseller.data.model.shorts.ShortsResponse
import com.socialseller.hfreseller.data.repository.stories.StoriesRepository
import com.socialseller.hfreseller.uistate.UiState
import com.socialseller.hfreseller.utility.OneTimeEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoriesViewModel @Inject constructor(
    private val storiesRepository: StoriesRepository
) : ViewModel() {

    private val _stories = MutableStateFlow(OneTimeEvent(UiState<ShortsResponse>()))
    val stories: StateFlow<OneTimeEvent<UiState<ShortsResponse>>> = _stories

    fun getStories() {
        viewModelScope.launch {
            _stories.value = OneTimeEvent(UiState(isLoading = true))
            val result = storiesRepository.getStories()
            _stories.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") }
                )

            )

        }
    }
}