package com.socialseller.hfreseller.ui.carts

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.adapter.cart.CartAdapter
import com.socialseller.hfreseller.data.model.order.Consumer
import com.socialseller.hfreseller.data.model.order.OrderRequest
import com.socialseller.hfreseller.data.model.order.VariantRequest
import com.socialseller.hfreseller.data.roomdatabase.entity.CartItems
import com.socialseller.hfreseller.data.viewmodel.cart.CartViewModel
import com.socialseller.hfreseller.data.viewmodel.home.HomeViewModel
import com.socialseller.hfreseller.data.viewmodel.order.OrderViewModel
import com.socialseller.hfreseller.databinding.FragmentCartBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CartFragment : Fragment() {

    private  var _binding : FragmentCartBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: CartAdapter
//    private var cartItems = DummyCart.getCartItems()

    private val viewModel: CartViewModel by activityViewModels()
    private val homeViewModel: HomeViewModel by viewModels()
    private val orderViewModel: OrderViewModel by activityViewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentCartBinding.inflate(inflater,container,false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }
        binding.noDataButton.setOnClickListener {
            findNavController().navigateUp()
        }

        // Setup adapter
        adapter = CartAdapter(mutableListOf(),
            onCartUpdated = { updatedItems ->
                updateOrderSummary(updatedItems)
            },
            onItemRemoved = { item ->
                removeFromCartUnified(item)

            },
            onQuantityChanged = { item ->
                viewModel.updateCart(item) // ✅ update DB with new qty
            }
        )

        binding.recyclerCart.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerCart.adapter = adapter

        // ✅ Observe Room data
        viewLifecycleOwner.lifecycleScope.launchWhenStarted {
            viewModel.cartItems.collect { items ->
                Log.d("CartFragment", "onViewCreated: ${items.size}")
                if (items.isEmpty()) {
                    binding.allNotAvailable.visibility = View.VISIBLE
                    binding.dataScroll.visibility = View.GONE
                }else{
                    binding.allNotAvailable.visibility = View.GONE
                    binding.dataScroll.visibility = View.VISIBLE
                    adapter.setItems(items.toMutableList())
                    updateOrderSummary(items)
                    val orderRequest = OrderRequest(
                        payment_mode = "COD",
                        variants = items.map { item ->
                            VariantRequest(
                                VariantId = item.variantId,
                                quantity = item.quantity,
                                selectedSize = item.selectedSize!!
                            )
                        },
                        consumer = Consumer(
                            name = "",
                            email = "",
                            phone = "",
                            isResellerOrder = false
                        ),
                        AddressId = 0,
                        ResellerId = 1
                    )
                    orderViewModel.orderRequest = orderRequest


                }

            }
        }


        // Checkout button
        binding.btnCheckout.setOnClickListener {
//            Toast.makeText(requireContext(), "Checkout clicked!", Toast.LENGTH_SHORT).show()
            val orderRequest =

            findNavController().navigate(R.id.addressFragment)
        }

        binding.cardWishList.setOnClickListener {
            findNavController().navigate(R.id.wishListFragment)
        }

        observeRemoveFromCart()

    }
    private fun removeFromCartUnified(item:CartItems){

        viewModel.removeFromCart(item) // ✅ update DB
        homeViewModel.removeFromCart(item.variantId) // ✅ update API

    }
    private fun observeRemoveFromCart() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                homeViewModel.removeFromCart.collect { state ->
                    when {
                        state.isLoading -> {
                            Log.d("remove from cart", "observeAddToCart: loading")
                        }
                        state.data != null -> {
                            Log.d("remove from cart", "observeAddToCart: ${state.data.message}")
                            Toast.makeText(requireContext(), state.data.message, Toast.LENGTH_SHORT)
                                .show()
                        }
                        state.error != null -> {
                            Log.d("remove from cart", "observeAddToCart: ${state.error}")
                            Toast.makeText(requireContext(), state.error, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun updateOrderSummary(items: List<CartItems>) {
        val subtotal = items.sumOf { it.sellingPrice * it.quantity }
        val deliveryCharge = items.sumOf { it.shippingValue * it.quantity }
        val total = subtotal + deliveryCharge

        binding.tvSubtotal.text = "₹${subtotal}"
        binding.tvDeliveryCharge.text = "₹${deliveryCharge}"
        binding.tvTotal.text = "₹${total}"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null

    }
}