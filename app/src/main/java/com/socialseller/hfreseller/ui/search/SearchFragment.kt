package com.socialseller.hfreseller.ui.search

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.recyclerview.widget.GridLayoutManager
import com.socialseller.hfreseller.adapter.searchproduct.ProductPagingAdapter
import com.socialseller.hfreseller.data.viewmodel.searchproduct.ProductViewModel
import com.socialseller.hfreseller.databinding.FragmentSearchBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SearchFragment : Fragment() {
    private val viewModel: ProductViewModel by viewModels()
    private lateinit var adapter: ProductPagingAdapter

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private var searchJob: Job? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ProductPagingAdapter{product ->
            Toast.makeText(requireContext(), "${product.name}", Toast.LENGTH_SHORT).show()
        }
        binding.recyclerViewSearch.adapter = adapter
        binding.recyclerViewSearch.layoutManager = GridLayoutManager(requireContext(),2)

        setupSearchBar()
        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }
        binding.noDataButton.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupSearchBar() {
        binding.searchHere.addTextChangedListener { query ->
            searchJob?.cancel()
            if (!query.isNullOrBlank()) {
                searchJob = lifecycleScope.launch {
                    delay(400) // debounce
                    viewModel.search(query.toString()).collectLatest {
                        adapter.submitData(it)
                    }
                }
            }
        }

        lifecycleScope.launch {
            adapter.loadStateFlow.collectLatest { loadStates ->
                binding.progressBar.visibility =
                    if (loadStates.refresh is LoadState.Loading) View.VISIBLE else View.GONE


                // Empty state check (when not loading + no items)
                val isListEmpty =
                    loadStates.refresh is LoadState.NotLoading && adapter.itemCount == 0

                binding.recyclerViewSearch.visibility = if (!isListEmpty) View.VISIBLE else View.GONE
                binding.allNotAvailable.visibility = if (isListEmpty) View.VISIBLE else View.GONE

            }
        }
    }
}