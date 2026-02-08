package com.socialseller.hfreseller.ui.bottommodelsheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.socialseller.hfreseller.data.model.address.AddAddressRequest
import com.socialseller.hfreseller.data.model.address.Address
import com.socialseller.hfreseller.data.viewmodel.home.HomeViewModel
import com.socialseller.hfreseller.databinding.BottomsheetAddAddressBinding
import com.socialseller.hfreseller.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddAddressBottomSheet(
    private val onSave: (Address) -> Unit
) : BottomSheetDialogFragment(){

    private lateinit var binding: BottomsheetAddAddressBinding  // using ViewBinding
    private val homeViewModel: HomeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = BottomsheetAddAddressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSave.setOnClickListener {
            if (validateInputs()) {
                val request = createAddressRequest()
                homeViewModel.addUserAddress(request)
            }
        }
        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launchWhenStarted {
            homeViewModel.addAddressUser.collect { state ->
                when {
                    state.isLoading -> {
//                        binding.progressBar.visibility = View.VISIBLE
                        binding.btnSave.isEnabled = false
                    }
                    state.data != null -> {
//                        binding.progressBar.visibility = View.GONE
//                        binding.btnSave.isEnabled = true

                        ToastUtil.showFancyToast(requireContext(), "Address added successfully")

                        // refresh list after saving
                        homeViewModel.getUserAddress()
                        dismiss()

                        homeViewModel.resetAddAddressState()


                    }
                    state.error != null -> {
//                        binding.progressBar.visibility = View.GONE
                        binding.btnSave.isEnabled = true
                        ToastUtil.showWarningToast(requireContext(), state.error)
                        homeViewModel.resetAddAddressState()
                    }
                }
            }
        }
    }

    private fun validateInputs(): Boolean {
        with(binding) {
            if (etName.text.isNullOrEmpty()) {
                etName.error = "Enter full name"
                return false
            }
            if (etPhone.text.isNullOrEmpty() || etPhone.text!!.length != 10) {
                etPhone.error = "Enter valid phone number"
                return false
            }
            if (etHouseNumber.text.isNullOrEmpty()) {
                etHouseNumber.error = "Enter house number"
                return false
            }
            if (etCity.text.isNullOrEmpty()) {
                etCity.error = "Enter city"
                return false
            }
            if (etPincode.text.isNullOrEmpty() || etPincode.text!!.length != 6) {
                etPincode.error = "Enter valid pincode"
                return false
            }
            if (etState.text.isNullOrEmpty()) {
                etState.error = "Enter state"
                return false
            }
            if (etCountry.text.isNullOrEmpty()) {
                etCountry.error = "Enter country"
                return false
            }
        }
        return true
    }

    private fun createAddressRequest(): AddAddressRequest {
        return AddAddressRequest(
            houseNumber = binding.etHouseNumber.text.toString(),
            email = binding.etEmail.text.toString(),
            name = binding.etName.text.toString(),
            addressLine1 = binding.etAddressLineOne.text.toString(),
            addressLine2 = binding.etAddressLineTwo.text.toString(),
            area = binding.etArea.text.toString(),
            pincode = binding.etPincode.text.toString(),
            city = binding.etCity.text.toString(),
            state = binding.etState.text.toString(),
            country = binding.etCountry.text.toString(),
            phone = binding.etPhone.text.toString(),
            countryCode = "+91"
        )
    }
}