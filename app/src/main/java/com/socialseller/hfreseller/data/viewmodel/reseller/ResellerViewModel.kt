package com.socialseller.hfreseller.data.viewmodel.reseller

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.hfreseller.data.model.aboutme.AboutMeResponse
import com.socialseller.hfreseller.data.model.check.CheckProductRequest
import com.socialseller.hfreseller.data.model.check.CheckProductResponse
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlan
import com.socialseller.hfreseller.data.model.reseller.ResellerDataResponse
import com.socialseller.hfreseller.data.repository.reseller.ResellerRepository
import com.socialseller.hfreseller.networklayer.Resource
import com.socialseller.hfreseller.uistate.UiState
import com.socialseller.hfreseller.utility.OneTimeEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResellerViewModel @Inject constructor(
    private val resellerRepository: ResellerRepository
) : ViewModel() {

    private val _resellerData = MutableStateFlow(OneTimeEvent(UiState<ResellerDataResponse>()))
    val resellerData: StateFlow<OneTimeEvent<UiState<ResellerDataResponse>>> = _resellerData

    fun getResellerWithUid(rid: String) {
        viewModelScope.launch {
            _resellerData.value = OneTimeEvent(UiState(isLoading = true))
            val result = resellerRepository.getResellerWithUid(rid)
            _resellerData.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") })
            )
        }
    }

    private val _joinResellerData = MutableStateFlow(OneTimeEvent(UiState<JoinReseller>()))
    val joinResellerData: StateFlow<OneTimeEvent<UiState<JoinReseller>>> = _joinResellerData
    fun joinResellerData(resellerId: ResellerId) {
        viewModelScope.launch {
            _joinResellerData.value = OneTimeEvent(UiState(isLoading = true))
            val result = resellerRepository.joinResellerData(resellerId)
            _joinResellerData.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") })
            )
        }
    }

    private val _aboutMe = MutableStateFlow(OneTimeEvent(UiState<AboutMeResponse>()))
    val aboutMe: StateFlow<OneTimeEvent<UiState<AboutMeResponse>>> = _aboutMe
    fun aboutMe() {
        viewModelScope.launch {
            _aboutMe.value = OneTimeEvent(UiState(isLoading = true))
            val result = resellerRepository.aboutMe()
            _aboutMe.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") })
            )
        }
    }

    private val _checkProduct = MutableStateFlow(OneTimeEvent(UiState<CheckProductResponse>()))
    val checkProduct: StateFlow<OneTimeEvent<UiState<CheckProductResponse>>> = _checkProduct
    fun checkProduct(checkProductRequest: CheckProductRequest) {
        viewModelScope.launch {
            _checkProduct.value = OneTimeEvent(UiState(isLoading = true))
            val result = resellerRepository.checkProduct(checkProductRequest)
            _checkProduct.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") })
            )
        }
    }


}