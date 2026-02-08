package com.socialseller.hfreseller.ui.wishlist

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.socialseller.hfreseller.adapter.home.ProductAdapter
import com.socialseller.hfreseller.data.model.Product
import com.socialseller.hfreseller.data.model.ProductVariant
import com.socialseller.hfreseller.data.model.wishlist.SelectedProductsRequest
import com.socialseller.hfreseller.data.viewmodel.home.HomeViewModel
import com.socialseller.hfreseller.databinding.FragmentWishListBinding
import com.socialseller.hfreseller.utility.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class WishListFragment : Fragment() {

    private var _binding: FragmentWishListBinding? = null
    private val binding get() = _binding!!

    private val homeViewModel: HomeViewModel by activityViewModels()

    @Inject
    lateinit var preferenceManager : PreferenceManager
    private lateinit var adapterProduct: ProductAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentWishListBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        preferenceManager = PreferenceManager(requireContext())
//
        val list = preferenceManager.getWishList()
//        if (list.isNotEmpty()){
        homeViewModel.getWishListProduct(SelectedProductsRequest(list))

//        }
        observeWishList()


        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.noDataButton.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun observeWishList() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                homeViewModel.wishList.collect { state ->

                    when{
                        state.isLoading -> {
                            binding.gridLayoutShimmer.visibility = View.VISIBLE //gridLayoutShimmer
                            binding.allNotAvailable.visibility = View.GONE
                        }
                        state.data != null -> {


                            val data = state.data.data
                            Log.d("WishList", "observeWishList: $data")
                            binding.gridLayoutShimmer.visibility = View.GONE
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

                            if (productMap.isNotEmpty()){
                                binding.allNotAvailable.visibility = View.GONE
                                adapterProduct = ProductAdapter(productMap) { product ->
                                    val action =
                                        WishListFragmentDirections.actionWishListFragmentToProductDetailsFragment(
                                            product.id
                                        )
                                    findNavController().navigate(action)
                                }
                                binding.myWishList.apply {
                                    layoutManager = GridLayoutManager(requireContext(), 2)
                                    adapter = this@WishListFragment.adapterProduct
                                    visibility = View.VISIBLE
                                }
                            }else{
                                binding.allNotAvailable.visibility = View.VISIBLE
                                binding.gridLayoutShimmer.visibility = View.GONE
                                binding.myWishList.visibility = View.GONE
                            }

                        }


                        state.error != null -> {
                            binding.gridLayoutShimmer.visibility = View.GONE
                            binding.allNotAvailable.visibility = View.VISIBLE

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