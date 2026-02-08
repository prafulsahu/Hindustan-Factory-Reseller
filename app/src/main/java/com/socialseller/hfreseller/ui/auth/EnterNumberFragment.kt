package com.socialseller.hfreseller.ui.auth

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.socialseller.hfreseller.data.viewmodel.AuthViewModel
import com.socialseller.hfreseller.databinding.FragmentEnterNumberBinding
import com.socialseller.hfreseller.utility.ProgressDialog
import com.socialseller.hfreseller.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class EnterNumberFragment : Fragment() {

    private var _binding: FragmentEnterNumberBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    private lateinit var progressDialog : ProgressDialog

    private lateinit var phone : String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentEnterNumberBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressDialog = ProgressDialog(requireContext())

        binding.btnNext.setOnClickListener {
            phone = binding.etPhoneNumber.text.toString().trim()

            if (phone.isEmpty()) {
                binding.tilPhoneNumber.error = "Please enter number"
            } else if (phone.length != 10) {
                binding.tilPhoneNumber.error = "Enter valid 10 digit number"
            } else {
                binding.tilPhoneNumber.error = null
                // ✅ Navigate to Verify Fragment & pass phone number

                viewModel.sendOtp(phone)

            }
        }

        // Observe UI state
        observeUiState()

        binding.signUpHereTextView.setOnClickListener {
            val action = EnterNumberFragmentDirections.actionEnterNumberFragmentToSignUpFragment()
            findNavController().navigate(action)
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when {
                        state.isLoading -> {
                            progressDialog.show()

                            // reset state after navigation (to avoid re-navigation on config change)
                            viewModel.resetState()
                        }
                        state.sendOtpResponse != null -> {
                            progressDialog.dismiss()
                            ToastUtil.showFancyToast(requireContext(), state.sendOtpResponse.message)

                            // Navigate to VerifyOtpFragment
                            val action = EnterNumberFragmentDirections
                                .actionEnterNumberFragmentToNumberVerifyFragment(phoneNumber= phone)
                            findNavController().navigate(action)

                            // reset state after navigation (to avoid re-navigation on config change)
                            viewModel.resetState()
                        }
                        state.error != null -> {
                            progressDialog.dismiss()
                            ToastUtil.showWarningToast(requireContext(), "No user exist with this number!! Please Sign up first!!")

                            // reset state after navigation (to avoid re-navigation on config change)
                            viewModel.resetState()
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null

    }
}