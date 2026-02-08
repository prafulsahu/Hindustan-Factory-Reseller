package com.socialseller.hfreseller.ui.orderedproductdetails

import android.os.Bundle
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
import com.socialseller.hfreseller.adapter.orderproductdetails.OrderProductDetailsAdapter
import com.socialseller.hfreseller.data.viewmodel.order.OrderViewModel
import com.socialseller.hfreseller.databinding.FragmentOrderProductDetailsBinding
import com.socialseller.hfreseller.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class OrderProductDetailsFragment : Fragment() {

    private var _binding: FragmentOrderProductDetailsBinding? = null
    private val binding get() = _binding!!

    private val orderViewModel: OrderViewModel by activityViewModels()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentOrderProductDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val args = OrderProductDetailsFragmentArgs.fromBundle(requireArguments())
        val orderId = args.orderId

        orderViewModel.getOrderDetails(orderId)
        observeOrderDetails()

        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }

    }

    private fun observeOrderDetails() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                orderViewModel.orderDetailsState.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
//                            progressDialog.show()
                            }

                            state.data != null -> {
                                val data = state.data.data
                                binding.tvConsumerName.text = data.consumer_name
                                binding.tvConsumerEmail.text = data.consumer_email
                                binding.tvConsumerMobile.text = data.consumer_phone

                                binding.tvOrderId.text = "Order ID : ${data.slug}"
                                binding.tvPaymentMethod.text = "Payment Mode : ${data.payment_mode}"

                                binding.tvSubTotalItem.text =
                                    "Subtotal (${data.orderVariants.size} item)"
                                val subTotal = data.orderVariants.sumOf { it.price }
                                val shippingCharge =
                                    data.orderVariants.sumOf { it.variant.product.shipping_value.toInt() }
                                binding.tvSubTotalPrice.text = subTotal.toString()
                                binding.tvShippingCharge.text = shippingCharge.toString()
                                val totalAmount = subTotal + shippingCharge
                                binding.tvTotalAmount.text = totalAmount.toString()

                                val adapter = OrderProductDetailsAdapter(data.orderVariants)
                                binding.recyclerViewOrderDetails.layoutManager =
                                    LinearLayoutManager(requireContext())
                                binding.recyclerViewOrderDetails.adapter = adapter


                            }

                            state.error != null -> {
//                            progressDialog.show()
                                ToastUtil.showWarningToast(requireContext(), state.error)
                            }
                        }
                    }
                }


            }
        }
    }
}