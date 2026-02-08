package com.socialseller.hfreseller.ui.home

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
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
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.adapter.home.BannerAdapter
import com.socialseller.hfreseller.adapter.home.FeatureBrandAdapter
import com.socialseller.hfreseller.adapter.home.FeatureProductAdapter
import com.socialseller.hfreseller.adapter.home.ProductAdapter
import com.socialseller.hfreseller.adapter.home.ProductTwoAdapter
import com.socialseller.hfreseller.data.ProductData
import com.socialseller.hfreseller.data.model.FeatureBrand
import com.socialseller.hfreseller.data.model.Product
import com.socialseller.hfreseller.data.model.ProductVariant
import com.socialseller.hfreseller.data.viewmodel.home.HomeViewModel
import com.socialseller.hfreseller.databinding.FragmentHomeBinding
import com.socialseller.hfreseller.utility.PreferenceManager
import com.socialseller.hfreseller.utility.ProgressDialog
import com.socialseller.hfreseller.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null

    private lateinit var adapter: FeatureBrandAdapter
    private lateinit var adapterFeatureProduct: FeatureProductAdapter

    @Inject
    lateinit var preferenceManager: PreferenceManager

    private lateinit var progressDialog: ProgressDialog

    private val viewmodel: HomeViewModel by viewModels()
    private lateinit var adapterProduct: ProductAdapter
    private lateinit var adapterProductTwo: ProductTwoAdapter
    private val binding get() = _binding!!
    private val handlers = Handler(Looper.getMainLooper())
    private var hintIndex = 0
    private var bannerImages: List<String> = emptyList()
    private var category: List<FeatureBrand> = emptyList()
    private var currentPage = 0
    private val delay: Long = 3000 // 3 seconds

    private val hintList = listOf(
        "Search products...",
        "Try 'Shoes' or 'Bags'",
        "Find your favorite brand",
        "Search by category",
        "Looking for offers?"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressDialog = ProgressDialog(requireContext())
        preferenceManager = PreferenceManager(requireContext())


        startHintRotation()


        imageSlider()

        brandFeature()

        featuredCollection()

//        domesticShipping()

        trendingProduct()

//        dealsForYou()

//        randomProducts()
        gerResellerProducts()

        binding.homeWishList.setOnClickListener {
            findNavController().navigate(R.id.wishListFragment)
        }

        binding.categoryViewMore.setOnClickListener {
            findNavController().navigate(R.id.categoryFragment)
        }

        binding.searchBox.setOnClickListener {
            findNavController().navigate(R.id.searchFragment)
            Toast.makeText(requireContext(), "Search", Toast.LENGTH_SHORT).show()
        }
        binding.textViewSearchHere.setOnClickListener {
            findNavController().navigate(R.id.searchFragment)

        }

        binding.whatsappImageView.setOnClickListener {
            val mobileNumber = "919343627496"
            val url = "https://wa.me/$mobileNumber" // WhatsApp official deep link

            try {
                val intent = Intent(Intent.ACTION_VIEW)
                intent.data = Uri.parse(url)
                intent.setPackage("com.whatsapp") // Ensure only WhatsApp handles this
                startActivity(intent)
            } catch (e: Exception) {
                // If WhatsApp is not installed
                Toast.makeText(
                    requireContext(),
                    "WhatsApp not installed on this device",
                    Toast.LENGTH_SHORT
                ).show()
            }

        }


    }

    private fun startHintRotation() {
        val runnable = object : Runnable {
            override fun run() {
                binding.textViewSearchHere.text = hintList[hintIndex]
                hintIndex = (hintIndex + 1) % hintList.size
                handlers.postDelayed(this, 3000) // change every 3 seconds
            }
        }
        handlers.post(runnable)
    }

    private fun dealsForYou() {
        adapterProduct = ProductAdapter(ProductData.productsDealsForYou) {
            findNavController().navigate(R.id.productDetailsFragment)
        }
        binding.recyclerViewDealsForYou.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = this@HomeFragment.adapterProduct
        }
    }

    private fun randomProducts() {
        viewmodel.randomProducts(10)
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.randomProduct.collect { state ->
                    when {
                        state.isLoading -> {
                            binding.shimmerTrendingRandom.visibility = View.VISIBLE
                        }

                        state.data != null -> {
                            binding.shimmerTrendingRandom.visibility = View.GONE
                            binding.layoutRandom.visibility = View.VISIBLE
                            binding.recyclerViewDealsForYou.visibility = View.VISIBLE
                            val products = state.data.data

                            val productMap = products.map {
                                Product(
                                    id = it.id,
                                    name = it.name,
                                    price = it.variants.firstOrNull()!!.price!!.toDouble(),
                                    rating = it.rating.toString(),
                                    imageThumbnail = it.thumbnail!!.url!!,
                                    totalReviews = "2",
                                    isFavorite = false,
                                    variants = it.variants.map { v ->
                                        ProductVariant(
                                            colorName = v.name,
                                            colorHexCode = v.primary_attribute?.hex_code,
                                            imageResId = v.thumbnail?.url
                                        )
                                    }
                                )
                            }

                            adapterProduct = ProductAdapter(productMap) { product ->
                                val action =
                                    HomeFragmentDirections.actionHomeFragmentToProductDetailsFragment(
                                        product.id
                                    )
                                findNavController().navigate(action)
                            }
                            binding.recyclerViewDealsForYou.apply {
                                layoutManager = GridLayoutManager(requireContext(), 2)
                                adapter = this@HomeFragment.adapterProduct
                            }

                            binding.recyclerViewDomesticShipping.apply {
                                layoutManager = GridLayoutManager(requireContext(), 2)
                                adapter = this@HomeFragment.adapterProduct
                            }
                        }

                        state.error != null -> {
                            binding.shimmerTrendingRandom.visibility = View.VISIBLE
                            ToastUtil.showWarningToast(requireContext(), state.error)
                            Log.d("Trending product", "trendingProduct: ${state.error}")
                        }
                    }
                }
            }
        }
    }

    private fun gerResellerProducts() {
        viewmodel.getResellerProducts(preferenceManager.resellerId.toString())

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.getResellerProducts.collect { state ->
                    when{
                        state.isLoading -> {
                            binding.shimmerTrending.visibility = View.VISIBLE
                        }

                        state.data != null -> {
                            binding.shimmerTrendingRandom.visibility = View.GONE
                            binding.layoutRandom.visibility = View.VISIBLE
                            binding.recyclerViewDealsForYou.visibility = View.VISIBLE
                            val products = state.data.data

                            // ✅ Filter out expired variants before mapping
                            val productMap = products.mapNotNull { product ->
                                // Filter active variants only
                                val activeVariants = product.variants
                                    ?.filter { variant ->
                                        val status = variant.booking_products?.bookStatus
                                        status == null || status.equals("ACTIVE", ignoreCase = true)
                                    }
                                    ?.takeIf { it.isNotEmpty() }

                                // Skip product if it has no active variants
                                if (activeVariants.isNullOrEmpty()) return@mapNotNull null

                                Product(
                                    id = product.id,
                                    name = product.name,
                                    price = activeVariants.first().imported_product?.reseller_price?.toDouble() ?: activeVariants.first().price?.toDouble(),
                                    rating = product.rating?.toString() ?: "0",
                                    imageThumbnail = product.thumbnail?.url ?: "",
                                    totalReviews = "2",
                                    isFavorite = false,
                                    variants = activeVariants.map { v ->
                                        ProductVariant(
                                            colorName = v.name,
                                            colorHexCode = v.primary_attribute?.hex_code,
                                            imageResId = v.thumbnail?.url
                                        )
                                    }
                                )
                            }

                            adapterProduct = ProductAdapter(productMap) { product ->
                                val action =
                                    HomeFragmentDirections.actionHomeFragmentToProductDetailsFragment(
                                        product.id
                                    )
                                findNavController().navigate(action)
                            }
                            binding.recyclerViewDealsForYou.apply {
                                layoutManager = GridLayoutManager(requireContext(), 2)
                                adapter = this@HomeFragment.adapterProduct
                            }

                            binding.recyclerViewDomesticShipping.apply {
                                layoutManager = GridLayoutManager(requireContext(), 2)
                                adapter = this@HomeFragment.adapterProduct
                            }
                        }

                        state.error != null -> {
                            binding.shimmerTrendingRandom.visibility = View.VISIBLE
                            ToastUtil.showWarningToast(requireContext(), state.error)
                            Log.d("Trending product", "trendingProduct: ${state.error}")
                        }
                    }
                }
            }
        }

    }

    private fun trendingProduct() {

        viewmodel.getTrendingProduct(4)

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.trendingProduct.collect { state ->
                    when {
                        state.isLoading -> {
                            binding.shimmerTrending.visibility = View.VISIBLE
                        }

                        state.data != null -> {
                            binding.shimmerTrending.visibility = View.GONE
                            binding.trendingLayout.visibility = View.GONE
                            binding.recyclerViewTrendingProduct.visibility = View.GONE
                            val products = state.data.data

                            val productMap = products.map {
                                Product(
                                    id = it.id,
                                    name = it.name,
                                    price = it.variants.firstOrNull()!!.price!!.toDouble(),
                                    rating = it.rating.toString(),
                                    imageThumbnail = it.thumbnail!!.url!!,
                                    totalReviews = "2",
                                    isFavorite = false,
                                    variants = it.variants.map { v ->
                                        ProductVariant(
                                            colorName = v.name,
                                            colorHexCode = v.primary_attribute?.hex_code,
                                            imageResId = v.thumbnail?.url
                                        )
                                    }
                                )
                            }

                            adapterProductTwo = ProductTwoAdapter(productMap) { product ->
                                val action =
                                    HomeFragmentDirections.actionHomeFragmentToProductDetailsFragment(
                                        product.id
                                    )
                                findNavController().navigate(action)
                            }
                            binding.recyclerViewTrendingProduct.apply {
                                layoutManager =
                                    LinearLayoutManager(
                                        requireContext(),
                                        LinearLayoutManager.HORIZONTAL,
                                        false
                                    )
                                adapter = this@HomeFragment.adapterProductTwo
                            }
                        }

                        state.error != null -> {
                            binding.shimmerTrending.visibility = View.GONE
                            binding.trendingLayout.visibility = View.GONE
                            binding.recyclerViewTrendingProduct.visibility = View.GONE
                            Log.d("Trending product", "trendingProduct: ${state.error}")
                        }
                    }
                }
            }
        }


    }


    private fun domesticShipping() {
        adapterProduct = ProductAdapter(ProductData.products) {
            findNavController().navigate(R.id.productDetailsFragment)
        }
        binding.recyclerViewDomesticShipping.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = this@HomeFragment.adapterProduct
        }
    }

    private fun featuredCollection() {

        viewmodel.getCollections()
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.collection.collect { state ->
                    when {
                        state.isLoading -> {
                            binding.collectionShimmer.startShimmer()
                        }

                        state.data != null -> {
                            binding.collectionShimmer.stopShimmer()
                            binding.collectionShimmer.visibility = View.GONE
                            binding.recyclerViewFeatureProductOne.visibility = View.VISIBLE
                            binding.headingFeaturedCollection.visibility = View.VISIBLE
                            val collections = state.data.data
                            val product = collections.map {
                                FeatureBrand(
                                    id = it.id,
                                    name = it.name,
                                    imageResId = it.thumbnail?.url
                                )
                            }

                            adapterFeatureProduct = FeatureProductAdapter(product)
                            binding.recyclerViewFeatureProductOne.apply {
                                layoutManager = GridLayoutManager(requireContext(), 4)
                                adapter = this@HomeFragment.adapterFeatureProduct
                            }

                        }

                        state.error != null -> {
                            ToastUtil.showWarningToast(requireContext(), state.error)
                        }

                    }
                }
            }
        }


    }

    private fun brandFeature() {

        viewmodel.getCategories()
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.categories.collect { state ->
                    when {
                        state.isLoading -> {
                            binding.brandShimmer.startShimmer()
                        }

                        state.data != null -> {
                            binding.brandShimmer.stopShimmer()

                            binding.brandShimmer.visibility = View.GONE
                            binding.recyclerViewFeatureBrand.visibility = View.VISIBLE
                            binding.featureBrandHeading.visibility = View.VISIBLE
                            val categories = state.data.data

                            category = categories.map {
                                FeatureBrand(
                                    id = it.id,
                                    name = it.name,
                                    imageResId = it.thumbnail.url
                                )
                            }

                            adapter = FeatureBrandAdapter(category) { featureBrand ->

                                val action =
                                    HomeFragmentDirections.actionHomeFragmentToCategoryProductFragment(
                                        category = featureBrand.name,
                                        categoryId = featureBrand.id,
                                        true
                                    )
                                findNavController().navigate(action)

                            }
                            binding.recyclerViewFeatureBrand.apply {
                                layoutManager = GridLayoutManager(requireContext(), 4)
                                adapter = this@HomeFragment.adapter
                            }

                        }

                        state.error != null -> {
                            ToastUtil.showWarningToast(requireContext(), state.error)
                        }

                    }
                }
            }
        }


    }

    private fun imageSlider() {

        viewmodel.getBanners()

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewmodel.bannerState.collect { state ->
                    when {
                        state.isLoading -> {
                            // Show shimmer / loader
                            binding.bannerShimmer.startShimmer()

                        }

                        state.data != null -> {
                            binding.bannerShimmer.stopShimmer()

                            binding.bannerShimmer.visibility = View.GONE
                            binding.viewPager.visibility = View.VISIBLE


                            val banners = state.data.data
                            Log.d("Banner images", "imageSlider: ${state.data}")
                            bannerImages = banners.mapNotNull { it.mobile_thumbnail?.url }

                            binding.viewPager.adapter = BannerAdapter(bannerImages)

                            // Attach mediator ONLY after adapter is set
                            TabLayoutMediator(
                                binding.tabLayout,
                                binding.viewPager
                            ) { tab, position ->
                                tab.setIcon(R.drawable.tab_selector)
                            }.attach()

                            // Apply tab margins
                            for (i in 0 until binding.tabLayout.tabCount) {
                                val tab =
                                    (binding.tabLayout.getChildAt(0) as ViewGroup).getChildAt(i)
                                val layoutParams = tab.layoutParams as ViewGroup.MarginLayoutParams
                                layoutParams.setMargins(2, 0, 2, 0)
                                tab.layoutParams = layoutParams
                            }


                            // 🔄 Auto-slide using coroutine (lifecycle-aware)
                            launch {
                                while (bannerImages.isNotEmpty()) {
                                    delay(delay) // 3 seconds
                                    val next =
                                        (binding.viewPager.currentItem + 1) % bannerImages.size
                                    binding.viewPager.setCurrentItem(next, true)
                                }
                            }
                        }

                        state.error != null -> {
                            ToastUtil.showWarningToast(requireContext(), state.error)
                            Log.d("Banner images", "imageSlider: ${state.error}")
                        }
                    }
                }
            }
        }


        // Track manual swipes
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                currentPage = position
            }
        })

    }

    override fun onDestroyView() {
        super.onDestroyView()
        handlers.removeCallbacksAndMessages(null)
        _binding = null
    }


}