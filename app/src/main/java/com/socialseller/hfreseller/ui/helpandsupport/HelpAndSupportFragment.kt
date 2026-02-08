package com.socialseller.hfreseller.ui.helpandsupport

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.socialseller.hfreseller.data.viewmodel.profile.ProfileViewModel
import com.socialseller.hfreseller.databinding.FragmentHelpAndSupportBinding
import com.socialseller.hfreseller.utility.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HelpAndSupportFragment : Fragment() {

    private var _binding: FragmentHelpAndSupportBinding? = null
    private val binding get() = _binding!!

    private val profileViewModel: ProfileViewModel by viewModels()

    private lateinit var progressDialog: ProgressDialog


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentHelpAndSupportBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        profileViewModel.globalBrand()
        observeGlobalBrand()

        progressDialog = ProgressDialog(requireContext())

        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }


    }

    private fun observeGlobalBrand() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                profileViewModel.globalBrand.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when{
                            state.isLoading -> {
                                // show loading
                                progressDialog.show()
                                Log.d("globalBrand", "observeGlobalBrand: Loading...")
                            }
                            state.data != null -> {
                                progressDialog.dismiss()
                                val data = state.data.data
                                binding.emailTextView.text = data.email
                                binding.whatsappTextView.text = data.whatsapp_number
                                binding.nameTextView.text = data.name
                                binding.address.text = data.address
                                binding.instagram.text = data.instagram
                                binding.facebook.text = data.facebook
                                binding.youtube.text = data.youtube
                                binding.helpAndSupportScrollView.visibility = View.VISIBLE

                            }
                            state.error != null -> {
                                progressDialog.dismiss()
                                Log.d("globalBrand", "observeGlobalBrand: Loading...${state.error}")
                                // show error
                            }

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