package com.socialseller.hfreseller.ui.address

import android.os.Bundle
import android.util.Log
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
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.adapter.address.AddressAdapter
import com.socialseller.hfreseller.data.model.address.Address
import com.socialseller.hfreseller.data.viewmodel.cart.CartViewModel
import com.socialseller.hfreseller.data.viewmodel.home.HomeViewModel
import com.socialseller.hfreseller.data.viewmodel.order.OrderViewModel
import com.socialseller.hfreseller.databinding.FragmentAddressBinding
import com.socialseller.hfreseller.ui.bottommodelsheet.AddAddressBottomSheet
import com.socialseller.hfreseller.utility.ProgressDialog
import com.socialseller.hfreseller.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AddressFragment : Fragment() {

    private var _binding: FragmentAddressBinding? = null
    private val binding get() = _binding!!

    private lateinit var addressAdapter: AddressAdapter
    private var selectedAddress: Address? = null
    private val orderViewModel: OrderViewModel by activityViewModels()
    private val cartViewModel: CartViewModel by activityViewModels()

    private val homeViewModel: HomeViewModel by activityViewModels()
    private val progressDialog: ProgressDialog by lazy {
        ProgressDialog(requireContext())
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentAddressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        homeViewModel.getUserAddress()
        observeUserAddress()

        setupRecyclerView()

        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnContinue.setOnClickListener {
            if (selectedAddress != null) {
                val finalOrder = orderViewModel.buildFinalOrder()
                if (finalOrder != null) {
                    Log.d("Order placed", "onViewCreated: $finalOrder")
                    orderViewModel.placeOrder(finalOrder)
                    //TODO need to observe
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Missing address or order data",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                Toast.makeText(requireContext(), "Please select an address", Toast.LENGTH_SHORT)
                    .show()
            }
        }
        binding.addAddress.setOnClickListener {
            val bottomSheet = AddAddressBottomSheet() { address ->
            }
            bottomSheet.show(parentFragmentManager, "AddAddressBottomSheet")
        }

        observePlacedOrder()
        observeEmptyCart()
    }

    private fun observePlacedOrder() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                orderViewModel.orderState.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
                                progressDialog.show()
                            }

                            state.data != null -> {
                                progressDialog.dismiss()
                                val data = state.data
                                ToastUtil.showFancyToast(
                                    requireContext(),
                                    "Order placed successfully"
                                )
                                orderViewModel.emptyCart()
                                cartViewModel.clearCart()

                            }

                            state.error != null -> {
                                progressDialog.show()
                                ToastUtil.showWarningToast(requireContext(), state.error)
                            }
                        }
                    }


                }

            }
        }
    }

    private fun observeEmptyCart() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                orderViewModel.emptyCartState.collect { event ->
                    event.getContentIfNotHandled()?.let{ state ->
                        when{
                            state.isLoading -> {
                                progressDialog.show()
                            }
                            state.data != null -> {
                                progressDialog.dismiss()
                                val data = state.data
                                findNavController().navigate(R.id.myOrderFragment)

                            }
                            state.error != null -> {
                                progressDialog.show()
                                ToastUtil.showWarningToast(requireContext(), state.error)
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
        addressAdapter = AddressAdapter(emptyList()) { address ->
            selectedAddress = address
            orderViewModel.setAddress(selectedAddress!!)
        }

        binding.recyclerViewAddress.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = addressAdapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}