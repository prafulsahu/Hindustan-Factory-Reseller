package com.socialseller.hfreseller.ui.categoryproduct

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
import androidx.recyclerview.widget.GridLayoutManager
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.adapter.home.ProductAdapter
import com.socialseller.hfreseller.data.ProductData
import com.socialseller.hfreseller.data.model.Product
import com.socialseller.hfreseller.data.model.ProductVariant
import com.socialseller.hfreseller.data.viewmodel.home.HomeViewModel
import com.socialseller.hfreseller.databinding.FragmentCategoryProductBinding
import com.socialseller.hfreseller.utility.ToastUtil
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CategoryProductFragment : Fragment() {

    private var _binding: FragmentCategoryProductBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapterProduct: ProductAdapter
    private val homeViewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentCategoryProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val args = CategoryProductFragmentArgs.fromBundle(requireArguments())
        val category = args.category
        val categoryId = args.categoryId
        val isCategory = args.isCategory

        Log.d("Category product", "categoryId: $categoryId")
        binding.categoryText.text = category
//        domesticShipping()

        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }
        if (isCategory) {
            randomProductsFromCategory(categoryId)
        }else{
            randomProductsFromSubcategory(subcategoryId =categoryId)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null

    }

    private fun randomProductsFromCategory(categoryId:Int) {
        homeViewModel.categoryProducts(categoryId)
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                homeViewModel.categoryProducts.collect { state ->
                    when{
                        state.isLoading ->{
                            binding.shimmerOne.visibility = View.VISIBLE
                            binding.shimmerTwo.visibility = View.VISIBLE
                        }
                        state.data != null ->{
                            binding.shimmerOne.visibility = View.GONE
                            binding.shimmerTwo.visibility = View.GONE
                            val products = state.data.data.Product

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
                            if (!productMap.isEmpty()){
                                binding.allNotAvailable.visibility = View.GONE
                                binding.recyclerViewCategoryProduct.visibility = View.VISIBLE

                                adapterProduct = ProductAdapter(productMap) { product ->
                                    val action = CategoryProductFragmentDirections.actionCategoryProductFragmentToProductDetailsFragment(product.id)
                                    findNavController().navigate(action)
                                }
                                binding.recyclerViewCategoryProduct.apply {
                                    layoutManager = GridLayoutManager(requireContext(), 2)
                                    adapter = this@CategoryProductFragment.adapterProduct
                                }
                            }else{
                                binding.allNotAvailable.visibility = View.VISIBLE
                                binding.recyclerViewCategoryProduct.visibility = View.GONE
                            }


                        }
                        state.error != null ->{
                            binding.allNotAvailable.visibility = View.VISIBLE
                            binding.recyclerViewCategoryProduct.visibility = View.GONE
//                            binding.shimmerTrendingRandom.visibility = View.VISIBLE
                            ToastUtil.showWarningToast(requireContext(), state.error)
                            Log.d("Category product", "trendingProduct: ${state.error}")
                        }
                    }
                }
            }
        }
    }

    private fun randomProductsFromSubcategory(subcategoryId:Int) {
        homeViewModel.subcategoryProducts(subcategoryId)
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                homeViewModel.subcategoryProducts.collect { state ->
                    when{
                        state.isLoading ->{
                            binding.shimmerOne.visibility = View.VISIBLE
                            binding.shimmerTwo.visibility = View.VISIBLE
                        }
                        state.data != null ->{
                            binding.shimmerOne.visibility = View.GONE
                            binding.shimmerTwo.visibility = View.GONE
                            val products = state.data.data?.products

                            val productMap = products?.map { products ->
                                Product(
                                    id = products.id!!,
                                    name = products.name!!,
                                    price = products.variants?.firstOrNull()!!.price!!.toDouble(),
                                    rating = products.rating.toString(),
                                    imageThumbnail = products.thumbnail!!.url!!,
                                    totalReviews = "2",
                                    isFavorite = false,
                                    variants = products.variants.map { v ->
                                        ProductVariant(
                                            colorName = v.name!!,
                                            colorHexCode = v.primary_attribute?.hex_code,
                                            imageResId = v.thumbnail?.url
                                        )
                                    }
                                )
                            }
                            if (!productMap.isNullOrEmpty()){
                                binding.allNotAvailable.visibility = View.GONE
                                binding.recyclerViewCategoryProduct.visibility = View.VISIBLE

                                adapterProduct = ProductAdapter(productMap) { product ->
                                    val action = CategoryProductFragmentDirections.actionCategoryProductFragmentToProductDetailsFragment(product.id)
                                    findNavController().navigate(action)
                                }
                                binding.recyclerViewCategoryProduct.apply {
                                    layoutManager = GridLayoutManager(requireContext(), 2)
                                    adapter = this@CategoryProductFragment.adapterProduct
                                }
                            }else{
                                binding.allNotAvailable.visibility = View.VISIBLE
                                binding.recyclerViewCategoryProduct.visibility = View.GONE
                            }


                        }
                        state.error != null ->{
                            binding.allNotAvailable.visibility = View.VISIBLE
                            binding.recyclerViewCategoryProduct.visibility = View.GONE
//                            binding.shimmerTrendingRandom.visibility = View.VISIBLE
                            ToastUtil.showWarningToast(requireContext(), state.error)
                            Log.d("Category product", "trendingProduct: ${state.error}")
                        }
                    }
                }
            }
        }
    }

    private fun domesticShipping() {
        adapterProduct = ProductAdapter(ProductData.productsDealsForYou){
            findNavController().navigate(R.id.productDetailsFragment)
        }
        binding.recyclerViewCategoryProduct.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = this@CategoryProductFragment.adapterProduct
        }
    }
}