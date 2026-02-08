package com.socialseller.hfreseller.ui.category

import android.os.Bundle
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
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.adapter.category.MainCategoryAdapter
import com.socialseller.hfreseller.adapter.category.SubCategoryAdapter
import com.socialseller.hfreseller.data.model.category.MainCategory
import com.socialseller.hfreseller.data.model.category.SubCategory
import com.socialseller.hfreseller.data.viewmodel.home.HomeViewModel
import com.socialseller.hfreseller.databinding.FragmentCategoriesBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class CategoriesFragment : Fragment() {

    private var _binding: FragmentCategoriesBinding? = null
    private val binding get() = _binding!!

    private val homeViewModel: HomeViewModel by viewModels()
    private lateinit var mainAdapter: MainCategoryAdapter
    private lateinit var subAdapter: SubCategoryAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentCategoriesBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        category()

        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.searchCard.setOnClickListener {
            findNavController().navigate(R.id.searchFragment)

        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun category() {

        homeViewModel.getCategories()
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                homeViewModel.categories.collect { state ->
                    when {

                        state.isLoading -> {
                            binding.progressbar.visibility = View.VISIBLE
                            binding.noCategory.visibility = View.GONE

                        }

                        state.data != null -> {

                            binding.progressbar.visibility = View.GONE
                            binding.noCategory.visibility = View.GONE
                            binding.categoryRecyclerView.visibility = View.VISIBLE

                            val categoryData = state.data.data
                            val mainCategoryList = categoryData.map { category ->
                                MainCategory(
                                    id = category.id,
                                    name = category.name,
                                    icon = category.thumbnail.url,
                                    subCategories = category.subCategories.map { sub ->
                                        SubCategory(
                                            id = sub.id,
                                            name = sub.name,
                                            image = sub.thumbnail.url,
                                            numberOfProducts = sub.products.toInt()
                                        )
                                    }
                                )
                            }

                            binding.rvMainCategory.layoutManager =
                                LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
                            binding.rvSubCategory.layoutManager = GridLayoutManager(requireContext(), 3)

                            mainAdapter = MainCategoryAdapter(mainCategoryList) { selectedCategory ->
                                val subCategories = selectedCategory.subCategories
                                if (subCategories.isEmpty()) {
                                    binding.noSubCategory.visibility = View.VISIBLE
                                    binding.rvSubCategory.visibility = View.GONE
                                } else {
                                    binding.noSubCategory.visibility = View.GONE
                                    binding.rvSubCategory.visibility = View.VISIBLE

                                    subAdapter = SubCategoryAdapter(subCategories){ subCategory ->
                                        if (subCategory.numberOfProducts > 0){
                                            val action = CategoriesFragmentDirections.actionCategoriesFragmentToCategoryProductFragment(subCategory.name,subCategory.id,false)
                                            findNavController().navigate(action)
                                        }else{
                                            Toast.makeText(requireContext(), "No product is available", Toast.LENGTH_SHORT).show()
                                        }

                                    }
                                    binding.rvSubCategory.adapter = subAdapter
                                }
                            }

                            binding.rvMainCategory.adapter = mainAdapter
                            binding.rvSubCategory.adapter = SubCategoryAdapter(mainCategoryList.first().subCategories){
                                Toast.makeText(requireContext(), "No product is available", Toast.LENGTH_SHORT).show()
                            }

                        }

                        state.error != null -> {
                            binding.progressbar.visibility = View.GONE
                            binding.categoryRecyclerView.visibility = View.GONE
                            binding.noCategory.visibility = View.VISIBLE
                        }

                    }
                }
            }
        }


    }
}