package com.socialseller.hfreseller.data.viewmodel.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.hfreseller.data.model.booking.BookingRequest
import com.socialseller.hfreseller.data.model.booking.BookingResponse
import com.socialseller.hfreseller.data.model.buy.BuyRequestRazorPay
import com.socialseller.hfreseller.data.model.buy.BuyResponseRazorPay
import com.socialseller.hfreseller.data.model.global.GlobalDataResponse
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlanVerifyRequest
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlanVerifyResponse
import com.socialseller.hfreseller.data.repository.walletandrazor.WalletAndRazorRepository
import com.socialseller.hfreseller.uistate.UiState
import com.socialseller.hfreseller.utility.OneTimeEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WalletAndRazorViewModel @Inject constructor(
    private val walletAndRazorRepository: WalletAndRazorRepository
) : ViewModel() {


    private val _payOnline = MutableStateFlow(OneTimeEvent(UiState<BuyResponseRazorPay>()))
    val payOnline: StateFlow<OneTimeEvent<UiState<BuyResponseRazorPay>>> = _payOnline

    fun payOnline(buyRequestRazorPay: BuyRequestRazorPay) {
        viewModelScope.launch {
            _payOnline.value = OneTimeEvent(UiState(isLoading = true))
            val result = walletAndRazorRepository.payOnline(buyRequestRazorPay)
            _payOnline.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") }
                )
            )

        }
    }

    private val _buyViaWallet = MutableStateFlow(OneTimeEvent(UiState<BuyResponseRazorPay>()))
    val buyViaWallet: StateFlow<OneTimeEvent<UiState<BuyResponseRazorPay>>> = _buyViaWallet

    fun buyViaWallet(buyRequestRazorPay: BuyRequestRazorPay) {
        viewModelScope.launch {
            _buyViaWallet.value = OneTimeEvent(UiState(isLoading = true))
            val result = walletAndRazorRepository.buyViaWallet(buyRequestRazorPay)
            _buyViaWallet.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") }
                )
            )

        }
    }

    private val _getGlobalData = MutableStateFlow(OneTimeEvent(UiState<GlobalDataResponse>()))
    val getGlobalData: StateFlow<OneTimeEvent<UiState<GlobalDataResponse>>> = _getGlobalData

    fun getGlobalData() {
        viewModelScope.launch {
            _getGlobalData.value = OneTimeEvent(UiState(isLoading = true))
            val result = walletAndRazorRepository.getGlobalData()
            _getGlobalData.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") }
                )
            )

        }
    }

    private val _buyOrderVerify =
        MutableStateFlow(OneTimeEvent(UiState<PremiumPlanVerifyResponse>()))
    val buyOrderVerify: StateFlow<OneTimeEvent<UiState<PremiumPlanVerifyResponse>>> =
        _buyOrderVerify

    fun buyOrderVerify(request: PremiumPlanVerifyRequest) { //Before implement check and verify end point
        viewModelScope.launch {
            _buyOrderVerify.value = OneTimeEvent(UiState(isLoading = true))
            val result = walletAndRazorRepository.buyOrderVerify(request)
            _buyOrderVerify.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") }
                )
            )

        }
    }

    private val _bookProduct = MutableStateFlow(OneTimeEvent(UiState<BookingResponse>()))
    val bookProduct: StateFlow<OneTimeEvent<UiState<BookingResponse>>> = _bookProduct

    fun bookProduct(request: BookingRequest) {
        viewModelScope.launch {
            _bookProduct.value = OneTimeEvent(UiState(isLoading = true))
            val result = walletAndRazorRepository.bookProduct(request)
            _bookProduct.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") }
                )
            )

        }
    }


}