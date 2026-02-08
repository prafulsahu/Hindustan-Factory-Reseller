package com.socialseller.hfreseller.data.viewmodel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialseller.hfreseller.data.model.courses.VideoResponse
import com.socialseller.hfreseller.data.model.helpandsupport.FactoryData
import com.socialseller.hfreseller.data.model.premiumplan.PremiumCheckOut
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlan
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlanRequest
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlanVerifyRequest
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlanVerifyResponse
import com.socialseller.hfreseller.data.model.profile.AddMoneyRequest
import com.socialseller.hfreseller.data.model.profile.AddMoneyResponse
import com.socialseller.hfreseller.data.model.profile.BankDetailsResponse
import com.socialseller.hfreseller.data.model.profile.BankTransferRequest
import com.socialseller.hfreseller.data.model.profile.BankTransferResponse
import com.socialseller.hfreseller.data.model.profile.FileUploadResponse
import com.socialseller.hfreseller.data.model.profile.UPITransferRequest
import com.socialseller.hfreseller.data.model.services.ServicesResponse
import com.socialseller.hfreseller.data.model.user.UpdateUserRequest
import com.socialseller.hfreseller.data.repository.profile.ProfileRepository
import com.socialseller.hfreseller.uistate.UiState
import com.socialseller.hfreseller.utility.OneTimeEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ProfileRepository
) : ViewModel() {

    private val _premiumPlan = MutableStateFlow(OneTimeEvent(UiState<PremiumPlan>()))
    val premiumPlan: StateFlow<OneTimeEvent<UiState<PremiumPlan>>> = _premiumPlan

    private val _planCheckOut = MutableStateFlow(OneTimeEvent(UiState<PremiumCheckOut>()))
    val planCheckOut: StateFlow<OneTimeEvent<UiState<PremiumCheckOut>>> = _planCheckOut

    private val _verifyPlan = MutableStateFlow(OneTimeEvent(UiState<PremiumPlanVerifyResponse>()))
    val verifyPlan: StateFlow<OneTimeEvent<UiState<PremiumPlanVerifyResponse>>> = _verifyPlan

    private val _tutorial = MutableStateFlow(OneTimeEvent(UiState<VideoResponse>()))
    val tutorial: StateFlow<OneTimeEvent<UiState<VideoResponse>>> = _tutorial

    private val _bankDetails = MutableStateFlow(OneTimeEvent(UiState<BankDetailsResponse>()))
    val bankDetails: StateFlow<OneTimeEvent<UiState<BankDetailsResponse>>> = _bankDetails

    private val _requestWithdrawal = MutableStateFlow(OneTimeEvent(UiState<BankTransferResponse>()))
    val requestWithdrawal: StateFlow<OneTimeEvent<UiState<BankTransferResponse>>> =
        _requestWithdrawal


    fun getPlans() {
        viewModelScope.launch {
            _premiumPlan.value = OneTimeEvent(UiState(isLoading = true))
            val result = repository.getPlans()
            _premiumPlan.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") })
            )
        }
    }

    fun planCheckOut(premiumPlanRequest: PremiumPlanRequest) {
        viewModelScope.launch {
            _planCheckOut.value = OneTimeEvent(UiState(isLoading = true))
            val result = repository.planCheckOut(premiumPlanRequest)
            _planCheckOut.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") })
            )
        }
    }

    fun planVerify(premiumPlanVerifyRequest: PremiumPlanVerifyRequest) {
        viewModelScope.launch {
            _verifyPlan.value = OneTimeEvent(UiState(isLoading = true))
            val result = repository.planVerify(premiumPlanVerifyRequest)
            _verifyPlan.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") })
            )
        }
    }

    fun getTutorial() {
        viewModelScope.launch {
            _tutorial.value = OneTimeEvent(UiState(isLoading = true))
            val result = repository.getTutorial()
            _tutorial.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") })
            )
        }

    }

    fun getBankDetails() {
        viewModelScope.launch {
            _bankDetails.value = OneTimeEvent(UiState(isLoading = true))
            val result = repository.getBankDetails()
            _bankDetails.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") })
            )
        }
    }

    fun requestWithdrawalUpi(request: UPITransferRequest) {
        viewModelScope.launch {
            _requestWithdrawal.value = OneTimeEvent(UiState(isLoading = true))
            val result = repository.requestWithdrawalUpi(request)
            _requestWithdrawal.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") }
                )
            )
        }
    }

    fun requestWithdrawalBank(request: BankTransferRequest) {
        viewModelScope.launch {
            _requestWithdrawal.value = OneTimeEvent(UiState(isLoading = true))
            val result = repository.requestWithdrawalBank(request)
            _requestWithdrawal.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") }
                )
            )
        }
    }

    private val _fileUpload = MutableStateFlow(OneTimeEvent(UiState<List<FileUploadResponse>>()))
    val fileUpload: StateFlow<OneTimeEvent<UiState<List<FileUploadResponse>>>> = _fileUpload

    fun fileUpload(file: File) {
        viewModelScope.launch {
            _fileUpload.value = OneTimeEvent(UiState(isLoading = true))
            try {
                val requestFile =
                    RequestBody.create("multipart/form-data".toMediaTypeOrNull(), file)
                val filePart = MultipartBody.Part.createFormData("file", file.name, requestFile)

                val result = repository.uploadFile(filePart)
                _fileUpload.value = OneTimeEvent(
                    result.fold(
                        onSuccess = { UiState(data = it) },
                        onFailure = { UiState(error = it.message ?: "Upload failed") }
                    )
                )
            } catch (e: Exception) {
                _fileUpload.value = OneTimeEvent(UiState(error = e.message ?: "Exception occurred"))
            }
        }
    }
    //addMoney(request: AddMoneyRequest) : Result<AddMoneyResponse>

    private val _addMoney = MutableStateFlow(OneTimeEvent(UiState<AddMoneyResponse>()))
    val addMoney: StateFlow<OneTimeEvent<UiState<AddMoneyResponse>>> = _addMoney

    fun addMoney(request: AddMoneyRequest) {
        viewModelScope.launch {
            _addMoney.value = OneTimeEvent(UiState(isLoading = true))
            val result = repository.addMoney(request)
            _addMoney.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") })
            )
        }
    }

    private val _globalBrand = MutableStateFlow(OneTimeEvent(UiState<FactoryData>()))
    val globalBrand: StateFlow<OneTimeEvent<UiState<FactoryData>>> = _globalBrand

    fun globalBrand() {
        viewModelScope.launch {
            _globalBrand.value = OneTimeEvent(UiState(isLoading = true))
            val result = repository.globalBrand()
            _globalBrand.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") }
                )
            )
        }
    }

    private val _services = MutableStateFlow(OneTimeEvent(UiState<ServicesResponse>()))
    val services: StateFlow<OneTimeEvent<UiState<ServicesResponse>>> = _services

    fun getAllServices() {
        viewModelScope.launch {
            _services.value = OneTimeEvent(UiState(isLoading = true))
            val result = repository.getAllServices()
            _services.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") }
                )
            )
        }
    }

    private val _updateUser = MutableStateFlow(OneTimeEvent(UiState<UpdateUserRequest>()))
    val updateUser: StateFlow<OneTimeEvent<UiState<UpdateUserRequest>>> = _updateUser

    fun updateUser(id:String,updateUserRequest: UpdateUserRequest) {
        viewModelScope.launch {
            _updateUser.value = OneTimeEvent(UiState(isLoading = true))
            val result = repository.updateUser(id,updateUserRequest)
            _updateUser.value = OneTimeEvent(
                result.fold(
                    onSuccess = { UiState(data = it) },
                    onFailure = { UiState(error = it.message ?: "Unknown error") }
                )
            )
        }
    }




}


