package com.socialseller.hfreseller.ui.profile

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.airbnb.lottie.LottieAnimationView
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.adapter.profile.TabAdapter
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlanRequest
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlanVerifyRequest
import com.socialseller.hfreseller.data.model.profile.AddMoneyRequest
import com.socialseller.hfreseller.data.model.profile.BankAccountDetails
import com.socialseller.hfreseller.data.model.profile.BankDetails
import com.socialseller.hfreseller.data.model.profile.BankTransferRequest
import com.socialseller.hfreseller.data.model.profile.TabItem
import com.socialseller.hfreseller.data.model.profile.UPIAccountDetails
import com.socialseller.hfreseller.data.model.profile.UPITransferRequest
import com.socialseller.hfreseller.data.viewmodel.profile.ProfileViewModel
import com.socialseller.hfreseller.data.viewmodel.reseller.ResellerViewModel
import com.socialseller.hfreseller.databinding.BottomSheetPaymentBinding
import com.socialseller.hfreseller.databinding.FragmentProfileBinding
import com.socialseller.hfreseller.databinding.WithdrawFundBottomSheetBinding
import com.socialseller.hfreseller.ui.auth.AuthActivity
import com.socialseller.hfreseller.ui.bottommodelsheet.PremiumPlanBottomSheet
import com.socialseller.hfreseller.utility.PreferenceManager
import com.socialseller.hfreseller.utility.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    var amountInInt = 0

    @Inject
    lateinit var preferenceManager: PreferenceManager

    private val profileViewModel: ProfileViewModel by activityViewModels()

    private val resellerViewModel: ResellerViewModel by activityViewModels()

    private lateinit var progressDialog: ProgressDialog

    private lateinit var tabAdapter: TabAdapter
    private val tabs = mutableListOf<TabItem>()

    lateinit var bottomSheetDialog: BottomSheetDialog

    private var activeBottomSheetBinding: BottomSheetPaymentBinding? = null

    // ✅ Modern file picker using Activity Result API
    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            val name = getFileName(requireContext(), selectedUri)
            activeBottomSheetBinding?.apply {
                tvUpload.text = name
                inputLayout.visibility = View.VISIBLE

                btnUploadFile.setOnClickListener {

                    val amount = etAmount.text.toString()
                    if (amount.isEmpty()) {
                        etAmount.error = "Enter amount"
                        etAmount.requestFocus()
                        return@setOnClickListener
                    }
                    amountInInt = amount.toInt()
                    bottomSheetDialog.dismiss()

                    // ✅ Convert URI to File
                    val file = createFileFromUri(selectedUri)
                    file?.let {
                        profileViewModel.fileUpload(it)
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        preferenceManager = PreferenceManager(requireContext())
        setupTabs()
//        loadSalesData("All") // default
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressDialog = ProgressDialog(requireContext())

        binding.userName.text = preferenceManager.name
        binding.userEmail.text = preferenceManager.email
        binding.textViewWalletBalance.text = preferenceManager.walletBalance.toString()
        Glide.with(requireContext()).load(preferenceManager.avatar)
            .placeholder(R.drawable.dummy_image).into(binding.avatar)



        binding.goToCart.setOnClickListener {
            findNavController().navigate(R.id.cartFragment)
        }

        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.myOrderLayout.setOnClickListener {
            findNavController().navigate(R.id.myOrderFragment)

        }

        binding.myProfileLayout.setOnClickListener {
            findNavController().navigate(R.id.profileInfoFragment)
        }

        binding.collectionLayout.setOnClickListener {
            findNavController().navigate(R.id.wishListFragment)
        }

        binding.serviceLayout.setOnClickListener {
            findNavController().navigate(R.id.servicesFragment)
        }

        binding.coursesLayout.setOnClickListener {
            findNavController().navigate(R.id.coursesFragment)
        }

        binding.myAddresses.setOnClickListener {
            findNavController().navigate(R.id.savedAddressFragment)
        }
        binding.helpAndSupportLayout.setOnClickListener {
            findNavController().navigate(R.id.helpAndSupportFragment)
        }

        binding.logoutLayout.setOnClickListener {
            preferenceManager.logout()
            startActivity(Intent(requireContext(), AuthActivity::class.java))
            requireActivity().finish()
        }

        resellerViewModel.aboutMe()
        observeAboutMe()

        binding.btnAddFund.setOnClickListener {
            profileViewModel.getBankDetails()
        }
        observeBankDetails()

        binding.btnWithdrawFund.setOnClickListener {
            showWithdrawBottomSheet()
        }
        requestWithdrawalObserve()

        observeFileUpload()
        observeAddMoney()

        textPremiumPlanSetUp()

        binding.tvWholesale.setOnClickListener {
            profileViewModel.getPlans()
        }
        observePremiumPlan()

        verifyPlan()

        observePlanCheckOut()
    }

    private fun textPremiumPlanSetUp() {
        if (preferenceManager.isPremium) {
            selectWholesale()
        } else {
            selectDropship()
        }
    }

    fun selectDropship() {
        binding.tvDropship.setBackgroundResource(R.drawable.bg_segment_left_selected)
        binding.tvWholesale.setBackgroundResource(R.drawable.bg_segment_right_unselected)
        binding.tvDropship.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        binding.tvWholesale.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                R.color.app_color
            )
        )
    }

    fun selectWholesale() {
        binding.tvDropship.setBackgroundResource(R.drawable.bg_segment_left_unselected)
        binding.tvWholesale.setBackgroundResource(R.drawable.bg_segment_right_selected)
        binding.tvDropship.setTextColor(ContextCompat.getColor(requireContext(), R.color.app_color))
        binding.tvWholesale.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
    }

    private fun createFileFromUri(uri: Uri): File? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val file = File(requireContext().cacheDir, getFileName(requireContext(), uri))
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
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
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun observeAboutMe() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                resellerViewModel.aboutMe.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
//                            binding.progressbar.visibility = View.VISIBLE
                                binding.textViewWalletBalance.text = "Loading...."

                            }

                            state.data != null -> {
//                                binding.swipeRefresh.isRefreshing = false
                            val walletBalance = state.data.data.wallet_balance
                                binding.textViewWalletBalance.text = "₹${walletBalance}"
//                            (activity as? HomeActivity)?.findViewById<TextView>(R.id.walletBalance)?.text = "₹${walletBalance}"
                            }

                            state.error != null -> {
//                                binding.swipeRefresh.isRefreshing = false

                            }
                        }
                    }


                }
            }
        }
    }


    private fun requestWithdrawalObserve() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                profileViewModel.requestWithdrawal.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
                                // show loading
                                progressDialog.show()
                            }

                            state.data != null -> {
                                progressDialog.dismiss()
                                val data = state.data.message
                                showSuccessDialog(data)
                            }

                            state.error != null -> {
                                progressDialog.dismiss()
                                // show error
                            }
                        }
                    }
                }
            }
        }
    }

    private fun observeBankDetails() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                profileViewModel.bankDetails.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
                                // show loading
                                progressDialog.show()
                            }

                            state.data != null -> {
                                progressDialog.dismiss()
                                val data = state.data.data
                                showPaymentBottomSheet(data)
                            }

                            state.error != null -> {
                                progressDialog.dismiss()
                                // show error
                            }
                        }
                    }
                }
            }
        }
    }

    private fun observeFileUpload() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                profileViewModel.fileUpload.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
                                // show loading
                                progressDialog.show()
                            }

                            state.data != null -> {
                                progressDialog.dismiss()
                                val data = state.data.firstOrNull()?.id ?: 0
                                profileViewModel.addMoney(
                                    AddMoneyRequest(
                                        amount = amountInInt,
                                        screenshot = data
                                    )
                                )
//                                showSuccessDialog()

                            }

                            state.error != null -> {
                                progressDialog.dismiss()
                                // show error
                            }
                        }
                    }
                }
            }
        }
    }

    private fun observeAddMoney() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                profileViewModel.addMoney.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
                                // show loading
                                progressDialog.show()
                            }

                            state.data != null -> {
                                progressDialog.dismiss()
                                val data = state.data.message
                                showSuccessDialog(data)

                            }

                            state.error != null -> {
                                progressDialog.dismiss()
                                // show error
                            }
                        }
                    }
                }
            }
        }
    }

    private fun observePremiumPlan() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                profileViewModel.premiumPlan.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
                                // show loading
                                progressDialog.show()
                            }

                            state.data != null -> {
                                progressDialog.dismiss()
                                val data = state.data
                                PremiumPlanBottomSheet(data.data) { selectedPlan ->
                                    profileViewModel.planCheckOut(
                                        PremiumPlanRequest(
                                            plan_id = selectedPlan.id
                                        )
                                    )
                                }.show(parentFragmentManager, "PremiumPlansBottomSheet")
                            }

                            state.error != null -> {
                                progressDialog.dismiss()
                                // show error
                            }
                        }
                    }
                }
            }
        }
    }

    private fun observePlanCheckOut() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                profileViewModel.planCheckOut.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
                                // show loading
                                progressDialog.show()
                            }

                            state.data != null -> {
                                progressDialog.dismiss()
                                val data = state.data.data
                                startPayment(data.id, state.data.key, data.amount, data.currency)
                            }

                            state.error != null -> {
                                Log.d("CheckOutplan ", "observePlanCheckOut: ${state.error}")
                                progressDialog.dismiss()
                                // show error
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


    private fun setupTabs() {
        tabs.addAll(
            listOf(
                TabItem("All", true),
                TabItem("Today"),
                TabItem("Yesterday"),
                TabItem("Weekly"),
                TabItem("Monthly")
            )
        )

        tabAdapter = TabAdapter(tabs) { position ->
            updateSelection(position)
        }

//        binding.recyclerTabs.layoutManager =
//            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
//        binding.recyclerTabs.adapter = tabAdapter
    }

    private fun updateSelection(selectedPos: Int) {
        tabs.forEachIndexed { index, tab ->
            tab.isSelected = index == selectedPos
        }
        tabAdapter.notifyDataSetChanged()

        val selectedTab = tabs[selectedPos].title
//        loadSalesData(selectedTab)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null

    }

    private fun showPaymentBottomSheet(data: BankDetails) {
        bottomSheetDialog = BottomSheetDialog(requireContext())
        val binding = BottomSheetPaymentBinding.inflate(LayoutInflater.from(requireContext()))
        bottomSheetDialog.setContentView(binding.root)

        // Keep binding reference
        activeBottomSheetBinding = binding

        // Default view
        binding.chipQr.isChecked = true

        Glide.with(requireContext()).load(data.qr_image.url).into(binding.imgQr)
        binding.layoutQr.visibility = View.VISIBLE //layoutUpload

        binding.etAccountName.text = "A/C Holder Name : ${data.account_holder_name}"
        binding.etAccountNumber.text = "Account Number : ${data.account_number}"
        binding.etIfsc.text = "IFSC Code : ${data.ifsc_code}"
        binding.layoutBank.visibility = View.GONE


        binding.chipGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                binding.chipQr.id -> {
                    binding.layoutQr.visibility = View.VISIBLE
                    binding.layoutBank.visibility = View.GONE
                }

                binding.chipBank.id -> {
                    binding.layoutQr.visibility = View.GONE
                    binding.layoutBank.visibility = View.VISIBLE
                }
            }
        }

        // ✅ Choose file click
        binding.btnChooseFile.setOnClickListener {
            // Create a chooser that filters to only image and PDF
            val mimeTypes = arrayOf("image/*", "application/pdf")

            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*" // needed to use multiple MIME types
                putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
            }

            // Use the Activity Result launcher
            filePickerLauncher.launch("*/*")
        }

        bottomSheetDialog.show()
    }

    private fun showWithdrawBottomSheet() {
        bottomSheetDialog = BottomSheetDialog(requireContext())
        val binding = WithdrawFundBottomSheetBinding.inflate(LayoutInflater.from(requireContext()))
        bottomSheetDialog.setContentView(binding.root)

        // Default view
        binding.chipUpiId.isChecked = true
        var isUPI = true
        binding.etUpiId.visibility = View.VISIBLE
        binding.layoutBank.visibility = View.GONE

        binding.etUserName.setText(preferenceManager.name ?: "")

        binding.buttonRequest.setOnClickListener {
            val userName = binding.etUserName.text.toString().trim()
            val amountStr = binding.etAmount.text.toString().trim()

            // Common Validation
            if (userName.isEmpty()) {
                binding.etUserName.error = "Enter your name"
                binding.etUserName.requestFocus()
                return@setOnClickListener
            }

            if (amountStr.isEmpty()) {
                binding.etAmount.error = "Enter amount"
                binding.etAmount.requestFocus()
                return@setOnClickListener
            }

            val amount = amountStr.toDoubleOrNull()
            if (amount == null || amount <= 0) {
                binding.etAmount.error = "Enter valid amount"
                binding.etAmount.requestFocus()
                return@setOnClickListener
            }

            // UPI Validation
            if (isUPI) {
                val upiId = binding.etUpiId.text.toString().trim()

                if (upiId.isEmpty()) {
                    binding.etUpiId.error = "Enter UPI ID"
                    binding.etUpiId.requestFocus()
                    return@setOnClickListener
                }

                val upiRegex = Regex("^[\\w.-]+@[\\w.-]+$")
                if (!upiRegex.matches(upiId)) {
                    binding.etUpiId.error = "Enter valid UPI ID (e.g. name@bank)"
                    binding.etUpiId.requestFocus()
                    return@setOnClickListener
                }

                // Valid → Send Request
                profileViewModel.requestWithdrawalUpi(
                    UPITransferRequest(
                        amount = amount,
                        method = "UPI",
                        account_details = UPIAccountDetails(
                            upiId = upiId,
                            holderName = userName
                        )
                    )
                )
            }
            // Bank Validation
            else {
                val accountName = binding.etAccountName.text.toString().trim()
                val accountNumber = binding.etAccountNumber.text.toString().trim()
                val ifsc = binding.etIfsc.text.toString().trim()
                val bankName = binding.etBankName.text.toString().trim()

                if (accountName.isEmpty()) {
                    binding.etAccountName.error = "Enter account holder name"
                    binding.etAccountName.requestFocus()
                    return@setOnClickListener
                }

                if (accountNumber.isEmpty() || accountNumber.length < 9) {
                    binding.etAccountNumber.error = "Enter valid account number"
                    binding.etAccountNumber.requestFocus()
                    return@setOnClickListener
                }

                val ifscRegex = Regex("^[A-Z]{4}0[A-Z0-9]{6}$")
                if (!ifscRegex.matches(ifsc)) {
                    binding.etIfsc.error = "Enter valid IFSC code"
                    binding.etIfsc.requestFocus()
                    return@setOnClickListener
                }

                if (bankName.isEmpty()) {
                    binding.etBankName.error = "Enter bank name"
                    binding.etBankName.requestFocus()
                    return@setOnClickListener
                }

                // Valid → Send Request
                profileViewModel.requestWithdrawalBank(
                    BankTransferRequest(
                        amount = amount,
                        method = "BANK_TRANSFER",
                        account_details = BankAccountDetails(
                            accountNumber = accountNumber,
                            ifsc = ifsc,
                            bankName = bankName,
                            holderName = accountName
                        )
                    )
                )
            }

            bottomSheetDialog.dismiss()
        }

        // Chip toggle
        binding.chipGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                binding.chipUpiId.id -> {
                    binding.etUpiId.visibility = View.VISIBLE
                    binding.layoutBank.visibility = View.GONE
                    isUPI = true
                }

                binding.chipBankDetails.id -> {
                    binding.etUpiId.visibility = View.GONE
                    binding.layoutBank.visibility = View.VISIBLE
                    isUPI = false
                }
            }
        }

        bottomSheetDialog.show()
    }


    // Helper to get filename from URI
    private fun getFileName(context: Context, uri: Uri): String {
        var name = "selected_file"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) {
                name = cursor.getString(nameIndex)
            }
        }
        return name
    }

    fun onPaymentSuccess(p0: String?, p1: PaymentData?) {
        val request = PremiumPlanVerifyRequest(
            razorpay_signature = p1?.signature ?: "",
            razorpay_order_id = p1?.orderId ?: "",
            razorpay_payment_id = p1?.paymentId ?: ""
        )

        profileViewModel.planVerify(request)
        Log.d("CheckOutplan start", "onPaymentError: $p1")
        Log.d("CheckOutplan start", "onPaymentError: $p0")
    }

    fun onPaymentError(p0: Int, p1: String?, p2: PaymentData?) {
        Toast.makeText(requireContext(), "Payment Failed: $p1", Toast.LENGTH_LONG).show()
        Log.d("CheckOutplan start", "onPaymentError: $p1")
        Log.d("CheckOutplan start", "onPaymentError: $p2")
    }

    private fun verifyPlan() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                profileViewModel.verifyPlan.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
                                // show loading
                                progressDialog.show()
                            }

                            state.data != null -> {
                                progressDialog.dismiss()
                                preferenceManager.isPremium = true
                                textPremiumPlanSetUp()
                                showSuccessDialog("You are now premium member!!")
                            }

                            state.error != null -> {
                                progressDialog.dismiss()
                                // show error
                            }
                        }
                    }

                }
            }
        }
    }


}