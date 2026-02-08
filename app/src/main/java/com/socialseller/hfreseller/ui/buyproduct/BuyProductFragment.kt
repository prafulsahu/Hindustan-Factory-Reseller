package com.socialseller.hfreseller.ui.buyproduct

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.airbnb.lottie.LottieAnimationView
import com.bumptech.glide.Glide
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.adapter.address.AddressAdapter
import com.socialseller.hfreseller.data.model.address.Address
import com.socialseller.hfreseller.data.model.buy.BuyRequestRazorPay
import com.socialseller.hfreseller.data.model.buy.Consumer
import com.socialseller.hfreseller.data.model.buy.Variant
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlanVerifyRequest
import com.socialseller.hfreseller.data.viewmodel.booking.WalletAndRazorViewModel
import com.socialseller.hfreseller.data.viewmodel.home.HomeViewModel
import com.socialseller.hfreseller.databinding.FragmentBuyProductBinding
import com.socialseller.hfreseller.utility.PreferenceManager
import com.socialseller.hfreseller.utility.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject
import kotlin.getValue

@AndroidEntryPoint
class BuyProductFragment : Fragment() {
    private var _binding: FragmentBuyProductBinding? = null
    private val binding get() = _binding!!

    private val addressViewModel: HomeViewModel by activityViewModels()
    private val walletAndRazorViewModel: WalletAndRazorViewModel by viewModels()
    private lateinit var addressAdapter: AddressAdapter
    private var selectedAddress: Address? = null
    private val args: BuyProductFragmentArgs by navArgs()

    @Inject
    lateinit var preferenceManager: PreferenceManager
    private var razorKey: String? = null

    var quantity: String? = null

    lateinit var progressDialog: ProgressDialog

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentBuyProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        preferenceManager = PreferenceManager(requireContext())
        progressDialog = ProgressDialog(requireContext())

        addressViewModel.getUserAddress()
        observeUserAddress()

        setupRecyclerView()

        observeGlobalData()

        observePayOnline()

        buyOrderVerify()

        observeBuyViaWallet()

        binding.addAddressButton.setOnClickListener {
            findNavController().navigate(R.id.profileFragment)
        }

        binding.walletButton.setOnClickListener {
            quantity = binding.etQuantity.text.toString()
            if (quantity.isNullOrEmpty()) {
                binding.etQuantity.error = "Please enter quantity"
                Toast.makeText(requireContext(), "Please enter quantity", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (selectedAddress == null) {
                Toast.makeText(requireContext(), "Please select address", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val buyRequestRazorPay = BuyRequestRazorPay(
                UserId = preferenceManager.userId,
                AddressId = selectedAddress?.id ?: 0,
                payment_mode = "PREPAID",
                consumer = Consumer(
                    name = preferenceManager.name ?: "",
                    phone = preferenceManager.mobileNumber ?: "",
                    email = preferenceManager.email ?: "",
                    isResellerOrder = true
                ),
                variants = listOf(
                    Variant(
                        VariantId = args.variantId,
                        quantity = quantity.toString(),
                        sellingPrice = args.importPrice,
                        selectedSize=args.selectedSize
                    )
                )

            )
            walletAndRazorViewModel.buyViaWallet(buyRequestRazorPay)
        }

        binding.payOnlineButton.setOnClickListener {
            quantity = binding.etQuantity.text.toString()
            if (quantity.isNullOrEmpty()) {
                binding.etQuantity.error = "Please enter quantity"
                Toast.makeText(requireContext(), "Please enter quantity", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (selectedAddress == null) {
                Toast.makeText(requireContext(), "Please select address", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            walletAndRazorViewModel.getGlobalData() //Step 1

        }

        binding.tvProduct.text = "Product : ${args.productName}"
        binding.tvVariant.text = "variant : ${args.variantName} (${args.selectedSize})"
        binding.tvPrice.text = "Price :Rs ${args.importPrice}"
        Glide.with(requireContext())
            .load(args.imageUrl)
            .placeholder(R.drawable.dummy_image)
            .error(R.drawable.dummy_image)
            .into(binding.ivProduct)
    }

    private fun setupRecyclerView() {
        addressAdapter = AddressAdapter(emptyList()) { address ->
            selectedAddress = address
            binding.paymentLayout.visibility = View.VISIBLE
            binding.shippingRadioGroup.visibility = View.VISIBLE
        }

        binding.addressRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = addressAdapter
        }
    }

    private fun observeUserAddress() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                addressViewModel.userAddress.collect { state ->
                    when {
                        state.isLoading -> {
//                            binding.progressBar.visibility = View.VISIBLE
                        }

                        state.data != null -> {
                            val data = state.data
                            data.let { response ->
                                val data = response.data
                                if (data.isNotEmpty()) {
                                    addressAdapter.updateData(data)
                                    binding.addressRecyclerView.visibility = View.VISIBLE
//                                    binding.addAddressButton.visibility = View.GONE
                                } else {
                                    binding.addressRecyclerView.visibility = View.GONE
//                                    binding.addAddressButton.visibility = View.VISIBLE
                                }

                            }

                        }

                        state.error != null -> {

                        }
                    }
                }
            }
        }
    }

    private fun observeGlobalData() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                walletAndRazorViewModel.getGlobalData.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
                                progressDialog.show()
                            }

                            state.data != null -> {
                                progressDialog.dismiss()
                                val data = state.data
                                data.let { response ->
                                    val data = response.data
                                    razorKey = data.razorpay_key
                                }

                                val buyRequestRazorPay = BuyRequestRazorPay(
                                    UserId = preferenceManager.userId,
                                    AddressId = selectedAddress?.id ?: 0,
                                    payment_mode = "PREPAID",
                                    consumer = Consumer(
                                        name = preferenceManager.name ?: "",
                                        phone = preferenceManager.mobileNumber ?: "",
                                        email = preferenceManager.email ?: "",
                                        isResellerOrder = true
                                    ),
                                    variants = listOf(
                                        Variant(
                                            VariantId = args.variantId,
                                            quantity = quantity.toString(),
                                            sellingPrice = args.importPrice,
                                            selectedSize = args.selectedSize
                                        )
                                    )

                                )
//                                Log.d("CheckOutplan start", "observeGlobalData: $buyRequestRazorPay")
                                walletAndRazorViewModel.payOnline(buyRequestRazorPay)

                            }

                            state.error != null -> {
                                progressDialog.dismiss()
                                Toast.makeText(requireContext(), state.error, Toast.LENGTH_SHORT)
                                    .show()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun observePayOnline() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                walletAndRazorViewModel.payOnline.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
                                progressDialog.show()
                            }

                            state.data != null -> {
                                progressDialog.dismiss()
                                val data = state.data
                                data.let { response ->
                                    startPayment(
                                        response.data.id,
                                        razorKey ?: "",
                                        response.data.amount,
                                        response.data.currency
                                    )


                                }

                            }

                            state.error != null -> {
                                progressDialog.dismiss()
                                Toast.makeText(requireContext(), state.error, Toast.LENGTH_SHORT)
                                    .show()
                            }
                        }
                    }

                }
            }
        }
    }

    private fun startPayment(orderId: String, key: String, amount: Int, currency: String) {
        val checkout = Checkout()
        checkout.setKeyID(key)

        try {  // ✅ Must be activity, not context

            val options = JSONObject()
            options.put("name", "Hindustan Factory")
            options.put("description", "Buy Premium membership")
            options.put("order_id", orderId) // ✅ important: pass orderId from backend
            options.put("currency", currency)
            options.put("amount", amount) // Razorpay needs amount in paise

            val retryObj = JSONObject()
            retryObj.put("enabled", true)
            retryObj.put("max_count", 2)
            options.put("retry", retryObj)

            val prefill = JSONObject()
            prefill.put("email", preferenceManager.email ?: "user@gmail.com")
            prefill.put("contact", preferenceManager.mobileNumber ?: "9999999999")
            options.put("prefill", prefill)

            Log.d("CheckOutplan start", "startPayment: $options")

            checkout.open(activity, options)

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Error in payment: " + e.message, Toast.LENGTH_LONG)
                .show()
        }
    }

    private fun buyOrderVerify() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                walletAndRazorViewModel.buyOrderVerify.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
                                progressDialog.show()
                            }

                            state.data != null -> {
                                progressDialog.dismiss()
                                val data = state.data
                                data.let { response ->
                                    showSuccessDialog("Order Placed Successfully")

                                }

                            }

                            state.error != null -> {
                                Toast.makeText(requireContext(), state.error, Toast.LENGTH_SHORT)
                                    .show()
                                progressDialog.dismiss()
                            }
                        }
                    }

                }
            }
        }
    }

    private fun observeBuyViaWallet() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                walletAndRazorViewModel.buyViaWallet.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
                                progressDialog.show()
                            }

                            state.data != null -> {
                                progressDialog.dismiss()
                                val data = state.data
                                data.let { response ->
                                    showSuccessDialog("Order Placed Successfully")
//                                    addressViewModel.aboutMe()

                                }

                            }

                            state.error != null -> {
                                progressDialog.dismiss()
                                Toast.makeText(requireContext(), state.error, Toast.LENGTH_SHORT)
                                    .show()
                            }
                        }
                    }

                }
            }
        }
    }

    private fun showSuccessDialog(message: String = "Request successfully submitted") {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_success)
        dialog.setCancelable(true)

        // Transparent rounded corners
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        // Access views
        val messageText = dialog.findViewById<TextView>(R.id.message)
        val okButton = dialog.findViewById<Button>(R.id.noDataButton)
        val animationView = dialog.findViewById<LottieAnimationView>(R.id.noInternetAnimation)

        // Set message dynamically
        messageText.text = message

        // Start animation (optional, already autoplay in XML)
        animationView.playAnimation()

        // OK button click
        okButton.setOnClickListener {
            findNavController().navigateUp()
            dialog.dismiss()
        }

        dialog.show()
    }

    fun onPaymentSuccess(p0: String?, p1: PaymentData?) {
        val request = PremiumPlanVerifyRequest(
            razorpay_signature = p1?.signature ?: "",
            razorpay_order_id = p1?.orderId ?: "",
            razorpay_payment_id = p1?.paymentId ?: ""
        )

        walletAndRazorViewModel.buyOrderVerify(request)
    }

    fun onPaymentError(p0: Int, p1: String?, p2: PaymentData?) {
        Toast.makeText(requireContext(), "Payment Failed: $p1", Toast.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}