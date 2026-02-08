package com.socialseller.hfreseller.ui.auth

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.auth.RegisterRequest
import com.socialseller.hfreseller.data.viewmodel.AuthViewModel
import com.socialseller.hfreseller.databinding.FragmentSignUpBinding
import com.socialseller.hfreseller.utility.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SignUpFragment : Fragment() {

    private var _binding: FragmentSignUpBinding? = null
    private val binding get() = _binding!!

    lateinit var progressDialog: ProgressDialog

    private val authViewModel: AuthViewModel by viewModels()



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentSignUpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        progressDialog = ProgressDialog(requireContext())

        // ✅ Submit click
        binding.submitBtn.setOnClickListener {
            if (validateFields()) {
                val request = RegisterRequest(
                    name = binding.nameET.text.toString().trim(),
                    email = binding.emailET.text.toString().trim(),
                    username = binding.emailET.text.toString().trim(),
                    phone = "+91${binding.phoneET.text.toString().trim()}"
                )

                authViewModel.register(request)
            }
        }

        observeRegister()

        binding.signInHereTextView.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun observeRegister() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.register.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
                                // show loading indicator if you have one
                                progressDialog.show()
                            }

                            state.data != null -> {
                                val messages = state.data.message
                                progressDialog.dismiss()
                                Toast.makeText(
                                    context,
                                    "✅ $messages",
                                    Toast.LENGTH_SHORT
                                ).show()

                                findNavController().navigateUp()
                            }

                            state.error != null -> {
                                progressDialog.dismiss()
                                Toast.makeText(context, "❌ ${state.error}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }

    }

    // ✅ Validate user input before submitting
    private fun validateFields(): Boolean {
        val name = binding.nameET.text.toString().trim()
        val email = binding.emailET.text.toString().trim()
        val phone = binding.phoneET.text.toString().trim()

        return when {
            name.isEmpty() -> {
                binding.nameET.error = "Please enter name"
                false
            }
            email.isEmpty() -> {
                binding.emailET.error = "Please enter email"
                false
            }
            phone.isEmpty() -> {
                binding.phoneET.error = "Please enter phone number"
                false
            }
            else -> true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}