package com.socialseller.hfreseller.ui.address

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialseller.hfreseller.adapter.address.AddressSavedAdapter
import com.socialseller.hfreseller.data.model.address.Address
import com.socialseller.hfreseller.data.viewmodel.home.HomeViewModel
import com.socialseller.hfreseller.databinding.FragmentSavedAddressBinding
import com.socialseller.hfreseller.ui.bottommodelsheet.AddAddressBottomSheet
import com.socialseller.hfreseller.utility.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class SavedAddressFragment : Fragment() {

    private var _binding: FragmentSavedAddressBinding? = null
    private val binding get() = _binding!!

    private val homeViewModel: HomeViewModel by activityViewModels()
    private lateinit var addressAdapter: AddressSavedAdapter
    private lateinit var progressDialog : ProgressDialog
    private var selectedAddress: Address? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentSavedAddressBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressDialog = ProgressDialog(requireContext())

        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }

        homeViewModel.getUserAddress()
        observeUserAddress()

        observeDeleteAddress()

        setupRecyclerView()

        binding.addAddress.setOnClickListener {
            val bottomSheet = AddAddressBottomSheet() { address ->
            }
            bottomSheet.show(parentFragmentManager, "AddAddressBottomSheet")
        }
    }

    private fun observeDeleteAddress() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                homeViewModel.deleteAddressUser.collect { event ->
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
                                homeViewModel.getUserAddress()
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

    private fun observeUserAddress() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                homeViewModel.userAddress.collect { state ->
                    when {
                        state.isLoading -> {
//                            binding.progressBar.visibility = View.VISIBLE
                        }

                        state.data != null -> {
                            val data = state.data
                            data.let { response ->
                                val data = response.data
                                addressAdapter.updateData(data)
                            }

                        }

                        state.error != null -> {

                        }
                    }
                }
            }
        }
    }

    private fun setupRecyclerView() {
        addressAdapter = AddressSavedAdapter(emptyList(), onDeleteAddress = { address ->
//            Toast.makeText(context, "Delete: ${address.name}", Toast.LENGTH_SHORT).show()
            homeViewModel.deleteAddressUser(address.id)
        }, onEditAddress = { address ->
            Toast.makeText(context, "Edit: Feature available soon!!", Toast.LENGTH_SHORT).show()
        })

        binding.recyclerViewAddress.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = addressAdapter
        }
    }
}