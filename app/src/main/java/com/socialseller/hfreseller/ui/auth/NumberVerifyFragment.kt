package com.socialseller.hfreseller.ui.auth

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.navArgs
import com.socialseller.hfreseller.HomeActivity
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.viewmodel.AuthViewModel
import com.socialseller.hfreseller.databinding.FragmentNumberVerifyBinding
import com.socialseller.hfreseller.utility.ProgressDialog
import com.socialseller.hfreseller.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class NumberVerifyFragment : Fragment() {

    private var _binding: FragmentNumberVerifyBinding? = null
    private val binding get() = _binding!!

    private var countDownTimer: CountDownTimer? = null
    private val otpTimeout: Long = 60000 // 1 minute in ms

    private val viewModel: AuthViewModel by viewModels()
    private lateinit var progressDialog: ProgressDialog

    private lateinit var phone: String
    private val args: NumberVerifyFragmentArgs by navArgs() // ✅ get phone number from args

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentNumberVerifyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressDialog = ProgressDialog(requireContext())

        phone = args.phoneNumber

        val maskedMobileNumber = "+91-XXX-XXX-" +phone?.takeLast(4)
        binding.textViewMaskMobile.text = "6 digit OTP sent to $maskedMobileNumber"

        binding.verifyOtpButton.setOnClickListener {
            val otp = getEnteredOtp()
            if (otp.length == 6) {
                viewModel.verifyOtp(phone, otp) // ✅ call ViewModel
            }else {
                ToastUtil.showWarningToast(requireContext(), "Enter valid 6-digit OTP")
            }
        }

        binding.textResendOtp.setOnClickListener {
            if (binding.textResendOtp.isEnabled) {
                // Call your resendOtp API here
                viewModel.sendOtp(phone) // 🔥 API call
                Toast.makeText(requireContext(), "Resending OTP...", Toast.LENGTH_SHORT).show()
                startOtpTimer() // restart timer after resend
            }
        }

//        binding.backButton.setOnClickListener {      findNavController().popBackStack(R.id.logInFragment, false) }

        setupOtpInputs()

        observeUiState()


    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when {
                        state.isLoading -> progressDialog.show()

                        state.verifyOtpResponse != null -> {
                             progressDialog.dismiss()
                            ToastUtil.showFancyToast(
                                requireContext(),
                                "OTP verified successfully"
                            )

                            // ✅ Navigate to next screen (e.g., HomeFragment)
                            startActivity(Intent(requireContext(), HomeActivity::class.java))
                            requireActivity().finish()

                            viewModel.resetState()
                        }

                        state.error != null -> {
                             progressDialog.dismiss()
                            ToastUtil.showWarningToast(requireContext(), state.error)
                            viewModel.resetState()
                        }
                    }
                }
            }
        }
    }

    private fun startOtpTimer() {
        binding.textResendOtp.isEnabled = false
        binding.textResendOtp.setTextColor(requireContext().getColor(R.color.app_color)) // during countdown


        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(otpTimeout, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                binding.textResendOtp.text = " Resend OTP in $seconds s"
            }

            override fun onFinish() {
                binding.textResendOtp.text = "Resend OTP"
                binding.textResendOtp.isEnabled = true
                binding.textResendOtp.setTextColor(requireContext().getColor(R.color.maroon)) // after finished
            }
        }.start()
    }

    private fun getEnteredOtp():String {
        return binding.otp1.text.toString() +
                binding.otp2.text.toString() +
                binding.otp3.text.toString() +
                binding.otp4.text.toString() +
                binding.otp5.text.toString() +
                binding.otp6.text.toString()
    }

    private fun setupOtpInputs() {
        val editTexts = listOf(
            binding.otp1,
            binding.otp2,
            binding.otp3,
            binding.otp4,
            binding.otp5,
            binding.otp6
        )

        for (i in editTexts.indices) {
            editTexts[i].addTextChangedListener(object : TextWatcher {

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    if (s?.length == 1 && i < editTexts.size - 1) {
                        editTexts[i + 1].requestFocus()
                    } else if (s?.isEmpty() == true && i > 0) {
                        editTexts[i - 1].requestFocus()
                    }
                    binding.verifyOtpButton.isEnabled = editTexts.all { it.text.isNotEmpty() }
                }
            })
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        countDownTimer?.cancel()
        _binding = null
    }
}