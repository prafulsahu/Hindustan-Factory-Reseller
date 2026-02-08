package com.socialseller.hfreseller.ui.myorder

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialseller.hfreseller.adapter.myorder.MyOrdersAdapter
import com.socialseller.hfreseller.data.viewmodel.order.OrderViewModel
import com.socialseller.hfreseller.databinding.FragmentMyOrderBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MyOrderFragment : Fragment() {

    private var _binding: FragmentMyOrderBinding? = null
    private val binding get() = _binding!!

    private val orderViewModel: OrderViewModel by activityViewModels()
    private lateinit var adapter: MyOrdersAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentMyOrderBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        orderViewModel.getMyOrders()
        observeMyOrders()

        binding.noDataButton.setOnClickListener {
            findNavController().navigateUp()
        }




        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.chipGroupOrders.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val chipId = checkedIds[0]
                val chip = group.findViewById<com.google.android.material.chip.Chip>(chipId)
                val text = chip?.text.toString()

                val selectedText = when (text.trim().lowercase()) {
                    "in transit" -> "INTRANSIT"
                    "out for delivery" -> "OUT_FOR_DELIVERY"
                    "all orders" -> "All Orders"
                    else -> text.replace(" ", "_").uppercase()  // default rule
                }
                if (selectedText.equals("All Orders", false)) {
                    orderViewModel.getMyOrders()
                } else {
                    orderViewModel.getMyOrders(selectedText)
                }
            }
        }
    }

    private fun observeMyOrders() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                orderViewModel.myOrderState.collect { state ->
                    when {
                        state.isLoading -> {
                            binding.myOrderShimmer.visibility = View.VISIBLE
                            binding.noProducts.visibility = View.GONE
                            binding.myOrders.visibility = View.GONE
                            Log.d("MyOrderFragment", "observeMyOrders: Loading")
                        }

                        state.data != null -> {
                            binding.myOrderShimmer.visibility = View.GONE
                            val data = state.data.data
                            Log.d("MyOrderFragment", "observeMyOrders: $data")
                            if (data.isEmpty()) {
                                binding.myOrders.visibility = View.GONE
                                binding.myOrderShimmer.visibility = View.GONE
                                binding.noProducts.visibility = View.VISIBLE
                            } else {
                                adapter = MyOrdersAdapter(data){
                                    val action = MyOrderFragmentDirections.actionMyOrderFragmentToOrderProductDetailsFragment(it.id)
                                    findNavController().navigate(action)
                                } // start with empty
                                binding.myOrders.layoutManager =
                                    LinearLayoutManager(requireContext())
                                binding.myOrders.adapter = adapter

                                binding.noProducts.visibility = View.GONE
                                binding.myOrders.visibility = View.VISIBLE
                            }

                        }

                        state.error != null -> {
                            binding.myOrderShimmer.visibility = View.GONE
                            binding.myOrders.visibility = View.GONE
                            binding.noProducts.visibility = View.VISIBLE
                            Log.d("MyOrderFragment", "observeMyOrders: ${state.error}")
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