package com.socialseller.hfreseller.ui.category

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialseller.hfreseller.adapter.category.CategoryAdapterTwo
import com.socialseller.hfreseller.data.model.FeatureBrand
import com.socialseller.hfreseller.data.viewmodel.home.HomeViewModel
import com.socialseller.hfreseller.databinding.FragmentCategoryBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CategoryFragment : Fragment() {

    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapterTwo: CategoryAdapterTwo

    private val homeViewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
//        setupViewPager()


        category()

        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun category() {

        homeViewModel.getCategories()
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                homeViewModel.categories.collect { state ->
                    when {
                        state.isLoading -> {
                            binding.categoryShimmer.visibility = View.VISIBLE
                            binding.categoryShimmer.startShimmer()
                        }

                        state.data != null -> {
                            binding.categoryShimmer.visibility = View.GONE
                            binding.categoryShimmer.stopShimmer()

                            val categoryData = state.data.data

                            val category = categoryData.map {
                                FeatureBrand(
                                    id = it.id,
                                    name = it.name,
                                    imageResId = it.thumbnail.url
                                )

                            }

                            adapterTwo = CategoryAdapterTwo(category) { featureBrand ->
                                val id = featureBrand.id
                                val action =
                                    CategoryFragmentDirections.actionCategoryFragmentToCategoryProductFragment(
                                        featureBrand.name,
                                        categoryId = id,
                                        true
                                    )
                                findNavController().navigate(action)
                            }
                            binding.categoryRecyclerView.apply {
                                visibility = View.VISIBLE
                                layoutManager =
                                    LinearLayoutManager(
                                        requireContext(),
                                        LinearLayoutManager.VERTICAL,
                                        false
                                    )
                                adapter = this@CategoryFragment.adapterTwo
                            }

                        }

                        state.error != null -> {
                            binding.categoryShimmer.visibility = View.VISIBLE
                            binding.categoryShimmer.startShimmer()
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

//    private fun setupViewPager() {
//        adapter = CategoryPagerAdapter(this)
//        binding.viewPager.adapter = adapter
//
//        val tabTitles = listOf("Women", "Men", "Kids")
//
//        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
//            tab.text = tabTitles[position]
//        }.attach()
//    }


}