package com.socialseller.hfreseller.ui.productdetails

import android.app.Dialog
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.text.HtmlCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import com.airbnb.lottie.LottieAnimationView
import com.bumptech.glide.Glide
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.adapter.productdetails.SizesAdapter
import com.socialseller.hfreseller.adapter.productdetails.VariantsAdapter
import com.socialseller.hfreseller.adapter.review.ReviewLoadStateAdapter
import com.socialseller.hfreseller.adapter.review.ReviewsAdapter
import com.socialseller.hfreseller.adapter.youmaylike.ProductYouMayLikeAdapter
import com.socialseller.hfreseller.data.FeatureBrandData
import com.socialseller.hfreseller.data.model.booking.BookingRequest
import com.socialseller.hfreseller.data.model.cart.AddToCartRequest
import com.socialseller.hfreseller.data.model.check.CheckProductRequest
import com.socialseller.hfreseller.data.model.productdetails.Variant
import com.socialseller.hfreseller.data.model.productdetails.apiproductdetails.Product
import com.socialseller.hfreseller.data.model.review.Summary
import com.socialseller.hfreseller.data.roomdatabase.entity.CartItems
import com.socialseller.hfreseller.data.viewmodel.booking.WalletAndRazorViewModel
import com.socialseller.hfreseller.data.viewmodel.cart.CartViewModel
import com.socialseller.hfreseller.data.viewmodel.home.HomeViewModel
import com.socialseller.hfreseller.data.viewmodel.reseller.ResellerViewModel
import com.socialseller.hfreseller.data.viewmodel.review.ProductReviewViewModel
import com.socialseller.hfreseller.databinding.FragmentProductDetailsBinding
import com.socialseller.hfreseller.databinding.ItemRatingSummaryBinding
import com.socialseller.hfreseller.ui.bottommodelsheet.AddReviewBottomSheet
import com.socialseller.hfreseller.utility.PreferenceManager
import com.socialseller.hfreseller.utility.ProgressDialog
import com.socialseller.hfreseller.utility.SharePopUp
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class ProductDetailsFragment : Fragment() {

    private var _binding: FragmentProductDetailsBinding? = null
    private val binding get() = _binding!!

    private lateinit var summaryBinding: ItemRatingSummaryBinding

    private lateinit var adapter: VariantsAdapter
    private lateinit var adapterYouMayLike: ProductYouMayLikeAdapter
    private val walletAndRazorViewModel: WalletAndRazorViewModel by activityViewModels()
    private val resellerViewModel: ResellerViewModel by activityViewModels()

    @Inject
    lateinit var preferenceManager: PreferenceManager

    private val homeViewModel: HomeViewModel by viewModels()
    private val cartViewModel: CartViewModel by activityViewModels()
    private val reviewViewModel: ProductReviewViewModel by viewModels()
    private lateinit var adapterReview: ReviewsAdapter
    lateinit var progressDialog: ProgressDialog

    var variantId = 0
    var quantityOfVariant = 0
    var productName = ""
    var variantName = ""
    var shippingValue = 0
    var sellingPrice = 0
    var imageUrl = ""
    var selectedSize: String? = null
    var dataProduct: Product? = null
    var productId = 0
    var startDate: String? = null
    var endDate: String? = null
    var totalDays: Int = 0

//    productDetails


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentProductDetailsBinding.inflate(inflater, container, false)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.productsDetails.setPadding(
                16,
                16,
                16,
                systemBarsInsets.bottom // add safe area padding
            )
            insets
        }
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        preferenceManager = PreferenceManager(requireContext())
        progressDialog = ProgressDialog(requireContext())
        summaryBinding = binding.includeRatingSummary

        val args = ProductDetailsFragmentArgs.fromBundle(requireArguments())
        productId = args.productId

        if (preferenceManager.isInWishList(productId)) {
            binding.wishListImageView.setImageResource(R.drawable.favorite_filled)
        } else {
            binding.wishListImageView.setImageResource(R.drawable.favorite_24px)
        }

        binding.wishListImageView.setOnClickListener {
            if (preferenceManager.isInWishList(productId)) {
                preferenceManager.removeFromWishList(productId)
                binding.wishListImageView.setImageResource(R.drawable.favorite_24px)
            } else {
                preferenceManager.addToWishList(productId)
                binding.wishListImageView.setImageResource(R.drawable.favorite_filled)
            }
        }

        binding.imageViewUploadButton.setOnClickListener {
            SharePopUp(
                context = requireContext(),
                activity = requireActivity(),
                productItem = dataProduct!!,
                lifecycleScope = viewLifecycleOwner.lifecycleScope
            ).show()
        }

//        setupVariants()
        setupYouMayLike()

        resellerViewModel.checkProduct(
            CheckProductRequest(
                productId = productId,
                resellerId = preferenceManager.resellerId?.toIntOrNull() ?: 0
            )
        )
        observeCheckProduct()

        binding.textView3.setOnClickListener {
            findNavController().navigateUp()
        }


        observeProductDetails()

        binding.buttonAddedToCart.setOnClickListener {
            findNavController().navigate(R.id.cartFragment)
        }
        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.selectDateLayout.setOnClickListener {
            showDateRangePicker()
        }

        binding.buttonAddToCart.setOnClickListener {
            if (variantId != 0 && quantityOfVariant != 0) {
                if (selectedSize != null) {
                    addToCartUnified()
                } else {
                    Toast.makeText(requireContext(), "Please select a size", Toast.LENGTH_SHORT)
                        .show()
                }

            } else {
                Toast.makeText(requireContext(), "Please select a variant", Toast.LENGTH_SHORT)
                    .show()
            }
        }
        observeAddToCart()

        binding.buttonBookNow.setOnClickListener {
            if (variantId != 0 && quantityOfVariant != 0) {
                if (selectedSize != null) {
                    val action =
                        ProductDetailsFragmentDirections.actionProductDetailsFragmentToBuyProductFragment(
                            productId = productId,
                            variantId = variantId,
                            productName = productName,
                            variantName = variantName,
                            importPrice = sellingPrice.toString(),
                            imageUrl = imageUrl,
                            selectedSize = selectedSize ?: ""
                        )
                    findNavController().navigate(action)
                }
            } else {
                Toast.makeText(requireContext(), "Please select a variant", Toast.LENGTH_SHORT)
                    .show()
            }
        }

//        binding.buttonBookNow.setOnClickListener {
//            if (variantId != 0 && quantityOfVariant != 0) {
//                if (selectedSize != null) {
//                    if (totalDays != 0) {
//                        walletAndRazorViewModel.bookProduct(
//                            BookingRequest(
//                                UserId = preferenceManager.userId,
//                                productId = productId,
//                                VariantId = variantId,
//                                booking_price = sellingPrice,
//                                productQuantity = quantityOfVariant,
//                                numberOfDays = totalDays,
//                                selectedSize = selectedSize!!
//                            )
//                        )
//                    } else {
//                        Toast.makeText(requireContext(), "Please select date", Toast.LENGTH_SHORT)
//                            .show()
//                    }
//
//                } else {
//                    Toast.makeText(requireContext(), "Please select a size", Toast.LENGTH_SHORT)
//                        .show()
//                }
//
//            } else {
//                Toast.makeText(requireContext(), "Please select a variant", Toast.LENGTH_SHORT)
//                    .show()
//            }
//        }
//        observerBookProduct()
    }

    private fun observeCheckProduct() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                resellerViewModel.checkProduct.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
                                binding.nestedLayout.visibility = View.GONE
                                binding.linearLayout.visibility = View.GONE
                                binding.noData.visibility = View.GONE
                                progressDialog.show()
                                Log.d("Product details", "observeCheckProduct: isLoading")

                            }

                            state.data != null -> {

                                progressDialog.dismiss()
                                homeViewModel.productDetails(
                                    productId,
                                    preferenceManager.resellerId?.toIntOrNull() ?: 0
                                )
                                Log.d("Product details", "observeCheckProduct: data")
                            }

                            state.error != null -> {
                                binding.nestedLayout.visibility = View.GONE
                                binding.linearLayout.visibility = View.GONE
                                binding.noData.visibility = View.VISIBLE
                                progressDialog.dismiss()
                                Log.d("Product details", "observeCheckProduct: error")
                            }
                        }
                    }


                }
            }
        }
    }

    private fun observerBookProduct() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                walletAndRazorViewModel.bookProduct.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when {
                            state.isLoading -> {
                                progressDialog.show()
                            }

                            state.data != null -> {
                                progressDialog.dismiss()
                                val data = state.data
                                data.let { response ->
                                    showSuccessDialog("Product booked Successfully!!")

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

    private fun addToCartUnified() {

        cartViewModel.tryAddToCart(
            CartItems(
                variantId = variantId,
                quantity = quantityOfVariant,
                sellingPrice = sellingPrice,
                note = "",
                selectedSize = selectedSize!!,
                variantName = variantName,
                productName = productName,
                shippingValue = shippingValue,
                imageUrl = imageUrl

            )
        ) { success ->
            if (success) {
                homeViewModel.addToCart(
                    AddToCartRequest(
                        VariantId = variantId,
                        quantity = quantityOfVariant,
                        selectedSize = selectedSize!!
                    )
                )
            } else {
                Toast.makeText(context, "Already exist", Toast.LENGTH_SHORT).show()
            }
        }


    }

    private fun observeAddToCart() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                homeViewModel.addToCart.collect { state ->
                    when {
                        state.isLoading -> {
                            Log.d("Add to cart", "observeAddToCart: loading")
                        }

                        state.data != null -> {
                            Log.d("Add to cart", "observeAddToCart: ${state.data.message}")
                            Toast.makeText(requireContext(), state.data.message, Toast.LENGTH_SHORT)
                                .show()
                            binding.buttonAddToCart.visibility = View.GONE
                            binding.buttonAddedToCart.visibility = View.VISIBLE
                        }

                        state.error != null -> {
                            Log.d("Add to cart", "observeAddToCart: ${state.error}")
                            Toast.makeText(requireContext(), state.error, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }

    }

    private fun observeProductDetails() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                homeViewModel.productDetails.collect { state ->
                    when {
                        state.isLoading -> {
                            binding.nestedLayout.visibility = View.GONE
                            binding.linearLayout.visibility = View.GONE
                            binding.noData.visibility = View.GONE
                            progressDialog.show()
                        }

                        state.data != null -> {
                            binding.nestedLayout.visibility = View.VISIBLE
                            binding.linearLayout.visibility = View.VISIBLE
                            binding.noData.visibility = View.GONE
                            progressDialog.dismiss()
                            val data = state.data.data
                            dataProduct = data.product
                            shippingValue = data.product.shipping_value?.toIntOrNull() ?: 0
                            productName = data.product.name
                            binding.productName.text = productName
                            binding.priceTextView.text =
                                "₹${data.product.variants.firstOrNull()?.imported_product?.reseller_price ?: data.product.variants.firstOrNull()?.price}.00"
                            binding.priceCutTextView.text =
                                "₹${data.product.variants.firstOrNull()?.imported_product?.reseller_strike_price ?: data.product.variants.firstOrNull()?.strike_price}.00"
                            binding.priceCutTextView.paintFlags =
                                binding.priceCutTextView.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                            if (data.product.cod_enabled) binding.codTextView.visibility =
                                View.VISIBLE else binding.codTextView.visibility = View.GONE

                            val rawDescription = data.product.description
                            val cleanText = HtmlCompat.fromHtml(
                                rawDescription!!,
                                HtmlCompat.FROM_HTML_MODE_LEGACY
                            ).toString()
                            binding.productDescription.text = cleanText

                            Glide.with(requireContext()).load(data.product.thumbnail?.url)
                                .placeholder(R.drawable.dummy).into(binding.thumbnailImage)
                            binding.galleryImageLayout.removeAllViews()

                            data.product.gallery?.forEach { media ->
                                val imageView = ImageView(requireContext()).apply {
                                    layoutParams = LinearLayout.LayoutParams(200, 200).apply {
                                        marginEnd = 8
                                    }
                                    scaleType = ImageView.ScaleType.CENTER_CROP
                                    Glide.with(this)
                                        .load(media.url)
                                        .into(this)
                                }
                                // Click → set this image as the main thumbnail
                                imageView.setOnClickListener {
                                    Glide.with(requireContext())
                                        .load(media.url)
                                        .placeholder(R.drawable.dummy)
                                        .into(binding.thumbnailImage)
                                }
                                binding.galleryImageLayout.addView(imageView)
                            }

                            val variantList = data.product.variants
                                .filter { variant ->
                                    val status = variant.booking_products?.bookStatus
                                    status == null || status.equals("ACTIVE", ignoreCase = true)
                                }
                                .map { variant ->
                                    Variant(
                                        id = variant.id,
                                        name = variant.name,
                                        price = "${variant.imported_product?.reseller_price ?: variant.price}",
                                        cutPrice = variant.strike_price,
                                        imageUrl = variant.thumbnail?.url,
                                        stock = variant.quantity,
                                        primaryAttribute = variant.primary_attribute,
                                        secondaryAttribute = variant.secondary_attribute
                                    )
                                }
                            setupVariants(variantList)

                            adapterReview = ReviewsAdapter()
                            binding.rvReviews.layoutManager = LinearLayoutManager(requireContext())
                            binding.rvReviews.adapter = adapterReview

                            binding.rvReviews.adapter = adapterReview.withLoadStateFooter(
                                footer = ReviewLoadStateAdapter { adapterReview.retry() }
                            )

                            // Listen for data load changes
                            adapterReview.addLoadStateListener { loadState ->
                                val isListEmpty = adapterReview.itemCount == 0 &&
                                        loadState.refresh is LoadState.NotLoading &&
                                        loadState.append.endOfPaginationReached

                                binding.reviewAndRatingLayout.visibility =
                                    if (isListEmpty) View.GONE else View.VISIBLE
                            }

                            lifecycleScope.launch {
                                reviewViewModel.getProductReviews(productId = data.product.id)
                                    .collectLatest { pagingData ->
                                        adapterReview.submitData(pagingData)
                                    }
                            }

                            viewLifecycleOwner.lifecycleScope.launch {
                                reviewViewModel.summaryFlow.collect { summary ->
                                    summary?.let {
                                        setSummaryData(it)
                                    }
                                }
                            }

                        }

                        state.error != null -> {
                            binding.nestedLayout.visibility = View.GONE
                            binding.linearLayout.visibility = View.GONE
                            binding.noData.visibility = View.VISIBLE
                            progressDialog.show()
                            Toast.makeText(requireContext(), state.error, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }

    }

    private fun setSummaryData(summary: Summary?) = with(summaryBinding) {

        if (summary == null ||
            summary.avgRating.isNullOrEmpty() ||
            summary.totalRatings == 0
        ) {
            // hide layout when no rating data
            binding.reviewAndRatingLayout.visibility = View.GONE
            return@with
        }

        binding.reviewAndRatingLayout.visibility = View.VISIBLE

        // --- 1️⃣ Average and total ---
        val avgRating = summary.avgRating.toFloatOrNull() ?: 0f
        tvAverage.text = summary.avgRating
        tvTotalRatings.text = "(${summary?.totalRatings} ratings)"
        ratingBarSummary.rating = avgRating

        // --- 2️⃣ Individual star counts ---
        val ratings = summary.ratings
        tv5Count.text = ratings?.five?.toString() ?: "0"
        tv4Count.text = ratings?.four?.toString() ?: "0"
        tv3Count.text = ratings?.three?.toString() ?: "0"
        tv2Count.text = ratings?.two?.toString() ?: "0"
        tv1Count.text = ratings?.one?.toString() ?: "0"

        // --- 3️⃣ Progress calculation ---
        val total = summary.totalRatings?.takeIf { it > 0 } ?: 1 // avoid divide by zero

        prog5.progress = (ratings?.five ?: 0) * 100 / total
        prog4.progress = (ratings?.four ?: 0) * 100 / total
        prog3.progress = (ratings?.three ?: 0) * 100 / total
        prog2.progress = (ratings?.two ?: 0) * 100 / total
        prog1.progress = (ratings?.one ?: 0) * 100 / total

        btnWriteReview.setOnClickListener {
            val bottomSheet = AddReviewBottomSheet(productId = productId) // pass actual productId
            bottomSheet.show(parentFragmentManager, "AddReviewBottomSheet")
        }
    }

    private fun setupYouMayLike() {
        adapterYouMayLike = ProductYouMayLikeAdapter(FeatureBrandData.getProducts()) { selected ->

        }
        binding.youMayLikeRecyclerview.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.youMayLikeRecyclerview.adapter = adapterYouMayLike
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupVariants(variant: List<Variant>) {


        adapter = VariantsAdapter(variant) { selected ->
            variantId = selected.id
            quantityOfVariant = 1
            imageUrl = selected.imageUrl!!
            variantName = selected.name!!
            sellingPrice = selected.price!!.toInt()
            selectedSize = null

            // ✅ Now setup sizes for this variant
            val sizes =
                selected.secondaryAttribute?.value ?: emptyList() // depends on your API model
            val sizesAdapter = SizesAdapter(sizes) { selectedSize ->
                this.selectedSize = selectedSize
//                Toast.makeText(requireContext(), "Selected Size: $selectedSize", Toast.LENGTH_SHORT)
//                    .show()
            }

            binding.rvSizes.layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            binding.rvSizes.adapter = sizesAdapter


            binding.priceTextView.text = selected.price
            binding.priceCutTextView.text =
                "₹${selected.cutPrice}.00"
        }

        binding.rvVariants.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        binding.rvVariants.adapter = adapter
    }

    private fun showDateRangePicker() {

        // Disable past dates
        val constraintsBuilder = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointForward.now()) // only future (>= today)


        val builder = MaterialDatePicker.Builder.dateRangePicker()
            .setCalendarConstraints(constraintsBuilder.build())

        val picker = builder.build()

        picker.show(parentFragmentManager, "DateRangePicker")

        picker.addOnPositiveButtonClickListener { dateRange ->
            val start = dateRange.first
            val end = dateRange.second

            startDate = formatDate(start)
            endDate = formatDate(end)

            val formatted = "$startDate - $endDate"
            binding.selectedDate.text = formatted

            totalDays = calculateDays(start, end)
            binding.selectedDays.text = "$totalDays Days"

        }
    }

    private fun calculateDays(start: Long?, end: Long?): Int {
        if (start == null || end == null) return 0
        val oneDayMillis = 24 * 60 * 60 * 1000
        return ((end - start) / oneDayMillis).toInt() + 1
    }

    private fun formatDate(timestamp: Long?): String {
        if (timestamp == null) return ""
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}